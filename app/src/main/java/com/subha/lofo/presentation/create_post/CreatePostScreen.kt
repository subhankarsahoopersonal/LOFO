package com.subha.lofo.presentation.create_post

import android.net.Uri
import androidx.activity.compose.BackHandler // NEW: Added BackHandler import
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

val AppBeige = Color(0xFFF6EFE6)
val TextDark = Color(0xFF1E1E1E)
val TextGray = Color(0xFF6E6E6E)
val PrimaryBlue = Color(0xFF385EFA)
val SearchBg = Color(0xFFFFFFFF)
val DividerColor = Color(0xFFE5DCD0)
val TagPurpleBg = Color(0xFFE9E4FE)
val TagPurpleText = Color(0xFF7A59E3)
val TagGreenBg = Color(0xFFDFF5E8)
val TagGreenText = Color(0xFF2EA667)
val TagBlueBg = Color(0xFFDFEAFF)
val TagBlueText = Color(0xFF4980F0)

// Helper to format seconds into MM:SS
fun formatTime(seconds: Long): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return String.format("%02d:%02d", minutes, remainingSeconds)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
    viewModel: CreatePostViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedImages by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var isUploading by remember { mutableStateOf(false) }

    // Observe the detailed rate limit state
    val rateLimitState by viewModel.rateLimitState.collectAsState()
    var currentSecondsRemaining by remember { mutableStateOf<Long?>(null) }

    val categories = listOf("Academic", "Lost & Found", "General")
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    val appFont = MaterialTheme.typography.bodyLarge.fontFamily

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 2)
    ) { uris ->
        if (uris.isNotEmpty()) {
            selectedImages = uris
        }
    }

    fun getCategoryColors(category: String): Pair<Color, Color> {
        return when (category) {
            "Academic" -> TagBlueBg to TagBlueText
            "Lost & Found" -> TagPurpleBg to TagPurpleText
            else -> TagGreenBg to TagGreenText
        }
    }

    // Live Countdown Logic for Seconds
    LaunchedEffect(rateLimitState.totalSecondsRemaining) {
        if (rateLimitState.totalSecondsRemaining != null) {
            currentSecondsRemaining = rateLimitState.totalSecondsRemaining
            while (currentSecondsRemaining != null && currentSecondsRemaining!! > 0) {
                delay(1000) // Wait 1 second
                currentSecondsRemaining = currentSecondsRemaining!! - 1
            }
            if (currentSecondsRemaining == 0L) {
                currentSecondsRemaining = null
            }
        } else {
            currentSecondsRemaining = null
        }
    }

    // NEW: Intercept the system back button/swipe so it triggers the refresh logic!
    // We disable it while uploading so they can't interrupt the network call.
    BackHandler(enabled = !isUploading) {
        onNavigateBack()
    }

    Scaffold(
        containerColor = AppBeige,
        topBar = {
            TopAppBar(
                title = { Text("Create Post", fontWeight = FontWeight.Bold, color = TextDark, fontFamily = appFont) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, enabled = !isUploading) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextDark)
                    }
                },
                actions = {
                    // Display the remaining allowance in the top bar
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .background(if (rateLimitState.postsRemaining == 0) Color(0xFFFFEBEE) else TagGreenBg, RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${rateLimitState.postsRemaining}/2 left",
                            color = if (rateLimitState.postsRemaining == 0) Color(0xFFD32F2F) else TagGreenText,
                            fontFamily = appFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBeige)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Title", color = TextGray, fontFamily = appFont) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(fontFamily = appFont, color = TextDark),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SearchBg, unfocusedContainerColor = SearchBg,
                    focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor
                )
            )

            Text("Category", fontWeight = FontWeight.SemiBold, color = TextDark, fontFamily = appFont)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    val (bgColor, textColor) = getCategoryColors(category)
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category, fontFamily = appFont, fontWeight = FontWeight.Medium) },
                        leadingIcon = if (selectedCategory == category) { { Icon(Icons.Filled.Check, null, tint = textColor) } } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = bgColor, selectedLabelColor = textColor,
                            containerColor = SearchBg, labelColor = TextGray
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = DividerColor, selectedBorderColor = Color.Transparent,
                            enabled = true, selected = selectedCategory == category
                        )
                    )
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                placeholder = { Text("Description", color = TextGray, fontFamily = appFont) },
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(12.dp),
                textStyle = LocalTextStyle.current.copy(fontFamily = appFont, color = TextDark),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SearchBg, unfocusedContainerColor = SearchBg,
                    focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Attach Images (Max 2)", fontWeight = FontWeight.SemiBold, color = TextDark, fontFamily = appFont)
                IconButton(
                    onClick = { photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    enabled = selectedImages.size < 2
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = "Add Image",
                        tint = if (selectedImages.size < 2) PrimaryBlue else TextGray
                    )
                }
            }

            if (selectedImages.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    selectedImages.forEach { uri ->
                        Box(modifier = Modifier.size(80.dp)) {
                            AsyncImage(
                                model = uri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(24.dp)
                                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                    .clickable { selectedImages = selectedImages.filter { it != uri } },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // The button reacts dynamically to the live seconds countdown
            Button(
                onClick = {
                    if (title.isNotBlank() && description.isNotBlank()) {
                        isUploading = true

                        viewModel.submitPost(
                            title = title,
                            description = description,
                            category = selectedCategory,
                            images = selectedImages,
                            context = context,
                            onSuccess = {
                                isUploading = false
                                onNavigateBack()
                            },
                            onError = {
                                isUploading = false
                            }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (currentSecondsRemaining != null) Color(0xFFD32F2F) else PrimaryBlue,
                    disabledContainerColor = DividerColor
                ),
                enabled = title.isNotBlank() && description.isNotBlank() && !isUploading && currentSecondsRemaining == null
            ) {
                if (isUploading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else if (currentSecondsRemaining != null) {
                    Text("Limit Reached. Wait ${formatTime(currentSecondsRemaining!!)}", fontFamily = appFont, fontWeight = FontWeight.Bold, color = Color.White)
                } else {
                    Text("Publish Post", fontFamily = appFont, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}