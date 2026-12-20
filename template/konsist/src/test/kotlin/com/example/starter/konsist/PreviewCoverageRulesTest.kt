package com.example.starter.konsist

import org.junit.Test
import kotlin.test.assertTrue

/**
 * Every public design system component has a catalog screen in `:app-preview`: a `<Name>PreviewContent` in
 * `preview.component` and a COMPONENT entry titled `<Name>` in `previewCatalog`. Navigation finds screens by
 * title, so the check is the same for nav2 and nav3.
 */
class PreviewCoverageRulesTest {
    /** Public top-level composables of `component.*`; internal `component.pressable` and private previews drop out. */
    private fun components(): List<String> =
        allProductionFiles()
            .filter { isInPackage(it.packagee?.name.orEmpty(), COMPONENT_PACKAGE) }
            .flatMap { it.functions(includeNested = false, includeLocal = false) }
            .filter { it.isTopLevel && it.hasAnnotationWithName("Composable") && it.hasPublicOrDefaultModifier }
            .map { it.name }
            .distinct()

    @Test
    fun `every public design system component has a preview content`() {
        val components = components()
        assertTrue(components.isNotEmpty(), "no design system components found, scope is wrong")
        val files = allProductionFiles().filter { isInPackage(it.packagee?.name.orEmpty(), PREVIEW_PACKAGE) }
        assertTrue(files.isNotEmpty(), "no app-preview sources found, scope is wrong")
        val contents =
            files
                .filter { it.packagee?.name == PREVIEW_COMPONENT_PACKAGE }
                .flatMap { it.functions(includeNested = false, includeLocal = false) }
                .filter { it.hasAnnotationWithName("Composable") && it.hasPublicOrDefaultModifier }
                .map { it.name }
                .toSet()
        val missing = components.filter { "$it$CONTENT_SUFFIX" !in contents }.map { "$it -> $it$CONTENT_SUFFIX" }
        assertTrue(
            missing.isEmpty(),
            "add a public @Composable in $PREVIEW_COMPONENT_PACKAGE for each component:\n${missing.joinToString("\n")}",
        )
    }

    @Test
    fun `every public design system component is listed in the catalog`() {
        val components = components()
        assertTrue(components.isNotEmpty(), "no design system components found, scope is wrong")
        val catalog =
            allProductionFiles().filter { file ->
                file.packagee?.name == CATALOG_PACKAGE && file.properties(includeNested = false).any { it.name == CATALOG }
            }
        assertTrue(catalog.size == 1, "$CATALOG must be declared exactly once in $CATALOG_PACKAGE, scope is wrong")
        // Comments go, strings stay: the title is a string literal.
        val text =
            catalog
                .single()
                .text
                .replace(Regex("""/\*[\s\S]*?\*/"""), "")
                .replace(Regex("""//[^\n]*"""), "")
        val missing =
            components.filterNot { name ->
                val entry = Regex("""\bPreviewCatalogItem\(\s*PreviewCategory\.COMPONENT\s*,\s*"${Regex.escape(name)}"\s*\)""")
                val content = Regex("""\b${Regex.escape(name + CONTENT_SUFFIX)}\s*\(""")
                entry.containsMatchIn(text) && content.containsMatchIn(text)
            }
        assertTrue(
            missing.isEmpty(),
            "add PreviewCatalogItem(PreviewCategory.COMPONENT, \"<Name>\") calling <Name>$CONTENT_SUFFIX() " +
                "to $CATALOG for:\n${missing.joinToString("\n")}",
        )
    }

    private companion object {
        const val COMPONENT_PACKAGE = "com.example.starter.core.designsystem.component"
        const val PREVIEW_PACKAGE = "com.example.starter.preview"
        const val PREVIEW_COMPONENT_PACKAGE = "$PREVIEW_PACKAGE.component"
        const val CATALOG_PACKAGE = "$PREVIEW_PACKAGE.catalog"
        const val CATALOG = "previewCatalog"
        const val CONTENT_SUFFIX = "PreviewContent"
    }
}
