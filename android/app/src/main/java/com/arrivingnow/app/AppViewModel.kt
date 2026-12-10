package com.arrivingnow.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.arrivingnow.app.data.AppNotification
import com.arrivingnow.app.data.CommissionConfig
import com.arrivingnow.app.data.CourierDocument
import com.arrivingnow.app.data.DeliveryOpportunity
import com.arrivingnow.app.data.DemoData
import com.arrivingnow.app.data.DemoOrder
import com.arrivingnow.app.data.FinanceEngine
import com.arrivingnow.app.data.LedgerEntry
import com.arrivingnow.app.data.MenuItem
import com.arrivingnow.app.data.Offer
import com.arrivingnow.app.data.OrderStatus
import com.arrivingnow.app.data.PaymentMethod
import com.arrivingnow.app.data.Settlement
import com.arrivingnow.app.data.UserRole
import com.arrivingnow.app.data.Wallet
import com.arrivingnow.app.data.WalletProviders
import com.arrivingnow.app.data.WalletRole
import com.arrivingnow.app.data.round2
import com.arrivingnow.app.navigation.Screen

enum class CourierSort(val label: String) { All("الكل"), Nearest("الأقرب"), Highest("الأعلى أجرًا") }

enum class Period(val label: String) { Day("اليوم"), Week("الأسبوع"), Month("الشهر") }

/**
 * حالة النموذج التفاعلي بالكامل: الجلسة، التنقل، الطلبات، المحافظ، ونسب العمولة.
 */
class AppViewModel : ViewModel() {

    // ---------------------------------------------------------------- التنقل
    private val backStack = mutableStateListOf<Screen>(Screen.Splash)

    val currentScreen: Screen get() = backStack.lastOrNull() ?: Screen.Splash
    val canGoBack: Boolean get() = backStack.size > 1

    fun navigate(screen: Screen) {
        backStack.add(screen)
    }

    fun openRoot(screen: Screen) {
        backStack.clear()
        backStack.add(screen)
    }

    fun goBack(): Boolean {
        if (!canGoBack) return false
        backStack.removeAt(backStack.lastIndex)
        return true
    }

    // ---------------------------------------------------------------- الجلسة
    var role by mutableStateOf<UserRole?>(null)
        private set
    var phone by mutableStateOf("")
        private set
    var fullPhone by mutableStateOf("")
        private set
    var countryCode by mutableStateOf("+967")
        private set
    var onboardingStep by mutableStateOf(0)
        private set
    var phoneError by mutableStateOf(false)
        private set
    var otpError by mutableStateOf(false)
        private set

    // ---------------------------------------------------------------- رسائل
    var message by mutableStateOf<String?>(null)
        private set

    fun consumeMessage() {
        message = null
    }

    fun notify(text: String) {
        message = text
    }

    fun updateOrderStatus(id: String, status: OrderStatus) {
        orders = orders.map { if (it.id == id) it.copy(status = status) else it }
    }

    // ---------------------------------------------------------------- البداية
    fun nextOnboarding() {
        onboardingStep = (onboardingStep + 1).coerceAtMost(2)
    }

    fun previousOnboarding() {
        onboardingStep = (onboardingStep - 1).coerceAtLeast(0)
    }

    fun skipOnboarding() {
        onboardingStep = 2
    }

    fun finishSplash() {
        if (currentScreen != Screen.Splash) return
        openRoot(Screen.Onboarding)
    }

    fun selectRole(value: UserRole) {
        role = value
    }

    fun continueFromRole() {
        if (role == null) {
            notify("اختر نوع الحساب للمتابعة")
            return
        }
        navigate(Screen.Login)
    }

    fun changeRole() {
        openRoot(Screen.RoleSelection)
    }

    fun setCountryCode(value: String) {
        countryCode = value
    }

    fun submitPhone(raw: String): Boolean {
        val digits = raw.filter { it.isDigit() }
        if (digits.length < 9) {
            phoneError = true
            return false
        }
        phone = digits
        fullPhone = "$countryCode $digits"
        phoneError = false
        navigate(Screen.Otp)
        return true
    }

