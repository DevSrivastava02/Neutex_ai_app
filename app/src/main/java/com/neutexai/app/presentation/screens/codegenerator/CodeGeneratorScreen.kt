package com.neutexai.app.presentation.screens.codegenerator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.neutexai.app.presentation.components.LoadingAnimation
import com.neutexai.app.presentation.components.CustomTextField
import com.neutexai.app.presentation.components.CustomDropdown
import com.neutexai.app.presentation.components.GradientButton
import com.neutexai.app.ui.theme.*
import com.neutexai.app.utils.Constants
import com.neutexai.app.utils.showToast
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeGeneratorScreen(
    onNavigateBack: () -> Unit,
    viewModel: CodeGeneratorViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    var description by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf(Constants.PROGRAMMING_LANGUAGES[0].second) }
    var selectedCodeType by remember { mutableStateOf(Constants.CODE_TYPES[0].second) }
    var selectedComplexity by remember { mutableStateOf(Constants.COMPLEXITY_LEVELS[0].second) }
    var showAdvancedOptions by remember { mutableStateOf(false) }

    // Auto-scroll when loading starts
    LaunchedEffect(uiState.isLoading) {
        if (uiState.isLoading) {
            delay(300)
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    // Auto-scroll when code is generated
    LaunchedEffect(uiState.generatedCode) {
        if (uiState.generatedCode != null) {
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
                            text = "Code Generator",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black // BLACK TEXT
                        )
                        Text(
                            text = "Generate code with AI assistance",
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
                        text = "Describe Your Code",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black, // BLACK TEXT
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Code Description Input
                    Text(
                        text = "Code Description",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black, // BLACK TEXT
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        placeholder = {
                            Text(
                                "e.g., Create a function to sort an array of numbers in ascending order",
                                color = Color.Black.copy(alpha = 0.6f) // BLACK HINT TEXT
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 6,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = Color(0xFF42A5F5), // Sky blue
                            unfocusedBorderColor = Color.Black.copy(alpha = 0.3f)
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Programming Language Selection
                    Text(
                        text = "Programming Language",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black, // BLACK TEXT
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    var languageExpanded by remember { mutableStateOf(false) }

                    ExposedDropdownMenuBox(
                        expanded = languageExpanded,
                        onExpandedChange = { languageExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = Constants.PROGRAMMING_LANGUAGES.find { it.second == selectedLanguage }?.first ?: selectedLanguage,
                            onValueChange = { },
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = languageExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = Color(0xFF42A5F5), // Sky blue border
                                unfocusedBorderColor = Color(0xFF42A5F5).copy(alpha = 0.7f),
                                focusedContainerColor = Color.White, // White background
                                unfocusedContainerColor = Color.White
                            )
                        )

                        ExposedDropdownMenu(
                            expanded = languageExpanded,
                            onDismissRequest = { languageExpanded = false }
                        ) {
                            Constants.PROGRAMMING_LANGUAGES.forEach { (display, value) ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = display,
                                            color = Color.Black
                                        )
                                    },
                                    onClick = {
                                        selectedLanguage = value
                                        languageExpanded = false
                                    }
                                )
                            }
                        }
                    }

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
                            // Code Type and Complexity Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Code Type",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.Black, // BLACK TEXT
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )

                                    var codeTypeExpanded by remember { mutableStateOf(false) }

                                    ExposedDropdownMenuBox(
                                        expanded = codeTypeExpanded,
                                        onExpandedChange = { codeTypeExpanded = it }
                                    ) {
                                        OutlinedTextField(
                                            value = Constants.CODE_TYPES.find { it.second == selectedCodeType }?.first ?: selectedCodeType,
                                            onValueChange = { },
                                            readOnly = true,
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = codeTypeExpanded) },
                                            modifier = Modifier
                                                .menuAnchor()
                                                .fillMaxWidth(),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = Color.Black,
                                                unfocusedTextColor = Color.Black,
                                                focusedBorderColor = Color(0xFF42A5F5), // Sky blue border
                                                unfocusedBorderColor = Color(0xFF42A5F5).copy(alpha = 0.7f),
                                                focusedContainerColor = Color.White, // White background
                                                unfocusedContainerColor = Color.White
                                            )
                                        )

                                        ExposedDropdownMenu(
                                            expanded = codeTypeExpanded,
                                            onDismissRequest = { codeTypeExpanded = false }
                                        ) {
                                            Constants.CODE_TYPES.forEach { (display, value) ->
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = display,
                                                            color = Color.Black
                                                        )
                                                    },
                                                    onClick = {
                                                        selectedCodeType = value
                                                        codeTypeExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Complexity Level",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.Black, // BLACK TEXT
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )

                                    var complexityExpanded by remember { mutableStateOf(false) }

                                    ExposedDropdownMenuBox(
                                        expanded = complexityExpanded,
                                        onExpandedChange = { complexityExpanded = it }
                                    ) {
                                        OutlinedTextField(
                                            value = Constants.COMPLEXITY_LEVELS.find { it.second == selectedComplexity }?.first ?: selectedComplexity,
                                            onValueChange = { },
                                            readOnly = true,
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = complexityExpanded) },
                                            modifier = Modifier
                                                .menuAnchor()
                                                .fillMaxWidth(),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = Color.Black,
                                                unfocusedTextColor = Color.Black,
                                                focusedBorderColor = Color(0xFF42A5F5), // Sky blue border
                                                unfocusedBorderColor = Color(0xFF42A5F5).copy(alpha = 0.7f),
                                                focusedContainerColor = Color.White, // White background
                                                unfocusedContainerColor = Color.White
                                            )
                                        )

                                        ExposedDropdownMenu(
                                            expanded = complexityExpanded,
                                            onDismissRequest = { complexityExpanded = false }
                                        ) {
                                            Constants.COMPLEXITY_LEVELS.forEach { (display, value) ->
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = display,
                                                            color = Color.Black
                                                        )
                                                    },
                                                    onClick = {
                                                        selectedComplexity = value
                                                        complexityExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Generate Button with Sky Blue Color
                    Button(
                        onClick = {
                            if (description.isNotBlank()) {
                                viewModel.generateCode(
                                    description = description,
                                    language = selectedLanguage,
                                    codeType = selectedCodeType,
                                    complexity = selectedComplexity
                                )
                                coroutineScope.launch {
                                    delay(100)
                                    scrollState.animateScrollTo(scrollState.maxValue)
                                }
                            } else {
                                context.showToast("Please describe what code you need")
                            }
                        },
                        enabled = !uiState.isLoading && description.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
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
                            text = if (uiState.isLoading) "Generating..." else "Generate Code",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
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
                        message = "Crafting your ${getLanguageName(selectedLanguage)} code with AI precision..."
                    )
                }
            }

            // Generated Code Card
            uiState.generatedCode?.let { code ->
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
                                text = "Generated ${getLanguageName(code.language)} Code",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black // BLACK TEXT
                            )

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF42A5F5).copy(alpha = 0.1f) // Sky blue background
                            ) {
                                Text(
                                    text = getLanguageName(code.language),
                                    fontSize = 12.sp,
                                    color = Color(0xFF42A5F5), // Sky blue text
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Code Block with Light Theme
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Black.copy(alpha = 0.05f) // Light gray background
                        ) {
                            Column {
                                // Code Header with Language Badge
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = Color.Black.copy(alpha = 0.03f),
                                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${code.language.lowercase()}.${getFileExtension(code.language)}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = FontFamily.Monospace
                                            ),
                                            color = Color.Black.copy(alpha = 0.7f) // BLACK TEXT
                                        )

                                        Surface(
                                            onClick = {
                                                clipboardManager.setText(AnnotatedString(code.code))
                                                context.showToast("Code copied to clipboard!")
                                            },
                                            shape = CircleShape,
                                            color = Color(0xFF42A5F5).copy(alpha = 0.1f),
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                Icon(
                                                    Icons.Default.ContentCopy,
                                                    contentDescription = "Copy code",
                                                    tint = Color(0xFF42A5F5), // Sky blue icon
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Code Content
                                Text(
                                    text = code.code,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                        .horizontalScroll(rememberScrollState()),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = FontFamily.Monospace
                                    ),
                                    color = Color.Black // BLACK TEXT
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Code Description
                        if (code.description.isNotBlank()) {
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
                                        text = "Description",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.Black.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        text = code.description,
                                        fontSize = 14.sp,
                                        color = Color.Black,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // Action Buttons with Sky Blue Theme
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(code.code))
                                    context.showToast("Code copied to clipboard!")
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

                            OutlinedButton(
                                onClick = {
                                    viewModel.downloadCode(code, context)
                                    context.showToast("Download started...")
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color(0xFF42A5F5) // Sky blue
                                )
                            ) {
                                Icon(
                                    Icons.Default.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Download")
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
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Generation Failed",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Red
                        )

                        Text(
                            text = error,
                            fontSize = 14.sp,
                            color = Color.Red
                        )

                        TextButton(
                            onClick = { viewModel.clearError() },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = Color.Red
                            )
                        ) {
                            Text("Dismiss")
                        }
                    }
                }
            }

            // Bottom padding for better scrolling
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

private fun getFileExtension(language: String): String {
    return when (language.lowercase()) {
        "python" -> "py"
        "javascript" -> "js"
        "typescript" -> "ts"
        "java" -> "java"
        "kotlin" -> "kt"
        "swift" -> "swift"
        "cpp", "c++" -> "cpp"
        "csharp", "c#" -> "cs"
        "go" -> "go"
        "rust" -> "rs"
        "php" -> "php"
        "ruby" -> "rb"
        "react" -> "jsx"
        "html" -> "html"
        "dart" -> "dart"
        else -> "txt"
    }
}

private fun getLanguageName(languageValue: String): String {
    return Constants.PROGRAMMING_LANGUAGES.find { it.second == languageValue }?.first ?: languageValue.capitalize()
}