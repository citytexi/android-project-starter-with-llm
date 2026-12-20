package com.example.starter.preview.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.starter.core.designsystem.component.loading.LoadingContent
import com.example.starter.core.designsystem.theme.StarterPreviewTheme
import com.example.starter.core.designsystem.theme.StarterTheme
import com.example.starter.core.ui.preview.StarterPreview
import com.example.starter.preview.foundation.PreviewBody
import com.example.starter.preview.foundation.PreviewSectionTitle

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
                .height(StarterTheme.dimension.x16)
                .background(StarterTheme.colors.bg.layerFloating, shape),
    ) {
        Box(Modifier.fillMaxSize().padding(StarterTheme.dimension.x4)) {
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
