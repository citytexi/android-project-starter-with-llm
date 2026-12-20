package com.example.starter.preview.foundation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.starter.core.designsystem.theme.StarterTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Full-length captures of the foundation screens in light and dark, so a token change shows up in
 * the UI diff. The tall qualifier fits each whole scroll body in one image.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h6000dp")
class FoundationCatalogScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun colorLight() = capture("catalog_color_light", darkTheme = false) { ColorPreviewContent() }

    @Test
    fun colorDark() = capture("catalog_color_dark", darkTheme = true) { ColorPreviewContent() }

    @Test
    fun typographyLight() = capture("catalog_typography_light", darkTheme = false) { TypographyPreviewContent(allTypographyStyles()) }

    @Test
    fun typographyDark() = capture("catalog_typography_dark", darkTheme = true) { TypographyPreviewContent(allTypographyStyles()) }

    // Regular weights only: 2× of all 42 styles would not fit the qualifier height.
    @Test
    fun typographyFontScale2Light() =
        capture("catalog_typography_fontscale2_light", darkTheme = false) {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                TypographyPreviewContent(allTypographyStyles().filter { (name, _) -> name.matches(REGULAR_STYLE) })
            }
        }

    @Test
    fun shapeLight() = capture("catalog_shape_light", darkTheme = false) { ShapePreviewContent() }

    @Test
    fun shapeDark() = capture("catalog_shape_dark", darkTheme = true) { ShapePreviewContent() }

    @Test
    fun materialLight() = capture("catalog_material_light", darkTheme = false) { MaterialPreviewContent() }

    @Test
    fun materialDark() = capture("catalog_material_dark", darkTheme = true) { MaterialPreviewContent() }

    private fun capture(
        name: String,
        darkTheme: Boolean,
        content: @Composable () -> Unit,
    ) {
        composeRule.setContent {
            StarterTheme(darkTheme = darkTheme) {
                // The screens draw no background, so paint the page color the app puts under them.
                Box(Modifier.width(412.dp).background(StarterTheme.colors.bg.layerDefault)) {
                    content()
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/outputs/roborazzi/$name.png")
    }

    private companion object {
        val REGULAR_STYLE = Regex("t[0-9]+Regular")
    }
}