    fun clearPhoneError() {
        phoneError = false
    }

    fun verifyOtp(code: String): Boolean {
        if (code != "1234") {
            otpError = true
            return false
        }
        otpError = false
        val target = when (role) {
            UserRole.Courier -> Screen.CourierHome
            else -> Screen.MerchantHome
        }
        openRoot(target)
        notify("تم تسجيل الدخول بنجاح")
        return true
    }

    fun clearOtpError() {
        otpError = false
    }

    fun resendOtp() {
        notify("أرسلنا رمز التحقق إلى رقمك.")
    }

    fun logout() {
        role = null
        phone = ""
        fullPhone = ""
        openRoot(Screen.RoleSelection)
        notify("تم تسجيل الخروج")
    }

    // ---------------------------------------------------------------- الطلبات
    var orders by mutableStateOf(DemoData.orders)
        private set
    var selectedOrderId by mutableStateOf<String?>(DemoData.orders.firstOrNull()?.id)
        private set
    var menuItems by mutableStateOf(DemoData.menu)
        private set
    var offers by mutableStateOf(DemoData.offers)
        private set
    var opportunities by mutableStateOf(DemoData.opportunities)
        private set
    var documents by mutableStateOf(DemoData.documents)
        private set
    var notifications by mutableStateOf(DemoData.notifications)
        private set
    var activeDeliveryId by mutableStateOf<String?>(null)
        private set

    fun selectOrder(id: String) { selectedOrderId = id; navigate(Screen.MerchantOrderDetail) }
    fun selectedOrder(): DemoOrder? = selectedOrderId?.let { orderById(it) } ?: orders.firstOrNull()
    fun openTracking(id: String) { selectedOrderId = id; navigate(Screen.MerchantTrack) }
    fun unreadNotifications(): Int = notifications.count { !it.read }
    fun markNotificationsRead() { notifications = notifications.map { it.copy(read = true) } }
    fun toggleMenuItem(id: String) { menuItems = menuItems.map { if (it.id == id) it.copy(available = !it.available) else it } }
    fun toggleOffer(id: String) { offers = offers.map { if (it.id == id) it.copy(active = !it.active) else it } }
    fun acceptOpportunity(id: String) {
        val opp = opportunities.firstOrNull { it.id == id } ?: return
        val newOrder = DemoOrder(
            id = opp.id, title = opp.title, customer = "عميل واصل الآن", phone = "+967 777 000 000",
            address = opp.dropoff, itemsCount = 1, itemsTotal = opp.earnings * 4, deliveryFee = opp.earnings / 1.2,
            distanceKm = opp.distanceKm, status = OrderStatus.Preparing, note = opp.note, courier = "عبدالله السالم"
        )
        if (orders.none { it.id == id }) orders = listOf(newOrder) + orders
        opportunities = opportunities.filterNot { it.id == id }
        activeDeliveryId = id
        selectedOrderId = id
        notify("تم قبول العرض #$id")
        navigate(Screen.CourierActive)
    }
    fun activeDelivery(): DemoOrder? = activeDeliveryId?.let { orderById(it) } ?: orders.firstOrNull { it.status == OrderStatus.OnWay || it.status == OrderStatus.Preparing }
    fun markPickedUp() {
        val o = activeDelivery() ?: return
        updateOrder(o.copy(status = OrderStatus.OnWay, courier = "عبدالله السالم"))
        notify("تم استلام الطلب من المتجر")
    }
    fun markDelivered() {
        val o = activeDelivery() ?: return
        val delivered = o.copy(status = OrderStatus.Done, courier = "عبدالله السالم")
        updateOrder(delivered)
        settleOrder(delivered)
        activeDeliveryId = null
        notify("تم تسليم الطلب #${o.id}")
    }
    fun addPaymentMethod(ownerId: String, provider: String, account: String, holder: String) {
        if (provider.isBlank() || account.isBlank() || holder.isBlank()) { notify("أكمل بيانات المحفظة"); return }
        val id = "pm-${System.currentTimeMillis()}"
        val first = paymentMethods.none { it.ownerId == ownerId }
        paymentMethods = paymentMethods + PaymentMethod(id, ownerId, provider, account, holder, isDefault = first)
        notify("تمت إضافة المحفظة")
    }
    fun setDefaultPaymentMethod(ownerId: String, id: String) {
        paymentMethods = paymentMethods.map { if (it.ownerId == ownerId) it.copy(isDefault = it.id == id) else it }
        notify("تم تعيين المحفظة الافتراضية")
    }
    fun deletePaymentMethod(id: String) {
        paymentMethods = paymentMethods.filterNot { it.id == id }
        notify("تم حذف المحفظة")
    }
    fun requestWithdraw(amount: Double) {
        val w = currentWallet()
        if (amount <= 0) { notify("أدخل مبلغًا صحيحًا"); return }
        if (amount > w.balance) { notify("الرصيد غير كافٍ"); return }
        applyWalletDelta(w.id, -amount)
        addLedger(w.id, null, -amount, "طلب سحب إلى المحفظة الخارجية")
        notify("تم تسجيل طلب السحب")
    }
    fun topUpDriver(amount: Double) {
        if (amount <= 0) { notify("أدخل مبلغًا صحيحًا"); return }
        applyWalletDelta(driverWallet.id, amount)
        addLedger(driverWallet.id, null, amount, "شحن رصيد المحفظة (تأكيد يدوي)")
        notify("تم شحن رصيد المندوب")
    }
    fun updateCommission(merchantRate: Double, driverRate: Double) {
        commission = commission.copy(merchantRate = merchantRate.coerceIn(0.0, 0.5), driverRate = driverRate.coerceIn(0.0, 0.5))
        notify("تم حفظ إعدادات العمولة")
    }
    var merchantFilter by mutableStateOf<OrderStatus?>(null)
        private set
    private var nextOrderNumber = 1046

