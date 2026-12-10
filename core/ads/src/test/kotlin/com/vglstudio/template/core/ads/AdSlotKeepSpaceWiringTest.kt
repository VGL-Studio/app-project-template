package com.vglstudio.template.core.ads

import android.app.Application
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.template.core.logging.RecordingAppLogger
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * [AdSlot] with `keepSpaceWhenEmpty` (from-app #607) under a real [AdsController]: the MREC frame holds 250 dp while
 * it is allowed, and gives the space back at once when `is_show_<code>` turns off or consent is withdrawn while the
 * screen is open. What a failure keeps is tested on [BannerSlotHost] (BannerSlotHostTest), where a fake ad view fails.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class AdSlotKeepSpaceWiringTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val application = ApplicationProvider.getApplicationContext<Application>()
    private val mrec = AdPlacement.GALLERY_BANNER_MREC
    private val settings = FakeRemoteSettings().apply { set(AdsSettings.placementEnabled(mrec), true) }

    private val controller by lazy {
        testAdsController(
            context = application,
            unitIds = OneUnit,
            flags = DefaultAdsFlags(settings),
            logger = RecordingAppLogger(),
        )
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    private fun start() {
        controller.start(application, AppActivityFilter { true })
        idle()
        controller.openConsentGateForTest()
        controller.admobReadyForTest()
        controller.setAppForegroundForTest(true)
        idle()
    }

    private fun show() {
        composeRule.setContent {
            CompositionLocalProvider(LocalAdsController provides controller) {
                Column {
                    AdSlot(mrec, Modifier.fillMaxWidth().testTag(SLOT), keepSpaceWhenEmpty = true)
                }
            }
        }
        settle()
    }

    private fun settle() {
        repeat(3) {
            composeRule.waitForIdle()
            idle()
        }
    }

    private fun height(): Dp = composeRule.onNodeWithTag(SLOT).getBoundsInRoot().height

    private fun assertHeight(message: String, expected: Dp) {
        assertEquals(message, expected.value, height().value, TOLERANCE_DP)
    }

    @Test
    fun keepSpace_switchedOffWhileOpen_collapsesTo0() {
        start()
        show()
        assertHeight("the MREC frame while allowed", MREC_HEIGHT)

        settings.set(AdsSettings.placementEnabled(mrec), false)
        settle()
        assertHeight("switched off remotely: no space", 0.dp)
    }

    @Test
    fun keepSpace_consentWithdrawnWhileOpen_collapsesTo0() {
        start()
        show()
        assertHeight("the MREC frame while allowed", MREC_HEIGHT)

        controller.closeConsentGateForTest()
        settle()
        assertHeight("consent withdrawn before any ad: no space", 0.dp)
    }

    private object OneUnit : AdUnitIds {
        override fun of(placement: AdPlacement): String = "unit-${placement.format.code}"

        override fun of(placement: AdPlacement, format: AdFormat): String = "unit-${format.code}"
    }

    private companion object {
        const val SLOT = "mrec"
        const val TOLERANCE_DP = 0.5f
        val MREC_HEIGHT = 250.dp
    }
}
