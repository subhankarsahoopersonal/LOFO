package com.subha.lofo.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subha.lofo.data.network.SupabaseClient
import com.subha.lofo.domain.model.Comment
import com.subha.lofo.domain.model.Like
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

// NEW: Data class to hold the live statistics
data class UserStats(val posts: Int = 0, val likes: Int = 0, val comments: Int = 0)

class AuthViewModel : ViewModel() {
    private val supabase = SupabaseClient.client

    var savedEmail: String = ""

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
                android.util.Log.e("SupabaseAuth", "OTP Error: ${e.message}", e)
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
                    profile != null
                } catch (e: Exception) {
                    false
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
                val currentUser = com.subha.lofo.data.network.SupabaseClient.client
                    .auth.currentUserOrNull()

                if (currentUser == null) {
                    onError("Error: User is not logged in.")
                    return@launch
                }

                val updatedProfile = com.subha.lofo.domain.model.Profile(
                    id = currentUser.id,
                    fullName = fullName,
                    registrationNumber = regNo,
                    department = department,
                    dob = dob,
                    semester = semester
                )

                com.subha.lofo.data.network.SupabaseClient.client
                    .postgrest["profiles"]
                    .upsert(updatedProfile)

                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
                onError(e.message ?: "An unknown error occurred.")
            }
        }
    }

    private val _userProfile = MutableStateFlow<Profile?>(null)
    val userProfile: StateFlow<Profile?> = _userProfile.asStateFlow()

    // NEW: StateFlow to hold the live counts
    private val _userStats = MutableStateFlow(UserStats())
    val userStats: StateFlow<UserStats> = _userStats.asStateFlow()

    fun fetchUserProfile() {
        viewModelScope.launch {
            try {
                val user = SupabaseClient.client.auth.currentUserOrNull()

                if (user != null) {
                    val profile = SupabaseClient.client.from("profiles")
                        .select { filter { eq("id", user.id) } }
                        .decodeSingle<Profile>()

                    _userProfile.value = profile

                    // NEW: Fetch all statistics using the same safe shapes we built for the Home feed
                    try {
                        val fetchedPosts = SupabaseClient.client.from("posts")
                            .select(columns = Columns.raw("*, profiles(*)")) { filter { eq("author_id", user.id) } }
                            .decodeList<Post>()

                        val fetchedLikes = SupabaseClient.client.from("likes")
                            .select { filter { eq("user_id", user.id) } }
                            .decodeList<Like>()

                        val fetchedComments = SupabaseClient.client.from("comments")
                            .select(columns = Columns.raw("*, profiles(*)")) { filter { eq("author_id", user.id) } }
                            .decodeList<Comment>()

                        _userStats.value = UserStats(
                            posts = fetchedPosts.size,
                            likes = fetchedLikes.size,
                            comments = fetchedComments.size
                        )
                    } catch (e: Exception) {
                        println("STATS FETCH ERROR: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                println("FETCH ERROR: ${e.message}")
            }
        }
    }

    fun uploadAvatar(uri: android.net.Uri, context: android.content.Context) {
        // Dispatchers.IO moves this heavy work off the UI thread!
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val userId = SupabaseClient.client.auth.currentUserOrNull()?.id
                if (userId == null) return@launch

                // 1. Read the image bytes safely in the background
                val imageBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (imageBytes == null) throw Exception("Could not read image from gallery.")

                val fileName = "${userId}_avatar.jpg"
                val bucket = SupabaseClient.client.storage.from("avatars")

                // 2. Upload to Supabase Storage
                bucket.upload(fileName, imageBytes) {
                    upsert = true
                }

                // 3. The Cache-Buster Trick: Add a timestamp so Coil knows it's a NEW image!
                val publicUrl = bucket.publicUrl(fileName) + "?t=${System.currentTimeMillis()}"

                // 4. Update the user's profile table
                SupabaseClient.client.postgrest["profiles"]
                    .update({ set("avatar_url", publicUrl) }) {
                        filter { eq("id", userId) }
                    }

                // 5. Switch back to the Main Thread to update the UI and show a success popup!
                withContext(Dispatchers.Main) {
                    fetchUserProfile()
                    android.widget.Toast.makeText(context, "Profile picture updated!", android.widget.Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                // If it fails, show EXACTLY why in a popup (e.g., RLS error, Network error)
                withContext(Dispatchers.Main) {
                    android.widget.Toast.makeText(context, "Upload failed: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}