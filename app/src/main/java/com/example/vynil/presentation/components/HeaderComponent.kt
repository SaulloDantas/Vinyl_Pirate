package com.example.vynil.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.vynil.core.designsystem.theme.VynilTheme

@Composable
fun HeaderComponent(
    modifier: Modifier = Modifier,
    title: String = "",
    subTitle: String? = null,
    iconBack: ImageVector? = Icons.AutoMirrored.Filled.ArrowBack,
    onBack: (() -> Unit)? = null,
    iconAction: ImageVector? = null,
    onAction: (() -> Unit)? = null,
    backContentDescription: String? = "Voltar",
    actionContentDescription: String? = null,
    actions: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = iconBack ?: Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = backContentDescription,
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            if (title.isNotEmpty()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!subTitle.isNullOrBlank()) {
                Text(
                    text = subTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (actions != null) {
            actions()
        } else if (iconAction != null && onAction != null) {
            IconButton(onClick = onAction) {
                Icon(
                    imageVector = iconAction,
                    contentDescription = actionContentDescription,
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HeaderComponentPreview() {
    VynilTheme {
        HeaderComponent(
            title = "Minhas Músicas",
            subTitle = "128 faixas encontradas",
            iconBack = Icons.AutoMirrored.Filled.ArrowBack,
            onBack = {},
            iconAction = Icons.Filled.MoreVert,
            onAction = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D0B12, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun HeaderComponentDarkPreview() {
    VynilTheme(darkTheme = true) {
        HeaderComponent(
            title = "Minhas Músicas",
            subTitle = "128 faixas encontradas",
            iconBack = Icons.Rounded.ArrowBackIosNew,
            onBack = {},
            iconAction = Icons.Filled.MoreVert,
            onAction = {}
        )
    }
}
