package com.arrivingnow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.arrivingnow.app.AppViewModel
import com.arrivingnow.app.data.UserRole
import com.arrivingnow.app.data.WalletRole
import com.arrivingnow.app.data.money
import com.arrivingnow.app.navigation.Screen
import com.arrivingnow.app.ui.components.AppIcons
import com.arrivingnow.app.ui.components.AppTopBar
import com.arrivingnow.app.ui.components.AvatarPicker
import com.arrivingnow.app.ui.components.BottomNav
import com.arrivingnow.app.ui.components.EmptyCard
import com.arrivingnow.app.ui.components.GhostButton
import com.arrivingnow.app.ui.components.GlassCard
import com.arrivingnow.app.ui.components.ImagePickerBox
import com.arrivingnow.app.ui.components.InfoRow
import com.arrivingnow.app.ui.components.KpiCard
import com.arrivingnow.app.ui.components.LabeledField
import com.arrivingnow.app.ui.components.ListRow
import com.arrivingnow.app.ui.components.PrimaryButton
import com.arrivingnow.app.ui.components.ScreenColumn
import com.arrivingnow.app.ui.components.SecondaryButton
import com.arrivingnow.app.ui.components.SectionTitle
import com.arrivingnow.app.ui.components.VelvetHeader
import com.arrivingnow.app.ui.theme.AquaAccent
import com.arrivingnow.app.ui.theme.ErrorRed
import com.arrivingnow.app.ui.theme.GlassBorderAqua
import com.arrivingnow.app.ui.theme.Ink
import com.arrivingnow.app.ui.theme.Success
import com.arrivingnow.app.ui.theme.TextSecondary
import com.arrivingnow.app.ui.theme.Velvet
import com.arrivingnow.app.ui.theme.VelvetSheen
import com.arrivingnow.app.ui.theme.WaterMist

