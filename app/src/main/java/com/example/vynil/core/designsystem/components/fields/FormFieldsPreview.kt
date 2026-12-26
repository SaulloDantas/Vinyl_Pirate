package com.example.vynil.core.designsystem.components.fields

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.vynil.core.designsystem.theme.VynilTheme

@Preview(showBackground = true)
@Composable
fun FormFieldsPreviewLight() {
    VynilTheme(darkTheme = false) {
        FormFieldsSampleContent()
    }
}

@Preview(showBackground = true)
@Composable
fun FormFieldsPreviewDark() {
    VynilTheme(darkTheme = true) {
        FormFieldsSampleContent()
    }
}

@Composable
private fun FormFieldsSampleContent() {
    var textValue by remember { mutableStateOf("Minha Playlist") }
    var passwordValue by remember { mutableStateOf("123456") }
    var selectedFolder by remember { mutableStateOf<String?>("Músicas/Rock") }
    var selectedGenre by remember { mutableStateOf<String?>("Rock") }
    var centsValue by remember { mutableLongStateOf(2990L) }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        VynilInputField(
            label = "Nome da Playlist",
            value = textValue,
            onValueChange = { textValue = it },
            placeholder = "Digite o nome da playlist",
            icon = Icons.Outlined.MusicNote,
        )

        VynilPasswordInputField(
            label = "Senha de Acesso",
            value = passwordValue,
            onValueChange = { passwordValue = it },
            placeholder = "Digite sua senha",
            icon = Icons.Outlined.Lock,
        )

        VynilSelectorInputField(
            label = "Pasta de Destino",
            text = selectedFolder ?: "Selecione uma pasta",
            icon = Icons.Outlined.Folder,
            onClick = {},
            showChevron = true,
        )

        VynilDropdownInputField(
            label = "Gênero Musical",
            selected = selectedGenre,
            options = listOf("Rock", "Pop", "MPB", "Jazz", "Eletrônica"),
            optionLabel = { it },
            onSelect = { selectedGenre = it },
            icon = Icons.Outlined.Person,
            placeholder = "Selecione um gênero",
        )

        VynilMoneyInputField(
            label = "Preço Sugerido",
            cents = centsValue,
            onCentsChange = { centsValue = it },
            helper = "Valor em Reais (BRL)"
        )
    }
}
