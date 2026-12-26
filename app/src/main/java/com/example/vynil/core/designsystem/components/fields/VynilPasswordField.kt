package com.example.vynil.core.designsystem.components.fields

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

/** Campo de texto de senha reutilizável com alternância de visibilidade. */
@Composable
fun VynilPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    hasError: Boolean = false,
    visible: Boolean? = null,
    onToggleVisibility: (() -> Unit)? = null,
) {
    var internalVisible by rememberSaveable { mutableStateOf(false) }
    val isVisible = visible ?: internalVisible
    val showToggle = visible == null || onToggleVisibility != null

    VynilTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        icon = icon,
        modifier = modifier,
        hasError = hasError,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailing = if (showToggle) {
            {
                IconButton(
                    onClick = {
                        if (onToggleVisibility != null) {
                            onToggleVisibility()
                        } else {
                            internalVisible = !internalVisible
                        }
                    },
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = if (isVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (isVisible) "Ocultar senha" else "Mostrar senha",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        } else {
            null
        },
    )
}

/** Par "Rótulo + Campo de Senha" reutilizável em formulários. */
@Composable
fun VynilPasswordInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    error: String? = null,
    visible: Boolean? = null,
    onToggleVisibility: (() -> Unit)? = null,
) {
    FormField(label = label, modifier = modifier, error = error) {
        VynilPasswordField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            icon = icon,
            hasError = error != null,
            visible = visible,
            onToggleVisibility = onToggleVisibility,
        )
    }
}
