package com.arrivingnow.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.arrivingnow.app.AppViewModel
import com.arrivingnow.app.data.AdminPermissions
import com.arrivingnow.app.data.CategoryItem
import com.arrivingnow.app.data.UserRole
import com.arrivingnow.app.data.money
import com.arrivingnow.app.navigation.Screen
import com.arrivingnow.app.ui.components.AppIcons
import com.arrivingnow.app.ui.components.AppTopBar
import com.arrivingnow.app.ui.components.FilterTabs
import com.arrivingnow.app.ui.components.GhostButton
import com.arrivingnow.app.ui.components.GlassCard
import com.arrivingnow.app.ui.components.ImagePickerBox
import com.arrivingnow.app.ui.components.InfoRow
import com.arrivingnow.app.ui.components.KpiCard
import com.arrivingnow.app.ui.components.LabeledField
import com.arrivingnow.app.ui.components.ListRow
import com.arrivingnow.app.ui.components.OrderCard
import com.arrivingnow.app.ui.components.PrimaryButton
import com.arrivingnow.app.ui.components.RouteMap
import com.arrivingnow.app.ui.components.ScreenColumn
import com.arrivingnow.app.ui.components.SecondaryButton
import com.arrivingnow.app.ui.components.SectionTitle
import com.arrivingnow.app.ui.theme.ErrorRed
import com.arrivingnow.app.ui.theme.Ink
import com.arrivingnow.app.ui.theme.Success
import com.arrivingnow.app.ui.theme.TextSecondary
import com.arrivingnow.app.ui.theme.Velvet
import com.arrivingnow.app.ui.theme.Warning
import com.arrivingnow.app.ui.theme.WaterMist
import kotlinx.coroutines.launch

