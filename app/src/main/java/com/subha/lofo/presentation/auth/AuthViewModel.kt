package com.subha.lofo.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subha.lofo.data.network.SupabaseClient
import com.subha.lofo.domain.model.Post
import com.subha.lofo.domain.model.Profile
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.OTP
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class UserStats(val posts: Int = 0, val likes: Int = 0, val comments: Int = 0)

// NEW: Ultra-lightweight model just for counting!
@kotlinx.serialization.Serializable
data class CountModel(val id: String)

@kotlinx.serialization.Serializable
data class SavedPostRecord(
    @kotlinx.serialization.SerialName("post_id") val postId: String,
    @kotlinx.serialization.SerialName("posts") val post: Post? = null
)

class AuthViewModel : ViewModel() {
    private val supabase = SupabaseClient.client

    var savedEmail: String = ""

    private val _userProfile = MutableStateFlow<Profile?>(null)
    val userProfile: StateFlow<Profile?> = _userProfile.asStateFlow()

    private val _userStats = MutableStateFlow(UserStats())
    val userStats: StateFlow<UserStats> = _userStats.asStateFlow()

    private val _myPosts = MutableStateFlow<List<Post>>(emptyList())
    val myPosts: StateFlow<List<Post>> = _myPosts.asStateFlow()

    private val _savedPosts = MutableStateFlow<List<Post>>(emptyList())
    val savedPosts: StateFlow<List<Post>> = _savedPosts.asStateFlow()

    // The Pre-fetch initialization block
    init {
        // As soon as this ViewModel is created (app launch), silently check if there's
        // an active session and grab the profile data immediately.
        viewModelScope.launch {
            try {
                supabase.auth.awaitInitialization()
                if (supabase.auth.currentUserOrNull() != null) {
                    fetchUserProfile()
                }
            } catch (e: Exception) {
                println("Auth Initialization failed: ${e.message}")
            }
        }
    }

