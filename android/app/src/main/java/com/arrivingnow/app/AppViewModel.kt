package com.arrivingnow.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.arrivingnow.app.data.AccountsCache
import com.arrivingnow.app.data.AdminPermissions
import com.arrivingnow.app.data.AppNotification
import com.arrivingnow.app.data.CatalogCache
import com.arrivingnow.app.data.CatalogSnapshot
import com.arrivingnow.app.data.Assistant
import com.arrivingnow.app.data.BannerItem
import com.arrivingnow.app.data.CategoryItem
import com.arrivingnow.app.data.CommissionConfig
import com.arrivingnow.app.data.CouponItem
import com.arrivingnow.app.data.CourierDocument
import com.arrivingnow.app.data.DeliveryOpportunity
import com.arrivingnow.app.data.DemoData
import com.arrivingnow.app.data.DemoOrder
import com.arrivingnow.app.data.FinanceEngine
import com.arrivingnow.app.data.LedgerEntry
import com.arrivingnow.app.data.MenuItem
import com.arrivingnow.app.data.Offer
import com.arrivingnow.app.data.OrderStatus
import com.arrivingnow.app.data.PaymentChannel
import com.arrivingnow.app.data.PaymentMethod
import com.arrivingnow.app.data.PendingAccount
import com.arrivingnow.app.data.PricingConfig
import com.arrivingnow.app.data.SessionStore
import com.arrivingnow.app.data.Settlement
import com.arrivingnow.app.data.StoreRecord
import com.arrivingnow.app.data.SupaResult
import com.arrivingnow.app.data.SupaSession
import com.arrivingnow.app.data.SupabaseRepository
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
        if (!loginWithSavedSession()) openRoot(Screen.Login)
    }

    /** استعادة جلسة محفوظة (تسجيل دخول دائم أو بعد التحقق بالبصمة). */
    fun loginWithSavedSession(): Boolean {
        val target = SessionStore.savedTarget() ?: return false
        currentUserName = SessionStore.savedIdentifier() ?: ""
        return when (target) {
            "MERCHANT" -> { openHomeFor(UserRole.Merchant); true }
            "COURIER" -> { openHomeFor(UserRole.Courier); true }
            "CUSTOMER" -> { customerName = currentUserName; openHomeFor(UserRole.Customer); true }
            "ADMIN" -> {
                adminLoggedIn = true
                adminName = "احمد محسون"
                currentUserName = "احمد محسون"
                adminPermissions = AdminPermissions.all.toSet()
                openRoot(Screen.AdminHome)
                true
            }
            else -> false
        }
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

    fun changeCountryCode(value: String) {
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
        val pending = pendingForCurrentPhone()
        if (pending != null && !pending.approved) {
            notify("حسابك بانتظار موافقة مدير النظام")
            return false
        }
        val target = when (role) {
            UserRole.Courier -> Screen.CourierHome
            UserRole.Customer -> Screen.CustomerHome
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
        adminLoggedIn = false
        SessionStore.clear()
        openRoot(Screen.Login)
        notify("تم تسجيل الخروج")
    }

    // ---------------------------------------------------------------- الطلبات
    var orders by mutableStateOf(DemoData.orders)
        private set
    var selectedOrderId by mutableStateOf<String?>(null)
        private set
    var activeDeliveryId by mutableStateOf<String?>(null)
        private set

    fun selectOrder(id: String) { selectedOrderId = id; navigate(Screen.MerchantOrderDetail) }
    fun selectedOrder(): DemoOrder? = selectedOrderId?.let { orderById(it) } ?: orders.firstOrNull()
    fun openTracking(id: String) { selectedOrderId = id; navigate(Screen.MerchantTrack) }
    fun activeDelivery(): DemoOrder? = activeDeliveryId?.let { orderById(it) } ?: orders.firstOrNull { it.status == OrderStatus.OnWay || it.status == OrderStatus.Preparing }
    fun markPickedUp() {
        val o = activeDelivery() ?: return
        updateOrder(o.copy(status = OrderStatus.OnWay, courier = currentUserName.ifBlank { "المندوب" }))
        notify("تم استلام الطلب من المتجر")
    }
    fun markDelivered() {
        val o = activeDelivery() ?: return
        val delivered = o.copy(status = OrderStatus.Done, courier = currentUserName.ifBlank { "المندوب" })
        updateOrder(delivered)
        settleOrder(delivered)
        activeDeliveryId = null
        notify("تم تسليم الطلب #${o.id}")
    }
    var merchantFilter by mutableStateOf<OrderStatus?>(null)
        private set
    private var nextOrderNumber = 1

    fun orderById(id: String): DemoOrder? = orders.firstOrNull { it.id == id }

    fun filterMerchantOrders(status: OrderStatus?) {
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
    val customerWallet: Wallet get() = wallets.first { it.role == WalletRole.Customer }

    fun walletFor(role: WalletRole): Wallet = wallets.first { it.role == role }

    fun currentWallet(): Wallet = when (role) {
        UserRole.Courier -> driverWallet
        UserRole.Customer -> customerWallet
        else -> merchantWallet
    }

    fun ledgerFor(walletId: String): List<LedgerEntry> =
        ledger.filter { it.walletId == walletId }

    fun paymentMethodsFor(ownerId: String): List<PaymentMethod> =
        paymentMethods.filter { it.ownerId == ownerId }

    fun ownerId(): String = when (role) {
        UserRole.Courier -> "courier"
        UserRole.Customer -> "customer"
        else -> "merchant"
    }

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
        notify("تم تقديم طلب سحب ${amount.toInt()} ر.ي")
        return true
    }

    fun topUpDriver(amount: Double): Boolean {
        if (amount <= 0) {
            notify("أدخل مبلغًا صحيحًا")
            return false
        }
        applyWalletDelta("wallet-driver", amount)
        addLedger("wallet-driver", null, amount, "شحن محفظة المندوب")
        notify("تم شحن المحفظة بمبلغ ${amount.toInt()} ر.ي")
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
    var storeName by mutableStateOf("متجري")
        private set
    var storePhone by mutableStateOf("")
        private set
    var storeAddress by mutableStateOf("")
        private set
    var storeHours by mutableStateOf("")
        private set
    var storeDescription by mutableStateOf("")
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
        imageUri: String? = null,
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
                imageUri = imageUri,
            )
        } else {
            menu = menu.map {
                if (it.id == itemId) it.copy(
                    name = name.trim(),
                    price = price,
                    category = category.ifBlank { "عام" },
                    description = description.trim(),
                    imageUri = imageUri ?: it.imageUri,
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

    fun chooseReportPeriod(period: Period) {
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

    fun chooseCourierSort(sort: CourierSort) {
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
        val newOrder = DemoOrder(
            id = opportunity.id,
            title = opportunity.title,
            customer = "عميل واصل الآن",
            phone = fullPhone,
            address = opportunity.dropoff,
            itemsCount = 1,
            itemsTotal = opportunity.earnings * 4,
            deliveryFee = opportunity.earnings / 1.2,
            distanceKm = opportunity.distanceKm,
            status = OrderStatus.Preparing,
            note = opportunity.note,
            courier = currentUserName.ifBlank { "المندوب" },
        )
        if (orders.none { it.id == id }) orders = listOf(newOrder) + orders
        opportunities = opportunities.filterNot { it.id == id }
        activeDeliveryId = id
        selectedOrderId = id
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

    fun chooseEarningsPeriod(period: Period) {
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

    // ---------------------------------------------------------------- العميل
    var currentUserName by mutableStateOf("")
        private set
    var customerName by mutableStateOf("")
        private set
    var customerAddress by mutableStateOf("")
        private set

    fun updateCustomerAddress(value: String) { customerAddress = value }
    var customerOrders by mutableStateOf(emptyList<DemoOrder>())
        private set
    var cart by mutableStateOf<Map<String, Int>>(emptyMap())
        private set

    fun addToCart(item: MenuItem) {
        cart = cart + (item.id to ((cart[item.id] ?: 0) + 1))
        notify("تمت إضافة ${item.name} إلى السلة")
    }

    fun removeFromCart(item: MenuItem) {
        val qty = cart[item.id] ?: return
        cart = if (qty <= 1) cart - item.id else cart + (item.id to (qty - 1))
    }

    fun cartItems(): List<Pair<MenuItem, Int>> =
        cart.entries.mapNotNull { entry -> menu.firstOrNull { it.id == entry.key }?.let { it to entry.value } }

    fun cartCount(): Int = cart.values.sum()

    fun cartTotal(): Double = cartItems().sumOf { it.first.price * it.second }

    fun checkoutCustomer(): Boolean {
        if (cart.isEmpty()) {
            notify("السلة فارغة")
            return false
        }
        if (customerAddress.isBlank()) {
            notify("أدخل عنوان التوصيل")
            return false
        }
        val total = cartTotal()
        val grand = round2(total + 12.0)
        if (customerWallet.balance < grand) {
            notify("رصيد المحفظة غير كافٍ، اشحن المحفظة أولًا")
            return false
        }
        val order = DemoOrder(
            id = (nextOrderNumber++).toString(),
            title = cartItems().joinToString(" + ") { it.first.name },
            customer = customerName,
            phone = fullPhone,
            address = customerAddress,
            itemsCount = cartCount(),
            itemsTotal = total,
            deliveryFee = 12.0,
            distanceKm = 2.4,
            status = OrderStatus.New,
            note = "طلب من التطبيق",
            paymentChannel = PaymentChannel.Wallet,
        )
        orders = listOf(order) + orders
        customerOrders = listOf(order) + customerOrders
        applyWalletDelta(customerWallet.id, -grand)
        addLedger(customerWallet.id, order.id, -grand, "دفع طلب #${order.id}")
        cart = emptyMap()
        selectedOrderId = order.id
        navigate(Screen.CustomerOrders)
        notify("تم إنشاء الطلب #${order.id}")
        return true
    }

    fun topUpCustomer(amount: Double) {
        if (amount <= 0) {
            notify("أدخل مبلغًا صحيحًا")
            return
        }
        applyWalletDelta(customerWallet.id, amount)
        addLedger(customerWallet.id, null, amount, "شحن محفظة العميل")
        notify("تم شحن المحفظة بمبلغ ${amount.toInt()} ر.ي")
    }

    // ---------------------------------------------------------------- كتالوج Supabase
    var stores by mutableStateOf<List<StoreRecord>>(emptyList())
        private set
    var catalogFromSupabase by mutableStateOf(false)
        private set

    fun applyCatalog(snapshot: CatalogSnapshot, cache: Boolean = true) {
        stores = snapshot.stores
        snapshot.stores.firstOrNull()?.let { store ->
            storeName = store.name
            storePhone = store.phone
            storeAddress = store.address
            storeHours = store.hours.ifBlank { storeHours }
            storeDescription = store.description
        }
        if (snapshot.menu.isNotEmpty()) {
            menu = snapshot.menu.map { record ->
                MenuItem(
                    id = record.id,
                    name = record.name,
                    price = record.price,
                    category = record.category,
                    description = record.description,
                    available = record.available,
                    imageUri = record.imageUrl,
                )
            }
        }
        catalogFromSupabase = true
        if (cache) CatalogCache.save(snapshot)
    }

    /** استرجاع آخر كتالوج محفوظ للعمل دون إنترنت. */
    fun restoreCatalog() {
        runCatching { CatalogCache.load()?.let { applyCatalog(it, cache = false) } }
    }

    /** تحديث الكتالوج من Supabase مع الإبقاء على النسخة المحفوظة عند الفشل. */
    suspend fun refreshCatalog() {
        runCatching {
            when (val result = SupabaseRepository.fetchCatalog()) {
                is SupaResult.Success -> if (result.value.stores.isNotEmpty()) applyCatalog(result.value)
                is SupaResult.Failure -> Unit
            }
        }
    }

    // ---------------------------------------------------------------- الحسابات والموافقات
    var pendingAccounts by mutableStateOf(emptyList<PendingAccount>())
        private set

    init {
        pendingAccounts = AccountsCache.load()
    }

    private fun persistAccounts() {
        AccountsCache.save(pendingAccounts)
    }

    /** مفتاح موحد للجوال: آخر 9 أرقام فقط بدون مفتاح الدولة. */
    fun phoneKey(raw: String): String = raw.filter { it.isDigit() }.takeLast(9)

    fun registerAccount(
        name: String,
        phone: String,
        selectedRole: UserRole,
        code: String,
        password: String,
        username: String = "",
    ): Boolean {
        val digits = phoneKey(phone)
        if (name.isBlank() || digits.length < 9 || password.length < 6) {
            notify("أدخل الاسم ورقم جوال من 9 أرقام وكلمة مرور من 6 أحرف على الأقل")
            return false
        }
        if (pendingAccounts.any { phoneKey(it.phone) == digits }) {
            notify("هذا الرقم مسجل مسبقًا")
            return false
        }
        pendingAccounts = pendingAccounts + PendingAccount(
            id = "acc-${System.currentTimeMillis()}",
            name = name.trim(),
            phone = digits,
            role = selectedRole,
            password = password,
            username = username.trim(),
        )
        role = selectedRole
        persistAccounts()
        notify("تم إنشاء الحساب، بانتظار موافقة مدير النظام")
        navigate(Screen.Login)
        return true
    }

    fun approveAccount(id: String) {
        pendingAccounts = pendingAccounts.map { if (it.id == id) it.copy(approved = true) else it }
        persistAccounts()
        notify("تم اعتماد الحساب")
    }

    fun rejectAccount(id: String) {
        pendingAccounts = pendingAccounts.filterNot { it.id == id }
        persistAccounts()
        notify("تم رفض الحساب")
    }

    fun setAccountPassword(id: String, newPassword: String) {
        if (newPassword.length < 6) {
            notify("كلمة المرور يجب أن تكون 6 أحرف على الأقل")
            return
        }
        pendingAccounts = pendingAccounts.map { if (it.id == id) it.copy(password = newPassword) else it }
        persistAccounts()
        notify("تم تعيين كلمة مرور جديدة")
    }

    /** حذف كلمة المرور: تُطلب من المستخدم كلمة جديدة عند الحاجة. */
    fun clearAccountPassword(id: String) {
        pendingAccounts = pendingAccounts.map { if (it.id == id) it.copy(password = "") else it }
        persistAccounts()
        notify("تم حذف كلمة المرور")
    }

    fun setAccountActive(id: String, active: Boolean) {
        pendingAccounts = pendingAccounts.map { if (it.id == id) it.copy(active = active) else it }
        persistAccounts()
        notify(if (active) "تم تفعيل الحساب" else "تم إيقاف الحساب")
    }

    fun changeAccountRole(id: String, newRole: UserRole) {
        pendingAccounts = pendingAccounts.map { if (it.id == id) it.copy(role = newRole) else it }
        persistAccounts()
        notify("تم تغيير نوع الحساب")
    }

    fun pendingForCurrentPhone(): PendingAccount? =
        pendingAccounts.firstOrNull { phoneKey(it.phone) == phoneKey(fullPhone) }

    /** تسجيل الدخول الموحد: جوال/اسم مستخدم + كلمة مرور. */
    fun passwordLogin(identifier: String, password: String, remember: Boolean): Boolean {
        val id = identifier.trim()
        val digits = phoneKey(id)

        // مدير النظام
        if ((id == "احمد محسون" || digits == "771421919") && password == "734840710") {
            adminLoggedIn = true
            adminName = "احمد محسون"
            currentUserName = "احمد محسون"
            adminPermissions = AdminPermissions.all.toSet()
            openRoot(Screen.AdminHome)
            if (remember) SessionStore.save(id, "ADMIN")
            notify("مرحبًا بك مدير النظام")
            return true
        }

        // مساعد إداري
        val assistant = assistants.firstOrNull {
            digits.isNotEmpty() && phoneKey(it.phone) == digits
        }
        if (assistant != null) {
            if (assistant.password != password) {
                notify("كلمة المرور غير صحيحة")
                return false
            }
            adminLoggedIn = true
            adminName = assistant.name
            currentUserName = assistant.name
            adminPermissions = assistant.permissions
            openRoot(Screen.AdminHome)
            notify("مرحبًا ${assistant.name}")
            return true
        }

        // بقية الحسابات
        val account = pendingAccounts.firstOrNull { account ->
            (digits.isNotEmpty() && phoneKey(account.phone) == digits) ||
                account.name.trim() == id ||
                (account.username.isNotBlank() && account.username.equals(id, ignoreCase = true))
        } ?: run {
            notify("لا يوجد حساب بهذه البيانات")
            return false
        }
        if (!account.active) {
            notify("الحساب موقوف، تواصل مع الإدارة")
            return false
        }
        if (!account.approved) {
            notify("حسابك بانتظار موافقة مدير النظام")
            return false
        }
        if (account.password.isBlank()) {
            notify("كلمة المرور محذوفة، اطلب من الإدارة تعيين كلمة جديدة")
            return false
        }
        if (account.password != password) {
            notify("كلمة المرور غير صحيحة")
            return false
        }
        currentUserName = account.name
        phone = account.phone
        fullPhone = account.phone
        if (account.role == UserRole.Customer) customerName = account.name
        openHomeFor(account.role)
        if (remember) SessionStore.save(id, account.role.name.uppercase())
        notify("مرحبًا ${account.name}")
        return true
    }

    // ---------------------------------------------------------------- المساعدون
    var assistants by mutableStateOf<List<Assistant>>(emptyList())
        private set

    fun addAssistant(name: String, phone: String, password: String, permissions: Set<String>): Boolean {
        if (name.isBlank() || phone.filter { it.isDigit() }.length < 9 || password.length < 6) {
            notify("أكمل اسم المساعد وجواله وكلمة مروره")
            return false
        }
        assistants = assistants + Assistant(
            id = "asst-${System.currentTimeMillis()}",
            name = name.trim(),
            phone = phone.trim(),
            password = password,
            permissions = permissions,
        )
        notify("تم إضافة المساعد")
        return true
    }

    fun removeAssistant(id: String) {
        assistants = assistants.filterNot { it.id == id }
        notify("تم حذف المساعد")
    }

    fun toggleAssistantPermission(id: String, permission: String) {
        assistants = assistants.map {
            if (it.id == id) {
                it.copy(permissions = if (permission in it.permissions) it.permissions - permission else it.permissions + permission)
            } else it
        }
    }

    // ---------------------------------------------------------------- جلسة Supabase
    var supaSession by mutableStateOf<SupaSession?>(null)
        private set

    fun saveSupaSession(session: SupaSession?) { supaSession = session }

    fun openHomeFor(selectedRole: UserRole) {
        openRoot(
            when (selectedRole) {
                UserRole.Merchant -> Screen.MerchantHome
                UserRole.Courier -> Screen.CourierHome
                UserRole.Customer -> Screen.CustomerHome
            }
        )
        role = selectedRole
    }

    // ---------------------------------------------------------------- صور الحسابات
    var storeImageUri by mutableStateOf<String?>(null)
        private set
    var merchantAvatarUri by mutableStateOf<String?>(null)
        private set
    var courierAvatarUri by mutableStateOf<String?>(null)
        private set
    var customerAvatarUri by mutableStateOf<String?>(null)
        private set

    fun setStoreImage(uri: String) { storeImageUri = uri }
    fun setMerchantAvatar(uri: String) { merchantAvatarUri = uri }
    fun setCourierAvatar(uri: String) { courierAvatarUri = uri }
    fun setCustomerAvatar(uri: String) { customerAvatarUri = uri }

    // ---------------------------------------------------------------- الإدارة
    var adminLoggedIn by mutableStateOf(false)
        private set
    var adminName by mutableStateOf("احمد محسون")
        private set
    var adminPermissions by mutableStateOf(AdminPermissions.all.toSet())
        private set

    fun adminLogout() {
        adminLoggedIn = false
        adminPermissions = AdminPermissions.all.toSet()
        adminName = "احمد محسون"
        SessionStore.clear()
        openRoot(Screen.Login)
        notify("تم خروج مدير النظام")
    }

    fun openAdminRoot() {
        adminLoggedIn = true
        adminName = "احمد محسون"
        adminPermissions = AdminPermissions.all.toSet()
        openRoot(Screen.AdminHome)
    }

    // ---------------------------------------------------------------- التسعيرة والمحتوى والتسويات
    var pricing by mutableStateOf(PricingConfig())
        private set

    fun savePricing(baseFee: Double, perKm: Double, driverRate: Double, storeRate: Double) {
        pricing = PricingConfig(
            baseDeliveryFee = baseFee.coerceAtLeast(0.0),
            perKmFee = perKm.coerceAtLeast(0.0),
            driverCommission = driverRate.coerceIn(0.0, 1.0),
            storeCommission = storeRate.coerceIn(0.0, 0.5),
        )
        commission = CommissionConfig(merchantRate = pricing.storeCommission, driverRate = pricing.driverCommission)
        notify("تم حفظ التسعيرة والعمولات")
    }

    var categories by mutableStateOf(
        listOf(CategoryItem("cat-1", "مطاعم"), CategoryItem("cat-2", "سوبرماركت"), CategoryItem("cat-3", "صيدليات"))
    )
        private set

    fun addCategory(name: String) {
        if (name.isBlank()) return
        categories = categories + CategoryItem("cat-${System.currentTimeMillis()}", name.trim())
        notify("تم إضافة القسم")
    }

    fun removeCategory(id: String) {
        categories = categories.filterNot { it.id == id }
    }

    var banners by mutableStateOf(listOf(BannerItem("ban-1", "عرض الافتتاح")))
        private set

    fun addBanner(title: String, imageUri: String?) {
        if (title.isBlank()) return
        banners = banners + BannerItem("ban-${System.currentTimeMillis()}", title.trim(), imageUri)
        notify("تم إضافة البانر")
    }

    fun removeBanner(id: String) {
        banners = banners.filterNot { it.id == id }
    }

    var coupons by mutableStateOf(listOf(CouponItem("cp-1", "WASEL10", 10.0)))
        private set

    fun addCoupon(code: String, value: Double) {
        if (code.isBlank() || value <= 0) {
            notify("أدخل كود الكوبون وقيمة الخصم")
            return
        }
        coupons = coupons + CouponItem("cp-${System.currentTimeMillis()}", code.trim().uppercase(), value)
        notify("تم إنشاء الكوبون")
    }

    fun toggleCoupon(id: String) {
        coupons = coupons.map { if (it.id == id) it.copy(active = !it.active) else it }
    }

    fun removeCoupon(id: String) {
        coupons = coupons.filterNot { it.id == id }
    }

    /** تصفية عهدة نقدية من مندوب: يسدد جزءًا من رصيده السالب وتستلم المنصة المبلغ. */
    fun settleDriverCustody(amount: Double) {
        if (amount <= 0) {
            notify("أدخل مبلغًا صحيحًا")
            return
        }
        applyWalletDelta(driverWallet.id, amount)
        applyWalletDelta(adminWallet.id, amount)
        addLedger(driverWallet.id, null, amount, "تصفية عهدة نقدية مع الإدارة")
        addLedger(adminWallet.id, null, amount, "استلام عهدة من مندوب")
        notify("تم تسجيل تصفية عهدة ${amount.toInt()} ر.ي")
    }

    /** تحويل مستحقات متجر من محفظة المنصة. */
    fun payoutMerchant(amount: Double) {
        if (amount <= 0 || amount > merchantWallet.balance || amount > adminWallet.balance) {
            notify("المبلغ غير متاح للتحويل")
            return
        }
        applyWalletDelta(merchantWallet.id, -amount)
        applyWalletDelta(adminWallet.id, -amount)
        addLedger(merchantWallet.id, null, -amount, "تحويل مستحقات إلى المتجر")
        addLedger(adminWallet.id, null, -amount, "صرف مستحقات متجر")
        notify("تم تحويل ${amount.toInt()} ر.ي للمتجر")
    }
}
