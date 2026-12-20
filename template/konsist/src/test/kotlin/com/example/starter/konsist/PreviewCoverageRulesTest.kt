package com.example.starter.konsist

import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.declaration.KoFunctionDeclaration
import org.junit.Test
import kotlin.test.assertTrue

/**
 * Every public design system component has a catalog screen in `:app-preview`: a `<Name>PreviewContent` in
 * `preview.component` and a COMPONENT entry titled `<Name>` whose content calls it. Navigation finds screens by
 * title, so the check is the same for nav2 and nav3.
 */
class PreviewCoverageRulesTest {
    /** One `PreviewCatalogItem(...)` call: its title, whether it is a COMPONENT entry, and its text up to the next entry. */
    private class CatalogEntry(
        val title: String?,
        val isComponent: Boolean,
        val text: String,
    )

    /**
     * Public top-level composables of `component.*` that draw UI. Internal `component.pressable`, previews and
     * value-returning composables (`rememberXxxState()`, lowercase by Compose convention) drop out.
     */
    private fun components(): List<String> =
        allProductionFiles()
            .filter { isInPackage(it.packagee?.name.orEmpty(), COMPONENT_PACKAGE) }
            .flatMap { it.functions(includeNested = false, includeLocal = false) }
            .filter { it.isTopLevel && it.isComposable() && it.hasPublicOrDefaultModifier }
            .filterNot { it.isPreview() }
            .filter { it.name.first().isUpperCase() && !it.hasReturnValue }
            .map { it.name }
            .distinct()

    /**
     * Annotation checks by resolved name too, so an aliased import (`import androidx.compose.runtime.Composable as C`,
     * then `@C`) still counts.
     */
    private fun KoFunctionDeclaration.isComposable(): Boolean =
        annotations.any { it.name == "Composable" || it.fullyQualifiedName == COMPOSABLE }

    private fun KoFunctionDeclaration.isPreview(): Boolean =
        annotations.any { "Preview" in it.name || "Preview" in it.fullyQualifiedName.orEmpty() }

    private fun previewFiles(): List<KoFileDeclaration> =
        allProductionFiles().filter { isInPackage(it.packagee?.name.orEmpty(), PREVIEW_PACKAGE) }

    /** Every `PreviewCatalogItem(` call in the preview sources, read without comments; strings stay for the title. */
    private fun catalogEntries(files: List<KoFileDeclaration>): List<CatalogEntry> =
        files.flatMap { file ->
            ENTRY_START
                .split(file.text.withoutCommentsKeepingStrings())
                .drop(1)
                .map { text ->
                    // The arguments before the content lambda; a component-name title has no brace.
                    val head = text.substringBefore('{')
                    val title = (NAMED_TITLE.find(head) ?: STRING_LITERAL.find(head))?.groupValues?.get(1)
                    CatalogEntry(title, COMPONENT_CATEGORY.containsMatchIn(head), text)
                }
        }

    @Test
    fun `every public design system component has a preview content`() {
        val components = components()
        assertTrue(components.isNotEmpty(), "no design system components found, scope is wrong")
        val files = previewFiles()
        assertTrue(files.isNotEmpty(), "no app-preview sources found, scope is wrong")
        val contents =
            files
                .filter { isInPackage(it.packagee?.name.orEmpty(), PREVIEW_COMPONENT_PACKAGE) }
                .flatMap { it.functions(includeNested = false, includeLocal = false) }
                .filter { it.isComposable() && it.hasPublicOrDefaultModifier }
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
        val files = previewFiles()
        val catalog = files.filter { file -> file.properties(includeNested = false).any { it.name == CATALOG } }
        assertTrue(catalog.size == 1, "$CATALOG must be declared exactly once in $PREVIEW_PACKAGE, scope is wrong")
        val entries = catalogEntries(files).filter { it.isComponent }
        assertTrue(entries.isNotEmpty(), "no PreviewCategory.COMPONENT entries found, scope is wrong")
        val missing =
            components.mapNotNull { name ->
                val titled = entries.filter { it.title == name }
                // The call must sit in the entry with that title, so two swapped entries are caught.
                val content = Regex("""\b${Regex.escape(name + CONTENT_SUFFIX)}\s*\(""")
                when {
                    titled.isEmpty() -> "$name: no PreviewCatalogItem(PreviewCategory.COMPONENT, \"$name\")"
                    titled.none { content.containsMatchIn(it.text) } -> "$name: its entry does not call $name$CONTENT_SUFFIX()"
                    else -> null
                }
            }
        assertTrue(
            missing.isEmpty(),
            "add PreviewCatalogItem(PreviewCategory.COMPONENT, \"<Name>\") calling <Name>$CONTENT_SUFFIX() " +
                "to $CATALOG:\n${missing.joinToString("\n")}",
        )
    }

    private companion object {
        const val COMPONENT_PACKAGE = "com.example.starter.core.designsystem.component"
        const val PREVIEW_PACKAGE = "com.example.starter.preview"
        const val PREVIEW_COMPONENT_PACKAGE = "$PREVIEW_PACKAGE.component"
        const val CATALOG = "previewCatalog"
        const val CONTENT_SUFFIX = "PreviewContent"
        const val COMPOSABLE = "androidx.compose.runtime.Composable"
        val ENTRY_START = Regex("""\bPreviewCatalogItem\s*\(""")
        val COMPONENT_CATEGORY = Regex("""\bCOMPONENT\b""")
        val NAMED_TITLE = Regex("""\btitle\s*=\s*"([^"]*)"""")
        val STRING_LITERAL = Regex(""""([^"]*)"""")
    }
}
