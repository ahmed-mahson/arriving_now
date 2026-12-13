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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
import com.arrivingnow.app.ui.components.FilterTabs
import com.arrivingnow.app.ui.components.GhostButton
import com.arrivingnow.app.ui.components.GlassCard
import com.arrivingnow.app.ui.components.InfoRow
import com.arrivingnow.app.ui.components.KpiCard
import com.arrivingnow.app.ui.components.LabeledField
import com.arrivingnow.app.ui.components.ListRow
import com.arrivingnow.app.ui.components.OrderCard
import com.arrivingnow.app.ui.components.OrderTimeline
import com.arrivingnow.app.ui.components.OsmMap
import com.arrivingnow.app.ui.components.PrimaryButton
import com.arrivingnow.app.ui.components.RouteMap
import com.arrivingnow.app.ui.components.ScreenColumn
import com.arrivingnow.app.ui.components.SecondaryButton
import com.arrivingnow.app.ui.components.SectionTitle
import com.arrivingnow.app.ui.components.StatusChip
import com.arrivingnow.app.ui.components.UriImage
import com.arrivingnow.app.ui.components.VelvetHeader
import com.arrivingnow.app.ui.theme.AquaAccent
import com.arrivingnow.app.ui.theme.AquaCyan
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
fun MerchantHomeScreen(vm: AppViewModel) {
    val orders = vm.orders
    val newCount = orders.count { it.status == OrderStatus.New }
    val activeCount = orders.count { it.status == OrderStatus.Preparing || it.status == OrderStatus.OnWay }
    val done = orders.filter { it.status == OrderStatus.Done }
    val sales = done.sumOf { it.itemsTotal }
    ScreenColumn(
        header = {
            VelvetHeader {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarPicker(
                    uriString = vm.merchantAvatarUri,
                    fallback = AppIcons.store,
                    onPicked = { vm.setMerchantAvatar(it) },
                    showButton = false,
                    size = 46.dp,
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(vm.storeName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text("مرحبًا، ${vm.currentUserName} · لوحة المتجر", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.75f))
                }
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(Color.White.copy(alpha = 0.16f)).clickable { vm.navigate(Screen.Notifications) }, contentAlignment = Alignment.Center) {
                    Icon(AppIcons.notifications, null, tint = Color.White)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiCard(newCount.toString(), "طلبات جديدة", Modifier.weight(1f), highlight = true, tag = "اليوم", onClick = { vm.navigate(Screen.MerchantOrders) })
                KpiCard(activeCount.toString(), "قيد التنفيذ", Modifier.weight(1f), highlight = true, tag = "نشط", onClick = { vm.navigate(Screen.MerchantOrders) })
                KpiCard(sales.money(), "مبيعات اليوم", Modifier.weight(1f), highlight = true, tag = "ر.ي")
            }
            }
        },
        bottomBar = { BottomNav(UserRole.Merchant, 0) { vm.navigate(it) } },
    ) {
        SectionTitle("إجراءات سريعة")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickAction("القائمة", AppIcons.list, Modifier.weight(1f)) { vm.navigate(Screen.MerchantMenu) }
            QuickAction("العروض", AppIcons.gift, Modifier.weight(1f)) { vm.navigate(Screen.MerchantOffers) }
            QuickAction("المحفظة", AppIcons.wallet, Modifier.weight(1f)) { vm.navigate(Screen.MerchantWallet) }
            QuickAction("المتجر", AppIcons.store, Modifier.weight(1f)) { vm.navigate(Screen.MerchantStore) }
        }
        SectionTitle("أحدث الطلبات", actionLabel = "عرض الكل") { vm.navigate(Screen.MerchantOrders) }
        orders.take(3).forEach { order ->
            OrderCard(order = order, onClick = { vm.selectOrder(order.id) })
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun QuickAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.78f)).border(1.dp, GlassBorderAqua, RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(WaterMist), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Velvet, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = Ink)
    }
}

