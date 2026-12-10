p = r'E:\arriving_now\android\app\src\main\java\com\arrivingnow\app\AppViewModel.kt'
s = open(p, encoding='utf-8', errors='replace').read()
old = """    // ---------------------------------------------------------------- �?�?���?�?�?�?
    var orders by mutableStateOf(DemoData.orders)
        private set"""
new = """    // ---------------------------------------------------------------- الطلبات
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
    }"""
if old not in s:
    print('NOT FOUND')
    # try to locate
    idx = s.find('var orders by mutableStateOf')
    print('idx', idx)
    raise SystemExit(1)
open(p,'w',encoding='utf-8').write(s.replace(old, new))
print('ok')
