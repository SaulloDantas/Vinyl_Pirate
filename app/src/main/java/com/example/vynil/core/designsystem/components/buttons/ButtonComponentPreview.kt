package com.example.vynil.core.designsystem.components.buttons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.vynil.core.designsystem.theme.VynilTheme

@Preview(showBackground = true)
@Composable
fun ButtonComponentPreview() {
    VynilTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ButtonComponent(
                text = "Salvar",
                onClick = {}
            )

            ButtonComponent(
                text = "Enviar E-mail",
                icon = Icons.AutoMirrored.Filled.Send,
                onClick = {}
            )

            ButtonComponent(
                text = "Avançar",
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                onClick = {}
            )

            SecondaryButtonComponent(
                text = "Novo Cadastro",
                onClick = {}
            )

            TextLinkButton(
                text = "Esqueci minha senha",
                onClick = {}
            )

            ButtonComponent(
                text = "Carregando",
                loading = true,
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ButtonComponentPreviewDark() {
    VynilTheme(
        darkTheme = true
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ButtonComponent(
                text = "Salvar",
                onClick = {}
            )

            ButtonComponent(
                text = "Enviar E-mail",
                icon = Icons.AutoMirrored.Filled.Send,
                onClick = {}
            )

            ButtonComponent(
                text = "Avançar",
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                onClick = {}
            )

            SecondaryButtonComponent(
                text = "Novo Cadastro",
                onClick = {}
            )

            TextLinkButton(
                text = "Esqueci minha senha",
                onClick = {}
            )

            ButtonComponent(
                text = "Carregando",
                loading = true,
                onClick = {}
            )
        }
    }
}
