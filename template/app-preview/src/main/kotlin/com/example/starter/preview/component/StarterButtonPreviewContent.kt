package com.example.starter.preview.component

import androidx.compose.runtime.Composable
import com.example.starter.core.designsystem.component.button.StarterButton
import com.example.starter.core.designsystem.theme.StarterPreviewTheme
import com.example.starter.core.ui.preview.StarterPreview
import com.example.starter.preview.foundation.PreviewBody
import com.example.starter.preview.foundation.PreviewSectionTitle

/** [StarterButton] enabled and disabled, with a short and a long label; draws no background of its own. */
@Composable
fun StarterButtonPreviewContent() {
    PreviewBody {
        PreviewSectionTitle("enabled")
        StarterButton(text = "Button", onClick = {})
        StarterButton(text = "A longer button label", onClick = {})
        PreviewSectionTitle("disabled")
        StarterButton(text = "Button", onClick = {}, enabled = false)
        StarterButton(text = "A longer button label", onClick = {}, enabled = false)
    }
}

@StarterPreview
@Composable
private fun StarterButtonPreviewContentPreview() {
    StarterPreviewTheme {
        StarterButtonPreviewContent()
    }
}
