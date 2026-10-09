package com.subha.lofo

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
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
import com.subha.lofo.presentation.feed.HomeViewModel // NEW: Imported HomeViewModel
import com.subha.lofo.presentation.notifications.NotificationsViewModel
import com.subha.lofo.presentation.post_details.PostDetailsScreen
import com.subha.lofo.presentation.post_details.PostDetailsViewModel
import com.subha.lofo.presentation.profile.ProfileScreen
import com.subha.lofo.presentation.theme.LOFOTheme
import com.subha.lofo.presentation.theme.PlusJakartaSans
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalFoundationApi::class, ExperimentalSharedTransitionApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LOFOTheme {
                CompositionLocalProvider(
                    LocalOverscrollConfiguration provides null
                ) {
                    val navController = rememberNavController()

                    // FIX: All our Core ViewModels are now Hoisted Masters!
                    val authViewModel: AuthViewModel = viewModel()
                    val masterNotificationsViewModel: NotificationsViewModel = viewModel()
                    val masterHomeViewModel: HomeViewModel = viewModel() // NEW: Hoisted Home ViewModel

                    SharedTransitionLayout {
                        val sharedTransitionScope = this

                        NavHost(
                            navController = navController,
                            startDestination = "splash",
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
                                val context = LocalContext.current
                                EmailScreen(
                                    onBackClick = { navController.popBackStack() },
                                    onContinueClick = { enteredEmail ->
                                        authViewModel.sendOtp(
                                            email = enteredEmail,
                                            onSuccess = { navController.navigate("otp/$enteredEmail") },
                                            onError = { errorMessage -> Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show() }
                                        )
                                    }
                                )
                            }

                            composable("otp/{email}") { backStackEntry ->
                                val userEmail = backStackEntry.arguments?.getString("email") ?: "you@college.edu"
                                val context = LocalContext.current
                                OtpScreen(
                                    email = userEmail,
                                    onBackClick = { navController.popBackStack() },
                                    onVerifyClick = { code ->
                                        authViewModel.verifyOtp(
                                            email = userEmail,
                                            otp = code,
                                            onSuccess = { hasProfile ->
                                                if (hasProfile) {
                                                    navController.navigate("home") { popUpTo(0) { inclusive = true } }
                                                } else {
                                                    navController.navigate("profile_setup") { popUpTo(0) { inclusive = true } }
                                                }
                                            },
                                            onError = { errorMessage -> Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show() }
                                        )
                                    }
                                )
                            }

                            composable(route = "profile_setup") {
                                ProfileSetupScreen(
                                    viewModel = authViewModel,
                                    onBackClick = { navController.popBackStack() },
                                    onContinueClick = { navController.navigate("home") { popUpTo("profile_setup") { inclusive = true } } }
                                )
                            }

                            composable(route = "home") {
                                val animatedVisibilityScope = this
                                HomeScreen(
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    viewModel = masterHomeViewModel, // FIX: Pass the master HomeViewModel here
                                    notificationsViewModel = masterNotificationsViewModel,
                                    onNavigateToCreatePost = { navController.navigate("create_post") },
                                    onPostClick = { postId -> navController.navigate("post_details/$postId") },
                                    onNavigateToProfile = { navController.navigate("profile") },
                                    onNavigateToNotifications = { navController.navigate("notifications") }
                                )
                            }

                            composable(route = "create_post") {
                                val viewModel: CreatePostViewModel = viewModel()
                                CreatePostScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = {
                                        // FIX: Silently trigger a refresh on the home screen right before we pop back!
                                        masterHomeViewModel.fetchPosts()
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable(route = "post_details/{postId}") { backStackEntry ->
                                val postId = backStackEntry.arguments?.getString("postId") ?: ""
                                val postDetailsViewModel: PostDetailsViewModel = viewModel()
                                val animatedVisibilityScope = this

                                PostDetailsScreen(
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    postId = postId,
                                    viewModel = postDetailsViewModel,
                                    onBackClick = {
                                        // Bonus FIX: Also silently refresh home when leaving post details,
                                        // ensuring likes and comments counts stay perfectly in sync!
                                        masterHomeViewModel.fetchPosts()
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable("profile") {
                                ProfileScreen(
                                    viewModel = authViewModel,
                                    onLogoutClick = {
                                        authViewModel.logout {
                                            navController.navigate("email") { popUpTo(0) { inclusive = true } }
                                        }
                                    },
                                    onNavigateToPostDetails = { postId -> navController.navigate("post_details/$postId") }
                                )
                            }

                            composable(route = "notifications") {
                                com.subha.lofo.presentation.notifications.NotificationsScreen(
                                    viewModel = masterNotificationsViewModel,
                                    onBackClick = { navController.popBackStack() },
                                    onPostClick = { postId -> navController.navigate("post_details/$postId") }
                                )
                            }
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