    fun orderById(id: String): DemoOrder? = orders.firstOrNull { it.id == id }

    fun setMerchantFilter(status: OrderStatus?) {
        merchantFilter = status
    }

    fun filteredOrders(): List<DemoOrder> =
        merchantFilter?.let { filter -> orders.filter { it.status == filter } } ?: orders

    fun simulateIncomingOrder() {
        val id = (nextOrderNumber++).toString()
        val order = DemoOrder(
            id = id,
            title = "وجبة مشاوي + عصير",
            customer = "عبدالعزيز الشمري",
            phone = "+967 777 555 121",
            address = "حي النرجس، مبنى 3",
            itemsCount = 3,
            itemsTotal = 66.0,
            deliveryFee = 12.0,
            distanceKm = 2.0,
            status = OrderStatus.New,
            note = "بدون فلفل",
        )
        orders = listOf(order) + orders
        notify("وصل طلب جديد #$id")
    }

    fun setOrderPaymentChannel(id: String, channel: com.arrivingnow.app.data.PaymentChannel) {
        orders = orders.map {
            if (it.id == id) it.copy(paymentChannel = channel) else it
        }
    }

    /** يقدّم حالة الطلب خطوة، ويُسوّي المستحقات عند التسليم. */
    fun advanceOrder(id: String) {
        val order = orderById(id) ?: return
        when (order.status) {
            OrderStatus.New -> {
                updateOrder(order.copy(status = OrderStatus.Preparing))
                notify("تم قبول الطلب وجاري تجهيزه")
            }

            OrderStatus.Preparing -> {
                updateOrder(order.copy(status = OrderStatus.OnWay))
                notify("أُرسل الطلب إلى المندوب")
            }

            OrderStatus.OnWay -> {
                updateOrder(order.copy(status = OrderStatus.Done))
                settleOrder(order)
                notify("تم التسليم وتسوية مستحقات الطلب")
            }

            OrderStatus.Done -> notify("الطلب مكتمل")
        }
    }

    private fun updateOrder(order: DemoOrder) {
        orders = orders.map { if (it.id == order.id) order else it }
    }

