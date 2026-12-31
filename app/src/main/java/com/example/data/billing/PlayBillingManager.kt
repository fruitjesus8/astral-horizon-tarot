package com.example.data.billing

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.data.model.SpreadsCatalog
import com.example.data.model.TarotSpread
import java.util.UUID

const val PLAY_BILLING_MODE_LIVE = "google_play_billing"
const val PLAY_BILLING_MODE_SANDBOX = "play_billing_sandbox"

const val PRODUCT_MONTHLY_SUB = "astral_monthly_membership"
const val PLAN_ID_MONTHLY_1499 = "monthly_1499"
const val MONTHLY_SUB_AMOUNT_CENTS = 1499

data class PlayBillingStatus(
    val isServiceConnected: Boolean = false,
    val loadedSpreadProductCount: Int = 0,
    val subProductLoaded: Boolean = false,
    val subPriceLabel: String = "$14.99/mo",
    val statusDetail: String = "Connecting to Google Play Billing…"
) {
    val hasLiveSpreadProducts: Boolean get() = isServiceConnected && loadedSpreadProductCount > 0
    val hasLiveSubProduct: Boolean get() = isServiceConnected && subProductLoaded
    val anyLiveProductLoaded: Boolean get() = hasLiveSpreadProducts || hasLiveSubProduct
    val badgeLabel: String
        get() = if (anyLiveProductLoaded) "Play Store Active" else "Play Test Sandbox"
}

sealed interface PreparedPlayCheckout {
    data class LiveProduct(
        val productId: String,
        val formattedPrice: String,
        val productDetails: ProductDetails,
        val offerToken: String? = null
    ) : PreparedPlayCheckout

    data class SandboxReady(
        val productId: String,
        val referenceId: String,
        val amountCents: Int,
        val formattedPrice: String,
        val description: String,
        val reason: String
    ) : PreparedPlayCheckout
}

sealed interface PlayPurchaseEvent {
    data class Completed(
        val productId: String,
        val orderId: String,
        val purchaseToken: String,
        val paymentMode: String,
        val autoRenewing: Boolean?
    ) : PlayPurchaseEvent

    data class Pending(val productId: String) : PlayPurchaseEvent
    data object Canceled : PlayPurchaseEvent
    data class Failed(val message: String) : PlayPurchaseEvent
}

data class RestoredPlayPurchases(
    val activeSubscriptionToken: String?,
    val activeSubscriptionProductId: String?,
    val activeSubscriptionOrderId: String?,
    val activeSubscriptionAutoRenewing: Boolean?,
    val unconsumedSingleCredits: List<Pair<String, String>> // orderId to purchaseToken
)

class PlayBillingManager(context: Context) {

    private val appContext: Context = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _status = MutableStateFlow(PlayBillingStatus())
    val status: StateFlow<PlayBillingStatus> = _status.asStateFlow()

    private val _purchaseEvents = MutableSharedFlow<PlayPurchaseEvent>(extraBufferCapacity = 8)
    val purchaseEvents: SharedFlow<PlayPurchaseEvent> = _purchaseEvents.asSharedFlow()

    private val paidProductIds: Set<String> = SpreadsCatalog.paidProductIds.toSet()
    private val spreadProductDetails = mutableMapOf<String, ProductDetails>()
    private var subProductDetails: ProductDetails? = null

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val list = purchases.orEmpty()
                if (list.isEmpty()) {
                    _purchaseEvents.tryEmit(PlayPurchaseEvent.Failed("No purchase details returned by Google Play."))
                } else {
                    list.forEach { purchase -> handlePurchase(purchase) }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _purchaseEvents.tryEmit(PlayPurchaseEvent.Canceled)
            }
            else -> {
                _purchaseEvents.tryEmit(PlayPurchaseEvent.Failed(mapBillingError(billingResult)))
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
        )
        .enableAutoServiceReconnection()
        .build()

    init {
        connectAndQueryProducts()
    }

