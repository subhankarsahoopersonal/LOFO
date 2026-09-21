package com.subha.lofo.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subha.lofo.data.network.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.OTP
import io.github.jan.supabase.auth.OtpType
import kotlinx.coroutines.launch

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

    fun verifyOtp(otp: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                // 2. Send the typed code back to Supabase to establish a session
                supabase.auth.verifyEmailOtp(
                    type = OtpType.Email.EMAIL,
                    email = savedEmail,
                    token = otp
                )
                onSuccess()
            } catch (e: Exception) {
                println("Verify OTP Error: ${e.message}")
            }
        }
    }
}