package com.example.vynil.core.designsystem.components.fields

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Campo clicável reutilizável: usado para seletores de data, pasta, modal, etc. */
@Composable
fun VynilSelectorField(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPlaceholder: Boolean = false,
    showChevron: Boolean = false,
    enabled: Boolean = true,
    hasError: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colors.surface,
        contentColor = colors.onBackground,
        border = fieldBorder(hasError = hasError),
    ) {
        FieldContent(icon = icon, showChevron = showChevron) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isPlaceholder || !enabled) colors.onSurfaceVariant else colors.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Par "Rótulo + Campo Clicável" reutilizável em formulários. */
@Composable
fun VynilSelectorInputField(
    label: String,
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    optional: Boolean = false,
    error: String? = null,
    isPlaceholder: Boolean = false,
    showChevron: Boolean = false,
    enabled: Boolean = true,
) {
    FormField(label = label, modifier = modifier, optional = optional, error = error) {
        VynilSelectorField(
            text = text,
            icon = icon,
            onClick = onClick,
            isPlaceholder = isPlaceholder,
            showChevron = showChevron,
            enabled = enabled,
            hasError = error != null,
        )
    }
}
