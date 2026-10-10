package com.subha.lofo.presentation.auth

import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subha.lofo.presentation.theme.PlusJakartaSans

val WarmBeige = Color(0xFFF3E8D6)
val PrimaryBlue = Color(0xFF4A60D4)
val CardBeige = Color(0xFFFDF8F2)
val TextDark = Color(0xFF1A1A1A)
val TextGray = Color(0xFF666666)

@Composable
fun EmailScreen(onBackClick: () -> Unit, onContinueClick: (String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val isEmailValid = Patterns.EMAIL_ADDRESS.matcher(email).matches()
    val focusManager = LocalFocusManager.current

    // Safely handle the system back gesture
    BackHandler(enabled = !isLoading) {
        onBackClick()
    }

    Box(modifier = Modifier.fillMaxSize().background(WarmBeige)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .systemBarsPadding()
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Welcome Back",
                fontFamily = PlusJakartaSans,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Enter your University email\nto continue",
                fontFamily = PlusJakartaSans,
                fontSize = 16.sp,
                color = TextGray,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Send // Changed to Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (email.isNotEmpty() && isEmailValid && !isLoading) {
                            focusManager.clearFocus()
                            isLoading = true
                            onContinueClick(email)
                        }
                    }
                ),
                placeholder = { Text("you@university.edu", color = Color.Gray, fontFamily = PlusJakartaSans) },
                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = "Email Icon", tint = TextDark) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBeige,
                    unfocusedContainerColor = CardBeige,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    focusManager.clearFocus()
                    isLoading = true
                    onContinueClick(email)
                },
                // Re-engineered logic: only enabled when valid and not loading
                enabled = email.isNotEmpty() && isEmailValid && !isLoading,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue,
                    disabledContainerColor = PrimaryBlue.copy(alpha = 0.5f)
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Send OTP", fontFamily = PlusJakartaSans, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Continue", modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = "Requirement", tint = TextGray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Only University email addresses are allowed", fontFamily = PlusJakartaSans, fontSize = 12.sp, color = TextGray)
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(modifier = Modifier.padding(bottom = 48.dp)) {
                Text("SAME\nCAMPUS\nBRIGHTER\nTOMORROWS", fontFamily = PlusJakartaSans, fontSize = 10.sp, letterSpacing = 2.sp, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                Box(modifier = Modifier.width(32.dp).height(1.dp).background(TextDark))
            }
        }
    }
}