    fun sendOtp(email: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                savedEmail = email
                supabase.auth.signInWith(OTP) {
                    this.email = email
                }
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
                onError(e.localizedMessage ?: "Unknown error occurred")
            }
        }
    }

    fun verifyOtp(email: String, otp: String, onSuccess: (Boolean) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                supabase.auth.verifyEmailOtp(
                    type = OtpType.Email.MAGIC_LINK,
                    email = email,
                    token = otp
                )

                val user = supabase.auth.currentUserOrNull()
                val hasProfile = try {
                    val profile = supabase.from("profiles")
                        .select { filter { eq("id", user?.id ?: "") } }
                        .decodeSingleOrNull<Profile>()

                    profile != null && profile.registrationNumber != null
                } catch (e: Exception) {
                    false
                }

                // If they just logged in successfully, fetch their profile data instantly!
                if (hasProfile) {
                    fetchUserProfile()
                }

                withContext(Dispatchers.Main) {
                    onSuccess(hasProfile)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onError(e.message ?: "Invalid OTP Code")
                }
            }
        }
    }

    fun checkAuthStatus(onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                SupabaseClient.client.auth.awaitInitialization()
                val isLoggedIn = SupabaseClient.client.auth.currentUserOrNull() != null
                onResult(isLoggedIn)
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                supabase.auth.signOut()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                onComplete()
            }
        }
    }

    fun saveProfileData(
        fullName: String,
        regNo: String,
        department: String,
        dob: String,
        semester: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val currentUser = SupabaseClient.client.auth.currentUserOrNull()

                if (currentUser == null) {
                    onError("Error: User is not logged in.")
                    return@launch
                }

                val updatedProfile = Profile(
                    id = currentUser.id,
                    fullName = fullName,
                    registrationNumber = regNo,
                    department = department,
                    dob = dob,
                    semester = semester
                )

                SupabaseClient.client.postgrest["profiles"].upsert(updatedProfile)

                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
                onError(e.message ?: "An unknown error occurred.")
            }
        }
    }

    fun fetchUserProfile() {
        viewModelScope.launch {
            try {
                val user = SupabaseClient.client.auth.currentUserOrNull()

                if (user != null) {
                    val profile = SupabaseClient.client.from("profiles")
                        .select { filter { eq("id", user.id) } }
                        .decodeSingle<Profile>()

                    _userProfile.value = profile

                    try {
                        // 1. Fetch user's own posts (we need the full data for the "My Posts" sheet)
                        val fetchedPosts = SupabaseClient.client.from("posts")
                            .select(columns = Columns.raw("*, profiles!posts_author_id_fkey(*)")) {
                                filter { eq("author_id", user.id) }
                            }
                            .decodeList<Post>()

                        _myPosts.value = fetchedPosts

                        // 2. OPTIMIZATION: Fetch ONLY the IDs for likes and comments to save massive bandwidth
                        val fetchedLikes = SupabaseClient.client.from("likes")
                            .select(columns = Columns.raw("id")) { filter { eq("user_id", user.id) } }
                            .decodeList<CountModel>()

                        val fetchedComments = SupabaseClient.client.from("comments")
                            .select(columns = Columns.raw("id")) { filter { eq("author_id", user.id) } }
                            .decodeList<CountModel>()

                        // Update the instantly available stats
                        _userStats.value = UserStats(
                            posts = fetchedPosts.size,
                            likes = fetchedLikes.size,
                            comments = fetchedComments.size
                        )

                        // 3. Fetch Saved Posts (Need full data for the saved sheet)
                        val fetchedSaves = SupabaseClient.client.from("saves")
                            .select(columns = Columns.raw("post_id, posts(*, profiles!posts_author_id_fkey(*))")) {
                                filter { eq("user_id", user.id) }
                            }
                            .decodeList<SavedPostRecord>()

                        _savedPosts.value = fetchedSaves.mapNotNull { it.post }

                    } catch (e: Exception) {
                        println("🚨 STATS/SAVES FETCH ERROR: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                println("🚨 FETCH ERROR: ${e.message}")
            }
        }
    }

    fun deletePost(postId: String, context: android.content.Context) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                SupabaseClient.client.from("posts").delete {
                    filter { eq("id", postId) }
                }

                withContext(Dispatchers.Main) {
                    val updatedList = _myPosts.value.filter { it.id != postId }
                    _myPosts.value = updatedList
                    _userStats.value = _userStats.value.copy(posts = updatedList.size)
                    android.widget.Toast.makeText(context, "Post deleted successfully", android.widget.Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    android.widget.Toast.makeText(context, "Failed to delete: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun unsavePost(postId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val user = SupabaseClient.client.auth.currentUserOrNull() ?: return@launch
                SupabaseClient.client.from("saves").delete {
                    filter {
                        eq("user_id", user.id)
                        eq("post_id", postId)
                    }
                }

                withContext(Dispatchers.Main) {
                    _savedPosts.value = _savedPosts.value.filter { it.id != postId }
                }
            } catch (e: Exception) {
                println("🚨 UNSAVE ERROR: ${e.message}")
            }
        }
    }

    fun uploadAvatar(uri: android.net.Uri, context: android.content.Context) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val userId = SupabaseClient.client.auth.currentUserOrNull()?.id
                if (userId == null) return@launch

                val imageBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (imageBytes == null) throw Exception("Could not read image from gallery.")

                val fileName = "${userId}_avatar.jpg"
                val bucket = SupabaseClient.client.storage.from("avatars")

                bucket.upload(fileName, imageBytes) { upsert = true }

                val publicUrl = bucket.publicUrl(fileName) + "?t=${System.currentTimeMillis()}"

                SupabaseClient.client.postgrest["profiles"]
                    .update({ set("avatar_url", publicUrl) }) { filter { eq("id", userId) } }

                withContext(Dispatchers.Main) {
                    fetchUserProfile()
                    android.widget.Toast.makeText(context, "Profile picture updated!", android.widget.Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    android.widget.Toast.makeText(context, "Upload failed: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}