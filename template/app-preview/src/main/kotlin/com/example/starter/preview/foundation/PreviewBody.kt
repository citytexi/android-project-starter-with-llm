package com.example.starter.preview.foundation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.starter.core.designsystem.theme.StarterTheme

/** Padded, evenly spaced column shared by the catalog screens (foundation and component). */
@Composable
internal fun PreviewBody(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.padding(StarterTheme.dimension.x4),
        verticalArrangement = Arrangement.spacedBy(StarterTheme.dimension.x2),
    ) {
        content()
    }
}
