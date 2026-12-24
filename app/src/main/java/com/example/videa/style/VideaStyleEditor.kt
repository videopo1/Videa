package com.example.videa.style

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Samodzielny ekran edycji stylu. Nie zapisuje niczego, dopóki użytkownik
 * nie naciśnie „Zapisz”; anulowanie wywołuje onCancel bez zapisu.
 */
@Composable
fun VideaStyleEditor(
    initialStyle: VideaStyle,
    onSave: (VideaStyle) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var draft by remember(initialStyle.id, initialStyle.updatedAtEpochMillis) {
        mutableStateOf(initialStyle)
    }
    var styleName by remember(initialStyle.id) { mutableStateOf(initialStyle.name) }
    var accentHex by remember(initialStyle.id) {
        mutableStateOf("#%08X".format(draft.accent))
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Dostosuj styl", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = styleName,
            onValueChange = { styleName = it.take(80) },
            label = { Text("Nazwa stylu") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Podgląd", style = MaterialTheme.typography.titleMedium)
                Surface(color = Color(draft.background), shape = MaterialTheme.shapes.large) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Videa", color = Color(draft.text), style = MaterialTheme.typography.titleLarge)
                        Surface(color = Color(draft.surface), shape = MaterialTheme.shapes.medium) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Biblioteka", color = Color(draft.text))
                                Text("Filmy", color = Color(draft.secondaryText))
                            }
                        }
                        Surface(color = Color(draft.accent), shape = MaterialTheme.shapes.medium) {
                            Text("Odtwórz", color = Color(draft.onAccent), modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                        }
                    }
                }
            }
        }
        Text("Promień narożników: ${draft.cornerRadiusDp} dp")
        Slider(
            value = draft.cornerRadiusDp.toFloat(),
            onValueChange = { draft = draft.copy(cornerRadiusDp = it.toInt()) },
            valueRange = 0f..40f
        )
        Text("Odstępy: ${draft.spacingDp} dp")
        Slider(
            value = draft.spacingDp.toFloat(),
            onValueChange = { draft = draft.copy(spacingDp = it.toInt()) },
            valueRange = 0f..48f
        )
        OutlinedTextField(
            value = accentHex,
            onValueChange = { value ->
                accentHex = value.take(9)
                val parsed = value.removePrefix("#").toLongOrNull(16)
                if (parsed != null && value.removePrefix("#").length == 8) {
                    draft = draft.copy(accent = parsed, onAccent = contrastingText(parsed))
                    errorMessage = null
                } else if (value.length > 1) {
                    errorMessage = "Podaj kolor w formacie #AARRGGBB."
                }
            },
            label = { Text("Kolor akcentu (#AARRGGBB)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    if (styleName.isBlank()) {
                        errorMessage = "Wpisz nazwę stylu."
                    } else if (errorMessage == null) {
                        onSave(draft.copy(name = styleName.trim(), source = "user").validated())
                    }
                }
            ) { Text("Zapisz") }
            OutlinedButton(onClick = onCancel) { Text("Anuluj") }
            OutlinedButton(
                onClick = {
                    draft = VideaStyle.Default.copy(id = initialStyle.id, name = styleName)
                    accentHex = "#%08X".format(draft.accent)
                    errorMessage = null
                }
            ) { Text("Resetuj podgląd") }
        }
    }
}

private fun contrastingText(argb: Long): Long {
    val red = ((argb shr 16) and 0xFF).toDouble()
    val green = ((argb shr 8) and 0xFF).toDouble()
    val blue = (argb and 0xFF).toDouble()
    val luminance = (0.299 * red + 0.587 * green + 0.114 * blue) / 255.0
    return if (luminance > 0.55) 0xFF101114 else 0xFFFFFFFF
}