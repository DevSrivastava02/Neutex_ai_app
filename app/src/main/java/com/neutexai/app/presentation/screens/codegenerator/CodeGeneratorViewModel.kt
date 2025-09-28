// Location: app/src/main/java/com/neutexai/app/presentation/screens/codegenerator/CodeGeneratorViewModel.kt

package com.neutexai.app.presentation.screens.codegenerator

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neutexai.app.data.model.GeneratedCode
import com.neutexai.app.data.repository.NeutexRepository
import com.neutexai.app.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CodeGeneratorViewModel @Inject constructor(
    private val repository: NeutexRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CodeGeneratorUiState())
    val uiState: StateFlow<CodeGeneratorUiState> = _uiState.asStateFlow()

    fun generateCode(
        description: String,
        language: String,
        codeType: String = "function",
        complexity: String = "standard"
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                repository.generateCode(
                    prompt = description,
                    language = language,
                    codeType = codeType,
                    complexity = complexity
                ).collect { result ->
                    when (result) {
                        is Resource.Loading -> {
                            _uiState.value = _uiState.value.copy(
                                isLoading = true,
                                error = null
                            )
                        }
                        is Resource.Success -> {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                generatedCode = result.data,
                                error = null
                            )
                        }
                        is Resource.Error -> {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                error = result.message ?: "Failed to generate code"
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Network error: ${e.localizedMessage}"
                )
            }
        }
    }

    fun downloadCode(code: GeneratedCode, context: Context) {
        viewModelScope.launch {
            try {
                // Implementation for downloading code as file
                // You can implement this based on your needs
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to download code: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class CodeGeneratorUiState(
    val isLoading: Boolean = false,
    val generatedCode: GeneratedCode? = null,
    val error: String? = null
)