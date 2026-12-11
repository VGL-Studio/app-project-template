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
 * [AdSlot] with `keepSpaceWhenEmpty` (from-app #607) under a real [AdsController].
 *
 * [keepSpace_failedBeforeAd_keeps250_defaultCollapses] checks that [AdSlot] passes the parameter down to
 * [BannerSlotHost]: an MREC whose only platform is MAX, not ready, fails its first send at once (`MAX_NOT_READY`), and
 * the slot that asked to keep its space stays at 250 dp while the default slot next to it collapses to 0 (B-08).
 *
 * The other two tests check that the parameter never keeps space without a frame: the MREC frame holds 250 dp while
 * it is allowed, and gives the space back at once when `is_show_<code>` turns off or consent is withdrawn while the
 * screen is open. They pass whether or not the parameter reaches [BannerSlotHost] (no failure happens in them).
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

    @Test
    fun keepSpace_failedBeforeAd_keeps250_defaultCollapses() {
        // The MREC asks MAX only: no AdMob unit for it, `ads_mediation_order` max, a MAX unit for its slot.
        settings.set(AdsSettings.ADS_MEDIATION_ORDER, "max")
        val maxOnly = testAdsController(
            context = application,
            unitIds = NoMrecUnit,
            flags = DefaultAdsFlags(settings),
            logger = RecordingAppLogger(),
            maxConfig = MaxConfig("key", "${AdFormat.BANNER_MREC.code}=mrec-unit"),
        ).also { it.maxBannerHeightForTest = { _, _ -> MREC_HEIGHT.value.toInt() } }
        maxOnly.start(application, AppActivityFilter { true })
        idle()
        maxOnly.openConsentGateForTest()
        maxOnly.admobReadyForTest()
        maxOnly.setAppForegroundForTest(true)
        idle()
        // MAX is never marked ready: the first send of each slot fails at once (MAX_NOT_READY), before any ad.
        assertEquals(false, maxOnly.maxReady.value)

        composeRule.setContent {
            CompositionLocalProvider(LocalAdsController provides maxOnly) {
                Column {
                    AdSlot(mrec, Modifier.fillMaxWidth().testTag(SLOT), keepSpaceWhenEmpty = true)
                    AdSlot(mrec, Modifier.fillMaxWidth().testTag(DEFAULT_SLOT))
                }
            }
        }
        settle()

        assertHeight("keepSpaceWhenEmpty after a failure before any ad", MREC_HEIGHT)
        // Control: the default MREC next to it collapses after the same failure (B-08).
        assertEquals(
            "default slot after a failure before any ad",
            0f,
            composeRule.onNodeWithTag(DEFAULT_SLOT).getBoundsInRoot().height.value,
            TOLERANCE_DP,
        )
    }

    private object OneUnit : AdUnitIds {
        override fun of(placement: AdPlacement): String = "unit-${placement.format.code}"

        override fun of(placement: AdPlacement, format: AdFormat): String = "unit-${format.code}"
    }

    /** No AdMob unit for the MREC (blank is none, B-04), so its frame has MAX only. */
    private object NoMrecUnit : AdUnitIds {
        override fun of(placement: AdPlacement): String =
            if (placement.format == AdFormat.BANNER_MREC) "" else "unit-${placement.format.code}"

        override fun of(placement: AdPlacement, format: AdFormat): String =
            if (format == AdFormat.BANNER_MREC) "" else "unit-${format.code}"
    }

    private companion object {
        const val SLOT = "mrec"
        const val DEFAULT_SLOT = "mrec-default"
        const val TOLERANCE_DP = 0.5f
        val MREC_HEIGHT = 250.dp
    }
}
