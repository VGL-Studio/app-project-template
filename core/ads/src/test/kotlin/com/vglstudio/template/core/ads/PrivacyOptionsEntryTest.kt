package com.vglstudio.template.core.ads

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * [PrivacyOptionsEntry]: the feature's entry point to the privacy options form is composed only while UMP requires it
 * (S-14), takes no space otherwise, and opens the form only while it is still required.
 */
@RunWith(AndroidJUnit4::class)
class PrivacyOptionsEntryTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val required = MutableStateFlow(false)
    private var opens = 0
    private var ignored = 0

    private val buttonText get() = composeRule.activity.getString(R.string.ads_privacy_options)

    private fun rowCount(tag: String = "entry_row"): Int = composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().size

    private fun change(block: () -> Unit) {
        composeRule.runOnIdle(block)
        composeRule.waitForIdle()
    }

    private fun setEntry(content: @Composable (openForm: () -> Unit) -> Unit) {
        composeRule.setContent {
            PrivacyOptionsEntryOf(
                required = required,
                open = { opens++ },
                onIgnored = { ignored++ },
                content = content,
            )
        }
        composeRule.waitForIdle()
    }

    @Test
    fun required_composesContent() {
        required.value = true
        setEntry { Box(Modifier.testTag("entry_row").height(48.dp)) }
        assertEquals(1, rowCount())
    }

    @Test
    fun notRequired_composesNothingAndTakesNoSpace() {
        composeRule.setContent {
            Column {
                Box(Modifier.testTag("above").fillMaxWidth().height(10.dp))
                PrivacyOptionsEntryOf(required = required, open = { opens++ }, onIgnored = { ignored++ }) {
                    Column {
                        Box(Modifier.testTag("entry_row").fillMaxWidth().height(48.dp))
                        HorizontalDivider(Modifier.testTag("entry_divider"))
                    }
                }
                Box(Modifier.testTag("below").fillMaxWidth().height(10.dp))
            }
        }
        composeRule.waitForIdle()
        assertEquals(0, rowCount())
        assertEquals(0, rowCount("entry_divider"))
        val aboveBottom = composeRule.onNodeWithTag("above").fetchSemanticsNode().boundsInRoot.bottom
        assertEquals(aboveBottom, composeRule.onNodeWithTag("below").fetchSemanticsNode().boundsInRoot.top, 0.5f)

        // Control: required, the row is there and pushes the next item down by at least its height.
        change { required.value = true }
        assertEquals(1, rowCount())
        val rowPx = with(composeRule.density) { 48.dp.toPx() }
        val belowTop = composeRule.onNodeWithTag("below").fetchSemanticsNode().boundsInRoot.top
        assertTrue("below at $belowTop, above ends at $aboveBottom", belowTop - aboveBottom >= rowPx - 0.5f)
    }

    @Test
    fun click_opensFormOnce() {
        required.value = true
        setEntry { openForm -> Button(onClick = openForm, modifier = Modifier.testTag("entry_row")) { Text("Row") } }
        composeRule.onNodeWithTag("entry_row").performClick()
        composeRule.waitForIdle()
        assertEquals(1, opens)
        assertEquals(0, ignored)
    }

    @Test
    fun staleAction_afterNotRequired_doesNotOpen() {
        required.value = true
        var saved: (() -> Unit)? = null
        setEntry { openForm ->
            saved = openForm
            Box(Modifier.testTag("entry_row"))
        }
        val action = assertNotNullAndGet(saved)
        // Control: while still required, the action opens the form.
        composeRule.runOnIdle { action() }
        assertEquals(1, opens)

        change { required.value = false }
        composeRule.runOnIdle { action() }
        assertEquals(1, opens)
        assertEquals(1, ignored)
    }

    @Test
    fun newOpenAction_usedAfterRecomposition() {
        required.value = true
        var countA = 0
        var countB = 0
        var open by mutableStateOf<() -> Unit>({ countA++ })
        composeRule.setContent {
            PrivacyOptionsEntryOf(required = required, open = open, onIgnored = { ignored++ }) { openForm ->
                Button(onClick = openForm, modifier = Modifier.testTag("entry_row")) { Text("Row") }
            }
        }
        composeRule.waitForIdle()
        change { open = { countB++ } }
        composeRule.onNodeWithTag("entry_row").performClick()
        composeRule.waitForIdle()
        assertEquals(0, countA)
        assertEquals(1, countB)
    }

    @Test
    fun becomesNotRequired_contentGoneAtOnce() {
        required.value = true
        setEntry { Box(Modifier.testTag("entry_row").height(48.dp)) }
        assertEquals(1, rowCount())
        change { required.value = false }
        assertEquals(0, rowCount())
    }

    @Test
    fun noAdsController_composesNothing() {
        composeRule.setContent {
            Column {
                PrivacyOptionsEntry { Box(Modifier.testTag("entry_row").height(48.dp)) }
                PrivacyOptionsButton()
            }
        }
        composeRule.waitForIdle()
        assertEquals(0, rowCount())
        assertEquals(0, composeRule.onAllNodesWithText(buttonText).fetchSemanticsNodes().size)
    }

    @Test
    fun button_lookAndClick() {
        required.value = true
        setEntry { openForm -> PrivacyOptionsTextButton(openForm) }
        composeRule.onNodeWithText(buttonText).performClick()
        composeRule.waitForIdle()
        assertEquals(1, opens)

        change { required.value = false }
        assertEquals(0, composeRule.onAllNodesWithText(buttonText).fetchSemanticsNodes().size)
    }

    @Test
    fun realController_notRequired_composesNothing() {
        val controller = testAdsController()
        // Control: no consent round ran, so UMP has not said the entry point is required.
        assertFalse(controller.privacyOptionsRequired.value)
        composeRule.setContent {
            AdsHost(controller) {
                Column {
                    PrivacyOptionsEntry { Box(Modifier.testTag("entry_row").height(48.dp)) }
                    PrivacyOptionsButton()
                }
            }
        }
        composeRule.waitForIdle()
        assertEquals(0, rowCount())
        assertEquals(0, composeRule.onAllNodesWithText(buttonText).fetchSemanticsNodes().size)
    }

    private fun assertNotNullAndGet(action: (() -> Unit)?): () -> Unit {
        assertNotNull("the content got no open action", action)
        return action!!
    }
}
