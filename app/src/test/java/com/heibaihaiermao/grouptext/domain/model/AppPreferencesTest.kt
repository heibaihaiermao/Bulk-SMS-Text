package com.heibaihaiermao.grouptext.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppPreferencesTest {
    @Test
    fun defaultsUseCanadaAndDeviceDefaultSim() {
        val preferences = AppPreferences()

        assertEquals("CA", preferences.defaultCountryIso)
        assertEquals(SimSelectionMode.DEVICE_DEFAULT, preferences.simSelectionMode)
        assertNull(preferences.explicitSubscriptionId)
    }

    @Test
    fun explicitSubscriptionRequiresItsRuntimeId() {
        val preferences = AppPreferences(
            simSelectionMode = SimSelectionMode.EXPLICIT_SUBSCRIPTION,
            explicitSubscriptionId = 4
        )

        assertEquals(4, preferences.explicitSubscriptionId)
    }

    @Test(expected = IllegalArgumentException::class)
    fun explicitModeWithoutSubscriptionIdIsRejected() {
        AppPreferences(simSelectionMode = SimSelectionMode.EXPLICIT_SUBSCRIPTION)
    }

    @Test(expected = IllegalArgumentException::class)
    fun countryMustBeAnIsoRegionCode() {
        AppPreferences(defaultCountryIso = "+1")
    }

    @Test(expected = IllegalArgumentException::class)
    fun explicitSubscriptionIdMustBeNonNegative() {
        AppPreferences(
            simSelectionMode = SimSelectionMode.EXPLICIT_SUBSCRIPTION,
            explicitSubscriptionId = -1
        )
    }
}
