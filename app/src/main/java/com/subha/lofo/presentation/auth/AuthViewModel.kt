package com.subha.lofo.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subha.lofo.data.network.SupabaseClient
import com.subha.lofo.domain.model.Profile
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.OTP
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AuthViewModel : ViewModel() {
    private val supabase = SupabaseClient.client

    // We temporarily store the email so the OtpScreen knows which inbox to verify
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
                e.printStackTrace() // This forces the red error into Logcat
                android.util.Log.e("SupabaseAuth", "OTP Error: ${e.message}", e)
                onError(e.localizedMessage ?: "Unknown error occurred")
            }
        }
    }

    fun verifyOtp(email: String, otp: String, onSuccess: (Boolean) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                // Note: If you are using the Supabase Kotlin SDK, ensure this matches your setup
                supabase.auth.verifyEmailOtp(
                    type = OtpType.Email.MAGIC_LINK,
                    email = email,
                    token = otp
                )

                // NEW: Check if this user already has a profile in the database
                val user = supabase.auth.currentUserOrNull()
                val hasProfile = try {
                    val profile = supabase.from("profiles")
                        .select { filter { eq("id", user?.id ?: "") } }
                        .decodeSingleOrNull<Profile>() // Returns null if no row is found
                    profile != null // true if profile exists, false if null
                } catch (e: Exception) {
                    false
                }

                // If the code reaches here, verification worked! Trigger navigation.
                withContext(Dispatchers.Main) {
                    onSuccess(hasProfile)
                }
            } catch (e: Exception) {
                // If Supabase rejects the OTP, show the exact reason in the Toast
                withContext(Dispatchers.Main) {
                    onError(e.message ?: "Invalid OTP Code")
                }
            }
        }
    }

    fun checkAuthStatus(onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                // 1. Wait for Supabase to load the disk session & refresh the token!
                SupabaseClient.client.auth.awaitInitialization()

                // 2. Now it is completely safe to check the status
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
                // Tell Supabase to invalidate the current session token
                supabase.auth.signOut()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                // Navigate back to the login screen regardless of network success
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
                // 1. Get the current logged-in user
                val currentUser = com.subha.lofo.data.network.SupabaseClient.client
                    .auth.currentUserOrNull()

                if (currentUser == null) {
                    onError("Error: User is not logged in.")
                    return@launch
                }

                // 2. Map the text fields to your Profile data class
                val updatedProfile = com.subha.lofo.domain.model.Profile(
                    id = currentUser.id,
                    fullName = fullName,
                    registrationNumber = regNo,
                    department = department,
                    dob = dob,
                    semester = semester
                )

                // 3. Upsert the profile into the database
                com.subha.lofo.data.network.SupabaseClient.client
                    .postgrest["profiles"]
                    .upsert(updatedProfile)

                // 4. Trigger success to move to the next screen
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
                onError(e.message ?: "An unknown error occurred.")
            }
        }
    }

    // 1. Create a state holder for the profile
    private val _userProfile = MutableStateFlow<Profile?>(null)
    val userProfile: StateFlow<Profile?> = _userProfile.asStateFlow()

    // 2. Fetch the profile from Supabase
    fun fetchUserProfile() {
        viewModelScope.launch {
            try {
                // 1. Prefix with SupabaseClient.client to access GoTrue Auth
                val user = SupabaseClient.client.auth.currentUserOrNull()

                if (user != null) {
                    // 2. Prefix with SupabaseClient.client to access PostgREST
                    val profile = SupabaseClient.client.from("profiles")
                        .select { filter { eq("id", user.id) } }
                        .decodeSingle<Profile>()

                    _userProfile.value = profile
                }
            } catch (e: Exception) {
                println("FETCH ERROR: ${e.message}")
            }
        }
    }
}