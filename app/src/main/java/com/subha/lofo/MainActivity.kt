package com.subha.lofo

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.subha.lofo.presentation.auth.AuthViewModel
import com.subha.lofo.presentation.auth.EmailScreen
import com.subha.lofo.presentation.auth.OtpScreen
import com.subha.lofo.presentation.auth.ProfileSetupScreen
import com.subha.lofo.presentation.create_post.CreatePostScreen
import com.subha.lofo.presentation.create_post.CreatePostViewModel
import com.subha.lofo.presentation.feed.HomeScreen
import com.subha.lofo.presentation.post_details.PostDetailsScreen
import com.subha.lofo.presentation.post_details.PostDetailsViewModel
import com.subha.lofo.presentation.profile.ProfileScreen
import com.subha.lofo.presentation.theme.LOFOTheme
import com.subha.lofo.presentation.theme.PlusJakartaSans
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalFoundationApi::class) // ADDED THIS
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LOFOTheme {

                // THIS APPLIES THE FIX GLOBALLY TO EVERY SCREEN IN THE APP!
                CompositionLocalProvider(
                    LocalOverscrollConfiguration provides null
                ) {
                    val navController = rememberNavController()

                    // Move ViewModel here so BOTH Email and OTP screens can use it
                    val authViewModel: AuthViewModel = viewModel()

                    NavHost(
                        navController = navController,
                        startDestination = "splash", // Start at splash screen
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
                                    // Ask the ViewModel to await Supabase initialization
                                    authViewModel.checkAuthStatus { isLoggedIn ->
                                        val startScreen = if (isLoggedIn) "home" else "email"

                                        navController.navigate(startScreen) {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }

                        composable("email") {
                            val authViewModel: AuthViewModel = viewModel()
                            val context = LocalContext.current // Needed for the Toast message

                            EmailScreen(
                                onBackClick = {
                                    navController.popBackStack()
                                },
                                onContinueClick = { enteredEmail ->
                                    // Call sendOtp with explicit named parameters
                                    authViewModel.sendOtp(
                                        email = enteredEmail,
                                        onSuccess = {
                                            navController.navigate("otp/$enteredEmail")
                                        },
                                        onError = { errorMessage ->
                                            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                                        }
                                    )
                                }
                            )
                        }

                        composable("otp/{email}") { backStackEntry ->
                            val userEmail = backStackEntry.arguments?.getString("email") ?: "you@college.edu"
                            val context = LocalContext.current // Added so we can show error Toasts

                            OtpScreen(
                                email = userEmail,
                                onBackClick = { navController.popBackStack() },
                                onVerifyClick = { code ->
                                    // Pass BOTH email and code, and handle success/errors
                                    authViewModel.verifyOtp(
                                        email = userEmail,
                                        otp = code,
                                        onSuccess = { hasProfile ->
                                            if (hasProfile) {
                                                // Returning user -> Go straight to Feed
                                                navController.navigate("home") {
                                                    popUpTo(0) { inclusive = true } // Wipe backstack so they can't go back to login
                                                }
                                            } else {
                                                // New user -> Go to Profile Setup
                                                navController.navigate("profile_setup") {
                                                    popUpTo(0) { inclusive = true }
                                                }
                                            }
                                        },
                                        onError = { errorMessage ->
                                            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                                        }
                                    )
                                }
                            )
                        }

                        composable(route = "profile_setup") {
                            // 1. Grab the ViewModel instance for this screen
                            val authViewModel: AuthViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

                            ProfileSetupScreen(
                                viewModel = authViewModel, // 2. Pass it as the first parameter
                                onBackClick = {
                                    navController.popBackStack()
                                },
                                onContinueClick = {
                                    navController.navigate(route = "home") {
                                        popUpTo(route = "profile_setup") {
                                            inclusive = true
                                        }
                                    }
                                }
                            )
                        }

                        composable(route = "home") {
                            HomeScreen(
                                onNavigateToCreatePost = {
                                    navController.navigate(route = "create_post")
                                },
                                onPostClick = { postId ->
                                    navController.navigate(route = "post_details/$postId")
                                },
                                onNavigateToProfile = {
                                    navController.navigate(route = "profile")
                                },
                                onNavigateToNotifications = { // NEW
                                    navController.navigate(route = "notifications")
                                }
                            )
                        }
                        composable(route = "create_post") {
                            val viewModel: CreatePostViewModel = viewModel()
                            CreatePostScreen(
                                viewModel = viewModel,
                                onNavigateBack = {
                                    navController.navigate("home") {
                                        popUpTo("create_post") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(route = "post_details/{postId}") { backStackEntry ->
                            // Extract the ID from the navigation route
                            val postId = backStackEntry.arguments?.getString("postId") ?: ""
                            // 1. Initialize the ViewModel
                            val postDetailsViewModel: PostDetailsViewModel = viewModel()

                            PostDetailsScreen(
                                postId = postId,
                                viewModel = postDetailsViewModel,
                                onBackClick = {
                                    // This makes the back arrow work
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("profile") {
                            val authViewModel: AuthViewModel = viewModel()

                            ProfileScreen(
                                viewModel = authViewModel,
                                onLogoutClick = {
                                    authViewModel.logout {
                                        navController.navigate("email") {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                },
                                // NEW: Passes the route command when a saved post is tapped!
                                onNavigateToPostDetails = { postId ->
                                    navController.navigate("post_details/$postId")
                                }
                            )
                        }
                        composable(route = "notifications") {
                            com.subha.lofo.presentation.notifications.NotificationsScreen(
                                onBackClick = {
                                    navController.popBackStack()
                                },
                                onPostClick = { postId -> // NEW: Handles the tap!
                                    navController.navigate(route = "post_details/$postId")
                                }
                            )
                        }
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
            text = "LO&FO",
            fontFamily = PlusJakartaSans,
            fontSize = 64.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.alpha(alpha.value)
        )
    }
}