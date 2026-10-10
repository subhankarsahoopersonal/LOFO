package com.subha.lofo.presentation.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subha.lofo.presentation.theme.PlusJakartaSans
import kotlinx.coroutines.delay

// The color variables were removed from here because they are
// already declared in EmailScreen.kt and shared across the auth package.

@Composable
fun OtpScreen(email: String = "you@university.edu", onBackClick: () -> Unit, onVerifyClick: (String) -> Unit) {
    var otpCode by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(60) }

    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    // Live countdown timer logic
    LaunchedEffect(timeLeft) {
        if (timeLeft > 0) {
            delay(1000L)
            timeLeft--
        }
    }

    // Auto-focus the OTP field when the screen opens
    LaunchedEffect(Unit) {
        delay(300) // Slight delay to ensure smooth transition before popping keyboard
        focusRequester.requestFocus()
    }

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
            Spacer(modifier = Modifier.height(16.dp))

            IconButton(
                onClick = onBackClick,
                enabled = !isLoading,
                modifier = Modifier.background(Color.Black.copy(alpha = 0.05f), CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextDark)
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Verify Your Email",
                fontFamily = PlusJakartaSans,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = buildAnnotatedString {
                    append("We've sent a 6-digit code to\n")
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = TextDark)) {
                        append(email)
                    }
                },
                fontFamily = PlusJakartaSans,
                fontSize = 16.sp,
                color = TextGray,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // 6-Digit Custom OTP Input
            BasicTextField(
                value = otpCode,
                onValueChange = { if (it.length <= 6) otpCode = it.filter { char -> char.isDigit() } },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (otpCode.length == 6 && !isLoading) {
                            focusManager.clearFocus()
                            isLoading = true
                            onVerifyClick(otpCode)
                        }
                    }
                ),
                modifier = Modifier.focusRequester(focusRequester),
                decorationBox = {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        repeat(6) { index ->
                            val char = when {
                                index >= otpCode.length -> ""
                                else -> otpCode[index].toString()
                            }
                            // Highlight the active box
                            val isFocusedBox = index == otpCode.length

                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(CardBeige, RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (isFocusedBox) 2.dp else 1.dp,
                                        color = if (isFocusedBox) PrimaryBlue else Color.LightGray.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = char,
                                    fontSize = 20.sp,
                                    fontFamily = PlusJakartaSans,
                                    color = TextDark,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Dynamic Timer Text
            Text(
                text = if (timeLeft > 0) "Code expires in 00:${timeLeft.toString().padStart(2, '0')}" else "Code expired",
                fontFamily = PlusJakartaSans,
                fontSize = 14.sp,
                color = if (timeLeft > 0) TextGray else Color(0xFFD32F2F),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Robust Button State
            Button(
                onClick = {
                    focusManager.clearFocus()
                    isLoading = true
                    onVerifyClick(otpCode)
                },
                enabled = otpCode.length == 6 && !isLoading,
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
                    Text("Verify & Continue", fontFamily = PlusJakartaSans, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Dynamic Resend Logic
            Text(
                text = "Resend OTP",
                fontFamily = PlusJakartaSans,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (timeLeft == 0) PrimaryBlue else TextGray.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = timeLeft == 0 && !isLoading) {
                        timeLeft = 60
                        otpCode = ""
                        focusRequester.requestFocus()
                        // Trigger Supabase RPC resend here
                    }
                    .padding(8.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.weight(1f))

            Column(modifier = Modifier.padding(bottom = 48.dp)) {
                Text("LEARN\nCONNECT\nGROW", fontFamily = PlusJakartaSans, fontSize = 10.sp, letterSpacing = 2.sp, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                Box(modifier = Modifier.width(32.dp).height(1.dp).background(TextDark))
            }
        }
    }
}