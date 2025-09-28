package com.neutexai.app.navigation




import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.neutexai.app.presentation.screens.home.HomeScreen
import com.neutexai.app.presentation.screens.texttoimage.TextToImageScreen
import com.neutexai.app.presentation.screens.chat.ChatScreen
import com.neutexai.app.presentation.screens.chat.ConversationHistoryScreen
import com.neutexai.app.presentation.screens.codegenerator.CodeGeneratorScreen
import com.neutexai.app.presentation.screens.objectdetection.ObjectDetectionScreen
import com.neutexai.app.presentation.screens.socialmedia.SocialMediaScreen
import com.neutexai.app.presentation.screens.documentsummarizer.DocumentSummarizerScreen
import com.neutexai.app.presentation.screens.taskautomation.TaskAutomationScreen
import com.neutexai.app.presentation.screens.texttovideo.TextToVideoScreen

@Composable
fun NeutexNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToFeature = { route ->
                    navController.navigate(route)
                }
            )
        }

        composable(Screen.TextToImage.route) {
            TextToImageScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Chat.route) {
            ChatScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToHistory = {
                    navController.navigate(Screen.ChatHistory.route)
                }
            )
        }

        composable(
            route = "${Screen.Chat.route}/{conversationId}",
            arguments = listOf(
                navArgument("conversationId") {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val conversationId = backStackEntry.arguments?.getString("conversationId")
            ChatScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToHistory = {
                    navController.navigate(Screen.ChatHistory.route)
                },
                conversationId = conversationId
            )
        }

        composable(Screen.ChatHistory.route) {
            ConversationHistoryScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onConversationSelected = { conversationId ->
                    navController.navigate("${Screen.Chat.route}/$conversationId") {
                        popUpTo(Screen.Chat.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.CodeGenerator.route) {
            CodeGeneratorScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.ObjectDetection.route) {
            ObjectDetectionScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.SocialMedia.route) {
            SocialMediaScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.DocumentSummarizer.route) {
            DocumentSummarizerScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.TaskAutomation.route) {
            TaskAutomationScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.TextToVideo.route) {
            TextToVideoScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}