    // ---------------------------------------------------------------- المالية
    var commission by mutableStateOf(CommissionConfig())
        private set
    var wallets by mutableStateOf(DemoData.wallets)
        private set
    var paymentMethods by mutableStateOf(DemoData.paymentMethods)
        private set
    var ledger by mutableStateOf(DemoData.ledger)
        private set

    val merchantWallet: Wallet get() = wallets.first { it.role == WalletRole.Merchant }
    val driverWallet: Wallet get() = wallets.first { it.role == WalletRole.Driver }
    val adminWallet: Wallet get() = wallets.first { it.role == WalletRole.Admin }

    fun walletFor(role: WalletRole): Wallet = wallets.first { it.role == role }

    fun currentWallet(): Wallet = when (role) {
        UserRole.Courier -> driverWallet
        else -> merchantWallet
    }

    fun ledgerFor(walletId: String): List<LedgerEntry> =
        ledger.filter { it.walletId == walletId }

    fun paymentMethodsFor(ownerId: String): List<PaymentMethod> =
        paymentMethods.filter { it.ownerId == ownerId }

    fun ownerId(): String = if (role == UserRole.Courier) "courier" else "merchant"

    fun settlementFor(order: DemoOrder): Settlement =
        FinanceEngine.settlement(order, commission)

    private fun applyWalletDelta(walletId: String, delta: Double) {
        wallets = wallets.map {
            if (it.id == walletId) it.copy(balance = round2(it.balance + delta)) else it
        }
    }

    private fun addLedger(walletId: String, orderId: String?, amount: Double, description: String) {
        ledger = listOf(
            LedgerEntry(
                id = "led-${System.currentTimeMillis()}-${ledger.size}",
                walletId = walletId,
                orderId = orderId,
                amount = round2(amount),
                description = description,
                createdAt = "الآن",
            )
        ) + ledger
    }

    /** تسوية الطلب: توزيع العمولة المزدوجة على المحافظ الداخلية. */
    fun settleOrder(order: DemoOrder) {
        if (order.settled) return
        val settlement = settlementFor(order)
        FinanceEngine.entriesFor(order, settlement).forEach { (walletId, amount) ->
            applyWalletDelta(walletId, amount)
            val label = when (walletId) {
                "wallet-admin" -> "عمولة المنصة للطلب #${order.id}"
                "wallet-merchant" -> "صافي مستحقات المتجر للطلب #${order.id}"
                else -> "تسوية محفظة المندوب للطلب #${order.id}"
            }
            addLedger(walletId, order.id, amount, label)
        }
        orders = orders.map { if (it.id == order.id) it.copy(settled = true) else it }

        if (driverWallet.isOverCreditLimit) {
            courierOnline = false
            notify("توقف استقبال الطلبات: تجاوز حد الائتمان، يرجى شحن المحفظة")
        }
    }

    fun setCommission(merchantRate: Double, driverRate: Double) {
        commission = CommissionConfig(
            merchantRate = merchantRate.coerceIn(0.0, 0.5),
            driverRate = driverRate.coerceIn(0.0, 0.5),
        )
        notify("تم حفظ نسب العمولة")
    }

    fun withdraw(walletId: String, amount: Double, destination: String): Boolean {
        val wallet = wallets.firstOrNull { it.id == walletId } ?: return false
        if (amount <= 0 || amount > wallet.balance) {
            notify("المبلغ غير متاح للسحب")
            return false
        }
        applyWalletDelta(walletId, -amount)
        addLedger(walletId, null, -amount, "سحب إلى $destination")
        notify("تم تقديم طلب سحب ${amount.toInt()} ر.س")
        return true
    }

    fun topUpDriver(amount: Double): Boolean {
        if (amount <= 0) {
            notify("أدخل مبلغًا صحيحًا")
            return false
        }
        applyWalletDelta("wallet-driver", amount)
        addLedger("wallet-driver", null, amount, "شحن محفظة المندوب")
        notify("تم شحن المحفظة بمبلغ ${amount.toInt()} ر.س")
        return true
    }

