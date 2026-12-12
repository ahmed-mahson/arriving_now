package com.arrivingnow.app.navigation

/** خريطة الشاشات: نموذج واحد يجمع مسار المتجر ومسار المندوب. */
sealed interface Screen {

    data object Splash : Screen
    data object Onboarding : Screen
    data object RoleSelection : Screen
    data object Login : Screen
    data object Register : Screen
    data object Otp : Screen

    // العميل
    data object CustomerHome : Screen
    data object CustomerOrders : Screen
    data object CustomerWallet : Screen
    data object CustomerAccount : Screen

    // صاحب متجر أو مطعم
    data object MerchantHome : Screen
    data object MerchantOrders : Screen
    data object MerchantOrderDetail : Screen
    data object MerchantTrack : Screen
    data object MerchantMenu : Screen
    data class MerchantMenuForm(val itemId: String? = null) : Screen
    data object MerchantOffers : Screen
    data object MerchantWallet : Screen
    data object MerchantReports : Screen
    data object MerchantAccount : Screen
    data object MerchantStore : Screen

    // مندوب توصيل
    data object CourierHome : Screen
    data object CourierAvailable : Screen
    data object CourierActive : Screen
    data object CourierEarnings : Screen
    data object CourierAccount : Screen
    data object CourierDocuments : Screen

    // الإدارة
    data object AdminHome : Screen

    // مشتركة
    data object Notifications : Screen
    data object Support : Screen
    data object Wallets : Screen
    data object AddPaymentMethod : Screen
    data object CommissionSettings : Screen
    data object StyleGuide : Screen
}
