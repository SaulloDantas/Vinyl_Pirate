package com.example.vynil.core.designsystem.components.fields

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

/** Extensão de conveniência para formatação de centavos em Real (BRL). */
fun Long.toBrl(): String {
    val locale = Locale.forLanguageTag("pt-BR")
    val format = NumberFormat.getCurrencyInstance(locale)
    return format.format(this / 100.0)
}

/** Par "Rótulo + Campo de valor monetário" reutilizável com formatação dinâmica em centavos. */
@Composable
fun VynilMoneyInputField(
    label: String,
    cents: Long,
    onCentsChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
    optional: Boolean = false,
    error: String? = null,
    compact: Boolean = false,
    maxDigits: Int = 11,
    formattedValue: String? = null,
    helper: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    var isFocused by remember { mutableStateOf(false) }
    val display = cents.toBrl()
    val textStyle = (if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall)
        .copy(
            color = if (cents == 0L) colors.onSurfaceVariant else colors.onBackground,
            fontFeatureSettings = "tnum",
        )

    FormField(label = label, modifier = modifier, optional = optional, error = error) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isFocused) colors.surface else colors.surfaceVariant.copy(alpha = 0.55f),
                border = fieldBorder(hasError = error != null, isFocused = isFocused),
                modifier = Modifier.fillMaxWidth(),
            ) {
                BasicTextField(
                    value = TextFieldValue(display, selection = TextRange(display.length)),
                    onValueChange = { new ->
                        val digits = new.text.filter(Char::isDigit).trimStart('0').take(maxDigits)
                        onCentsChange(digits.toLongOrNull() ?: 0L)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused }
                        .padding(horizontal = 14.dp, vertical = if (compact) 12.dp else 14.dp),
                    singleLine = true,
                    textStyle = textStyle,
                    cursorBrush = SolidColor(colors.primary),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                )
            }
            if (helper != null) {
                Text(
                    text = helper,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
            } else if (formattedValue != null && cents == 0L) {
                Text(
                    text = formattedValue,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}
