package com.vglstudio.template.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.template.core.designsystem.catalog.BrandCatalog
import com.vglstudio.template.core.designsystem.catalog.CATALOG_CONTENT_TAG
import com.vglstudio.template.core.designsystem.catalog.CatalogPage
import com.vglstudio.template.core.designsystem.catalog.ColorCatalog
import com.vglstudio.template.core.designsystem.catalog.SpacingAndComponentCatalog
import com.vglstudio.template.core.designsystem.catalog.TypographyCatalog
import com.vglstudio.template.core.designsystem.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * A catalog page taller than the frame must overflow, not squeeze its last rows: a bounded column shrinks the rows
 * that no longer fit, so a check that only says "everything is inside the frame" stays green on a page that does not
 * fit. The frame is the standard design frame of the catalog screenshots, 411 x 891 dp.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class CatalogPageLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun tallPage_keepsNaturalRowHeight_andOverflowsFrame() {
        composeRule.setContent {
            AppTheme {
                CatalogPage(title = "Tall page") {
                    repeat(TALL_ROWS) { index ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(TALL_ROW_HEIGHT)
                                .testTag(rowTag(index)),
                        )
                    }
                }
            }
        }

        // Five rows of 200 dp need more than the 891 dp frame, so the last row must reach past its bottom edge.
        val frame = composeRule.onRoot().getUnclippedBoundsInRoot()
        val lastRow = composeRule.onNodeWithTag(rowTag(TALL_ROWS - 1)).getUnclippedBoundsInRoot()
        assertEquals("last row height", TALL_ROW_HEIGHT.value, (lastRow.bottom - lastRow.top).value, 0.5f)
        assertTrue(
            "last row bottom ${lastRow.bottom} should pass the frame bottom ${frame.bottom}",
            lastRow.bottom > frame.bottom,
        )
    }

    @Test
    fun colorCatalog_fitsFrame() = assertFitsFrame { ColorCatalog() }

    @Test
    fun typographyCatalog_fitsFrame() = assertFitsFrame { TypographyCatalog() }

    @Test
    fun spacingAndComponentCatalog_fitsFrame() = assertFitsFrame { SpacingAndComponentCatalog() }

    @Test
    fun brandCatalog_fitsFrame() = assertFitsFrame { BrandCatalog() }

    /** The page content keeps its natural height, so its bottom edge shows whether every row fits the frame. */
    private fun assertFitsFrame(page: @Composable () -> Unit) {
        composeRule.setContent { AppTheme { page() } }

        val frame = composeRule.onRoot().getUnclippedBoundsInRoot()
        val content = composeRule.onNodeWithTag(CATALOG_CONTENT_TAG).getUnclippedBoundsInRoot()
        assertTrue(
            "catalog content bottom ${content.bottom} should be inside the frame bottom ${frame.bottom}",
            content.bottom <= frame.bottom,
        )
    }

    private fun rowTag(index: Int) = "tall_row_$index"

    private companion object {
        const val TALL_ROWS = 5
        val TALL_ROW_HEIGHT = 200.dp
    }
}
