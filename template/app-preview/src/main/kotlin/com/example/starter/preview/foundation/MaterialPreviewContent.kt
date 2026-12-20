package com.example.starter.preview.foundation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.starter.core.designsystem.theme.StarterPreviewTheme
import com.example.starter.core.designsystem.theme.StarterTheme
import com.example.starter.core.ui.preview.StarterPreview

/**
 * Stock Material 3 components under [StarterTheme], to check that the Material mapping leaves no
 * default (purple) role behind; draws no background of its own.
 */
@Composable
fun MaterialPreviewContent() {
    PreviewBody {
        Button(onClick = {}) { Text("Button") }
        FilledTonalButton(onClick = {}) { Text("FilledTonalButton") }
        OutlinedButton(onClick = {}) { Text("OutlinedButton") }
        TextButton(onClick = {}) { Text("TextButton") }
        Card(modifier = Modifier.fillMaxWidth()) {
            Text("Card", modifier = Modifier.padding(StarterTheme.dimension.x4))
        }
        Snackbar(action = { TextButton(onClick = {}) { Text("Action") } }) { Text("Snackbar") }
        OutlinedTextField(value = "OutlinedTextField", onValueChange = {})
    }
}

@StarterPreview
@Composable
private fun MaterialPreviewContentPreview() {
    StarterPreviewTheme {
        MaterialPreviewContent()
    }
}
