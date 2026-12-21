package com.example.starter.preview.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.starter.core.designsystem.component.loading.LoadingContent
import com.example.starter.core.designsystem.theme.StarterPreviewTheme
import com.example.starter.core.designsystem.theme.StarterTheme
import com.example.starter.core.ui.preview.StarterPreview
import com.example.starter.preview.foundation.PreviewBody
import com.example.starter.preview.foundation.PreviewSectionTitle

private val SAMPLE_BORDER_WIDTH = 1.dp

/** [LoadingContent] in its three states: first load, refresh and loaded; draws no background of its own. */
@Composable
fun LoadingContentPreviewContent() {
    PreviewBody {
        PreviewSectionTitle("first load")
        LoadingSample(isLoading = true, hasContent = false)
        PreviewSectionTitle("refresh")
        LoadingSample(isLoading = true, hasContent = true)
        PreviewSectionTitle("loaded")
        LoadingSample(isLoading = false, hasContent = true)
    }
}

@Composable
private fun LoadingSample(
    isLoading: Boolean,
    hasContent: Boolean,
) {
    val shape = RoundedCornerShape(StarterTheme.radius.r3)
    LoadingContent(
        isLoading = isLoading,
        hasContent = hasContent,
        modifier =
            Modifier
                .fillMaxWidth()
                // A minimum, not a fixed height: at 2× font the sample text grows the box instead of being cut off.
                .heightIn(min = StarterTheme.dimension.x16)
                // Clip so the refresh bar keeps to the rounded corners; the border marks the box on a same-colored page.
                .clip(shape)
                .background(StarterTheme.colors.bg.layerFloating)
                .border(SAMPLE_BORDER_WIDTH, StarterTheme.colors.stroke.neutralMuted, shape),
    ) {
        Box(Modifier.fillMaxWidth().padding(StarterTheme.dimension.x4)) {
            Text("Content", style = StarterTheme.typography.t4Medium, color = StarterTheme.colors.fg.neutral)
        }
    }
}

@StarterPreview
@Composable
private fun LoadingContentPreviewContentPreview() {
    StarterPreviewTheme {
        LoadingContentPreviewContent()
    }
}
