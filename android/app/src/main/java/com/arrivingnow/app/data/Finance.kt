package com.arrivingnow.app.data

import kotlin.math.round

/** تدوير المبالغ إلى هللتين لتجنّب فروق الكسور العشرية. */
fun round2(value: Double): Double = round(value * 100) / 100

enum class WalletRole(val label: String) {
    Admin("محفظة المنصة"),
    Merchant("محفظة المتجر"),
    Driver("محفظة المندوب"),
    Customer("محفظة العميل"),
}

/**
 * محفظة داخلية (Internal Wallet) لكل طرف: المتجر، المندوب، والمنصة.
 * للمندوب حد ائتمان لأن عمولة المنصة تُخصم من رصيده في طلبات الدفع النقدي.
 */
data class Wallet(
    val id: String,
    val ownerName: String,
    val role: WalletRole,
    val balance: Double,
    val creditLimit: Double = 0.0,
) {
    val isOverCreditLimit: Boolean
        get() = role == WalletRole.Driver && balance <= -creditLimit
}

/** حساب محفظة إلكترونية خارجية (ون كاش، جوالي، فلوسك، كاش، الكريمي...). */
data class PaymentMethod(
    val id: String,
    val ownerId: String,
    val provider: String,
    val accountNumber: String,
    val holderName: String,
    val isDefault: Boolean,
)

val WalletProviders = listOf(
    "ون كاش (OneCash)",
    "جوالي (Jawali)",
    "فلوسك (Floosak)",
    "كاش (Cash)",
    "بنك الكريمي (Kuraimi)",
)

data class LedgerEntry(
    val id: String,
    val walletId: String,
    val orderId: String?,
    val amount: Double,
    val description: String,
    val createdAt: String,
)

/** نسب العمولة المزدوجة: نسبة من قيمة المنتجات ونسبة من رسوم التوصيل. */
data class CommissionConfig(
    val merchantRate: Double = 0.15,
    val driverRate: Double = 0.20,
)

/** توزيع مبالغ طلب واحد وفق النسب المعتمدة. */
data class Settlement(
    val itemsTotal: Double,
    val deliveryFee: Double,
    val merchantRate: Double,
    val driverRate: Double,
) {
    val adminFromMerchant: Double get() = round2(itemsTotal * merchantRate)
    val merchantNet: Double get() = round2(itemsTotal - adminFromMerchant)
    val adminFromDriver: Double get() = round2(deliveryFee * driverRate)
    val driverNet: Double get() = round2(deliveryFee - adminFromDriver)
    val adminTotal: Double get() = round2(adminFromMerchant + adminFromDriver)
    val customerTotal: Double get() = round2(itemsTotal + deliveryFee)
}

object FinanceEngine {

    fun settlement(order: DemoOrder, commission: CommissionConfig): Settlement =
        Settlement(
            itemsTotal = order.itemsTotal,
            deliveryFee = order.deliveryFee,
            merchantRate = commission.merchantRate,
            driverRate = commission.driverRate,
        )

    /**
     * القيود المالية عند إتمام الطلب.
     *
     * الدفع النقدي: المندوب استلم المبلغ كاملًا من العميل، ودفع للمتجر صافي مستحقاته.
     * لذلك تُخصم عمولة المنصة كاملة من محفظة المندوب، وتُضاف إلى محفظة المنصة.
     *
     * الدفع الإلكتروني: المبلغ يدخل حساب المنصة؛ تُضاف أرباح المنصة، وصافي المتجر،
     * وصافي المندوب إلى محافظهم الداخلية.
     */
    fun entriesFor(order: DemoOrder, settlement: Settlement): List<Pair<String, Double>> =
        when (order.paymentChannel) {
            PaymentChannel.Cash -> listOf(
                "wallet-driver" to -settlement.adminTotal,
                "wallet-admin" to settlement.adminTotal,
            )

            PaymentChannel.Wallet -> listOf(
                "wallet-admin" to settlement.adminTotal,
                "wallet-merchant" to settlement.merchantNet,
                "wallet-driver" to settlement.driverNet,
            )
        }
}
