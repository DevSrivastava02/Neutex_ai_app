// Location: app/src/main/java/com/neutexai/app/presentation/components/CustomDropdown.kt

package com.neutexai.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.neutexai.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDropdown(
    selectedValue: String,
    onValueChange: (String) -> Unit,
    options: List<String>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { if (enabled) expanded = it }
        ) {
            OutlinedTextField(
                value = selectedValue,
                onValueChange = { },
                readOnly = true,
                enabled = enabled,
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Dropdown arrow",
                        tint = if (enabled) NeutexOnSurface else NeutexOnSurface.copy(alpha = 0.4f)
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeutexPrimary,
                    unfocusedBorderColor = NeutexOnSurface.copy(alpha = 0.3f),
                    focusedTextColor = NeutexOnSurface,
                    unfocusedTextColor = NeutexOnSurface,
                    disabledTextColor = NeutexOnSurface.copy(alpha = 0.4f),
                    disabledBorderColor = NeutexOnSurface.copy(alpha = 0.2f),
                    focusedContainerColor = NeutexSurface,
                    unfocusedContainerColor = NeutexSurface
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .exposedDropdownSize()
                    .background(NeutexSurface)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option,
                                color = NeutexOnSurface
                            )
                        },
                        onClick = {
                            onValueChange(option)
                            expanded = false
                        },
                        colors = MenuDefaults.itemColors(
                            textColor = NeutexOnSurface,
                            leadingIconColor = NeutexOnSurface,
                            trailingIconColor = NeutexOnSurface,
                            disabledTextColor = NeutexOnSurface.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.background(color=NeutexSurface)
                    )
                }
            }
        }
    }
}