package com.example.starter.preview.foundation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.starter.core.designsystem.theme.StarterPreviewTheme
import com.example.starter.core.designsystem.theme.StarterTheme
import com.example.starter.core.designsystem.theme.shadow.StarterShadowToken
import com.example.starter.core.designsystem.theme.shadow.tokenShadow
import com.example.starter.core.ui.preview.StarterPreview

private val SAMPLE_BORDER_WIDTH = 1.dp

/** Spacing, radius and shadow tokens drawn at their real size; draws no background of its own. */
@Composable
fun ShapePreviewContent() {
    PreviewBody {
        PreviewSectionTitle("spacing")
        spacings().forEach { (name, size) -> SpacingBar(name, size) }
        PreviewSectionTitle("radius")
        radii().forEach { (name, shape) -> RadiusBox(name, shape) }
        PreviewSectionTitle("shadow")
        val s = StarterTheme.shadows
        listOf("s1" to s.s1, "s2" to s.s2, "s3" to s.s3).forEach { (name, token) -> ShadowCard(name, token) }
    }
}

@Composable
private fun spacings(): List<Pair<String, Dp>> {
    val d = StarterTheme.dimension
    return listOf(
        "x0Half" to d.x0Half,
        "x1" to d.x1,
        "x1Half" to d.x1Half,
        "x2" to d.x2,
        "x2Half" to d.x2Half,
        "x3" to d.x3,
        "x3Half" to d.x3Half,
        "x4" to d.x4,
        "x4Half" to d.x4Half,
        "x5" to d.x5,
        "x6" to d.x6,
        "x7" to d.x7,
        "x8" to d.x8,
        "x9" to d.x9,
        "x10" to d.x10,
        "x12" to d.x12,
        "x14" to d.x14,
        "x16" to d.x16,
        "spacingX.globalGutter" to d.spacingX.globalGutter,
        "spacingX.betweenChips" to d.spacingX.betweenChips,
        "spacingY.betweenText" to d.spacingY.betweenText,
        "spacingY.componentDefault" to d.spacingY.componentDefault,
        "spacingY.screenBottom" to d.spacingY.screenBottom,
    )
}

@Composable
private fun radii(): List<Pair<String, Shape>> {
    val r = StarterTheme.radius
    return listOf(
        "r0Half" to RoundedCornerShape(r.r0Half),
        "r1" to RoundedCornerShape(r.r1),
        "r1Half" to RoundedCornerShape(r.r1Half),
        "r2" to RoundedCornerShape(r.r2),
        "r2Half" to RoundedCornerShape(r.r2Half),
        "r3" to RoundedCornerShape(r.r3),
        "r3Half" to RoundedCornerShape(r.r3Half),
        "r4" to RoundedCornerShape(r.r4),
        "r5" to RoundedCornerShape(r.r5),
        "r6" to RoundedCornerShape(r.r6),
        "full" to r.full,
    )
}

@Composable
private fun SpacingBar(
    name: String,
    size: Dp,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(StarterTheme.dimension.x3),
    ) {
        Box(
            Modifier
                .width(size)
                .height(StarterTheme.dimension.x3)
                .background(StarterTheme.colors.bg.brandSolid),
        )
        Text(
            "$name ${size.value}dp",
            style = StarterTheme.typography.t2Regular,
            color = StarterTheme.colors.fg.neutral,
        )
    }
}

@Composable
private fun RadiusBox(
    name: String,
    shape: Shape,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(StarterTheme.dimension.x3),
    ) {
        Box(
            Modifier
                .size(StarterTheme.dimension.x12)
                .background(StarterTheme.colors.bg.brandWeak, shape)
                .border(SAMPLE_BORDER_WIDTH, StarterTheme.colors.stroke.brandSolid, shape),
        )
        Text(name, style = StarterTheme.typography.t3Regular, color = StarterTheme.colors.fg.neutral)
    }
}

@Composable
private fun ShadowCard(
    name: String,
    token: StarterShadowToken,
) {
    val shape = RoundedCornerShape(StarterTheme.radius.r3)
    Box(
        Modifier
            .padding(StarterTheme.dimension.x3)
            .fillMaxWidth()
            .height(StarterTheme.dimension.x16)
            .tokenShadow(token, shape)
            .background(StarterTheme.colors.bg.layerFloating, shape)
            .padding(StarterTheme.dimension.x4),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(name, style = StarterTheme.typography.t4Medium, color = StarterTheme.colors.fg.neutral)
    }
}

@StarterPreview
@Composable
private fun ShapePreviewContentPreview() {
    StarterPreviewTheme {
        ShapePreviewContent()
    }
}
