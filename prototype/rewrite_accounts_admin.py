p = r"E:\arriving_now\android\app\src\main\java\com\arrivingnow\app\AppViewModel.kt"
s = open(p, encoding='utf-8').read()
marker = "    // ---------------------------------------------------------------- الحسابات والموافقات"
idx = s.find(marker)
assert idx != -1
new = r'''    // ---------------------------------------------------------------- الحسابات والموافقات
    var pendingAccounts by mutableStateOf(
        listOf(
            PendingAccount("acc-2", "خالد العتيبي", "+967 777 123 456", UserRole.Merchant, approved = true, password = "123456", email = "merchant@arrivingnow.app"),
            PendingAccount("acc-3", "عبدالله السالم", "+967 770 555 222", UserRole.Courier, approved = true, password = "123456", email = "courier@arrivingnow.app"),
            PendingAccount("acc-4", "محمد العتيبي", "+967 777 000 111", UserRole.Customer, approved = true, password = "123456", email = "customer@arrivingnow.app"),
            PendingAccount("acc-1", "سارة الحربي", "+967 770 334 119", UserRole.Courier),
        )
    )
        private set

    fun registerAccount(
        name: String,
        phone: String,
        selectedRole: UserRole,
        code: String,
        password: String,
        email: String = "",
    ): Boolean {
        val digits = phone.filter { it.isDigit() }
        if (name.isBlank() || digits.length < 9 || password.length < 6) {
            notify("أدخل الاسم ورقم الجوال وكلمة مرور من 6 أحرف على الأقل")
            return false
        }
        val full = "$code $digits"
        if (pendingAccounts.any { it.phone == full }) {
            notify("هذا الرقم مسجل مسبقًا")
            return false
        }
        pendingAccounts = pendingAccounts + PendingAccount(
            id = "acc-${System.currentTimeMillis()}",
            name = name.trim(),
            phone = full,
            role = selectedRole,
            password = password,
            email = email.trim(),
        )
        role = selectedRole
        notify("تم إنشاء الحساب، بانتظار موافقة مدير النظام")
        navigate(Screen.Login)
        return true
    }

    fun approveAccount(id: String) {
        pendingAccounts = pendingAccounts.map { if (it.id == id) it.copy(approved = true) else it }
        notify("تم اعتماد الحساب")
    }

    fun rejectAccount(id: String) {
        pendingAccounts = pendingAccounts.filterNot { it.id == id }
        notify("تم رفض الحساب")
    }

    fun setAccountPassword(id: String, newPassword: String) {
        if (newPassword.length < 6) {
            notify("كلمة المرور يجب أن تكون 6 أحرف على الأقل")
            return
        }
        pendingAccounts = pendingAccounts.map { if (it.id == id) it.copy(password = newPassword) else it }
        notify("تم تعيين كلمة مرور جديدة")
    }

    /** حذف كلمة المرور: تُطلب من المستخدم كلمة جديدة عند الحاجة. */
    fun clearAccountPassword(id: String) {
        pendingAccounts = pendingAccounts.map { if (it.id == id) it.copy(password = "") else it }
        notify("تم حذف كلمة المرور")
    }

    fun setAccountActive(id: String, active: Boolean) {
        pendingAccounts = pendingAccounts.map { if (it.id == id) it.copy(active = active) else it }
        notify(if (active) "تم تفعيل الحساب" else "تم إيقاف الحساب")
    }

    fun changeAccountRole(id: String, newRole: UserRole) {
        pendingAccounts = pendingAccounts.map { if (it.id == id) it.copy(role = newRole) else it }
        notify("تم تغيير نوع الحساب")
    }

    fun pendingForCurrentPhone(): PendingAccount? =
        pendingAccounts.firstOrNull { it.phone == fullPhone }

    /** تسجيل الدخول الموحد: جوال/اسم مستخدم + كلمة مرور. */
    fun passwordLogin(identifier: String, password: String, remember: Boolean): Boolean {
        val id = identifier.trim()
        val digits = id.filter { it.isDigit() }

        // مدير النظام
        if ((id == "احمد محسون" || digits == "771421919") && password == "734840710") {
            adminLoggedIn = true
            adminName = "احمد محسون"
            adminPermissions = AdminPermissions.all.toSet()
            openRoot(Screen.AdminHome)
            if (remember) SessionStore.save(id, "ADMIN")
            notify("مرحبًا بك مدير النظام")
            return true
        }

        // مساعد إداري
        val assistant = assistants.firstOrNull {
            digits.isNotEmpty() && it.phone.filter { c -> c.isDigit() } == digits
        }
        if (assistant != null) {
            if (assistant.password != password) {
                notify("كلمة المرور غير صحيحة")
                return false
            }
            adminLoggedIn = true
            adminName = assistant.name
            adminPermissions = assistant.permissions
            openRoot(Screen.AdminHome)
            notify("مرحبًا ${assistant.name}")
            return true
        }

        // بقية الحسابات
        val account = pendingAccounts.firstOrNull { account ->
            (digits.isNotEmpty() && account.phone.filter { it.isDigit() } == digits) ||
                account.name.trim() == id ||
                (account.email.isNotBlank() && account.email.equals(id, ignoreCase = true))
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
'''
s = s[:idx] + new
open(p, 'w', encoding='utf-8').write(s)
print('ok')
