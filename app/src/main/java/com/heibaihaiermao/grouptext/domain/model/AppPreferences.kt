package com.heibaihaiermao.grouptext.domain.model

/** The persisted user preferences that are shared across app features. */
data class AppPreferences(
    val defaultCountryIso: String = DEFAULT_COUNTRY_ISO,
    val simSelectionMode: SimSelectionMode = SimSelectionMode.DEVICE_DEFAULT,
    val explicitSubscriptionId: Int? = null
) {
    init {
        require(defaultCountryIso.matches(Regex("^[A-Z]{2}$"))) {
            "defaultCountryIso must be a two-letter uppercase ISO region code"
        }
        require(explicitSubscriptionId == null || explicitSubscriptionId >= 0) {
            "explicitSubscriptionId must be a non-negative active-subscription ID"
        }
        require(
            (simSelectionMode == SimSelectionMode.EXPLICIT_SUBSCRIPTION) == (explicitSubscriptionId != null)
        ) {
            "An explicit subscription ID must be present only for explicit SIM selection"
        }
    }

    companion object {
        const val DEFAULT_COUNTRY_ISO = "CA"
    }
}

enum class SimSelectionMode {
    DEVICE_DEFAULT,
    EXPLICIT_SUBSCRIPTION
}
