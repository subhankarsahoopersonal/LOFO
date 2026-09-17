package com.subha.lofo.presentation.auth

import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subha.lofo.R
import com.subha.lofo.presentation.theme.PlusJakartaSans

val WarmBeige = Color(0xFFF3E8D6)
val PrimaryBlue = Color(0xFF4A60D4)
val CardBeige = Color(0xFFFDF8F2)
val TextDark = Color(0xFF1A1A1A)
val TextGray = Color(0xFF666666)

@Composable
fun EmailScreen(onBackClick: () -> Unit, onContinueClick: (String) -> Unit) {
    var email by remember { mutableStateOf("") }
    val isEmailValid = Patterns.EMAIL_ADDRESS.matcher(email).matches()

    Box(modifier = Modifier.fillMaxSize().background(WarmBeige)) {
        // Background Illustration Placeholder (Add bg_campus to res/drawable)
        // Image(
        //     painter = painterResource(id = R.drawable.bg_campus),
        //     contentDescription = null,
        //     contentScale = ContentScale.Crop,
        //     modifier = Modifier.fillMaxSize()
        // )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .systemBarsPadding()
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Back Button
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.background(Color.Black.copy(alpha = 0.05f), CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextDark)
            }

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
                text = "Enter your college email\nto continue",
                fontFamily = PlusJakartaSans,
                fontSize = 16.sp,
                color = TextGray,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Email Input
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                placeholder = { Text("you@college.edu", color = Color.Gray, fontFamily = PlusJakartaSans) },
                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = TextDark) },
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

            // Send OTP Button
            Button(
                onClick = { onContinueClick(email) },
                enabled = email.isEmpty() || isEmailValid, // Enabled empty for testing, restrict in prod
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Send OTP", fontFamily = PlusJakartaSans, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Footer Note
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = TextGray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Only college email addresses are allowed", fontFamily = PlusJakartaSans, fontSize = 12.sp, color = TextGray)
            }

            Spacer(modifier = Modifier.weight(1f))

            // Bottom Illustration Text
            Column(modifier = Modifier.padding(bottom = 48.dp)) {
                Text("SAME\nCAMPUS\nBRIGHTER\nTOMORROWS", fontFamily = PlusJakartaSans, fontSize = 10.sp, letterSpacing = 2.sp, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                Box(modifier = Modifier.width(32.dp).height(1.dp).background(TextDark))
            }
        }
    }
}