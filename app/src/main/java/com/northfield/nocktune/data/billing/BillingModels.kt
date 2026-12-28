package com.northfield.nocktune.data.billing

enum class AppTier {
    FREE,
    PRO,
}

enum class ProPlan(
    val productId: String,
    val isSubscription: Boolean,
    val fallbackPrice: String,
) {
    MONTHLY("nocktune_pro_monthly", true, "$4.99 / mo"),
    YEARLY("nocktune_pro_yearly", true, "$34.99 / yr"),
    LIFETIME("nocktune_pro_lifetime", false, "$64.99"),
}

data class BillingUiState(
    val activeTier: AppTier = AppTier.FREE,
    val hasVerifiedPlayEntitlement: Boolean = false,
    val isProPreviewEnabled: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val isConnectingOrPurchasing: Boolean = false,
    val productPrices: Map<String, String> = ProPlan.entries.associate { it.productId to it.fallbackPrice },
    val statusMessage: String? = null,
)
