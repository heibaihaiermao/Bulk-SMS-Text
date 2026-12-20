package com.heibaihaiermao.grouptext.platform.subscriptions

import android.content.Context
import android.telephony.SubscriptionManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** A real active subscription returned by Android; phone numbers are never used as labels. */
data class ActiveSubscription(
    val subscriptionId: Int,
    val displayLabel: String,
    val slotIndex: Int?
)

interface SubscriptionProvider {
    /** Returns an empty list when there are no active subscriptions or access is unavailable. */
    fun getActiveSubscriptions(): List<ActiveSubscription>
}

class AndroidSubscriptionProvider @Inject constructor(
    @ApplicationContext private val context: Context
) : SubscriptionProvider {

    override fun getActiveSubscriptions(): List<ActiveSubscription> {
        val manager = context.getSystemService(SubscriptionManager::class.java)
            ?: return emptyList()

        return try {
            manager.activeSubscriptionInfoList.orEmpty()
                .map { info ->
                    val displayName = info.displayName?.toString()?.trim()
                        ?.takeIf { it.isNotEmpty() }
                    val carrierName = info.carrierName?.toString()?.trim()
                        ?.takeIf { it.isNotEmpty() }
                    val slotIndex = info.simSlotIndex.takeIf { it >= 0 }
                    val baseLabel = displayName ?: carrierName ?: "Mobile network"
                    val slotLabel = slotIndex?.let { "SIM ${it + 1}" }
                    val label = when {
                        slotLabel == null -> baseLabel
                        baseLabel.contains(slotLabel, ignoreCase = true) -> baseLabel
                        else -> "$baseLabel 路 $slotLabel"
                    }
                    ActiveSubscription(
                        subscriptionId = info.subscriptionId,
                        displayLabel = label,
                        slotIndex = slotIndex
                    )
                }
                .distinctBy { it.subscriptionId }
                .sortedWith(compareBy<ActiveSubscription>({ it.slotIndex ?: Int.MAX_VALUE }, { it.displayLabel }))
        } catch (_: SecurityException) {
            emptyList()
        } catch (_: UnsupportedOperationException) {
            emptyList()
        }
    }
}