    fun addPaymentMethod(
        provider: String,
        accountNumber: String,
        holderName: String,
        makeDefault: Boolean,
    ): Boolean {
        if (accountNumber.isBlank() || holderName.isBlank()) {
            notify("أدخل رقم المحفظة واسم صاحبها")
            return false
        }
        val owner = ownerId()
        val firstMethod = paymentMethodsFor(owner).isEmpty()
        val shouldDefault = makeDefault || firstMethod
        if (shouldDefault) {
            paymentMethods = paymentMethods.map {
                if (it.ownerId == owner) it.copy(isDefault = false) else it
            }
        }
        paymentMethods = paymentMethods + PaymentMethod(
            id = "pm-${System.currentTimeMillis()}",
            ownerId = owner,
            provider = provider,
            accountNumber = accountNumber.trim(),
            holderName = holderName.trim(),
            isDefault = shouldDefault,
        )
        notify("تمت إضافة المحفظة")
        return true
    }

    fun setDefaultPaymentMethod(id: String) {
        val target = paymentMethods.firstOrNull { it.id == id } ?: return
        paymentMethods = paymentMethods.map {
            if (it.ownerId == target.ownerId) it.copy(isDefault = it.id == id) else it
        }
        notify("تم تعيين المحفظة الافتراضية")
    }

    fun removePaymentMethod(id: String) {
        val target = paymentMethods.firstOrNull { it.id == id } ?: return
        paymentMethods = paymentMethods.filterNot { it.id == id }
        if (target.isDefault) {
            val next = paymentMethods.firstOrNull { it.ownerId == target.ownerId }
            if (next != null) setDefaultPaymentMethod(next.id)
        }
        notify("تم حذف المحفظة")
    }

    val walletProviders: List<String> get() = WalletProviders

    // ---------------------------------------------------------------- المتجر
    var storeOpen by mutableStateOf(true)
        private set
    var storeName by mutableStateOf("مطعم البيت الشامي")
        private set
    var storePhone by mutableStateOf("+967 777 412 388")
        private set
    var storeAddress by mutableStateOf("شارع الأمير سلطان، صنعاء")
        private set
    var storeHours by mutableStateOf("11:00 صباحًا — 11:00 مساءً")
        private set
    var storeDescription by mutableStateOf("مطاعم شامية ومشاوي طازجة يوميًا")
        private set

    fun toggleStoreOpen() {
        storeOpen = !storeOpen
        notify(if (storeOpen) "المتجر يستقبل الطلبات" else "تم إيقاف استقبال الطلبات")
    }

    fun saveStore(
        name: String,
        phone: String,
        address: String,
        hours: String,
        description: String,
    ) {
        storeName = name.ifBlank { storeName }
        storePhone = phone.ifBlank { storePhone }
        storeAddress = address.ifBlank { storeAddress }
        storeHours = hours.ifBlank { storeHours }
        storeDescription = description.ifBlank { storeDescription }
        notify("تم حفظ بيانات المتجر")
    }

    var menu by mutableStateOf(DemoData.menu)
        private set

    fun toggleMenuItem(id: String) {
        menu = menu.map { if (it.id == id) it.copy(available = !it.available) else it }
    }

    fun deleteMenuItem(id: String) {
        menu = menu.filterNot { it.id == id }
        notify("تم حذف الصنف")
    }

    fun saveMenuItem(
        itemId: String?,
        name: String,
        price: Double,
        category: String,
        description: String,
    ): Boolean {
        if (name.isBlank() || price <= 0) {
            notify("أدخل اسم الصنف والسعر")
            return false
        }
        if (itemId == null) {
            menu = menu + MenuItem(
                id = "menu-${System.currentTimeMillis()}",
                name = name.trim(),
                price = price,
                category = category.ifBlank { "عام" },
                description = description.trim(),
                available = true,
            )
        } else {
            menu = menu.map {
                if (it.id == itemId) it.copy(
                    name = name.trim(),
                    price = price,
                    category = category.ifBlank { "عام" },
                    description = description.trim(),
                ) else it
            }
        }
        notify("تم حفظ الصنف")
        return true
    }

    var offers by mutableStateOf(DemoData.offers)
        private set

