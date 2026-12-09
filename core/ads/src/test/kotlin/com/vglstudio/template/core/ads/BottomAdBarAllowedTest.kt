package com.vglstudio.template.core.ads

import android.app.Application
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * [rememberBottomAdBarAllowed] under a real [AdsController]: consent, the switch of the placement and an ad unit for
 * the slot the bar draws (the native small with `is_show_native_bottom`, the banner otherwise, AdMob or MAX).
 */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class BottomAdBarAllowedTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val application = ApplicationProvider.getApplicationContext<Application>()
    private val placement = AdPlacement.SAMPLE_NATIVE_SMALL
    private val settings = FakeRemoteSettings().apply {
        set(AdsSettings.placementEnabled(placement), true)
        set(AdsSettings.IS_SHOW_NATIVE_BOTTOM, true)
        set(AdsSettings.IS_SHOW_NATIVE_COLLAP, false)
    }

    /** Every value the function returned, in order. */
    private val values = mutableListOf<Boolean?>()

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    private fun settle() {
        composeRule.waitForIdle()
        idle()
        composeRule.waitForIdle()
    }

    /** Started (so the global flags are read), with consent open unless [consent] is false. */
    private fun controller(
        unitIds: AdUnitIds = GoogleTestAdUnitIds,
        maxConfig: MaxConfig = MaxConfig.NONE,
        consent: Boolean = true,
    ): AdsController = testAdsController(
        context = application,
        unitIds = unitIds,
        flags = DefaultAdsFlags(settings),
        maxConfig = maxConfig,
    ).also {
        it.start(application, AppActivityFilter { true })
        idle()
        if (consent) it.openConsentGateForTest()
        idle()
    }

    private fun show(controller: AdsController?) {
        composeRule.setContent {
            if (controller == null) {
                values += rememberBottomAdBarAllowed(placement)
            } else {
                CompositionLocalProvider(LocalAdsController provides controller) {
                    values += rememberBottomAdBarAllowed(placement)
                }
            }
        }
        settle()
    }

    private fun last(): Boolean? = values.last()

    @Test
    fun noController_false() {
        show(null)
        assertEquals(false, last())
    }

    @Test
    fun switchOn_consentOpen_true() {
        show(controller())
        assertEquals(true, last())
    }

    @Test
    fun switchOff_false() {
        settings.set(AdsSettings.placementEnabled(placement), false)
        show(controller())
        assertEquals(false, last())
    }

    @Test
    fun noConsent_false() {
        show(controller(consent = false))
        assertEquals(false, last())
    }

    @Test
    fun noUnit_false() {
        show(controller(unitIds = AdUnitIds { null }))
        assertEquals(false, last())
    }

    @Test
    fun switchNotKnownYet_null_thenFollowsSwitch() {
        // The switch of the placement has given no value yet; the other flags are known.
        val switchKnown = MutableStateFlow(false)
        val defaults = DefaultAdsFlags(settings)
        val flags = object : AdsFlags by defaults {
            @OptIn(ExperimentalCoroutinesApi::class)
            override fun placementEnabled(placement: AdPlacement): Flow<Boolean> =
                switchKnown.filter { it }.flatMapLatest { defaults.placementEnabled(placement) }
        }
        val controller = testAdsController(context = application, flags = flags).also {
            it.start(application, AppActivityFilter { true })
            idle()
            it.openConsentGateForTest()
            idle()
        }
        show(controller)
        // Not false: a screen keeps the room of the bar undecided until the switch is known (MC-12).
        assertEquals(listOf<Boolean?>(null), values.distinct())

        switchKnown.value = true
        settle()
        assertEquals(true, last())
    }

    @Test
    fun switchedOffLater_false() {
        show(controller())
        // Control: allowed before the switch turns off.
        assertEquals(true, last())
        settings.set(AdsSettings.placementEnabled(placement), false)
        settle()
        assertEquals(false, last())
    }

    @Test
    fun nativeBottomOff_readsBannerUnit() {
        settings.set(AdsSettings.IS_SHOW_NATIVE_BOTTOM, false)
        show(controller(unitIds = OnlyFormatUnitIds(AdFormat.BANNER)))
        assertEquals(true, last())
    }

    @Test
    fun nativeBottomOff_nativeUnitOnly_false() {
        // The banner layer draws the bar: a unit for the native small slot alone does not allow it.
        settings.set(AdsSettings.IS_SHOW_NATIVE_BOTTOM, false)
        show(controller(unitIds = OnlyFormatUnitIds(AdFormat.NATIVE_SMALL)))
        assertEquals(false, last())
    }

    @Test
    fun nativeBottomOn_bannerUnitOnly_false() {
        // The native layer draws the bar: a banner unit alone does not allow it.
        show(controller(unitIds = OnlyFormatUnitIds(AdFormat.BANNER)))
        assertEquals(false, last())
    }

    @Test
    fun nativeBottomOff_onlyMaxUnit_true() {
        settings.set(AdsSettings.IS_SHOW_NATIVE_BOTTOM, false)
        settings.set(AdsSettings.ADS_MEDIATION_ORDER, MediationOrder.MAX_ADMOB.code)
        show(controller(unitIds = AdUnitIds { null }, maxConfig = MaxConfig(FAKE_KEY, "banner=fake-max-banner")))
        assertEquals(true, last())
    }

    @Test
    fun otherFormat_throws() {
        val error = runCatching {
            composeRule.setContent { rememberBottomAdBarAllowed(AdPlacement.GALLERY_BANNER) }
            composeRule.waitForIdle()
        }.exceptionOrNull()
        assertTrue("expected IllegalArgumentException, got $error", error is IllegalArgumentException)
    }

    /** A unit for [format] only, whatever the placement. */
    private class OnlyFormatUnitIds(private val format: AdFormat) : AdUnitIds {
        override fun of(placement: AdPlacement): String? = of(placement, placement.format)

        override fun of(placement: AdPlacement, format: AdFormat): String? =
            if (format == this.format) "fake-${format.code}-unit" else null
    }

    private companion object {
        val FAKE_KEY = "FAKE" + "k".repeat(82)
    }
}
