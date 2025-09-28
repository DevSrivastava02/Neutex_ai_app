package com.neutexai.app.presentation.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.neutexai.app.presentation.components.FeatureCard
import com.neutexai.app.presentation.components.GradientBackground
import com.neutexai.app.presentation.components.VoiceButton
import com.neutexai.app.utils.showToast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToFeature: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val features by viewModel.features.collectAsState()
    var isDarkMode by remember { mutableStateOf(false) }

    if (isDarkMode) {
        // Dark mode background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1F2937),
                            Color(0xFF111827)
                        )
                    )
                )
        ) {
            HomeContent(features, context, viewModel, onNavigateToFeature, isDarkMode) {
                isDarkMode = !isDarkMode
            }
        }
    } else {
        // Light mode with original background
        GradientBackground {
            HomeContent(features, context, viewModel, onNavigateToFeature, isDarkMode) {
                isDarkMode = !isDarkMode
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeContent(
    features: List<com.neutexai.app.data.model.Feature>,
    context: android.content.Context,
    viewModel: HomeViewModel,
    onNavigateToFeature: (String) -> Unit,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding() // FIXED: Add status bar padding
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp), // FIXED: Add extra top padding
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // FIXED: Header Card with improved spacing
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDarkMode)
                    Color(0xFF374151).copy(alpha = 0.9f)
                else
                    Color.White.copy(alpha = 0.9f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp), // FIXED: Increased padding
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Title Section with better spacing
                Column(
                    modifier = Modifier.weight(1f) // FIXED: Use weight for better distribution
                ) {
                    Text(
                        text = "Neutex AI",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 28.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = if (isDarkMode) Color.White else Color(0xFF1F2937)
                    )
                    Spacer(modifier = Modifier.height(4.dp)) // FIXED: Add proper spacing
                    Text(
                        text = "Advanced AI Platform",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.3.sp
                        ),
                        color = if (isDarkMode)
                            Color(0xFF60A5FA)
                        else
                            Color(0xFF3B82F6)
                    )
                }

                // Action Buttons with better spacing
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp), // FIXED: Increased spacing
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface( // FIXED: Add surface for better button appearance
                        onClick = onToggleDarkMode,
                        shape = CircleShape,
                        color = if (isDarkMode)
                            Color(0xFF4B5563).copy(alpha = 0.3f)
                        else
                            Color(0xFFF3F4F6),
                        modifier = Modifier.size(44.dp) // FIXED: Consistent button size
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle Dark Mode",
                                tint = if (isDarkMode)
                                    Color(0xFFFBBF24)
                                else
                                    Color(0xFF6B7280),
                                modifier = Modifier.size(22.dp) // FIXED: Consistent icon size
                            )
                        }
                    }

                    Surface( // FIXED: Add surface for better button appearance
                        onClick = {
                            context.showToast("Settings coming soon!")
                        },
                        shape = CircleShape,
                        color = if (isDarkMode)
                            Color(0xFF4B5563).copy(alpha = 0.3f)
                        else
                            Color(0xFFF3F4F6),
                        modifier = Modifier.size(44.dp) // FIXED: Consistent button size
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = if (isDarkMode)
                                    Color.White
                                else
                                    Color(0xFF374151),
                                modifier = Modifier.size(22.dp) // FIXED: Consistent icon size
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Welcome Section (unchanged but with better spacing)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDarkMode)
                    Color(0xFF374151).copy(alpha = 0.9f)
                else
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Welcome to Neutex AI",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center,
                    color = if (isDarkMode) Color.White else MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Discover the power of artificial intelligence with our comprehensive suite of AI tools",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = if (isDarkMode)
                        Color.White.copy(alpha = 0.8f)
                    else
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Voice Button
                VoiceButton(
                    onVoiceInput = { voiceText ->
                        viewModel.handleVoiceCommand(voiceText) { route ->
                            onNavigateToFeature(route)
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Features Grid (unchanged)
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(features) { feature ->
                FeatureCard(
                    feature = feature,
                    onClick = {
                        if (feature.isComingSoon) {
                            context.showToast("${feature.title} is coming soon!")
                        } else {
                            onNavigateToFeature(feature.route)
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}