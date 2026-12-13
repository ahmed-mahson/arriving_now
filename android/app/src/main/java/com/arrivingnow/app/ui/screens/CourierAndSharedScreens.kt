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
import androidx.compose.ui.unit.dp
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import com.arrivingnow.app.AppViewModel
import com.arrivingnow.app.data.OrderStatus
import com.arrivingnow.app.data.PaymentChannel
import com.arrivingnow.app.data.UserRole
import com.arrivingnow.app.data.money
import com.arrivingnow.app.navigation.Screen
import com.arrivingnow.app.ui.components.AppIcons
import com.arrivingnow.app.ui.components.AppTopBar
import com.arrivingnow.app.ui.components.AvatarPicker
import com.arrivingnow.app.ui.components.BottomNav
import com.arrivingnow.app.ui.components.EmptyCard
import com.arrivingnow.app.ui.components.GhostButton
import com.arrivingnow.app.ui.components.GlassCard
import com.arrivingnow.app.ui.components.InfoRow
import com.arrivingnow.app.ui.components.KpiCard
import com.arrivingnow.app.ui.components.LabeledField
import com.arrivingnow.app.ui.components.ListRow
import com.arrivingnow.app.ui.components.OrderTimeline
import com.arrivingnow.app.ui.components.OsmMap
import com.arrivingnow.app.ui.components.PrimaryButton
import com.arrivingnow.app.ui.components.RouteMap
import com.arrivingnow.app.ui.components.RouteStops
import com.arrivingnow.app.ui.components.ScreenColumn
import com.arrivingnow.app.ui.components.SecondaryButton
import com.arrivingnow.app.ui.components.SectionTitle
import com.arrivingnow.app.ui.components.StatusChip
import com.arrivingnow.app.ui.components.VelvetHeader
import com.arrivingnow.app.ui.theme.AquaAccent
import com.arrivingnow.app.ui.theme.ErrorRed
import com.arrivingnow.app.ui.theme.GlassBorderAqua
import com.arrivingnow.app.ui.theme.Ink
import com.arrivingnow.app.ui.theme.Success
import com.arrivingnow.app.ui.theme.TextSecondary
import com.arrivingnow.app.ui.theme.Velvet
import com.arrivingnow.app.ui.theme.VelvetSheen
import com.arrivingnow.app.ui.theme.Warning
import com.arrivingnow.app.ui.theme.WaterMist

