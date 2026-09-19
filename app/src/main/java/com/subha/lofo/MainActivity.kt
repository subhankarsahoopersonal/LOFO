package com.subha.lofo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.subha.lofo.presentation.auth.EmailScreen
import com.subha.lofo.presentation.auth.OtpScreen
import com.subha.lofo.presentation.auth.ProfileSetupScreen
import com.subha.lofo.presentation.feed.HomeScreen
import com.subha.lofo.presentation.theme.LOFOTheme
import com.subha.lofo.presentation.theme.PlusJakartaSans
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LOFOTheme {
                val navController = rememberNavController()

                // We define global slide animations here so ALL screens transition exactly the same way
                NavHost(
                    navController = navController,
                    startDestination = "home",
                    enterTransition = {
                        slideIntoContainer(
                            towards = androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.Left,
                            animationSpec = tween(300)
                        )
                    },
                    popExitTransition = {
                        slideOutOfContainer(
                            towards = androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.Right,
                            animationSpec = tween(300)
                        )
                    }
                ) {

                    composable("splash") {
                        SplashScreen(
                            onTimeout = {
                                navController.navigate("email") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("email") {
                        EmailScreen(
                            onBackClick = { navController.popBackStack() },
                            onContinueClick = { enteredEmail ->
                                navController.navigate("otp/$enteredEmail")
                            }
                        )
                    }

                    composable("otp/{email}") { backStackEntry ->
                        val userEmail = backStackEntry.arguments?.getString("email") ?: "you@college.edu"

                        OtpScreen(
                            email = userEmail,
                            onBackClick = { navController.popBackStack() },
                            onVerifyClick = { code ->
                                // FIX: Simple navigate. No popUpTo! This ensures the back stack exists for the Back button.
                                navController.navigate("profile_setup")
                            }
                        )
                    }

                    composable(route = "profile_setup") {
                        ProfileSetupScreen(
                            onBackClick = {
                                navController.popBackStack()
                            },
                            onContinueClick = {
                                // This tells the app to slide over to the HomeScreen
                                navController.navigate("home") {
                                    // This clears the setup screen so the user can't hit 'back' to return to it
                                    popUpTo("profile_setup") {
                                        inclusive = true
                                    }
                                }
                            }
                        )
                    }

                    // ADD THIS BLOCK
                    composable(route = "home") {
                        HomeScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(key1 = Unit) {
        alpha.animateTo(targetValue = 1f, animationSpec = tween(durationMillis = 1000))
        delay(1000)
        onTimeout()
    }
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "LOFO",
            fontFamily = PlusJakartaSans,
            fontSize = 64.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.alpha(alpha.value)
        )
    }
}