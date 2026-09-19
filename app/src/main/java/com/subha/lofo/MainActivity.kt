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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.subha.lofo.presentation.auth.EmailScreen
import com.subha.lofo.presentation.auth.OtpScreen
import com.subha.lofo.presentation.auth.ProfileSetupScreen
import com.subha.lofo.presentation.create_post.CreatePostScreen
import com.subha.lofo.presentation.create_post.CreatePostViewModel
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
                    // TEMPORARILY CHANGED: Set to "create_post" so you can test it instantly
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
                                navController.navigate("home") {
                                    popUpTo("profile_setup") {
                                        inclusive = true
                                    }
                                }
                            }
                        )
                    }

                    composable(route = "home") {
                        HomeScreen(
                            onNavigateToCreatePost = {
                                navController.navigate("create_post")
                            }
                        )
                    }

                    // NEW BLOCK: Create Post Screen Route
                    composable(route = "create_post") {
                        val viewModel: CreatePostViewModel = viewModel()
                        CreatePostScreen(
                            viewModel = viewModel,
                            onNavigateBack = {
                                // When publish/back is clicked, return to home
                                navController.navigate("home") {
                                    popUpTo("create_post") { inclusive = true }
                                }
                            }
                        )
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