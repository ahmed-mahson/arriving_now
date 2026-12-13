package com.arrivingnow.app

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arrivingnow.app.navigation.Screen
import com.arrivingnow.app.ui.screens.AdminHomeScreen
import com.arrivingnow.app.ui.screens.CourierAccountScreen
import com.arrivingnow.app.ui.screens.CourierActiveScreen
import com.arrivingnow.app.ui.screens.CourierAvailableScreen
import com.arrivingnow.app.ui.screens.CourierDocumentsScreen
import com.arrivingnow.app.ui.screens.CourierEarningsScreen
import com.arrivingnow.app.ui.screens.CourierHomeScreen
import com.arrivingnow.app.ui.screens.CustomerAccountScreen
import com.arrivingnow.app.ui.screens.CustomerHomeScreen
import com.arrivingnow.app.ui.screens.CustomerOrdersScreen
import com.arrivingnow.app.ui.screens.CustomerWalletScreen
import com.arrivingnow.app.ui.screens.LoginScreen
import com.arrivingnow.app.ui.screens.MenuItemFormScreen
import com.arrivingnow.app.ui.screens.MerchantAccountScreen
import com.arrivingnow.app.ui.screens.MerchantHomeScreen
import com.arrivingnow.app.ui.screens.MerchantMenuScreen
import com.arrivingnow.app.ui.screens.MerchantOffersScreen
import com.arrivingnow.app.ui.screens.MerchantOrderDetailScreen
import com.arrivingnow.app.ui.screens.MerchantOrdersScreen
import com.arrivingnow.app.ui.screens.MerchantReportsScreen
import com.arrivingnow.app.ui.screens.MerchantStoreScreen
import com.arrivingnow.app.ui.screens.MerchantTrackScreen
import com.arrivingnow.app.ui.screens.MerchantWalletScreen
import com.arrivingnow.app.ui.screens.NotificationsScreen
import com.arrivingnow.app.ui.screens.OnboardingScreen
import com.arrivingnow.app.ui.screens.OtpScreen
import com.arrivingnow.app.ui.screens.RegisterScreen
import com.arrivingnow.app.ui.screens.RoleSelectionScreen
import com.arrivingnow.app.ui.screens.SplashScreen
import com.arrivingnow.app.ui.screens.SupportScreen
import com.arrivingnow.app.ui.theme.ArrivingNowTheme

class MainActivity : ComponentActivity() {

    /** قناة الإشعارات الافتراضية بصوت بوق السيارة. */
    private fun createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val soundUri = android.net.Uri.parse("android.resource://$packageName/${R.raw.car_horn}")
            val attributes = android.media.AudioAttributes.Builder()
                .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                .build()
            val channel = android.app.NotificationChannel(
                "orders",
                "الطلبات والإشعارات",
                android.app.NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "تنبيهات الطلبات والعروض"
                setSound(soundUri, attributes)
                enableVibration(true)
            }
            getSystemService(android.app.NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.arrivingnow.app.data.SessionStore.init(applicationContext)
        com.arrivingnow.app.data.CatalogCache.init(applicationContext)
        com.arrivingnow.app.data.AccountsCache.init(applicationContext)
        createNotificationChannel()
        enableEdgeToEdge()
        setContent {
            ArrivingNowTheme {
                Surface(Modifier.fillMaxSize()) {
                    ArrivingNowApp()
                }
            }
        }
    }
}

@Composable
fun ArrivingNowApp(vm: AppViewModel = viewModel()) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        vm.restoreCatalog()
        vm.refreshCatalog()
    }
    LaunchedEffect(vm.message) {
        vm.message?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show(); vm.consumeMessage() }
    }
    BackHandler(enabled = vm.canGoBack) { vm.goBack() }

    val current = vm.currentScreen
    val view = LocalView.current
    SideEffect {
        val window = (context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars =
                current != Screen.Splash && current != Screen.MerchantHome && current != Screen.CourierHome
            isAppearanceLightNavigationBars = false
        }
    }

    when (current) {
        Screen.Splash -> SplashScreen(vm)
        Screen.Onboarding -> OnboardingScreen(vm)
        Screen.RoleSelection -> RoleSelectionScreen(vm)
        Screen.Login -> LoginScreen(vm)
        Screen.Register -> RegisterScreen(vm)
        Screen.Otp -> OtpScreen(vm)

        Screen.MerchantHome -> MerchantHomeScreen(vm)
        Screen.MerchantOrders -> MerchantOrdersScreen(vm)
        Screen.MerchantOrderDetail -> MerchantOrderDetailScreen(vm)
        Screen.MerchantTrack -> MerchantTrackScreen(vm)
        Screen.MerchantMenu -> MerchantMenuScreen(vm)
        is Screen.MerchantMenuForm -> MenuItemFormScreen(vm, current.itemId)
        Screen.MerchantOffers -> MerchantOffersScreen(vm)
        Screen.MerchantWallet -> MerchantWalletScreen(vm)
        Screen.MerchantReports -> MerchantReportsScreen(vm)
        Screen.MerchantAccount -> MerchantAccountScreen(vm)
        Screen.MerchantStore -> MerchantStoreScreen(vm)

        Screen.CourierHome -> CourierHomeScreen(vm)
        Screen.CourierAvailable -> CourierAvailableScreen(vm)
        Screen.CourierActive -> CourierActiveScreen(vm)
        Screen.CourierEarnings -> CourierEarningsScreen(vm)
        Screen.CourierAccount -> CourierAccountScreen(vm)
        Screen.CourierDocuments -> CourierDocumentsScreen(vm)

        Screen.CustomerHome -> CustomerHomeScreen(vm)
        Screen.CustomerOrders -> CustomerOrdersScreen(vm)
        Screen.CustomerWallet -> CustomerWalletScreen(vm)
        Screen.CustomerAccount -> CustomerAccountScreen(vm)

        Screen.Notifications -> NotificationsScreen(vm)
        Screen.Support -> SupportScreen(vm)
        Screen.AdminHome -> AdminHomeScreen(vm)
        else -> Unit
    }
}
