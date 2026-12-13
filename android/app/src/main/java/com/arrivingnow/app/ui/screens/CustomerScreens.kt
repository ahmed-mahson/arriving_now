package com.arrivingnow.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.arrivingnow.app.AppViewModel
import com.arrivingnow.app.data.UserRole
import com.arrivingnow.app.data.money
import com.arrivingnow.app.navigation.Screen
import com.arrivingnow.app.ui.components.AppIcons
import com.arrivingnow.app.ui.components.AppTopBar
import com.arrivingnow.app.ui.components.AvatarPicker
import com.arrivingnow.app.ui.components.BottomNav
import com.arrivingnow.app.ui.components.EmptyCard
import com.arrivingnow.app.ui.components.FilterTabs
import com.arrivingnow.app.ui.components.GhostButton
import com.arrivingnow.app.ui.components.GlassCard
import com.arrivingnow.app.ui.components.InfoRow
import com.arrivingnow.app.ui.components.LabeledField
import com.arrivingnow.app.ui.components.ListRow
import com.arrivingnow.app.ui.components.OrderCard
import com.arrivingnow.app.ui.components.PrimaryButton
import com.arrivingnow.app.ui.components.ScreenColumn
import com.arrivingnow.app.ui.components.SectionTitle
import com.arrivingnow.app.ui.components.UriImage
import com.arrivingnow.app.ui.components.VelvetHeader
import com.arrivingnow.app.ui.theme.AquaAccent
import com.arrivingnow.app.ui.theme.ErrorRed
import com.arrivingnow.app.ui.theme.Ink
import com.arrivingnow.app.ui.theme.Success
import com.arrivingnow.app.ui.theme.TextSecondary
import com.arrivingnow.app.ui.theme.Velvet
import com.arrivingnow.app.ui.theme.WaterMist

