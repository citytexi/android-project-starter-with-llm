package com.example.starter.preview.foundation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.starter.core.designsystem.theme.StarterTheme

/** Heading that separates the groups inside a catalog screen (foundation and component). */
@Composable
internal fun PreviewSectionTitle(text: String) {
    Text(
        text = text,
        style = StarterTheme.typography.t5Bold,
        color = StarterTheme.colors.fg.neutral,
        modifier = Modifier.padding(top = StarterTheme.dimension.x3),
    )
}
