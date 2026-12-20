package com.example.starter.preview.scaffold

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.starter.core.designsystem.theme.StarterPreviewTheme
import com.example.starter.core.designsystem.theme.StarterTheme
import com.example.starter.core.ui.preview.StarterPreview

/** Shared frame of a catalog screen: back button, title, then [content] in a vertical scroll. */
@Composable
fun PreviewScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = StarterTheme.dimension.x1),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) {
                Text(text = "뒤로", style = StarterTheme.typography.t5Medium)
            }
            // No maxLines: at 2× font a long title wraps instead of being cut off.
            Text(
                text = title,
                modifier = Modifier.weight(1f).padding(horizontal = StarterTheme.dimension.x2),
                style = StarterTheme.typography.t6Bold,
                color = StarterTheme.colors.fg.neutral,
            )
        }
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
        ) {
            content()
        }
    }
}

@StarterPreview
@Composable
private fun PreviewScaffoldPreview() {
    StarterPreviewTheme {
        PreviewScaffold(title = "Color", onBack = {}) {
            Text(text = "Body", color = StarterTheme.colors.fg.neutral)
        }
    }
}
