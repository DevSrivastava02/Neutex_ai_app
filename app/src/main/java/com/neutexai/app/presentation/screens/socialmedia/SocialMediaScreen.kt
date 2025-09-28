package com.neutexai.app.presentation.screens.socialmedia

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neutexai.app.presentation.components.LoadingAnimation
import com.neutexai.app.presentation.components.StyleChip
import com.neutexai.app.utils.Constants
import com.neutexai.app.utils.showToast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialMediaScreen(
    onNavigateBack: () -> Unit,
    viewModel: SocialMediaViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    var topic by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf("") } // CHANGED: No default platform selected
    var tone by remember { mutableStateOf("Professional") }
    var showAdvancedOptions by remember { mutableStateOf(false) }

    val toneOptions = listOf("Professional", "Casual", "Funny", "Inspiring", "Educational")

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) { // WHITE BACKGROUND
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp)
        ) {
            // Enhanced Header Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White), // WHITE CARD
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onNavigateBack,
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.1f),
                        modifier = Modifier
                            .size(44.dp)
                            .padding(end = 16.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.Black, // BLACK ICON
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Social Media Generator",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black // BLACK TEXT
                        )
                        Text(
                            text = "Create engaging social content",
                            fontSize = 14.sp,
                            color = Color.Black.copy(alpha = 0.7f),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            // Input Section Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White), // WHITE CARD
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Create Social Media Content",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black, // BLACK TEXT
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Topic Input
                    Text(
                        text = "Topic or Theme",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black, // BLACK TEXT
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                "e.g., Sustainable living tips, New product launch, Motivational Monday",
                                color = Color.Black.copy(alpha = 0.6f) // BLACK HINT TEXT
                            )
                        },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = Color(0xFF42A5F5), // Sky blue
                            unfocusedBorderColor = Color.Black.copy(alpha = 0.3f)
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Advanced Options Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Advanced Options",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black // BLACK TEXT
                        )

                        Surface(
                            onClick = { showAdvancedOptions = !showAdvancedOptions },
                            shape = CircleShape,
                            color = Color(0xFF42A5F5).copy(alpha = 0.1f), // Sky blue background
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = if (showAdvancedOptions) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (showAdvancedOptions) "Hide Advanced Options" else "Show Advanced Options",
                                    tint = Color(0xFF42A5F5), // Sky blue icon
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Advanced Options Section (Collapsible)
                    AnimatedVisibility(
                        visible = showAdvancedOptions,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(top = 16.dp)
                        ) {
                            // Platform Selection - MOVED HERE
                            Text(
                                text = "Select Platform",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Black, // BLACK TEXT
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(Constants.SOCIAL_PLATFORMS) { (platformName, platformValue) ->
                                    FilterChip(
                                        onClick = { selectedPlatform = platformValue },
                                        label = {
                                            Text(
                                                text = platformName,
                                                color = if (selectedPlatform == platformValue) Color.White else Color.Black.copy(alpha = 0.6f) // CHANGED: Gray when not selected
                                            )
                                        },
                                        selected = selectedPlatform == platformValue,
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFF42A5F5), // Sky blue when selected
                                            selectedLabelColor = Color.White,
                                            containerColor = Color.Gray.copy(alpha = 0.2f), // CHANGED: Gray background when not selected
                                            labelColor = Color.Black.copy(alpha = 0.6f) // CHANGED: Gray text when not selected
                                        )
                                    )
                                }
                            }

                            // Content Tone Selection
                            Text(
                                text = "Content Tone",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Black, // BLACK TEXT
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(toneOptions) { toneOption ->
                                    FilterChip(
                                        onClick = { tone = toneOption },
                                        label = {
                                            Text(
                                                text = toneOption,
                                                color = if (tone == toneOption) Color.White else Color(0xFF42A5F5)
                                            )
                                        },
                                        selected = tone == toneOption,
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFF42A5F5), // Sky blue when selected
                                            selectedLabelColor = Color.White,
                                            containerColor = Color(0xFF42A5F5).copy(alpha = 0.1f), // Light sky blue
                                            labelColor = Color(0xFF42A5F5)
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Generate Button with Sky Blue Color
                    Button(
                        onClick = {
                            when {
                                topic.isBlank() -> context.showToast("Please enter a topic")
                                selectedPlatform.isEmpty() -> context.showToast("Please select a platform") // ADDED: Platform validation
                                else -> viewModel.generateSocialMediaContent(topic, selectedPlatform, tone)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading && topic.isNotBlank() && selectedPlatform.isNotEmpty(), // CHANGED: Added platform check
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF42A5F5), // SKY BLUE BUTTON
                            disabledContainerColor = Color(0xFF42A5F5).copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = if (uiState.isLoading) "Generating..." else "Generate Content",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }

            // Loading Animation Card
            AnimatedVisibility(visible = uiState.isLoading) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White), // WHITE CARD
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    LoadingAnimation(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        message = "Creating engaging social media content..."
                    )
                }
            }

            // Generated Content Card
            uiState.generatedContent?.let { content ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White), // WHITE CARD
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Generated Content",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black // BLACK TEXT
                            )

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF42A5F5).copy(alpha = 0.1f) // Sky blue background
                            ) {
                                Text(
                                    text = Constants.SOCIAL_PLATFORMS.find { it.second == content.platform }?.first ?: content.platform,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontSize = 12.sp,
                                    color = Color(0xFF42A5F5) // Sky blue text
                                )
                            }
                        }

                        // Content Text
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Black.copy(alpha = 0.05f) // Light gray background
                        ) {
                            Text(
                                text = content.content,
                                modifier = Modifier.padding(16.dp),
                                fontSize = 14.sp,
                                color = Color.Black // BLACK TEXT
                            )
                        }

                        // Hashtags
                        if (content.hashtags.isNotEmpty()) {
                            Text(
                                text = "Suggested Hashtags:",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Black // BLACK TEXT
                            )

                            Text(
                                text = content.hashtags.joinToString(" ") { "#$it" },
                                fontSize = 14.sp,
                                color = Color(0xFF42A5F5) // Sky blue hashtags
                            )
                        }

                        // Action Buttons with Sky Blue Theme
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val fullContent = "${content.content}\n\n${content.hashtags.joinToString(" ") { "#$it" }}"
                                    clipboardManager.setText(AnnotatedString(fullContent))
                                    context.showToast("Content copied to clipboard!")
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color(0xFF42A5F5) // Sky blue
                                )
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy")
                            }

                            Button(
                                onClick = {
                                    viewModel.shareContent(content, context)
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF42A5F5) // Sky blue
                                )
                            ) {
                                Icon(
                                    Icons.Default.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Share")
                            }
                        }
                    }
                }
            }

            // Error Message Card
            uiState.error?.let { error ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Red.copy(alpha = 0.1f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = error,
                        fontSize = 14.sp,
                        color = Color.Red,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Bottom padding for better scrolling
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}