@Composable
fun MerchantOrdersScreen(vm: AppViewModel) {
    val tabs = listOf<OrderStatus?>(null, OrderStatus.New, OrderStatus.Preparing, OrderStatus.OnWay, OrderStatus.Done)
    val labels = listOf("الكل", "جديد", "قيد التجهيز", "في الطريق", "تم التسليم")
    val selected = tabs.indexOf(vm.merchantFilter).coerceAtLeast(0)
    ScreenColumn(bottomBar = { BottomNav(UserRole.Merchant, 1) { vm.navigate(it) } }) {
        AppTopBar("الطلبات", "إدارة ومتابعة الطلبات", onBack = { vm.goBack() }, onNotifications = { vm.navigate(Screen.Notifications) })
        FilterTabs(labels, selected, onSelect = { vm.filterMerchantOrders(tabs[it]) })
        Spacer(Modifier.height(14.dp))
        val list = vm.filteredOrders()
        if (list.isEmpty()) {
            EmptyCard("لا توجد طلبات في هذه الحالة.")
        } else {
            list.forEach { order ->
                OrderCard(order = order, onClick = { vm.selectOrder(order.id) })
                Spacer(Modifier.height(10.dp))
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun MerchantOrderDetailScreen(vm: AppViewModel) {
    val order = vm.selectedOrder() ?: run {
        ScreenColumn { Spacer(Modifier.height(20.dp)); EmptyCard("لم يتم العثور على الطلب.") }
        return
    }
    val settlement = vm.settlementFor(order)
    ScreenColumn {
        AppTopBar("تفاصيل الطلب", "رقم الطلب #${order.id}", onBack = { vm.goBack() })
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("الطلب #${order.id}", style = MaterialTheme.typography.titleMedium, color = Ink, modifier = Modifier.weight(1f))
                StatusChip(order.status)
            }
            Spacer(Modifier.height(10.dp))
            InfoRow("العميل", order.customer)
            InfoRow("رقم الجوال", order.phone)
            InfoRow("العنوان", order.address)
            InfoRow("المسافة", "${order.distanceKm} كم")
            InfoRow("ملاحظة", order.note)
        }
        SectionTitle("ملخص الطلب")
        GlassCard {
            InfoRow("قيمة الأصناف", "${order.itemsTotal.money()} ر.ي")
            InfoRow("رسوم التوصيل", "${order.deliveryFee.money()} ر.ي")
            InfoRow("الإجمالي للعميل", "${order.total.money()} ر.ي", valueColor = Velvet)
        }
        SectionTitle("العمولة والتسوية (نموذج مزدوج)")
        GlassCard {
            InfoRow("عمولة المنصة من المتجر (${(vm.commission.merchantRate * 100).toInt()}%)", "${settlement.adminFromMerchant.money()} ر.ي")
            InfoRow("عمولة المنصة من المندوب (${(vm.commission.driverRate * 100).toInt()}%)", "${settlement.adminFromDriver.money()} ر.ي")
            InfoRow("إجمالي عمولة المنصة", "${settlement.adminTotal.money()} ر.ي", valueColor = Velvet)
            InfoRow("صافي المتجر", "${settlement.merchantNet.money()} ر.ي", valueColor = Success)
            InfoRow("صافي المندوب", "${settlement.driverNet.money()} ر.ي", valueColor = Success)
            Spacer(Modifier.height(8.dp))
            Text(
                if (order.paymentChannel == PaymentChannel.Cash) "نقدًا: المندوب يستلم المبلغ كاملًا وتُخصم عمولة المنصة من محفظته الداخلية."
                else "محفظة إلكترونية: تستلم المنصة المبلغ وتوزع المستحقات على المحافظ.",
                style = MaterialTheme.typography.bodySmall, color = TextSecondary
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton("تتبع", onClick = { vm.openTracking(order.id) }, modifier = Modifier.weight(1f), icon = AppIcons.location)
            SecondaryButton("المحادثة", onClick = { vm.navigate(Screen.Support) }, modifier = Modifier.weight(1f), icon = AppIcons.chat)
        }
        Spacer(Modifier.height(10.dp))
        val nextLabel = when (order.status) {
            OrderStatus.New -> "قبول الطلب وبدء التجهيز"
            OrderStatus.Preparing -> "تسليم للمندوب (في الطريق)"
            OrderStatus.OnWay -> "تأكيد التسليم وتسوية العمولة"
            OrderStatus.Done -> "تم التسليم"
        }
        PrimaryButton(nextLabel, onClick = { vm.advanceOrder(order.id) }, enabled = order.status != OrderStatus.Done)
        Spacer(Modifier.height(8.dp))
        if (order.status == OrderStatus.New) {
            GhostButton("رفض الطلب", onClick = { vm.updateOrderStatus(order.id, OrderStatus.Done); vm.notify("تم رفض الطلب") })
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun MerchantTrackScreen(vm: AppViewModel) {
    val order = vm.selectedOrder() ?: vm.orders.firstOrNull()
    ScreenColumn {
        AppTopBar("تتبع الطلب", if (order != null) "طلب #${order.id} · ${order.customer}" else "تتبع مباشر", onBack = { vm.goBack() })
        OsmMap(height = 260.dp)
        Spacer(Modifier.height(16.dp))
        GlassCard {
            Text("حالة الطلب", style = MaterialTheme.typography.titleSmall, color = Ink)
            Spacer(Modifier.height(14.dp))
            OrderTimeline(stage = when (order?.status) {
                OrderStatus.New -> 0
                OrderStatus.Preparing -> 1
                OrderStatus.OnWay -> 2
                OrderStatus.Done -> 3
                null -> 0
            })
            Spacer(Modifier.height(14.dp))
            InfoRow("المندوب", order?.courier ?: "بانتظار إسناد مندوب")
            InfoRow("الوجهة", order?.address ?: "—")
            InfoRow("الدفع", if (order?.paymentChannel == PaymentChannel.Wallet) "محفظة إلكترونية" else "نقدًا عند الاستلام")
        }
        Spacer(Modifier.height(12.dp))
        PrimaryButton("فتح المحادثة", onClick = { vm.navigate(Screen.Support) }, icon = AppIcons.chat)
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun MerchantMenuScreen(vm: AppViewModel) {
    ScreenColumn {
        AppTopBar("القائمة", "إدارة أصناف المتجر", onBack = { vm.goBack() })
        vm.menu.forEach { item ->
            GlassCard(padding = 14.dp, onClick = { vm.navigate(Screen.MerchantMenuForm(item.id)) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    UriImage(
                        uriString = item.imageUri,
                        modifier = Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(WaterMist),
                        fallback = { Icon(AppIcons.restaurant, null, tint = Velvet) },
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.titleSmall, color = Ink)
                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("${item.price.money()} ر.ي · ${item.category}", style = MaterialTheme.typography.labelMedium, color = Velvet)
                    }
                    Switch(
                        checked = item.available,
                        onCheckedChange = { vm.toggleMenuItem(item.id) },
                        colors = SwitchDefaults.colors(checkedTrackColor = VelvetSheen, checkedThumbColor = Color.White)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(8.dp))
        SecondaryButton("إضافة صنف جديد", onClick = { vm.navigate(Screen.MerchantMenuForm(null)) }, icon = AppIcons.add)
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun MerchantOffersScreen(vm: AppViewModel) {
    ScreenColumn {
        AppTopBar("العروض", "عروض المتجر والترويج", onBack = { vm.goBack() })
        vm.offers.forEach { offer ->
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(offer.title, style = MaterialTheme.typography.titleSmall, color = Ink)
                        Spacer(Modifier.height(4.dp))
                        Text(offer.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(Modifier.height(6.dp))
                        Text(if (offer.active) "نشط" else "متوقف", style = MaterialTheme.typography.labelSmall, color = if (offer.active) Success else Warning)
                    }
                    Switch(checked = offer.active, onCheckedChange = { vm.toggleOffer(offer.id) }, colors = SwitchDefaults.colors(checkedTrackColor = VelvetSheen, checkedThumbColor = Color.White))
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        SectionTitle("إنشاء عرض جديد")
        GlassCard {
            var offerTitle by remember { mutableStateOf("") }
            var offerText by remember { mutableStateOf("") }
            LabeledField("عنوان العرض", offerTitle, { offerTitle = it }, placeholder = "خصم 20% على الطلبات")
            Spacer(Modifier.height(8.dp))
            LabeledField("التفاصيل", offerText, { offerText = it }, placeholder = "ساري حتى نهاية الشهر")
            Spacer(Modifier.height(10.dp))
            SecondaryButton("نشر العرض", icon = AppIcons.add, onClick = {
                if (vm.addOffer(offerTitle, offerText)) {
                    offerTitle = ""
                    offerText = ""
                }
            })
        }
        Spacer(Modifier.height(18.dp))
    }
}
