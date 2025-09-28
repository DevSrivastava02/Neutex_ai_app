package com.neutexai.app.presentation.components

// Location: app/src/main/java/com/neutexai/app/presentation/components/CustomTextField.kt



import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neutexai.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    minLines: Int = 1,
    maxLines: Int = Int.MAX_VALUE,
    enabled: Boolean = true,
    isError: Boolean = false,
    supportingText: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = placeholder,
                color = NeutexOnSurface.copy(alpha = 0.6f),
                fontSize = 14.sp
            )
        },
        minLines = minLines,
        maxLines = maxLines,
        enabled = enabled,
        isError = isError,
        supportingText = supportingText?.let { { Text(it) } },
        textStyle = TextStyle(
            color = NeutexOnSurface,
            fontSize = 14.sp
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NeutexPrimary,
            unfocusedBorderColor = NeutexOnSurface.copy(alpha = 0.3f),
            cursorColor = NeutexPrimary,
            focusedTextColor = NeutexOnSurface,
            unfocusedTextColor = NeutexOnSurface,
            disabledTextColor = NeutexOnSurface.copy(alpha = 0.4f),
            disabledBorderColor = NeutexOnSurface.copy(alpha = 0.2f)
        ),
        shape = RoundedCornerShape(12.dp)
    )
}