    fun connectAndQueryProducts() {
        if (billingClient.isReady) {
            queryAllProducts()
            return
        }
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _status.value = _status.value.copy(
                        isServiceConnected = true,
                        statusDetail = "Connected to Google Play. Loading catalog…"
                    )
                    queryAllProducts()
                } else {
                    _status.value = PlayBillingStatus(
                        isServiceConnected = false,
                        statusDetail = "Play Test Sandbox active (${mapBillingError(billingResult)}). Configure Play Console products to switch live."
                    )
                }
            }

            override fun onBillingServiceDisconnected() {
                _status.value = _status.value.copy(
                    isServiceConnected = false,
                    statusDetail = "Google Play Billing disconnected. Reconnecting automatically when needed."
                )
            }
        })
    }

    private fun queryAllProducts() {
        querySpreadProducts()
        querySubscriptionProduct()
    }

    private fun querySpreadProducts() {
        if (paidProductIds.isEmpty()) return
        val productList = paidProductIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { result, detailsResult ->
            spreadProductDetails.clear()
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                detailsResult.productDetailsList.forEach { detail ->
                    spreadProductDetails[detail.productId] = detail
                }
            }
            scope.launch {
                val updated = _status.value.copy(
                    loadedSpreadProductCount = spreadProductDetails.size
                )
                _status.value = updated.copy(statusDetail = buildStatusDetail(updated))
            }
        }
    }

    private fun querySubscriptionProduct() {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PRODUCT_MONTHLY_SUB)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                )
            )
            .build()

        billingClient.queryProductDetailsAsync(params) { result, detailsResult ->
            val found = if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                detailsResult.productDetailsList.firstOrNull { it.productId == PRODUCT_MONTHLY_SUB }
            } else null

            subProductDetails = found
            val phasePrice = found?.subscriptionOfferDetails
                ?.firstOrNull()
                ?.pricingPhases
                ?.pricingPhaseList
                ?.firstOrNull()
                ?.formattedPrice
            val formattedPrice = phasePrice?.let { "$it/mo" } ?: "$14.99/mo"

            scope.launch {
                val updated = _status.value.copy(
                    subProductLoaded = found != null,
                    subPriceLabel = formattedPrice
                )
                _status.value = updated.copy(statusDetail = buildStatusDetail(updated))
            }
        }
    }

    private fun buildStatusDetail(state: PlayBillingStatus): String {
        val totalSpreads = paidProductIds.size
        return when {
            state.loadedSpreadProductCount == totalSpreads && state.hasLiveSubProduct ->
                "Live catalog ready: all $totalSpreads spread tiers & $PRODUCT_MONTHLY_SUB"
            state.anyLiveProductLoaded ->
                "Partially connected (${state.loadedSpreadProductCount}/$totalSpreads spreads loaded). Missing items use test sandbox."
            state.isServiceConnected ->
                "Google Play connected. Publish spread product IDs & $PRODUCT_MONTHLY_SUB in Play Console for live charges."
            else ->
                "Play Test Sandbox active. Publish product IDs in Google Play Console for live purchases."
        }
    }

    fun prepareSpreadCheckout(spread: TarotSpread): PreparedPlayCheckout {
        val details = spreadProductDetails[spread.productId]
        return if (billingClient.isReady && details != null) {
            PreparedPlayCheckout.LiveProduct(
                productId = details.productId,
                formattedPrice = details.oneTimePurchaseOfferDetails?.formattedPrice ?: spread.formattedPrice,
                productDetails = details,
                offerToken = null
            )
        } else {
            PreparedPlayCheckout.SandboxReady(
                productId = spread.productId.ifBlank { "spread_${spread.id}" },
                referenceId = "gpa_test_${UUID.randomUUID().toString().replace("-", "").take(14)}",
                amountCents = spread.priceCents,
                formattedPrice = spread.formattedPrice,
                description = "${spread.title} Reading (${spread.formattedPrice})",
                reason = if (billingClient.isReady) {
                    "Product '${spread.productId}' is not published in Play Console yet."
                } else {
                    "Google Play Store billing service is unavailable on this device."
                }
            )
        }
    }

    fun prepareSubscriptionCheckout(): PreparedPlayCheckout {
        val details = subProductDetails
        val offerToken = details?.subscriptionOfferDetails?.firstOrNull()?.offerToken
        return if (billingClient.isReady && details != null && !offerToken.isNullOrBlank()) {
            val phasePrice = details.subscriptionOfferDetails
                ?.firstOrNull()
                ?.pricingPhases
                ?.pricingPhaseList
                ?.firstOrNull()
                ?.formattedPrice
            PreparedPlayCheckout.LiveProduct(
                productId = details.productId,
                formattedPrice = phasePrice?.let { "$it/mo" } ?: "$14.99/mo",
                productDetails = details,
                offerToken = offerToken
            )
        } else {
            PreparedPlayCheckout.SandboxReady(
                productId = PRODUCT_MONTHLY_SUB,
                referenceId = "gpa_sub_${UUID.randomUUID().toString().replace("-", "").take(14)}",
                amountCents = MONTHLY_SUB_AMOUNT_CENTS,
                formattedPrice = "$14.99/mo",
                description = "Astral Horizon Monthly Membership ($14.99/mo)",
                reason = if (billingClient.isReady) {
                    "Subscription '$PRODUCT_MONTHLY_SUB' is not published in Play Console yet."
                } else {
                    "Google Play Store billing service is unavailable on this device."
                }
            )
        }
    }

    fun launchPurchaseFlow(
        activity: Activity,
        prepared: PreparedPlayCheckout.LiveProduct
    ): Result<Unit> {
        if (!billingClient.isReady) {
            return Result.failure(IllegalStateException("Google Play Billing is still connecting. Please try again."))
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(prepared.productDetails)
        if (!prepared.offerToken.isNullOrBlank()) {
            productParamsBuilder.setOfferToken(prepared.offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        return if (result.responseCode == BillingClient.BillingResponseCode.OK) {
            Result.success(Unit)
        } else {
            Result.failure(IllegalStateException(mapBillingError(result)))
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        val firstProduct = purchase.productsList.firstOrNull()
        val productId = firstProduct?.productId.orEmpty()
        val autoRenewing = firstProduct?.isAutoRenewing
        val orderId = purchase.orderId?.takeIf { it.isNotBlank() }
            ?: "gpa_${UUID.randomUUID().toString().replace("-", "").take(14)}"

        when (purchase.purchaseState) {
            Purchase.PurchaseState.PURCHASED -> {
                if (productId in paidProductIds) {
                    val consumeParams = ConsumeParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()
                    billingClient.consumeAsync(consumeParams) { result, _ ->
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            _purchaseEvents.tryEmit(
                                PlayPurchaseEvent.Completed(
                                    productId = productId,
                                    orderId = orderId,
                                    purchaseToken = purchase.purchaseToken,
                                    paymentMode = PLAY_BILLING_MODE_LIVE,
                                    autoRenewing = null
                                )
                            )
                        } else {
                            _purchaseEvents.tryEmit(
                                PlayPurchaseEvent.Failed("Purchase received but could not be consumed: ${mapBillingError(result)}")
                            )
                        }
                    }
                } else {
                    if (!purchase.isAcknowledged) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ackParams) { result ->
                            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                                _purchaseEvents.tryEmit(
                                    PlayPurchaseEvent.Completed(
                                        productId = productId,
                                        orderId = orderId,
                                        purchaseToken = purchase.purchaseToken,
                                        paymentMode = PLAY_BILLING_MODE_LIVE,
                                        autoRenewing = autoRenewing
                                    )
                                )
                            } else {
                                _purchaseEvents.tryEmit(
                                    PlayPurchaseEvent.Failed("Subscription received but acknowledgment failed: ${mapBillingError(result)}")
                                )
                            }
                        }
                    } else {
                        _purchaseEvents.tryEmit(
                            PlayPurchaseEvent.Completed(
                                productId = productId,
                                orderId = orderId,
                                purchaseToken = purchase.purchaseToken,
                                paymentMode = PLAY_BILLING_MODE_LIVE,
                                autoRenewing = autoRenewing
                            )
                        )
                    }
                }
            }
            Purchase.PurchaseState.PENDING -> {
                _purchaseEvents.tryEmit(PlayPurchaseEvent.Pending(productId))
            }
            else -> {
                _purchaseEvents.tryEmit(PlayPurchaseEvent.Failed("Purchase could not be completed."))
            }
        }
    }

    fun restorePurchases(onResult: (Result<RestoredPlayPurchases>) -> Unit) {
        if (!billingClient.isReady) {
            onResult(Result.failure(IllegalStateException("Google Play Billing is unavailable right now.")))
            return
        }
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        billingClient.queryPurchasesAsync(subsParams) { subResult, subPurchases ->
            if (subResult.responseCode != BillingClient.BillingResponseCode.OK) {
                onResult(Result.failure(IllegalStateException(mapBillingError(subResult))))
                return@queryPurchasesAsync
            }
            val activeSub = subPurchases.firstOrNull { purchase ->
                purchase.purchaseState == Purchase.PurchaseState.PURCHASED &&
                    purchase.productsList.any { it.productId == PRODUCT_MONTHLY_SUB }
            }
            val subProduct = activeSub?.productsList?.firstOrNull { it.productId == PRODUCT_MONTHLY_SUB }

            val inAppParams = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
            billingClient.queryPurchasesAsync(inAppParams) { inAppResult, inAppPurchases ->
                val unconsumed = if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    inAppPurchases
                        .filter {
                            it.purchaseState == Purchase.PurchaseState.PURCHASED &&
                                it.productsList.any { p -> p.productId in paidProductIds }
                        }
                        .map {
                            val id = it.orderId?.takeIf { o -> o.isNotBlank() }
                                ?: "gpa_${UUID.randomUUID().toString().replace("-", "").take(12)}"
                            id to it.purchaseToken
                        }
                } else emptyList()

                if (activeSub != null && !activeSub.isAcknowledged) {
                    val ackParams = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(activeSub.purchaseToken)
                        .build()
                    billingClient.acknowledgePurchase(ackParams) { }
                }

                onResult(
                    Result.success(
                        RestoredPlayPurchases(
                            activeSubscriptionToken = activeSub?.purchaseToken,
                            activeSubscriptionProductId = subProduct?.productId,
                            activeSubscriptionOrderId = activeSub?.orderId,
                            activeSubscriptionAutoRenewing = subProduct?.isAutoRenewing,
                            unconsumedSingleCredits = unconsumed
                        )
                    )
                )
            }
        }
    }

    fun openPlaySubscriptionCenter(context: Context, productId: String = PRODUCT_MONTHLY_SUB): Boolean {
        val uri = Uri.parse(
            "https://play.google.com/store/account/subscriptions?sku=$productId&package=${context.packageName}"
        )
        val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    private fun mapBillingError(result: BillingResult): String {
        val base = when (result.responseCode) {
            BillingClient.BillingResponseCode.BILLING_UNAVAILABLE ->
                result.debugMessage.ifBlank { "Google Play Billing unavailable" }
            BillingClient.BillingResponseCode.ITEM_UNAVAILABLE ->
                "Product not yet published in Play Console"
            BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE ->
                "Play Store service temporarily unreachable"
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED ->
                "You already own this item. Try Restore Purchases."
            BillingClient.BillingResponseCode.USER_CANCELED ->
                "Purchase canceled"
            else ->
                result.debugMessage.ifBlank { "Billing error (${result.responseCode})" }
        }
        return base
    }

    fun release() {
        scope.cancel()
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }
}
