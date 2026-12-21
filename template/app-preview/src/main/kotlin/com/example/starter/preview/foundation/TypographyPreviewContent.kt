package com.example.starter.preview.foundation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import com.example.starter.core.designsystem.theme.StarterPreviewTheme
import com.example.starter.core.designsystem.theme.StarterTheme
import com.example.starter.core.ui.preview.StarterPreview

private const val SAMPLE_TEXT = "다람쥐 헌 쳇바퀴 Aa 123"

/** Each of [styles] rendered with a sample sentence under its name; draws no background of its own. */
@Composable
fun TypographyPreviewContent(styles: List<Pair<String, TextStyle>>) {
    PreviewBody {
        styles.forEach { (name, style) ->
            Text(name, style = StarterTheme.typography.t2Regular, color = StarterTheme.colors.fg.neutralMuted)
            Text(SAMPLE_TEXT, style = style, color = StarterTheme.colors.fg.neutral)
        }
    }
}

@StarterPreview
@Composable
private fun TypographyPreviewContentPreview() {
    StarterPreviewTheme {
        TypographyPreviewContent(styles = allTypographyStyles())
    }
}
