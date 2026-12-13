package com.arrivingnow.app.data

/**
 * لم تعد هناك بيانات تجريبية. تبدأ القوائم فارغة، وتُملأ من:
 * - Supabase (المتاجر والأصناف)، أو
 * - إدخال المستخدم نفسه (الحسابات، الطلبات، المحافظ...).
 */
object DemoData {

    val orders = emptyList<DemoOrder>()
    val menu = emptyList<MenuItem>()
    val offers = emptyList<Offer>()
    val opportunities = emptyList<DeliveryOpportunity>()
    val documents = emptyList<CourierDocument>()
    val notifications = emptyList<AppNotification>()
    val paymentMethods = emptyList<PaymentMethod>()
    val ledger = emptyList<LedgerEntry>()

    // محافظ داخلية بالأدوار الأساسية، تبدأ برصيد صفر.
    val wallets = listOf(
        Wallet("wallet-admin", "حساب المنصة", WalletRole.Admin, balance = 0.0),
        Wallet("wallet-merchant", "حساب المتجر", WalletRole.Merchant, balance = 0.0),
        Wallet("wallet-driver", "حساب المندوب", WalletRole.Driver, balance = 0.0, creditLimit = 10_000.0),
        Wallet("wallet-customer", "حساب العميل", WalletRole.Customer, balance = 0.0),
    )
}
