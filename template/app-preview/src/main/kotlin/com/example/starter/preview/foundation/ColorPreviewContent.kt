package com.example.starter.preview.foundation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.starter.core.designsystem.theme.StarterPreviewTheme
import com.example.starter.core.designsystem.theme.StarterTheme
import com.example.starter.core.ui.preview.StarterPreview

private val SWATCH_BORDER_WIDTH = 1.dp

/** Every bg, fg and stroke color token as a swatch with its name; draws no background of its own. */
@Composable
fun ColorPreviewContent() {
    PreviewBody {
        PreviewSectionTitle("bg")
        bgSwatches().forEach { (name, color) -> Swatch(name, color) }
        PreviewSectionTitle("fg")
        fgSwatches().forEach { (name, color) -> Swatch(name, color) }
        PreviewSectionTitle("stroke")
        strokeSwatches().forEach { (name, color) -> Swatch(name, color) }
    }
}

@Composable
private fun Swatch(
    name: String,
    color: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(StarterTheme.dimension.x3),
    ) {
        // The border keeps swatches close to the page color (layerDefault, transparent) visible.
        Box(
            Modifier
                .size(width = StarterTheme.dimension.x12, height = StarterTheme.dimension.x6)
                .background(color)
                .border(SWATCH_BORDER_WIDTH, StarterTheme.colors.stroke.neutralMuted),
        )
        Text(name, style = StarterTheme.typography.t3Regular, color = StarterTheme.colors.fg.neutral)
    }
}

@Composable
private fun bgSwatches(): List<Pair<String, Color>> {
    val c = StarterTheme.colors.bg
    return listOf(
        "brandSolid" to c.brandSolid,
        "brandSolidPressed" to c.brandSolidPressed,
        "brandWeak" to c.brandWeak,
        "brandWeakPressed" to c.brandWeakPressed,
        "criticalSolid" to c.criticalSolid,
        "criticalSolidPressed" to c.criticalSolidPressed,
        "criticalWeak" to c.criticalWeak,
        "criticalWeakPressed" to c.criticalWeakPressed,
        "disabled" to c.disabled,
        "informativeSolid" to c.informativeSolid,
        "informativeSolidPressed" to c.informativeSolidPressed,
        "informativeWeak" to c.informativeWeak,
        "informativeWeakPressed" to c.informativeWeakPressed,
        "layerBasement" to c.layerBasement,
        "layerDefault" to c.layerDefault,
        "layerDefaultPressed" to c.layerDefaultPressed,
        "layerFloating" to c.layerFloating,
        "layerFloatingPressed" to c.layerFloatingPressed,
        "neutralInverted" to c.neutralInverted,
        "neutralInvertedPressed" to c.neutralInvertedPressed,
        "neutralMuted" to c.neutralMuted,
        "neutralSolid" to c.neutralSolid,
        "neutralSolidPressed" to c.neutralSolidPressed,
        "neutralSolidMuted" to c.neutralSolidMuted,
        "neutralSolidMutedPressed" to c.neutralSolidMutedPressed,
        "neutralSubtle" to c.neutralSubtle,
        "neutralWeak" to c.neutralWeak,
        "neutralWeakAlpha" to c.neutralWeakAlpha,
        "neutralWeakAlphaPressed" to c.neutralWeakAlphaPressed,
        "neutralWeakPressed" to c.neutralWeakPressed,
        "overlay" to c.overlay,
        "overlayMuted" to c.overlayMuted,
        "positiveSolid" to c.positiveSolid,
        "positiveSolidPressed" to c.positiveSolidPressed,
        "positiveWeak" to c.positiveWeak,
        "positiveWeakPressed" to c.positiveWeakPressed,
        "transparent" to c.transparent,
        "transparentPressed" to c.transparentPressed,
        "transparentSelected" to c.transparentSelected,
        "transparentSelectedPressed" to c.transparentSelectedPressed,
        "warningSolid" to c.warningSolid,
        "warningSolidPressed" to c.warningSolidPressed,
        "warningWeak" to c.warningWeak,
        "warningWeakPressed" to c.warningWeakPressed,
    )
}

@Composable
private fun fgSwatches(): List<Pair<String, Color>> {
    val c = StarterTheme.colors.fg
    return listOf(
        "brand" to c.brand,
        "brandContrast" to c.brandContrast,
        "critical" to c.critical,
        "criticalContrast" to c.criticalContrast,
        "disabled" to c.disabled,
        "informative" to c.informative,
        "informativeContrast" to c.informativeContrast,
        "neutral" to c.neutral,
        "neutralInverted" to c.neutralInverted,
        "neutralMuted" to c.neutralMuted,
        "neutralSubtle" to c.neutralSubtle,
        "onBrandSolid" to c.onBrandSolid,
        "onCriticalSolid" to c.onCriticalSolid,
        "onInformativeSolid" to c.onInformativeSolid,
        "onNeutralSolid" to c.onNeutralSolid,
        "onPositiveSolid" to c.onPositiveSolid,
        "onWarningSolid" to c.onWarningSolid,
        "placeholder" to c.placeholder,
        "positive" to c.positive,
        "positiveContrast" to c.positiveContrast,
        "warning" to c.warning,
        "warningContrast" to c.warningContrast,
    )
}

@Composable
private fun strokeSwatches(): List<Pair<String, Color>> {
    val c = StarterTheme.colors.stroke
    return listOf(
        "brandSolid" to c.brandSolid,
        "brandWeak" to c.brandWeak,
        "criticalSolid" to c.criticalSolid,
        "criticalWeak" to c.criticalWeak,
        "focusRing" to c.focusRing,
        "informativeSolid" to c.informativeSolid,
        "informativeWeak" to c.informativeWeak,
        "neutralContrast" to c.neutralContrast,
        "neutralMuted" to c.neutralMuted,
        "neutralSolid" to c.neutralSolid,
        "neutralSubtle" to c.neutralSubtle,
        "neutralWeak" to c.neutralWeak,
        "positiveSolid" to c.positiveSolid,
        "positiveWeak" to c.positiveWeak,
        "warningSolid" to c.warningSolid,
        "warningWeak" to c.warningWeak,
    )
}

@StarterPreview
@Composable
private fun ColorPreviewContentPreview() {
    StarterPreviewTheme {
        ColorPreviewContent()
    }
}
