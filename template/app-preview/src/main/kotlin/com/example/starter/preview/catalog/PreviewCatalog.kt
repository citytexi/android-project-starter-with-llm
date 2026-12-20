package com.example.starter.preview.catalog

import com.example.starter.preview.foundation.ColorPreviewContent
import com.example.starter.preview.foundation.MaterialPreviewContent
import com.example.starter.preview.foundation.ShapePreviewContent
import com.example.starter.preview.foundation.TypographyPreviewContent
import com.example.starter.preview.foundation.allTypographyStyles
import com.example.starter.preview.scaffold.PreviewScaffold

/**
 * Screens listed on the home, in display order within each [PreviewCategory]. Adding a screen is
 * one entry here; navigation looks screens up by title, so no variant file changes.
 */
val previewCatalog: List<PreviewCatalogItem> =
    listOf(
        PreviewCatalogItem(PreviewCategory.FOUNDATION, "Color") { onBack ->
            PreviewScaffold(title = "Color", onBack = onBack) { ColorPreviewContent() }
        },
        PreviewCatalogItem(PreviewCategory.FOUNDATION, "Typography") { onBack ->
            PreviewScaffold(title = "Typography", onBack = onBack) { TypographyPreviewContent(allTypographyStyles()) }
        },
        PreviewCatalogItem(PreviewCategory.FOUNDATION, "Shape") { onBack ->
            PreviewScaffold(title = "Shape", onBack = onBack) { ShapePreviewContent() }
        },
        PreviewCatalogItem(PreviewCategory.FOUNDATION, "Material") { onBack ->
            PreviewScaffold(title = "Material", onBack = onBack) { MaterialPreviewContent() }
        },
    )
