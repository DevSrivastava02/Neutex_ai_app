// Location: app/src/main/java/com/neutexai/app/presentation/screens/texttoimage/TextToImageScreen.kt

package com.neutexai.app.presentation.screens.texttoimage

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.neutexai.app.R
import com.neutexai.app.presentation.components.CustomDropdown
import com.neutexai.app.presentation.components.CustomTextField
import com.neutexai.app.presentation.components.GradientButton
import com.neutexai.app.presentation.components.LoadingAnimation
import com.neutexai.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextToImageScreen(
    onNavigateBack: (() -> Unit)? = null,
    viewModel: TextToImageViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    var prompt by remember { mutableStateOf("") }
    var showAdvancedOptions by remember { mutableStateOf(false) }

    // Advanced options state
    var selectedProvider by remember { mutableStateOf("Pollinations") }
    var selectedStyle by remember { mutableStateOf("realistic") }
    var aspectRatio by remember { mutableStateOf("1:1") }
    var outputFormat by remember { mutableStateOf("jpeg") }
    var negativePrompt by remember { mutableStateOf("") }

    val providers = listOf("Pollinations", "Stable Diffusion", "Gemini")
    val styles = listOf("realistic", "artistic", "cartoon", "anime", "digital art", "oil painting")
    val ratios = listOf("1:1", "16:9", "9:16", "4:3", "3:4")
    val formats = listOf("jpeg", "png", "webp")

    // Auto-scroll when loading starts
    LaunchedEffect(uiState.isLoading) {
        if (uiState.isLoading) {
            delay(300)
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    // Auto-scroll when image is generated
    LaunchedEffect(uiState.generatedImage) {
        if (uiState.generatedImage != null) {
            delay(500)
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) { // WHITE BACKGROUND
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp)
        ) {
            // Header Card with Light Theme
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
                    onNavigateBack?.let { backAction ->
                        Surface(
                            onClick = backAction,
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
                                    tint = Color.Black, // BLACK TEXT
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "AI Image Generator",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black // BLACK TEXT
                        )
                        Text(
                            text = "Create stunning images with AI",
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
                        text = "Create Your Image",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black, // BLACK TEXT
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Main Prompt Input
                    Text(
                        text = "Image Prompt",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black, // BLACK TEXT
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        placeholder = {
                            Text(
                                "e.g., A majestic sunset over mountain peaks with golden light...",
                                color = Color.Black.copy(alpha = 0.6f) // BLACK HINT TEXT
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = NeutexPrimary,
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
                            color = NeutexPrimary.copy(alpha = 0.1f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = if (showAdvancedOptions) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (showAdvancedOptions) "Hide Advanced Options" else "Show Advanced Options",
                                    tint = NeutexPrimary,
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
                            // Provider and Style Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "AI Provider",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.Black, // BLACK TEXT
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    CustomDropdown(
                                        selectedValue = selectedProvider,
                                        onValueChange = { selectedProvider = it },
                                        options = providers,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Art Style",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.Black, // BLACK TEXT
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    CustomDropdown(
                                        selectedValue = selectedStyle,
                                        onValueChange = { selectedStyle = it },
                                        options = styles,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            // Aspect Ratio and Format Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Aspect Ratio",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.Black, // BLACK TEXT
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    CustomDropdown(
                                        selectedValue = aspectRatio,
                                        onValueChange = { aspectRatio = it },
                                        options = ratios,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Format",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.Black, // BLACK TEXT
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    CustomDropdown(
                                        selectedValue = outputFormat,
                                        onValueChange = { outputFormat = it },
                                        options = formats,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            // Negative Prompt
                            Column {
                                Text(
                                    text = "Negative Prompt (What to avoid)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black, // BLACK TEXT
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                OutlinedTextField(
                                    value = negativePrompt,
                                    onValueChange = { negativePrompt = it },
                                    placeholder = {
                                        Text(
                                            "e.g., blurry, low quality, distorted, ugly...",
                                            color = Color.Black.copy(alpha = 0.6f) // BLACK HINT TEXT
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 2,
                                    maxLines = 3,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.Black,
                                        unfocusedTextColor = Color.Black,
                                        focusedBorderColor = NeutexPrimary,
                                        unfocusedBorderColor = Color.Black.copy(alpha = 0.3f)
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Generate Button with Light Blue Color
                    Button(
                        onClick = {
                            if (prompt.isNotBlank() && !uiState.isLoading) {
                                viewModel.generateImage(
                                    prompt = prompt,
                                    provider = selectedProvider,
                                    style = selectedStyle,
                                    aspectRatio = aspectRatio,
                                    outputFormat = outputFormat,
                                    negativePrompt = negativePrompt.takeIf { it.isNotBlank() }
                                )
                                coroutineScope.launch {
                                    delay(100)
                                    scrollState.animateScrollTo(scrollState.maxValue)
                                }
                            }
                        },
                        enabled = prompt.isNotBlank() && !uiState.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF42A5F5), // LIGHT BLUE BUTTON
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
                            text = if (uiState.isLoading) "Generating..." else "Generate Image",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Loading Indicator with Card
            AnimatedVisibility(
                visible = uiState.isLoading,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
            ) {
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
                        message = "Creating your masterpiece...\nThis may take 30-60 seconds"
                    )
                }
            }

            // Generated Image Display with Card
            uiState.generatedImage?.let { image ->
                AnimatedVisibility(
                    visible = true,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Generated Image",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black // BLACK TEXT
                                )

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = NeutexPrimary.copy(alpha = 0.1f)
                                ) {
                                    Text(
                                        text = "✨ AI Created",
                                        fontSize = 12.sp,
                                        color = NeutexPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Enhanced Image Display
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(
                                        if (image.url.startsWith("/")) {
                                            File(image.url)
                                        } else {
                                            image.url
                                        }
                                    )
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Generated image",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(
                                        when (aspectRatio) {
                                            "16:9" -> 16f / 9f
                                            "9:16" -> 9f / 16f
                                            "4:3" -> 4f / 3f
                                            "3:4" -> 3f / 4f
                                            else -> 1f
                                        }
                                    )
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop,
                                placeholder = painterResource(id = R.drawable.ic_image_placeholder),
                                error = painterResource(id = R.drawable.ic_image_error)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Enhanced Image Details
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.Black.copy(alpha = 0.05f)
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Text(
                                        text = "Prompt",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.Black.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        text = image.prompt,
                                        fontSize = 14.sp,
                                        color = Color.Black,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row {
                                        Text(
                                            text = "Provider: ${image.provider}",
                                            fontSize = 12.sp,
                                            color = Color.Black.copy(alpha = 0.6f),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "Style: $selectedStyle",
                                            fontSize = 12.sp,
                                            color = Color.Black.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Enhanced Action Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        viewModel.downloadImage(image.url, context)
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = NeutexPrimary
                                    )
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_download),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Save")
                                }

                                OutlinedButton(
                                    onClick = {
                                        viewModel.shareImage(image.url, context)
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = NeutexPrimary
                                    )
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_share),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Share")
                                }

                                OutlinedButton(
                                    onClick = {
                                        viewModel.clearGeneratedImage()
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = Color.Red
                                    )
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_delete),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Clear")
                                }
                            }
                        }
                    }
                }
            }

            // Enhanced Error Display
            uiState.error?.let { error ->
                AnimatedVisibility(
                    visible = true,
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut()
                ) {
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_error),
                                contentDescription = null,
                                tint = Color.Red,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = error,
                                color = Color.Red,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { viewModel.clearError() }
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_close),
                                    contentDescription = "Close",
                                    tint = Color.Red,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom padding for better scrolling
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}