    fun toggleOffer(id: String) {
        offers = offers.map { if (it.id == id) it.copy(active = !it.active) else it }
    }

    fun deleteOffer(id: String) {
        offers = offers.filterNot { it.id == id }
        notify("تم حذف العرض")
    }

    fun addOffer(title: String, description: String): Boolean {
        if (title.isBlank()) {
            notify("أدخل عنوان العرض")
            return false
        }
        offers = listOf(
            Offer("offer-${System.currentTimeMillis()}", title.trim(), description.trim(), true)
        ) + offers
        notify("تم إنشاء العرض")
        return true
    }

    var reportPeriod by mutableStateOf(Period.Week)
        private set

    fun setReportPeriod(period: Period) {
        reportPeriod = period
    }

    // ---------------------------------------------------------------- المندوب
    var courierOnline by mutableStateOf(true)
        private set
    var courierSort by mutableStateOf(CourierSort.All)
        private set
    var opportunities by mutableStateOf(DemoData.opportunities)
        private set
    var hasActiveDelivery by mutableStateOf(false)
        private set
    var activeStage by mutableStateOf(0)
        private set
    var earningsPeriod by mutableStateOf(Period.Week)
        private set
    var documents by mutableStateOf(DemoData.documents)
        private set

    fun toggleCourierOnline() {
        courierOnline = !courierOnline
        notify(if (courierOnline) "أنت متاح لاستلام الطلبات" else "تم الإيقاف المؤقت")
    }

    fun setCourierSort(sort: CourierSort) {
        courierSort = sort
    }

    fun sortedOpportunities(): List<DeliveryOpportunity> = when (courierSort) {
        CourierSort.All -> opportunities
        CourierSort.Nearest -> opportunities.sortedBy { it.distanceKm }
        CourierSort.Highest -> opportunities.sortedByDescending { it.fee }
    }

    fun acceptOpportunity(id: String): Boolean {
        if (!courierOnline) {
            notify("ابدأ العمل أولًا لاستلام الطلبات")
            return false
        }
        val opportunity = opportunities.firstOrNull { it.id == id } ?: return false
        opportunities = opportunities.filterNot { it.id == id }
        hasActiveDelivery = true
        activeStage = 0
        navigate(Screen.CourierActive)
        notify("تم قبول الطلب #${opportunity.id}")
        return true
    }

    fun advanceDelivery() {
        if (activeStage < 3) {
            activeStage += 1
            val labels = listOf(
                "تم الوصول إلى موقع الاستلام",
                "تم استلام الطلب",
                "وصلت إلى موقع التسليم",
            )
            notify(labels[activeStage - 1])
            return
        }
        // إتمام التوصيل: إيداع أجر التوصيل في محفظة المندوب.
        applyWalletDelta("wallet-driver", 16.0)
        addLedger("wallet-driver", null, 16.0, "أجر توصيل الطلب النشط")
        hasActiveDelivery = false
        activeStage = 0
        openRoot(Screen.CourierHome)
        notify("أحسنت! تم إنهاء التوصيل وإضافة الأجر")
    }

    fun setEarningsPeriod(period: Period) {
        earningsPeriod = period
    }

    fun uploadDocument(id: String) {
        documents = documents.map {
            if (it.id == id) it.copy(verified = true, hint = "تم التحقق منها") else it
        }
        notify("تم رفع الوثيقة بنجاح")
    }

    // ---------------------------------------------------------------- الإشعارات والدعم
    var notifications by mutableStateOf(DemoData.notifications)
        private set
    var faqOpenIndex by mutableStateOf(-1)
        private set

    fun markAllNotificationsRead() {
        notifications = notifications.map { it.copy(read = true) }
        notify("تم تعليم الإشعارات كمقروءة")
    }

    fun openNotification(id: String) {
        notifications = notifications.map { if (it.id == id) it.copy(read = true) else it }
    }

    fun toggleFaq(index: Int) {
        faqOpenIndex = if (faqOpenIndex == index) -1 else index
    }

    fun unreadNotifications(): Int = notifications.count { !it.read }
}