@Composable
fun CourierHomeScreen(vm: AppViewModel) {
    val active = vm.activeDelivery()
    val earnings = vm.orders.filter { it.status == OrderStatus.Done }.sumOf { vm.settlementFor(it).driverNet }
    ScreenColumn(
        header = {
            VelvetHeader {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarPicker(
                    uriString = vm.courierAvatarUri,
                    fallback = AppIcons.scooter,
                    onPicked = { vm.setCourierAvatar(it) },
                    showButton = false,
                    size = 46.dp,
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("مرحبًا، ${vm.currentUserName}", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text("جاهز لاستلام طلبات جديدة", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.75f))
                }
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(Color.White.copy(alpha = 0.16f)).clickable { vm.navigate(Screen.Notifications) }, contentAlignment = Alignment.Center) {
                    Icon(AppIcons.notifications, null, tint = Color.White)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(vm.opportunities.size.toString(), "عروض متاحة", Modifier.weight(1f), highlight = true)
                KpiCard((if (active != null) 1 else 0).toString(), "توصيل نشط", Modifier.weight(1f), highlight = true)
                KpiCard(earnings.money(), "أرباح اليوم", Modifier.weight(1f), highlight = true, tag = "ر.ي")
            }
            }
        },
        bottomBar = { BottomNav(UserRole.Courier, 0) { vm.navigate(it) } },
    ) {
        SectionTitle("التوصيل الحالي", actionLabel = if (active != null) "فتح" else null) { vm.navigate(Screen.CourierActive) }
        if (active == null) {
            EmptyCard("لا يوجد توصيل نشط الآن. اقبل عرضًا جديدًا للبدء.")
        } else {
            GlassCard(onClick = { vm.navigate(Screen.CourierActive) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("طلب #${active.id}", style = MaterialTheme.typography.titleMedium, color = Ink, modifier = Modifier.weight(1f))
                    StatusChip(active.status)
                }
                Spacer(Modifier.height(6.dp))
                Text("${active.title} · ${active.address}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(6.dp))
                Text("ربح التوصيل المتوقع: ${vm.settlementFor(active).driverNet.money()} ر.ي", style = MaterialTheme.typography.labelMedium, color = Velvet)
            }
        }
        SectionTitle("عروض قريبة", actionLabel = "عرض الكل") { vm.navigate(Screen.CourierAvailable) }
        vm.opportunities.take(2).forEach { opp ->
            GlassCard(padding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(opp.title, style = MaterialTheme.typography.titleSmall, color = Ink)
                        Text("${opp.pickup} → ${opp.dropoff} · ${opp.distanceKm} كم", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("${opp.earnings.money()} ر.ي · ${opp.etaMinutes} دقيقة", style = MaterialTheme.typography.labelMedium, color = Velvet)
                    }
                    GhostButton("قبول", onClick = { vm.acceptOpportunity(opp.id) })
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun CourierAvailableScreen(vm: AppViewModel) {
    val blocked = vm.driverWallet.balance < -vm.driverWallet.creditLimit
    ScreenColumn(bottomBar = { BottomNav(UserRole.Courier, 1) { vm.navigate(it) } }) {
        AppTopBar("العروض المتاحة", "اختر الطلب المناسب لك", onBack = { vm.goBack() }, onNotifications = { vm.navigate(Screen.Notifications) })
        if (blocked) {
            GlassCard {
                Text("تم إيقاف استقبال العروض", style = MaterialTheme.typography.titleSmall, color = ErrorRed)
                Spacer(Modifier.height(4.dp))
                Text("رصيد محفظتك تجاوز حد الائتمان (${vm.driverWallet.creditLimit.money()} ر.ي). اشحن المحفظة لتستمر.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                GhostButton("شحن المحفظة", onClick = { vm.navigate(Screen.CourierEarnings) })
            }
            Spacer(Modifier.height(12.dp))
        }
        if (vm.opportunities.isEmpty()) {
            EmptyCard("لا توجد عروض متاحة الآن.")
        } else {
            vm.opportunities.forEach { opp ->
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("طلب #${opp.id}", style = MaterialTheme.typography.titleSmall, color = Ink, modifier = Modifier.weight(1f))
                        Text("${opp.earnings.money()} ر.ي", style = MaterialTheme.typography.titleSmall, color = Velvet)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(opp.title, style = MaterialTheme.typography.bodyMedium, color = Ink)
                    Text("استلام: ${opp.pickup}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text("تسليم: ${opp.dropoff}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text("${opp.distanceKm} كم · ${opp.etaMinutes} دقيقة · ${opp.note}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton("قبول العرض", onClick = { vm.acceptOpportunity(opp.id) }, enabled = !blocked)
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun CourierActiveScreen(vm: AppViewModel) {
    val order = vm.activeDelivery()
    ScreenColumn(bottomBar = { BottomNav(UserRole.Courier, 2) { vm.navigate(it) } }) {
        AppTopBar("التوصيل النشط", if (order != null) "طلب #${order.id}" else "لا يوجد توصيل", onBack = { vm.goBack() })
        if (order == null) {
            EmptyCard("لا يوجد توصيل نشط. اقبل عرضًا من شاشة العروض.")
            Spacer(Modifier.height(12.dp))
            PrimaryButton("عرض العروض المتاحة", onClick = { vm.navigate(Screen.CourierAvailable) })
            return@ScreenColumn
        }
        OsmMap(height = 240.dp)
        Spacer(Modifier.height(14.dp))
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("طلب #${order.id}", style = MaterialTheme.typography.titleMedium, color = Ink, modifier = Modifier.weight(1f))
                StatusChip(order.status)
            }
            Spacer(Modifier.height(10.dp))
            RouteStops(pickupDone = order.status == OrderStatus.OnWay || order.status == OrderStatus.Done, dropoffDone = order.status == OrderStatus.Done)
            Spacer(Modifier.height(12.dp))
            OrderTimeline(stage = when (order.status) { OrderStatus.New -> 0; OrderStatus.Preparing -> 1; OrderStatus.OnWay -> 2; OrderStatus.Done -> 3 })
            Spacer(Modifier.height(12.dp))
            InfoRow("الدفع", if (order.paymentChannel == PaymentChannel.Cash) "نقدًا عند الاستلام" else "محفظة إلكترونية")
            InfoRow("صافي ربحك", "${vm.settlementFor(order).driverNet.money()} ر.ي", valueColor = Success)
            InfoRow("عمولة المنصة", "${vm.settlementFor(order).adminTotal.money()} ر.ي", valueColor = Warning)
        }
        Spacer(Modifier.height(12.dp))
        if (order.status == OrderStatus.Preparing) {
            PrimaryButton("تم الاستلام من المتجر", onClick = { vm.markPickedUp() }, icon = AppIcons.check)
        } else if (order.status == OrderStatus.OnWay) {
            PrimaryButton("تم التسليم للعميل", onClick = { vm.markDelivered() }, icon = AppIcons.checkCircle)
        } else {
            PrimaryButton("الطلب مكتمل", onClick = { vm.navigate(Screen.CourierHome) }, enabled = true)
        }
        Spacer(Modifier.height(10.dp))
        SecondaryButton("تواصل مع الدعم", onClick = { vm.navigate(Screen.Support) }, icon = AppIcons.support)
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun CourierEarningsScreen(vm: AppViewModel) {
    val wallet = vm.driverWallet
    val methods = vm.paymentMethodsFor("courier")
    var provider by remember { mutableStateOf("جوالي (Jawali)") }
    var account by remember { mutableStateOf("") }
    var holder by remember { mutableStateOf(vm.currentUserName.ifBlank { "المندوب" }) }
    var withdraw by remember { mutableStateOf("") }
    var topup by remember { mutableStateOf("") }
    val blocked = wallet.balance < -wallet.creditLimit

    ScreenColumn(bottomBar = { BottomNav(UserRole.Courier, 3) { vm.navigate(it) } }) {
        AppTopBar("الأرباح والمحفظة", "رصيدك، العمولة، وحد الائتمان", onBack = { vm.goBack() })
        GlassCard {
            Text("رصيد محفظة المندوب", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text("${wallet.balance.money()} ر.ي", style = MaterialTheme.typography.headlineLarge, color = if (wallet.balance < 0) ErrorRed else Velvet)
            Spacer(Modifier.height(6.dp))
            InfoRow("حد الائتمان", "${wallet.creditLimit.money()} ر.ي")
            InfoRow("حالة الاستقبال", if (blocked) "موقوف حتى الشحن" else "نشط", valueColor = if (blocked) ErrorRed else Success)
            Spacer(Modifier.height(8.dp))
            Text("عند الدفع نقدًا: تستلم كامل المبلغ من العميل، وتُخصم عمولة المنصة من محفظتك الداخلية. عند تجاوز الحد يتم إيقاف استقبال العروض.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        SectionTitle("شحن المحفظة / تسوية العمولة")
        GlassCard {
            LabeledField("مبلغ الشحن (ر.ي)", topup, { topup = it.filter { c -> c.isDigit() || c == '.' } }, placeholder = "500")
            Spacer(Modifier.height(10.dp))
            PrimaryButton("تأكيد شحن الرصيد", onClick = { vm.topUpDriver(topup.toDoubleOrNull() ?: 0.0); topup = "" })
            Spacer(Modifier.height(6.dp))
            Text("في الإنتاج يتم التأكيد بعد إشعار الدفع من OneCash/جوالي/الكريمي.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        SectionTitle("المحافظ الخارجية")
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
            Text("إضافة محفظة استلام", style = MaterialTheme.typography.titleSmall, color = Ink)
            Spacer(Modifier.height(8.dp))
            LabeledField("المزوّد", provider, { provider = it })
            Spacer(Modifier.height(8.dp))
            LabeledField("رقم المحفظة", account, { account = it })
            Spacer(Modifier.height(8.dp))
            LabeledField("اسم المالك", holder, { holder = it })
            Spacer(Modifier.height(10.dp))
            SecondaryButton("إضافة", onClick = { vm.addPaymentMethod(provider, account, holder, makeDefault = false); account = "" }, icon = AppIcons.add)
        }
        SectionTitle("سحب الأرباح")
        GlassCard {
            LabeledField("مبلغ السحب (ر.ي)", withdraw, { withdraw = it.filter { c -> c.isDigit() || c == '.' } }, placeholder = "200")
            Spacer(Modifier.height(10.dp))
            PrimaryButton("طلب سحب", onClick = { vm.withdraw(vm.driverWallet.id, withdraw.toDoubleOrNull() ?: 0.0, "المحفظة الافتراضية"); withdraw = "" })
        }
        SectionTitle("سجل المحفظة")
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
fun CourierAccountScreen(vm: AppViewModel) {
    ScreenColumn(bottomBar = { BottomNav(UserRole.Courier, 4) { vm.navigate(it) } }) {
        AppTopBar("الحساب", "حساب مندوب التوصيل", onBack = { vm.goBack() })
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarPicker(
                    uriString = vm.courierAvatarUri,
                    fallback = AppIcons.scooter,
                    onPicked = { vm.setCourierAvatar(it) },
                    showButton = false,
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(vm.currentUserName.ifBlank { "المندوب" }, style = MaterialTheme.typography.titleMedium, color = Ink)
                    Text(vm.fullPhone, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text("اضغط على الصورة لتغييرها", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }
        SectionTitle("الإعدادات")
        GlassCard(padding = 0.dp) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                ListRow(AppIcons.document, "المستندات", subtitle = "الهوية، الرخصة، المركبة", onClick = { vm.navigate(Screen.CourierDocuments) })
                ListRow(AppIcons.wallet, "الأرباح والمحفظة", subtitle = "الرصيد والسحب", onClick = { vm.navigate(Screen.CourierEarnings) })
                ListRow(AppIcons.notifications, "الإشعارات", onClick = { vm.navigate(Screen.Notifications) })
                ListRow(AppIcons.support, "الدعم والمساعدة", onClick = { vm.navigate(Screen.Support) })
            }
        }
        Spacer(Modifier.height(16.dp))
        SecondaryButton("تسجيل الخروج", onClick = { vm.logout() }, icon = AppIcons.logout)
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun CourierDocumentsScreen(vm: AppViewModel) {
    ScreenColumn {
        AppTopBar("المستندات", "وثائق مندوب التوصيل", onBack = { vm.goBack() })
        vm.documents.forEach { doc ->
            GlassCard(padding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(WaterMist), contentAlignment = Alignment.Center) {
                        Icon(AppIcons.document, null, tint = Velvet)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(doc.name, style = MaterialTheme.typography.titleSmall, color = Ink)
                        Text(doc.hint, style = MaterialTheme.typography.bodySmall, color = if (doc.verified) Success else Warning)
                    }
                    Icon(if (doc.verified) AppIcons.checkCircle else AppIcons.pending, null, tint = if (doc.verified) Success else Warning)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun NotificationsScreen(vm: AppViewModel) {
    ScreenColumn {
        AppTopBar("الإشعارات", "آخر التحديثات", onBack = { vm.goBack() })
        GhostButton("تحديد الكل كمقروء", onClick = { vm.markAllNotificationsRead() })
        Spacer(Modifier.height(12.dp))
        vm.notifications.forEach { n ->
            GlassCard(padding = 14.dp) {
                Row(verticalAlignment = Alignment.Top) {
                    Box(Modifier.size(10.dp).padding(top = 6.dp).clip(CircleShape).background(if (n.read) GlassBorderAqua else VelvetSheen))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(n.title, style = MaterialTheme.typography.titleSmall, color = Ink)
                        Spacer(Modifier.height(2.dp))
                        Text(n.text, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(Modifier.height(4.dp))
                        Text(n.time, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun SupportScreen(vm: AppViewModel) {
    var msg by remember { mutableStateOf("") }
    val context = LocalContext.current
    ScreenColumn {
        AppTopBar("الدعم والمساعدة", "نحن هنا لمساعدتك", onBack = { vm.goBack() })
        GlassCard {
            ListRow(
                AppIcons.phone,
                "اتصال بالدعم",
                subtitle = "734840710 · 771421919",
                onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:734840710"))) }
                },
            )
            ListRow(
                AppIcons.chat,
                "واتساب",
                subtitle = "734840710",
                onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/967734840710"))) }
                },
            )
            ListRow(
                AppIcons.send,
                "تليجرام",
                subtitle = "771421919",
                onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/+967771421919"))) }
                },
            )
            ListRow(AppIcons.help, "الأسئلة الشائعة", subtitle = "الطلبات، الدفع، والمحفظة", onClick = { vm.notify("قسم الأسئلة الشائعة قيد التوسعة") })
        }
        SectionTitle("أرسل رسالة")
        GlassCard {
            LabeledField("رسالتك", msg, { msg = it }, placeholder = "اكتب مشكلتك أو اقتراحك هنا", singleLine = false)
            Spacer(Modifier.height(10.dp))
            PrimaryButton("إرسال", onClick = { if (msg.isNotBlank()) { msg = ""; vm.notify("تم استلام رسالتك") } }, icon = AppIcons.send)
        }
        Spacer(Modifier.height(18.dp))
    }
}