/** لوحة إدارة شاملة بتبويبات حسب صلاحيات مدير النظام أو المساعد. */
@Composable
fun AdminHomeScreen(vm: AppViewModel) {
    val availableTabs = AdminPermissions.all.filter { it in vm.adminPermissions }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tab = availableTabs.getOrElse(selectedTab) { AdminPermissions.OVERVIEW }

    ScreenColumn {
        AppTopBar(
            title = "الإدارة",
            subtitle = "${vm.adminName} · مدير النظام",
            onBack = { vm.adminLogout() },
            onNotifications = { vm.navigate(Screen.Notifications) },
        )
        FilterTabs(availableTabs.map { AdminPermissions.label(it) }, selectedTab, onSelect = { selectedTab = it })
        Spacer(Modifier.height(12.dp))
        when (tab) {
            AdminPermissions.OVERVIEW -> AdminOverviewTab(vm)
            AdminPermissions.USERS -> AdminUsersTab(vm)
            AdminPermissions.ASSISTANTS -> AdminAssistantsTab(vm)
            AdminPermissions.FINANCIALS -> AdminFinancialsTab(vm)
            AdminPermissions.PRICING -> AdminPricingTab(vm)
            AdminPermissions.CONTENT -> AdminContentTab(vm)
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun AdminOverviewTab(vm: AppViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<String?>(null) }
    var checking by remember { mutableStateOf(false) }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        KpiCard(vm.orders.size.toString(), "الطلبات", Modifier.weight(1f), highlight = true, tag = "حالي")
        KpiCard(vm.opportunities.size.toString(), "عروض التوصيل", Modifier.weight(1f), highlight = true)
        KpiCard(vm.adminWallet.balance.money(), "محفظة المنصة", Modifier.weight(1f), highlight = true, tag = "ر.ي")
    }
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        KpiCard(vm.merchantWallet.balance.money(), "محفظة المتجر", Modifier.weight(1f))
        KpiCard(vm.driverWallet.balance.money(), "محفظة المندوب", Modifier.weight(1f))
        KpiCard(vm.customerWallet.balance.money(), "محفظة العميل", Modifier.weight(1f))
    }

    SectionTitle("الخريطة الحية")
    RouteMap(height = 200.dp, caption = "مواقع تجريبية · Realtime لاحقًا")
    GlassCard {
        InfoRow("الطلبات النشطة", vm.orders.count { it.status.name != "Done" }.toString())
        InfoRow("المناديب المتصلون", vm.opportunities.size.toString())
        InfoRow("المتاجر المفتوحة", "1")
    }

    SectionTitle("الطلبات الجارية", actionLabel = "عرض الكل") { vm.navigate(Screen.MerchantOrders) }
    vm.orders.take(3).forEach { order ->
        OrderCard(order = order, onClick = { vm.selectOrder(order.id) })
        Spacer(Modifier.height(10.dp))
    }

    SectionTitle("قاعدة البيانات")
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(AppIcons.store, null, tint = Velvet, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Supabase · PostgreSQL", style = MaterialTheme.typography.titleSmall, color = Ink)
            Spacer(Modifier.weight(1f))
            Text(if (status == null) "غير مختبر" else "مختبر", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        Spacer(Modifier.height(6.dp))
        InfoRow("المشروع", "fndyygmbwutomxxnbjly")
        InfoRow("المفتاح", "publishable · عام", valueColor = Success)
        if (status != null) {
            Spacer(Modifier.height(4.dp))
            Text(status!!, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Spacer(Modifier.height(8.dp))
        GhostButton(
            if (checking) "جارٍ الاختبار…" else "اختبار الاتصال",
            icon = AppIcons.refresh,
            onClick = {
                checking = true
                scope.launch {
                    status = when (val result = com.arrivingnow.app.data.SupabaseClient.authSettings()) {
                        is com.arrivingnow.app.data.SupaResult.Success -> {
                            val external = result.value.optJSONObject("external")
                            val email = external?.optBoolean("email") == true
                            val phone = external?.optBoolean("phone") == true
                            "متصل ✓ · تسجيل بالبريد: ${if (email) "مفعّل" else "متوقف"} · بالهاتف: ${if (phone) "مفعّل" else "متوقف"}"
                        }
                        is com.arrivingnow.app.data.SupaResult.Failure -> "تعذر الاتصال: ${result.message}"
                    }
                    checking = false
                }
            },
        )
        Spacer(Modifier.height(6.dp))
        GhostButton("فتح لوحة Supabase", icon = AppIcons.card, onClick = {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://supabase.com/dashboard/project/fndyygmbwutomxxnbjly"))
            )
        })
    }
}

@Composable
private fun AdminUsersTab(vm: AppViewModel) {
    var editingId by remember { mutableStateOf<String?>(null) }
    var newPassword by remember { mutableStateOf("") }

    SectionTitle("المستخدمون والوثائق")
    vm.pendingAccounts.forEach { account ->
        GlassCard(padding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(WaterMist),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        when (account.role) {
                            UserRole.Merchant -> AppIcons.store
                            UserRole.Courier -> AppIcons.scooter
                            UserRole.Customer -> AppIcons.person
                        },
                        null,
                        tint = Velvet,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(account.name, style = MaterialTheme.typography.titleSmall, color = Ink)
                    Text("${account.phone} · ${account.role.label}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text(
                        (if (account.approved) "معتمد" else "بانتظار الموافقة") + " · " + (if (account.active) "نشط" else "موقوف"),
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            !account.active -> ErrorRed
                            account.approved -> Success
                            else -> Warning
                        },
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (!account.approved) GhostButton("اعتماد", icon = AppIcons.check, onClick = { vm.approveAccount(account.id) })
                GhostButton(if (account.active) "إيقاف" else "تفعيل", icon = AppIcons.person, onClick = { vm.setAccountActive(account.id, !account.active) })
                GhostButton("تغيير النوع", icon = AppIcons.refresh, onClick = {
                    val next = when (account.role) {
                        UserRole.Customer -> UserRole.Merchant
                        UserRole.Merchant -> UserRole.Courier
                        UserRole.Courier -> UserRole.Customer
                    }
                    vm.changeAccountRole(account.id, next)
                })
                GhostButton("كلمة المرور", icon = AppIcons.lock, onClick = {
                    editingId = if (editingId == account.id) null else account.id
                    newPassword = ""
                })
            }
            if (editingId == account.id) {
                Spacer(Modifier.height(8.dp))
                LabeledField("كلمة مرور جديدة", newPassword, { newPassword = it }, password = true)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GhostButton("تعيين", icon = AppIcons.check, onClick = {
                        vm.setAccountPassword(account.id, newPassword)
                        editingId = null
                    })
                    GhostButton("حذف كلمة المرور", icon = AppIcons.delete, onClick = {
                        vm.clearAccountPassword(account.id)
                        editingId = null
                    })
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun AdminAssistantsTab(vm: AppViewModel) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var permissions by remember { mutableStateOf(setOf<String>()) }

    SectionTitle("إضافة مساعد")
    GlassCard {
        LabeledField("اسم المساعد", name, { name = it })
        Spacer(Modifier.height(8.dp))
        LabeledField("رقم الجوال", phone, { phone = it.filter { c -> c.isDigit() || c == '+' || c == ' ' } })
        Spacer(Modifier.height(8.dp))
        LabeledField("كلمة المرور", password, { password = it }, password = true)
        Spacer(Modifier.height(10.dp))
        Text("الصلاحيات", style = MaterialTheme.typography.labelMedium, color = Ink)
        AdminPermissions.all.forEach { permission ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = permission in permissions,
                    onCheckedChange = { checked ->
                        permissions = if (checked) permissions + permission else permissions - permission
                    },
                    colors = CheckboxDefaults.colors(checkedColor = Velvet),
                )
                Text(AdminPermissions.label(permission), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
        Spacer(Modifier.height(10.dp))
        PrimaryButton("حفظ المساعد", onClick = {
            if (vm.addAssistant(name, phone, password, permissions)) {
                name = ""
                phone = ""
                password = ""
                permissions = emptySet()
            }
        })
    }

    SectionTitle("المساعدون الحاليون")
    if (vm.assistants.isEmpty()) {
        GlassCard { Text("لا يوجد مساعدون بعد.", style = MaterialTheme.typography.bodySmall, color = TextSecondary) }
    } else {
        vm.assistants.forEach { assistant ->
            GlassCard(padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(assistant.name, style = MaterialTheme.typography.titleSmall, color = Ink)
                        Text(assistant.phone, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text(
                            assistant.permissions.joinToString(" · ") { AdminPermissions.label(it) }.ifBlank { "بدون صلاحيات" },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                    GhostButton("حذف", icon = AppIcons.delete, onClick = { vm.removeAssistant(assistant.id) })
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun AdminFinancialsTab(vm: AppViewModel) {
    var custody by remember { mutableStateOf("") }
    var payout by remember { mutableStateOf("") }

    SectionTitle("المحافظ")
    GlassCard(padding = 12.dp) {
        listOf(
            "المنصة" to vm.adminWallet,
            "المتجر" to vm.merchantWallet,
            "المندوب" to vm.driverWallet,
            "العميل" to vm.customerWallet,
        ).forEach { (label, wallet) ->
            InfoRow(label, "${wallet.balance.money()} ر.ي", valueColor = if (wallet.balance < 0) ErrorRed else Ink)
        }
    }

    SectionTitle("تصفية عهدة المندوب")
    GlassCard {
        Text(
            "المندوب يسدد العهدة النقدية للإدارة. يُضاف المبلغ لمحفظته ويُستلم في محفظة المنصة.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
        )
        Spacer(Modifier.height(10.dp))
        LabeledField("المبلغ (ر.ي)", custody, { custody = it.filter { c -> c.isDigit() || c == '.' } }, placeholder = "1000")
        Spacer(Modifier.height(10.dp))
        PrimaryButton("تصفية العهدة", onClick = {
            vm.settleDriverCustody(custody.toDoubleOrNull() ?: 0.0)
            custody = ""
        })
    }

    SectionTitle("تحويل مستحقات متجر")
    GlassCard {
        InfoRow("رصيد المتجر", "${vm.merchantWallet.balance.money()} ر.ي")
        Spacer(Modifier.height(8.dp))
        LabeledField("المبلغ (ر.ي)", payout, { payout = it.filter { c -> c.isDigit() || c == '.' } }, placeholder = "500")
        Spacer(Modifier.height(10.dp))
        PrimaryButton("تحويل المستحقات", onClick = {
            vm.payoutMerchant(payout.toDoubleOrNull() ?: 0.0)
            payout = ""
        })
    }

    SectionTitle("آخر القيود المالية")
    vm.ledger.take(8).forEach { entry ->
        GlassCard(padding = 10.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(entry.description, style = MaterialTheme.typography.bodySmall, color = Ink)
                    Text(entry.createdAt, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                Text(
                    (if (entry.amount >= 0) "+" else "") + entry.amount.money() + " ر.ي",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (entry.amount >= 0) Success else ErrorRed,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun AdminPricingTab(vm: AppViewModel) {
    var baseFee by remember { mutableStateOf(vm.pricing.baseDeliveryFee.toInt().toString()) }
    var perKm by remember { mutableStateOf(vm.pricing.perKmFee.toInt().toString()) }
    var driverRate by remember { mutableStateOf((vm.pricing.driverCommission * 100).toInt().toString()) }
    var storeRate by remember { mutableStateOf((vm.pricing.storeCommission * 100).toInt().toString()) }

    SectionTitle("التسعيرة والعمولات")
    GlassCard {
        LabeledField("سعر فتح العداد (أول كم)", baseFee, { baseFee = it.filter { c -> c.isDigit() } }, placeholder = "500")
        Spacer(Modifier.height(8.dp))
        LabeledField("سعر الكيلومتر الإضافي", perKm, { perKm = it.filter { c -> c.isDigit() } }, placeholder = "200")
        Spacer(Modifier.height(8.dp))
        LabeledField("نسبة المندوب من التوصيل %", driverRate, { driverRate = it.filter { c -> c.isDigit() } }, placeholder = "80")
        Spacer(Modifier.height(8.dp))
        LabeledField("نسبة التطبيق من المتجر %", storeRate, { storeRate = it.filter { c -> c.isDigit() } }, placeholder = "10")
        Spacer(Modifier.height(12.dp))
        PrimaryButton("حفظ الإعدادات المالية", onClick = {
            vm.savePricing(
                (baseFee.toDoubleOrNull() ?: 500.0),
                (perKm.toDoubleOrNull() ?: 200.0),
                ((driverRate.toDoubleOrNull() ?: 80.0) / 100.0),
                ((storeRate.toDoubleOrNull() ?: 10.0) / 100.0),
            )
        })
    }
    Spacer(Modifier.height(10.dp))
    GlassCard {
        InfoRow("فتح العداد", "${vm.pricing.baseDeliveryFee.money()} ر.ي")
        InfoRow("الكيلومتر", "${vm.pricing.perKmFee.money()} ر.ي")
        InfoRow("عمولة المندوب", "${(vm.pricing.driverCommission * 100).toInt()}%")
        InfoRow("عمولة المتجر", "${(vm.pricing.storeCommission * 100).toInt()}%")
    }
}

@Composable
private fun AdminContentTab(vm: AppViewModel) {
    var category by remember { mutableStateOf("") }
    var bannerTitle by remember { mutableStateOf("") }
    var bannerImage by remember { mutableStateOf<String?>(null) }
    var couponCode by remember { mutableStateOf("") }
    var couponValue by remember { mutableStateOf("") }

    SectionTitle("الأقسام")
    GlassCard {
        vm.categories.forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.name, style = MaterialTheme.typography.bodyMedium, color = Ink, modifier = Modifier.weight(1f))
                GhostButton("حذف", icon = AppIcons.delete, onClick = { vm.removeCategory(item.id) })
            }
        }
        Spacer(Modifier.height(8.dp))
        LabeledField("قسم جديد", category, { category = it }, placeholder = "مثال: صيدليات")
        Spacer(Modifier.height(8.dp))
        SecondaryButton("إضافة القسم", icon = AppIcons.add, onClick = {
            vm.addCategory(category)
            category = ""
        })
    }

    SectionTitle("البانرات الإعلانية")
    GlassCard {
        vm.banners.forEach { banner ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(banner.title, style = MaterialTheme.typography.bodyMedium, color = Ink, modifier = Modifier.weight(1f))
                GhostButton("حذف", icon = AppIcons.delete, onClick = { vm.removeBanner(banner.id) })
            }
        }
        Spacer(Modifier.height(8.dp))
        ImagePickerBox(
            uriString = bannerImage,
            onPicked = { bannerImage = it },
            modifier = Modifier.fillMaxWidth().height(110.dp),
            label = "صورة البانر",
            shape = RoundedCornerShape(14.dp),
        )
        Spacer(Modifier.height(8.dp))
        LabeledField("عنوان البانر", bannerTitle, { bannerTitle = it }, placeholder = "عرض نهاية الأسبوع")
        Spacer(Modifier.height(8.dp))
        SecondaryButton("إضافة البانر", icon = AppIcons.add, onClick = {
            vm.addBanner(bannerTitle, bannerImage)
            bannerTitle = ""
            bannerImage = null
        })
    }

    SectionTitle("كوبونات الخصم")
    GlassCard {
        vm.coupons.forEach { coupon ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${coupon.code} · ${coupon.value}%", style = MaterialTheme.typography.bodyMedium, color = Ink, modifier = Modifier.weight(1f))
                GhostButton(if (coupon.active) "إيقاف" else "تفعيل", icon = AppIcons.refresh, onClick = { vm.toggleCoupon(coupon.id) })
                Spacer(Modifier.width(6.dp))
                GhostButton("حذف", icon = AppIcons.delete, onClick = { vm.removeCoupon(coupon.id) })
            }
        }
        Spacer(Modifier.height(8.dp))
        LabeledField("كود الكوبون", couponCode, { couponCode = it }, placeholder = "WASEL20")
        Spacer(Modifier.height(8.dp))
        LabeledField("نسبة الخصم %", couponValue, { couponValue = it.filter { c -> c.isDigit() || c == '.' } }, placeholder = "20")
        Spacer(Modifier.height(8.dp))
        SecondaryButton("إنشاء الكوبون", icon = AppIcons.add, onClick = {
            vm.addCoupon(couponCode, couponValue.toDoubleOrNull() ?: 0.0)
            couponCode = ""
            couponValue = ""
        })
    }
}
