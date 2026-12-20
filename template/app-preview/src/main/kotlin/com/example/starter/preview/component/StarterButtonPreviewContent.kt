package com.example.starter.preview.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.starter.core.designsystem.component.button.StarterButton
import com.example.starter.core.designsystem.theme.StarterPreviewTheme
import com.example.starter.core.ui.preview.StarterPreview
import com.example.starter.preview.foundation.PreviewBody
import com.example.starter.preview.foundation.PreviewSectionTitle

private const val LONG_LABEL = "A label long enough to wrap onto a second line on a phone-width screen"

/**
 * [StarterButton] enabled and disabled: a short label, a label long enough to wrap, and a full-width button.
 * Draws no background of its own.
 */
@Composable
fun StarterButtonPreviewContent() {
    PreviewBody {
        PreviewSectionTitle("enabled")
        StarterButton(text = "Button", onClick = {})
        StarterButton(text = LONG_LABEL, onClick = {})
        StarterButton(text = "Full width", onClick = {}, modifier = Modifier.fillMaxWidth())
        PreviewSectionTitle("disabled")
        StarterButton(text = "Button", onClick = {}, enabled = false)
        StarterButton(text = LONG_LABEL, onClick = {}, enabled = false)
        StarterButton(text = "Full width", onClick = {}, modifier = Modifier.fillMaxWidth(), enabled = false)
    }
}

@StarterPreview
@Composable
private fun StarterButtonPreviewContentPreview() {
    StarterPreviewTheme {
        StarterButtonPreviewContent()
    }
}
