package com.subha.lofo.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subha.lofo.data.network.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.OTP
import io.github.jan.supabase.auth.OtpType
import kotlinx.coroutines.Dispatchers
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

    fun verifyOtp(email: String, otp: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                // Note: If you are using the Supabase Kotlin SDK, ensure this matches your setup
                supabase.auth.verifyEmailOtp(
                    type = OtpType.Email.MAGIC_LINK,
                    email = email,
                    token = otp
                )

                // If the code reaches here, verification worked! Trigger navigation.
                withContext(Dispatchers.Main) {
                    onSuccess()
                }
            } catch (e: Exception) {
                // If Supabase rejects the OTP, show the exact reason in the Toast
                withContext(Dispatchers.Main) {
                    onError(e.message ?: "Invalid OTP Code")
                }
            }
        }
    }

    fun isUserLoggedIn(): Boolean {
        return supabase.auth.currentUserOrNull() != null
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
}