@Composable
fun CustomerHomeScreen(vm: AppViewModel) {
    var categoryIndex by remember { mutableIntStateOf(0) }
    val categories = listOf("الكل", "وجبات رئيسية", "بيتزا", "مشروبات")
    val items = if (categoryIndex == 0) vm.menu else vm.menu.filter { it.category == categories[categoryIndex] }

    ScreenColumn(bottomBar = { BottomNav(UserRole.Customer, 0) { vm.navigate(it) } }) {
        VelvetHeader {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarPicker(
                    uriString = vm.customerAvatarUri,
                    fallback = AppIcons.person,
                    onPicked = { vm.setCustomerAvatar(it) },
                    showButton = false,
                    size = 46.dp,
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("مرحبًا، ${vm.customerName}", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text("اطلب من مطاعمك المفضلة", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.75f))
                }
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))
                        .clickable { vm.navigate(Screen.Notifications) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(AppIcons.notifications, null, tint = Color.White)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("المحفظة ", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.75f))
                Text(
                    "${vm.customerWallet.balance.money()} ر.ي",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                )
            }
        }

        SectionTitle("ابحث عن وجبتك")
        FilterTabs(categories, categoryIndex, onSelect = { categoryIndex = it })
        Spacer(Modifier.height(8.dp))

        GlassCard(padding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                UriImage(
                    uriString = vm.storeImageUri,
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(WaterMist),
                    fallback = { Icon(AppIcons.restaurant, null, tint = Velvet) },
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(vm.storeName, style = MaterialTheme.typography.titleSmall, color = Ink)
                    Text(
                        listOf(vm.storeHours, vm.storeAddress).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "مفتوح الآن" },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }

        SectionTitle("القائمة")
        items.forEach { item ->
            GlassCard(padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    UriImage(
                        uriString = item.imageUri,
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(WaterMist),
                        fallback = { Icon(AppIcons.restaurant, null, tint = Velvet) },
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.titleSmall, color = Ink)
                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("${item.price.money()} ر.ي", style = MaterialTheme.typography.labelMedium, color = Velvet)
                    }
                    GhostButton("إضافة", icon = AppIcons.add, onClick = { vm.addToCart(item) })
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        if (vm.cartCount() > 0) {
            SectionTitle("السلة")
            GlassCard {
                LabeledField(
                    "عنوان التوصيل",
                    vm.customerAddress,
                    { vm.updateCustomerAddress(it) },
                    placeholder = "الحي، الشارع، أقرب معلم",
                    singleLine = false,
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${vm.cartCount()} أصناف · ${vm.cartTotal().money()} ر.ي", style = MaterialTheme.typography.titleSmall, color = Ink)
                        Text("+ 12 ر.ي توصيل", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    GhostButton("إتمام الطلب", icon = AppIcons.check, onClick = { vm.checkoutCustomer() })
                }
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun CustomerOrdersScreen(vm: AppViewModel) {
    ScreenColumn(bottomBar = { BottomNav(UserRole.Customer, 1) { vm.navigate(it) } }) {
        AppTopBar(
            title = "طلباتي",
            subtitle = "تابع طلباتك الحالية والسابقة",
            onBack = { vm.goBack() },
            onNotifications = { vm.navigate(Screen.Notifications) },
        )
        if (vm.customerOrders.isEmpty()) {
            EmptyCard("لا توجد طلبات بعد. ابدأ من الرئيسية.")
        } else {
            vm.customerOrders.forEach { order ->
                OrderCard(order = order, onClick = { vm.openTracking(order.id) })
                Spacer(Modifier.height(10.dp))
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun CustomerWalletScreen(vm: AppViewModel) {
    val wallet = vm.customerWallet
    val methods = vm.paymentMethodsFor("customer")
    var topup by remember { mutableStateOf("") }
    var provider by remember { mutableStateOf("ون كاش (OneCash)") }
    var account by remember { mutableStateOf("") }
    var holder by remember { mutableStateOf("محمد العتيبي") }

    ScreenColumn(bottomBar = { BottomNav(UserRole.Customer, 2) { vm.navigate(it) } }) {
        AppTopBar("المحفظة", "رصيدك وطرق الدفع", onBack = { vm.goBack() })
        GlassCard {
            Text("رصيد المحفظة", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text("${wallet.balance.money()} ر.ي", style = MaterialTheme.typography.headlineLarge, color = Velvet)
            Spacer(Modifier.height(8.dp))
            LabeledField("مبلغ الشحن (ر.ي)", topup, { topup = it.filter { c -> c.isDigit() || c == '.' } }, placeholder = "500")
            Spacer(Modifier.height(10.dp))
            PrimaryButton("شحن الرصيد", onClick = {
                vm.topUpCustomer(topup.toDoubleOrNull() ?: 0.0)
                topup = ""
            })
        }

        SectionTitle("طرق الدفع")
        methods.forEach { m ->
            GlassCard(padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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
            Text("إضافة طريقة دفع", style = MaterialTheme.typography.titleSmall, color = Ink)
            Spacer(Modifier.height(8.dp))
            LabeledField("المزوّد", provider, { provider = it })
            Spacer(Modifier.height(8.dp))
            LabeledField("رقم المحفظة", account, { account = it })
            Spacer(Modifier.height(8.dp))
            LabeledField("اسم المالك", holder, { holder = it })
            Spacer(Modifier.height(10.dp))
            GhostButton("إضافة المحفظة", icon = AppIcons.add, onClick = {
                vm.addPaymentMethod(provider, account, holder, makeDefault = false)
                account = ""
            })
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
                    Text(
                        (if (e.amount >= 0) "+" else "") + e.amount.money() + " ر.ي",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (e.amount >= 0) Success else ErrorRed,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun CustomerAccountScreen(vm: AppViewModel) {
    ScreenColumn(bottomBar = { BottomNav(UserRole.Customer, 3) { vm.navigate(it) } }) {
        AppTopBar("الحساب", "بياناتك وعناوينك", onBack = { vm.goBack() })
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarPicker(
                    uriString = vm.customerAvatarUri,
                    fallback = AppIcons.person,
                    onPicked = { vm.setCustomerAvatar(it) },
                    showButton = false,
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(vm.customerName, style = MaterialTheme.typography.titleMedium, color = Ink)
                    Text(vm.fullPhone, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text("اضغط على الصورة لتغييرها", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }
        SectionTitle("عناويني")
        GlassCard(padding = 0.dp) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                ListRow(AppIcons.location, "المنزل", subtitle = "حي النرجس، مبنى 14، الدور 2", trailing = "افتراضي")
                ListRow(AppIcons.location, "العمل", subtitle = "شارع الأمير سلطان، عمارة 7")
            }
        }
        SectionTitle("الإعدادات")
        GlassCard(padding = 0.dp) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                ListRow(AppIcons.wallet, "المحفظة", subtitle = "الرصيد وطرق الدفع", onClick = { vm.navigate(Screen.CustomerWallet) })
                ListRow(AppIcons.notifications, "الإشعارات", onClick = { vm.navigate(Screen.Notifications) })
                ListRow(AppIcons.support, "الدعم والمساعدة", onClick = { vm.navigate(Screen.Support) })
            }
        }
        Spacer(Modifier.height(16.dp))
        GhostButton("تسجيل الخروج", icon = AppIcons.logout, onClick = { vm.logout() })
        Spacer(Modifier.height(18.dp))
    }
}
