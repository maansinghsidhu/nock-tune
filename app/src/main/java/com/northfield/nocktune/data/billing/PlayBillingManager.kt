package com.northfield.nocktune.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.nocktune.data.local.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PlayBillingManager(
    context: Context,
    private val prefsRepo: PreferencesRepository,
    private val scope: CoroutineScope,
) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val productDetailsById = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    init {
        scope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                _state.update { current ->
                    val effectiveTier = computeEffectiveTier(
                        hasVerifiedPlay = current.hasVerifiedPlayEntitlement,
                        isPreviewEnabled = prefs.proPreviewEnabled,
                    )
                    current.copy(
                        isProPreviewEnabled = prefs.proPreviewEnabled,
                        activeTier = effectiveTier,
                    )
                }
            }
        }
    }

    fun startConnectionAndRefresh() {
        if (billingClient.isReady) {
            queryCatalogAndEntitlements()
            return
        }
        _state.update { it.copy(isConnectingOrPurchasing = true) }
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    _state.update { it.copy(isConnectingOrPurchasing = false) }
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        queryCatalogAndEntitlements()
                    } else {
                        _state.update {
                            it.copy(statusMessage = result.debugMessage.ifBlank { null })
                        }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _state.update { it.copy(isConnectingOrPurchasing = false) }
                }
            },
        )
    }

    fun onResumeReconcile() {
        if (billingClient.isReady) {
            queryOwnedPurchases()
        } else {
            startConnectionAndRefresh()
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            startConnectionAndRefresh()
            return
        }
        queryOwnedPurchases(userInitiated = true)
    }

    fun setProPreviewEnabled(enabled: Boolean) {
        scope.launch {
            prefsRepo.setProPreviewEnabled(enabled)
        }
    }

    fun launchPurchase(activity: Activity, plan: ProPlan) {
        val details = productDetailsById[plan.productId]
        if (!billingClient.isReady || details == null) {
            _state.update {
                it.copy(
                    statusMessage = "Play Store catalog unavailable offline. Use Debug/Test Pro Preview for offline evaluation.",
                )
            }
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (plan.isSubscription) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                _state.update {
                    it.copy(statusMessage = "Subscription offer unavailable right now.")
                }
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        _state.update { it.copy(isConnectingOrPurchasing = true, statusMessage = null) }
        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update {
                it.copy(
                    isConnectingOrPurchasing = false,
                    statusMessage = result.debugMessage.ifBlank { "Purchase flow not started." },
                )
            }
        }
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        _state.update { it.copy(isConnectingOrPurchasing = false) }
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    processPurchases(purchases)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase canceled.") }
            }
            else -> {
                _state.update {
                    it.copy(statusMessage = billingResult.debugMessage.ifBlank { "Billing error ${billingResult.responseCode}" })
                }
            }
        }
    }

    private fun queryCatalogAndEntitlements() {
        val subsProducts = ProPlan.entries.filter { it.isSubscription }.map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it.productId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val inappProducts = ProPlan.entries.filter { !it.isSubscription }.map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it.productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }

        queryDetailsForType(subsProducts)
        queryDetailsForType(inappProducts)
        queryOwnedPurchases()
    }

    private fun queryDetailsForType(products: List<QueryProductDetailsParams.Product>) {
        if (products.isEmpty()) return
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()
        billingClient.queryProductDetailsAsync(params) { billingResult, result ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val updatedPrices = mutableMapOf<String, String>()
                for (detail in result.productDetailsList) {
                    productDetailsById[detail.productId] = detail
                    val formatted = detail.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice
                        ?: detail.oneTimePurchaseOfferDetails?.formattedPrice
                    if (!formatted.isNullOrBlank()) {
                        updatedPrices[detail.productId] = formatted
                    }
                }
                if (updatedPrices.isNotEmpty()) {
                    _state.update { current ->
                        current.copy(productPrices = current.productPrices + updatedPrices)
                    }
                }
            }
        }
    }

    private fun queryOwnedPurchases(userInitiated: Boolean = false) {
        val collected = mutableListOf<Purchase>()
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inappParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(subsParams) { subsResult, subsList ->
            val subsOk = subsResult.responseCode == BillingClient.BillingResponseCode.OK
            if (subsOk) collected.addAll(subsList)
            billingClient.queryPurchasesAsync(inappParams) { inappResult, inappList ->
                val inappOk = inappResult.responseCode == BillingClient.BillingResponseCode.OK
                if (inappOk) collected.addAll(inappList)
                if (subsOk && inappOk) {
                    processPurchases(collected, userInitiated)
                } else if (userInitiated) {
                    _state.update {
                        it.copy(statusMessage = "Unable to verify Play purchases right now.")
                    }
                }
            }
        }
    }

    private fun processPurchases(
        purchases: List<Purchase>,
        userInitiatedRestore: Boolean = false,
    ) {
        val validIds = ProPlan.entries.map { it.productId }.toSet()
        val matching = purchases.filter { p -> p.products.any { it in validIds } }
        val hasPurchased = matching.any { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        val hasPending = matching.any { it.purchaseState == Purchase.PurchaseState.PENDING }

        matching.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED && !it.isAcknowledged }
            .forEach { purchase ->
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                billingClient.acknowledgePurchase(ackParams) { }
            }

        scope.launch(Dispatchers.Main.immediate) {
            _state.update { current ->
                val effectiveTier = computeEffectiveTier(
                    hasVerifiedPlay = hasPurchased,
                    isPreviewEnabled = current.isProPreviewEnabled,
                )
                val msg = when {
                    hasPending && !hasPurchased -> "Purchase is pending payment confirmation."
                    userInitiatedRestore && hasPurchased -> "Pro entitlement restored."
                    userInitiatedRestore && !hasPurchased -> "No active Play purchases found."
                    else -> current.statusMessage
                }
                current.copy(
                    hasVerifiedPlayEntitlement = hasPurchased,
                    hasPendingPurchase = hasPending,
                    activeTier = effectiveTier,
                    statusMessage = msg,
                )
            }
        }
    }

    fun destroy() {
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }

    companion object {
        fun computeEffectiveTier(
            hasVerifiedPlay: Boolean,
            isPreviewEnabled: Boolean,
        ): AppTier = if (hasVerifiedPlay || isPreviewEnabled) AppTier.PRO else AppTier.FREE

        fun evaluatePurchaseStates(
            states: List<Int>,
            isPreviewEnabled: Boolean = false,
        ): Pair<AppTier, Boolean> {
            val hasPurchased = states.any { it == Purchase.PurchaseState.PURCHASED }
            val hasPending = states.any { it == Purchase.PurchaseState.PENDING }
            return computeEffectiveTier(hasPurchased, isPreviewEnabled) to hasPending
        }
    }
}