@Composable
fun MerchantWalletScreen(vm: AppViewModel) {
    val wallet = vm.merchantWallet
    val methods = vm.paymentMethodsFor("merchant")
    var provider by remember { mutableStateOf("ون كاش (OneCash)") }
    var account by remember { mutableStateOf("") }
    var holder by remember { mutableStateOf(vm.currentUserName.ifBlank { "صاحب المتجر" }) }
    var withdraw by remember { mutableStateOf("") }
    var merchantRate by remember { mutableStateOf((vm.commission.merchantRate * 100).toInt().toString()) }
    var driverRate by remember { mutableStateOf((vm.commission.driverRate * 100).toInt().toString()) }

    ScreenColumn(bottomBar = { BottomNav(UserRole.Merchant, 3) { vm.navigate(it) } }) {
        AppTopBar("المحفظة والعمولة", "الأرباح، التسوية، وطرق الاستلام", onBack = { vm.goBack() }, onNotifications = { vm.navigate(Screen.Notifications) })
        GlassCard {
            Text("رصيد المتجر المتاح", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text("${wallet.balance.money()} ر.ي", style = MaterialTheme.typography.headlineLarge, color = Velvet)
            Spacer(Modifier.height(8.dp))
            Text("العمولة الحالية: ${ (vm.commission.merchantRate * 100).toInt() }% من قيمة المنتجات للمنصة.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        SectionTitle("إعداد عمولة المنصة (أحمد محسون / الإدارة)")
        GlassCard {
            Text("تُحسب العمولة على قيمة المنتجات + عمولة توصيل من المندوب. هذا يطابق نموذج التطبيقات الشبيه (نسبة من الطلب ونسبة/رسوم من التوصيل).", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(10.dp))
            LabeledField("عمولة المتجر %", merchantRate, { merchantRate = it.filter { c -> c.isDigit() } }, placeholder = "15")
            Spacer(Modifier.height(10.dp))
            LabeledField("عمولة المندوب % من التوصيل", driverRate, { driverRate = it.filter { c -> c.isDigit() } }, placeholder = "20")
            Spacer(Modifier.height(10.dp))
            PrimaryButton("حفظ إعدادات العمولة", onClick = {
                vm.setCommission((merchantRate.toDoubleOrNull() ?: 15.0) / 100.0, (driverRate.toDoubleOrNull() ?: 20.0) / 100.0)
            })
        }
        SectionTitle("طرق الاستلام / المحافظ الخارجية")
        methods.forEach { m ->
            GlassCard(padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(WaterMist), contentAlignment = Alignment.Center) {
                        Icon(AppIcons.wallet, null, tint = Velvet)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(m.provider, style = MaterialTheme.typography.titleSmall, color = Ink)
                        Text("${m.accountNumber} · ${m.holderName}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        if (m.isDefault) Text("الافتراضية", style = MaterialTheme.typography.labelSmall, color = Success)
                    }
                    if (!m.isDefault) GhostButton("تعيين", onClick = { vm.setDefaultPaymentMethod(m.id) })
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        GlassCard {
            Text("إضافة محفظة", style = MaterialTheme.typography.titleSmall, color = Ink)
            Spacer(Modifier.height(10.dp))
            LabeledField("المزوّد (OneCash / جوالي / فلوسك / كريمي)", provider, { provider = it }, placeholder = "ون كاش (OneCash)")
            Spacer(Modifier.height(8.dp))
            LabeledField("رقم المحفظة / الحساب", account, { account = it }, placeholder = "777xxxxxx")
            Spacer(Modifier.height(8.dp))
            LabeledField("اسم المالك", holder, { holder = it }, placeholder = "الاسم الكامل")
            Spacer(Modifier.height(10.dp))
            SecondaryButton("إضافة المحفظة", onClick = {
                vm.addPaymentMethod(provider, account, holder, makeDefault = false)
                account = ""
            }, icon = AppIcons.add)
        }
        SectionTitle("سحب الرصيد")
        GlassCard {
            LabeledField("مبلغ السحب (ر.ي)", withdraw, { withdraw = it.filter { c -> c.isDigit() || c == '.' } }, placeholder = "500")
            Spacer(Modifier.height(10.dp))
            PrimaryButton("طلب سحب", onClick = { vm.withdraw(vm.merchantWallet.id, withdraw.toDoubleOrNull() ?: 0.0, "المحفظة الافتراضية"); withdraw = "" })
        }
        SectionTitle("سجل العمليات")
        val entries = vm.ledgerFor(wallet.id)
        if (entries.isEmpty()) EmptyCard("لا توجد عمليات بعد.") else entries.take(8).forEach { e ->
            GlassCard(padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(e.description, style = MaterialTheme.typography.bodyMedium, color = Ink)
                        Text(e.createdAt, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Text((if (e.amount >= 0) "+" else "") + e.amount.money() + " ر.ي", style = MaterialTheme.typography.labelLarge, color = if (e.amount >= 0) Success else ErrorRed)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun MerchantReportsScreen(vm: AppViewModel) {
    val done = vm.orders.filter { it.status == com.arrivingnow.app.data.OrderStatus.Done }
    val total = done.sumOf { it.itemsTotal }
    val commission = done.sumOf { vm.settlementFor(it).adminFromMerchant }
    ScreenColumn(bottomBar = { BottomNav(UserRole.Merchant, 2) { vm.navigate(it) } }) {
        AppTopBar("التقارير", "ملخص أداء المتجر", onBack = { vm.goBack() })
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiCard(done.size.toString(), "طلبات مكتملة", Modifier.weight(1f))
            KpiCard(total.money(), "إجمالي المبيعات", Modifier.weight(1f), highlight = true)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiCard(commission.money(), "عمولة المنصة", Modifier.weight(1f))
            KpiCard((total - commission).money(), "صافي المتجر", Modifier.weight(1f))
        }
        SectionTitle("آخر العمليات")
        GlassCard {
            done.take(5).forEach { o ->
                InfoRow("طلب #${o.id}", "${o.itemsTotal.money()} ر.ي", valueColor = Ink)
            }
            if (done.isEmpty()) Text("لا توجد بيانات بعد.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun MerchantAccountScreen(vm: AppViewModel) {
    ScreenColumn(bottomBar = { BottomNav(UserRole.Merchant, 3) { vm.navigate(it) } }) {
        AppTopBar("الحساب", "إدارة حساب المتجر", onBack = { vm.goBack() })
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarPicker(
                    uriString = vm.merchantAvatarUri,
                    fallback = AppIcons.store,
                    onPicked = { vm.setMerchantAvatar(it) },
                    showButton = false,
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(vm.storeName, style = MaterialTheme.typography.titleMedium, color = Ink)
                    Text(vm.fullPhone.ifBlank { "+967 777 123 456" }, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text("اضغط على الصورة لتغييرها", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }
        SectionTitle("الإعدادات")
        GlassCard(padding = 0.dp) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                ListRow(AppIcons.store, "إعدادات المتجر", subtitle = "الاسم، العنوان، أوقات العمل", onClick = { vm.navigate(Screen.MerchantStore) })
                ListRow(AppIcons.wallet, "المحفظة والعمولة", subtitle = "الأرصدة وطرق الاستلام", onClick = { vm.navigate(Screen.MerchantWallet) })
                ListRow(AppIcons.notifications, "الإشعارات", subtitle = "آخر التحديثات", onClick = { vm.navigate(Screen.Notifications) })
                ListRow(AppIcons.support, "الدعم والمساعدة", subtitle = "تواصل معنا", onClick = { vm.navigate(Screen.Support) })
            }
        }
        Spacer(Modifier.height(16.dp))
        SecondaryButton("تسجيل الخروج", onClick = { vm.logout() }, icon = AppIcons.logout)
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun MenuItemFormScreen(vm: AppViewModel, itemId: String?) {
    val existing = itemId?.let { id -> vm.menu.firstOrNull { it.id == id } }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var price by remember { mutableStateOf(existing?.price?.toString() ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var imageUri by remember { mutableStateOf(existing?.imageUri) }

    ScreenColumn {
        AppTopBar(
            title = if (existing == null) "إضافة صنف" else "تعديل صنف",
            subtitle = "بيانات الصنف والسعر",
            onBack = { vm.goBack() },
        )
        ImagePickerBox(
            uriString = imageUri,
            onPicked = { imageUri = it },
            modifier = Modifier.fillMaxWidth().height(130.dp),
            label = "إضافة صورة الصنف",
        )
        Spacer(Modifier.height(12.dp))
        GlassCard {
            LabeledField("اسم الصنف", name, { name = it }, placeholder = "برجر مزدوج")
            Spacer(Modifier.height(10.dp))
            LabeledField(
                "السعر (ر.ي)",
                price,
                { price = it.filter { c -> c.isDigit() || c == '.' } },
                placeholder = "42",
                keyboardType = KeyboardType.Number,
            )
            Spacer(Modifier.height(10.dp))
            LabeledField("القسم", category, { category = it }, placeholder = "وجبات رئيسية")
            Spacer(Modifier.height(10.dp))
            LabeledField("الوصف", description, { description = it }, placeholder = "المكونات والتفاصيل", singleLine = false)
        }
        Spacer(Modifier.height(14.dp))
        PrimaryButton("حفظ الصنف", onClick = {
            val ok = vm.saveMenuItem(itemId, name, price.toDoubleOrNull() ?: 0.0, category, description, imageUri)
            if (ok) vm.goBack()
        })
        if (existing != null) {
            Spacer(Modifier.height(8.dp))
            GhostButton("حذف الصنف", icon = AppIcons.delete, onClick = {
                vm.deleteMenuItem(existing.id)
                vm.goBack()
            })
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun MerchantStoreScreen(vm: AppViewModel) {
    var name by remember { mutableStateOf(vm.storeName) }
    var address by remember { mutableStateOf("صنعاء - شارع حدة") }
    var hours by remember { mutableStateOf("9:00 ص - 12:00 م") }
    ScreenColumn {
        AppTopBar("إعدادات المتجر", "معلومات النشاط", onBack = { vm.goBack() })
        ImagePickerBox(
            uriString = vm.storeImageUri,
            onPicked = { vm.setStoreImage(it) },
            modifier = Modifier.fillMaxWidth().height(150.dp),
            label = "إضافة صورة المتجر",
        )
        Spacer(Modifier.height(12.dp))
        GlassCard {
            LabeledField("اسم المتجر", name, { name = it })
            Spacer(Modifier.height(10.dp))
            LabeledField("العنوان", address, { address = it })
            Spacer(Modifier.height(10.dp))
            LabeledField("أوقات العمل", hours, { hours = it })
            Spacer(Modifier.height(14.dp))
            PrimaryButton("حفظ التغييرات", onClick = { vm.notify("تم حفظ إعدادات المتجر") })
        }
        Spacer(Modifier.height(18.dp))
    }
}
