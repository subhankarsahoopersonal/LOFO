package com.subha.lofo.presentation.create_post

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// --- Your App Colors (You can move these to Color.kt later for global access) ---
val AppBeige = Color(0xFFF6EFE6)
val TextDark = Color(0xFF1E1E1E)
val TextGray = Color(0xFF6E6E6E)
val PrimaryBlue = Color(0xFF385EFA)
val SearchBg = Color(0xFFFFFFFF)
val DividerColor = Color(0xFFE5DCD0)

// Tag Colors (Removed Orange for Teammate)
val TagPurpleBg = Color(0xFFE9E4FE)
val TagPurpleText = Color(0xFF7A59E3)
val TagGreenBg = Color(0xFFDFF5E8)
val TagGreenText = Color(0xFF2EA667)
val TagBlueBg = Color(0xFFDFEAFF)
val TagBlueText = Color(0xFF4980F0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
    viewModel: CreatePostViewModel,
    onNavigateBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    // Removed "Teammate" from the list of options
    val categories = listOf("Academic", "Lost & Found", "General")
    var selectedCategory by remember { mutableStateOf(categories.first()) }

    // Grab the global Plus Jakarta Sans font
    val appFont = MaterialTheme.typography.bodyLarge.fontFamily

    // Helper to map categories to your specific tag colors (Removed Teammate case)
    fun getCategoryColors(category: String): Pair<Color, Color> {
        return when (category) {
            "Academic" -> TagBlueBg to TagBlueText
            "Lost & Found" -> TagPurpleBg to TagPurpleText // Shifted purple up
            else -> TagGreenBg to TagGreenText // "General"
        }
    }

    Scaffold(
        containerColor = AppBeige, // Applied background color
        topBar = {
            TopAppBar(
                title = { Text("Create Post", fontWeight = FontWeight.Bold, color = TextDark, fontFamily = appFont) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppBeige
                )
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
            // 1. Title Input
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Title", color = TextGray, fontFamily = appFont) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(fontFamily = appFont, color = TextDark),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SearchBg,
                    unfocusedContainerColor = SearchBg,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = DividerColor,
                    cursorColor = PrimaryBlue
                )
            )

            // 2. Category Chips
            Text("Category", fontWeight = FontWeight.SemiBold, color = TextDark, fontFamily = appFont)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    val (bgColor, textColor) = getCategoryColors(category)

                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category, fontFamily = appFont, fontWeight = FontWeight.Medium) },
                        leadingIcon = if (selectedCategory == category) {
                            { Icon(Icons.Filled.Check, contentDescription = "Selected", tint = textColor) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = bgColor,
                            selectedLabelColor = textColor,
                            containerColor = SearchBg,
                            labelColor = TextGray
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = DividerColor,
                            selectedBorderColor = Color.Transparent,
                            enabled = true,
                            selected = selectedCategory == category
                        )
                    )
                }
            }

            // 3. Description Input
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                placeholder = { Text("Description", color = TextGray, fontFamily = appFont) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(12.dp),
                textStyle = LocalTextStyle.current.copy(fontFamily = appFont, color = TextDark),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SearchBg,
                    unfocusedContainerColor = SearchBg,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = DividerColor,
                    cursorColor = PrimaryBlue
                )
            )

            // 4. Publish Button
            Button(
                onClick = {
                    if (title.isNotBlank() && description.isNotBlank()) {
                        viewModel.submitPost(title, description, selectedCategory) {
                            onNavigateBack()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue,
                    disabledContainerColor = DividerColor
                ),
                enabled = title.isNotBlank() && description.isNotBlank()
            ) {
                Text(
                    "Publish Post",
                    fontFamily = appFont,
                    fontWeight = FontWeight.Bold,
                    color = if (title.isNotBlank() && description.isNotBlank()) Color.White else TextGray
                )
            }
        }
    }
}