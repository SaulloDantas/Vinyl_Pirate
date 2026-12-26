package com.example.vynil.core.designsystem.components.fields

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/** Campo de seleção Dropdown reutilizável genérico com opção de adicionar novo item. */
@Composable
fun <T> VynilDropdownField(
    selected: T?,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    hasError: Boolean = false,
    optionIcon: ((T) -> ImageVector)? = null,
    optionTint: ((T) -> Color)? = null,
    createLabel: String? = null,
    onCreateClick: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    var expanded by remember { mutableStateOf(false) }

    Box(modifier) {
        VynilSelectorField(
            text = selected?.let(optionLabel) ?: placeholder,
            icon = icon,
            onClick = { expanded = true },
            isPlaceholder = selected == null,
            showChevron = true,
            enabled = enabled,
            hasError = hasError,
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option), color = colors.onBackground) },
                    leadingIcon = optionIcon?.let { resolve ->
                        {
                            Icon(
                                imageVector = resolve(option),
                                contentDescription = null,
                                tint = optionTint?.invoke(option) ?: colors.onSurfaceVariant,
                            )
                        }
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                )
            }
            if (createLabel != null && onCreateClick != null) {
                HorizontalDivider(color = colors.outline)
                DropdownMenuItem(
                    text = { Text(createLabel, color = colors.primary) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = colors.primary,
                        )
                    },
                    onClick = {
                        expanded = false
                        onCreateClick()
                    },
                )
            }
        }
    }
}

/** Par "Rótulo + Campo Dropdown" reutilizável em formulários. */
@Composable
fun <T> VynilDropdownInputField(
    label: String,
    selected: T?,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    optional: Boolean = false,
    error: String? = null,
    placeholder: String = "",
    enabled: Boolean = true,
    optionIcon: ((T) -> ImageVector)? = null,
    optionTint: ((T) -> Color)? = null,
    createLabel: String? = null,
    onCreateClick: (() -> Unit)? = null,
) {
    FormField(label = label, modifier = modifier, optional = optional, error = error) {
        VynilDropdownField(
            selected = selected,
            options = options,
            optionLabel = optionLabel,
            onSelect = onSelect,
            icon = icon,
            placeholder = placeholder,
            enabled = enabled,
            hasError = error != null,
            optionIcon = optionIcon,
            optionTint = optionTint,
            createLabel = createLabel,
            onCreateClick = onCreateClick,
        )
    }
}
