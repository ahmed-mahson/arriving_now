package com.arrivingnow.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeliveryDining
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExitToApp
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PendingActions
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrivingnow.app.R
import com.arrivingnow.app.data.DemoOrder
import com.arrivingnow.app.data.OrderStatus
import com.arrivingnow.app.data.UserRole
import com.arrivingnow.app.data.money
import com.arrivingnow.app.navigation.Screen
import com.arrivingnow.app.ui.theme.AquaAccent
import com.arrivingnow.app.ui.theme.AquaCyan
import com.arrivingnow.app.ui.theme.AquaGlow
import com.arrivingnow.app.ui.theme.ErrorRed
import com.arrivingnow.app.ui.theme.GlassBorderAqua
import com.arrivingnow.app.ui.theme.GlassGradient
import com.arrivingnow.app.ui.theme.IconInactive
import com.arrivingnow.app.ui.theme.Ink
import com.arrivingnow.app.ui.theme.ScreenGradient
import com.arrivingnow.app.ui.theme.Success
import com.arrivingnow.app.ui.theme.TextSecondary
import com.arrivingnow.app.ui.theme.Velvet
import com.arrivingnow.app.ui.theme.VelvetDeep
import com.arrivingnow.app.ui.theme.VelvetSheen
import com.arrivingnow.app.ui.theme.Warning
import com.arrivingnow.app.ui.theme.WaterMist
import com.arrivingnow.app.ui.theme.velvetBrush

/** جميع الأيقونات في مكان واحد لسهولة الاستبدال. */
object AppIcons {
    val home: ImageVector = Icons.Outlined.Home
    val orders: ImageVector = Icons.Outlined.ReceiptLong
    val list: ImageVector = Icons.Outlined.List
    val reports: ImageVector = Icons.Outlined.BarChart
    val person: ImageVector = Icons.Outlined.Person
    val settings: ImageVector = Icons.Outlined.Settings
    val notifications: ImageVector = Icons.Outlined.Notifications
    val back: ImageVector = Icons.AutoMirrored.Outlined.ArrowBack
    val check: ImageVector = Icons.Outlined.Check
    val checkCircle: ImageVector = Icons.Outlined.CheckCircle
    val close: ImageVector = Icons.Outlined.Close
    val add: ImageVector = Icons.Outlined.Add
    val search: ImageVector = Icons.Outlined.Search
    val phone: ImageVector = Icons.Outlined.Phone
    val chat: ImageVector = Icons.Outlined.ChatBubbleOutline
    val location: ImageVector = Icons.Outlined.LocationOn
    val more: ImageVector = Icons.Outlined.MoreVert
    val star: ImageVector = Icons.Outlined.Star
    val edit: ImageVector = Icons.Outlined.Edit
    val delete: ImageVector = Icons.Outlined.Delete
    val info: ImageVector = Icons.Outlined.Info
    val lock: ImageVector = Icons.Outlined.Lock
    val refresh: ImageVector = Icons.Outlined.Refresh
    val store: ImageVector = Icons.Outlined.Storefront
    val cart: ImageVector = Icons.Outlined.ShoppingCart
    val scooter: ImageVector = Icons.Outlined.DeliveryDining
    val restaurant: ImageVector = Icons.Outlined.Restaurant
    val wallet: ImageVector = Icons.Outlined.AccountBalanceWallet
    val payments: ImageVector = Icons.Outlined.Payments
    val card: ImageVector = Icons.Outlined.CreditCard
    val shipping: ImageVector = Icons.Outlined.LocalShipping
    val packageIcon: ImageVector = Icons.Outlined.Inventory2
    val trending: ImageVector = Icons.Outlined.TrendingUp
    val calendar: ImageVector = Icons.Outlined.CalendarMonth
    val document: ImageVector = Icons.Outlined.Description
    val support: ImageVector = Icons.Outlined.HeadsetMic
    val help: ImageVector = Icons.Outlined.HelpOutline
    val navigation: ImageVector = Icons.Outlined.Navigation
    val gift: ImageVector = Icons.Outlined.CardGiftcard
    val pending: ImageVector = Icons.Outlined.PendingActions
    val schedule: ImageVector = Icons.Outlined.Schedule
    val warning: ImageVector = Icons.Outlined.Warning
    val logout: ImageVector = Icons.Outlined.ExitToApp
    val send: ImageVector = Icons.Outlined.Send
    val arrowDown: ImageVector = Icons.Outlined.KeyboardArrowDown
}

// ------------------------------------------------------------------ layout

/** شاشة قياسية بخلفية متدرجة ومحتوى قابل للتمرير وشريط سفلي اختياري. */
@Composable
fun ScreenColumn(
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
    horizontalPadding: Dp = 22.dp,
    header: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxSize().background(ScreenGradient).imePadding()) {
        header?.invoke()
        val contentModifier = if (scrollable) {
            Modifier.weight(1f).verticalScroll(rememberScrollState())
        } else {
            Modifier.weight(1f)
        }
        Column(
            modifier = contentModifier
                .fillMaxWidth()
                .then(if (bottomBar == null) Modifier.navigationBarsPadding() else Modifier)
                .padding(horizontal = horizontalPadding),
            content = content,
        )
        bottomBar?.invoke()
    }
}

/** هيدر بتدرج Cobalt Velvet. */
@Composable
fun VelvetHeader(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(velvetBrush())
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        content = content,
    )
}

@Composable
fun StepProgress(step: Int, total: Int = 3, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(CircleShape)
            .background(AquaAccent.copy(alpha = 0.22f))
    ) {
        Box(
            Modifier
                .fillMaxWidth((step + 1).toFloat() / total)
                .height(4.dp)
                .clip(CircleShape)
                .background(VelvetSheen)
        )
    }
}

@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier, light: Boolean = false) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(if (light) AquaGlow else AquaCyan))
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = if (light) AquaGlow else Velvet,
        )
    }
}

@Composable
fun BrandBar(
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
    light: Boolean = false,
) {
    Row(
        modifier.fillMaxWidth().statusBarsPadding(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.arriving_now_logo),
            contentDescription = "شعار واصل الآن",
            modifier = Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)),
            contentScale = ContentScale.Crop,
        )
        Spacer(Modifier.width(11.dp))
        Column {
            Text(
                "واصل الآن",
                style = MaterialTheme.typography.titleLarge,
                color = if (light) Color.White else Ink,
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    "ARRIVING NOW",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (light) AquaGlow else VelvetSheen,
                    letterSpacing = 1.5.sp,
                )
            }
        }
        Spacer(Modifier.weight(1f))
        TextButton(onClick = onHelp) {
            Text("مساعدة", color = if (light) AquaGlow else TextSecondary)
        }
    }
}

@Composable
fun AppTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    onNotifications: (() -> Unit)? = null,
    onMore: (() -> Unit)? = null,
    light: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val tint = if (light) Color.White else Ink
    val subTint = if (light) Color.White.copy(alpha = 0.75f) else TextSecondary
    Row(modifier.fillMaxWidth().statusBarsPadding().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(if (light) Color.White.copy(alpha = 0.16f) else Color.White)
                    .border(1.dp, if (light) Color.Transparent else GlassBorderAqua, RoundedCornerShape(13.dp))
            ) {
                Icon(AppIcons.back, contentDescription = "رجوع", tint = if (light) Color.White else TextSecondary)
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = tint)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = subTint, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (onNotifications != null) {
            IconButton(
                onClick = onNotifications,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(if (light) Color.White.copy(alpha = 0.16f) else Color.White)
            ) {
                Icon(AppIcons.notifications, contentDescription = "الإشعارات", tint = if (light) Color.White else TextSecondary)
            }
        }
        if (onMore != null) {
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = onMore) {
                Icon(AppIcons.more, contentDescription = "المزيد", tint = tint)
            }
        }
    }
}

// ------------------------------------------------------------------ buttons

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(56.dp),
        enabled = enabled,
        shape = RoundedCornerShape(17.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Velvet,
            contentColor = Color.White,
            disabledContainerColor = Velvet.copy(alpha = 0.3f),
            disabledContentColor = Color.White.copy(alpha = 0.7f),
        ),
        contentPadding = PaddingValues(horizontal = 18.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
        if (icon != null) {
            Spacer(Modifier.width(8.dp))
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White.copy(alpha = 0.7f),
            contentColor = Velvet,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(13.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = WaterMist,
            contentColor = Velvet,
        ),
        contentPadding = PaddingValues(horizontal = 14.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, style = MaterialTheme.typography.labelMedium)
    }
}

// ------------------------------------------------------------------ surfaces

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(GlassGradient)
            .border(1.dp, GlassBorderAqua, shape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(padding),
        content = content,
    )
}

@Composable
fun StatusChip(status: OrderStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        OrderStatus.New -> AquaCyan.copy(alpha = 0.14f) to Velvet
        OrderStatus.Preparing -> Warning.copy(alpha = 0.12f) to Warning
        OrderStatus.OnWay -> VelvetSheen.copy(alpha = 0.14f) to Velvet
        OrderStatus.Done -> Success.copy(alpha = 0.12f) to Success
    }
    Row(
        modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(fg))
        Spacer(Modifier.width(5.dp))
        Text(status.label, style = MaterialTheme.typography.labelSmall, color = fg)
    }
}

@Composable
fun KpiCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    tag: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier
            .clip(shape)
            .background(if (highlight) velvetBrush() else Brush.linearGradient(listOf(Color.White, Color.White)))
            .border(1.dp, if (highlight) Color.Transparent else GlassBorderAqua, shape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(11.dp),
    ) {
        if (tag != null) {
            Text(
                tag,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlight) Color.White.copy(alpha = 0.8f) else TextSecondary,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (highlight) Color.White.copy(alpha = 0.16f) else WaterMist)
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            )
        }
        Text(
            value,
            style = MaterialTheme.typography.headlineMedium,
            color = if (highlight) Color.White else Velvet,
            maxLines = 1,
        )
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = if (highlight) Color.White.copy(alpha = 0.8f) else TextSecondary,
        )
    }
}

@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier.fillMaxWidth().padding(top = 14.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = Ink, modifier = Modifier.weight(1f))
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction, contentPadding = PaddingValues(0.dp)) {
                Text(actionLabel, style = MaterialTheme.typography.labelMedium, color = VelvetSheen)
            }
        }
    }
}

@Composable
fun FilterTabs(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Velvet else TextSecondary,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (selected) WaterMist else Color.White.copy(alpha = 0.75f))
                    .border(1.dp, if (selected) AquaAccent.copy(alpha = 0.5f) else GlassBorderAqua, CircleShape)
                    .clickable { onSelect(index) }
                    .padding(horizontal = 13.dp, vertical = 7.dp),
            )
        }
    }
}

// ------------------------------------------------------------------ orders

@Composable
fun OrderCard(order: DemoOrder, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = 0.8f))
            .border(1.dp, GlassBorderAqua, shape)
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        Box(
            Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(WaterMist),
            contentAlignment = Alignment.Center,
        ) {
            Text("#${order.id}", style = MaterialTheme.typography.labelMedium, color = Velvet)
        }
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    order.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = Ink,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                StatusChip(order.status)
            }
            Spacer(Modifier.height(3.dp))
            Text(
                "${order.customer} · ${order.itemsCount} أصناف · ${order.total.money()} ر.ي · ${order.distanceKm} كم",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
    }
}

// ------------------------------------------------------------------ navigation

private data class NavItem(val label: String, val icon: ImageVector, val screen: Screen)

@Composable
fun BottomNav(
    role: UserRole,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    onNavigate: (Screen) -> Unit,
) {
    val items = when (role) {
        UserRole.Merchant -> listOf(
            NavItem("الرئيسية", AppIcons.home, Screen.MerchantHome),
            NavItem("الطلبات", AppIcons.orders, Screen.MerchantOrders),
            NavItem("التقارير", AppIcons.reports, Screen.MerchantReports),
            NavItem("الحساب", AppIcons.person, Screen.MerchantAccount),
        )

        UserRole.Courier -> listOf(
            NavItem("الرئيسية", AppIcons.home, Screen.CourierHome),
            NavItem("العروض", AppIcons.shipping, Screen.CourierAvailable),
            NavItem("التوصيل", AppIcons.scooter, Screen.CourierActive),
            NavItem("الأرباح", AppIcons.wallet, Screen.CourierEarnings),
            NavItem("الحساب", AppIcons.person, Screen.CourierAccount),
        )

        UserRole.Customer -> listOf(
            NavItem("الرئيسية", AppIcons.home, Screen.CustomerHome),
            NavItem("طلباتي", AppIcons.orders, Screen.CustomerOrders),
            NavItem("المحفظة", AppIcons.wallet, Screen.CustomerWallet),
            NavItem("الحساب", AppIcons.person, Screen.CustomerAccount),
        )
    }
    Surface(
        color = Color.White.copy(alpha = 0.92f),
        shadowElevation = 14.dp,
        modifier = modifier.fillMaxWidth().navigationBarsPadding(),
    ) {
        Row(
            Modifier.fillMaxWidth().height(68.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                Column(
                    Modifier
                        .weight(1f)
                        .clickable { onNavigate(item.screen) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        item.icon,
                        contentDescription = item.label,
                        tint = if (selected) Velvet else IconInactive,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) Velvet else IconInactive,
                        fontWeight = if (selected) FontWeight.W700 else FontWeight.W600,
                    )
                }
            }
        }
    }
}

// ------------------------------------------------------------------ map / timeline

@Composable
fun RouteMap(
    modifier: Modifier = Modifier,
    height: Dp = 220.dp,
    caption: String = "موقعك مشترك فقط أثناء التوصيل",
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFEAF2FA))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // مباني
            drawRoundRect(Color(0xFFDDE9F5), Offset(w * 0.04f, h * 0.08f), Size(w * 0.28f, h * 0.24f), CornerRadius(10f))
            drawRoundRect(Color(0xFFDDE9F5), Offset(w * 0.36f, h * 0.08f), Size(w * 0.4f, h * 0.24f), CornerRadius(10f))
            drawRoundRect(Color(0xFFDDE9F5), Offset(w * 0.8f, h * 0.4f), Size(w * 0.18f, h * 0.3f), CornerRadius(10f))
            drawRoundRect(Color(0xFFDDE9F5), Offset(w * 0.06f, h * 0.62f), Size(w * 0.26f, h * 0.3f), CornerRadius(10f))
            // شوارع
            val street = Color.White
            drawLine(street, Offset(0f, h * 0.4f), Offset(w, h * 0.4f), strokeWidth = 18f)
            drawLine(street, Offset(0f, h * 0.74f), Offset(w, h * 0.74f), strokeWidth = 14f)
            drawLine(street, Offset(w * 0.34f, 0f), Offset(w * 0.34f, h), strokeWidth = 14f)
            drawLine(street, Offset(w * 0.78f, 0f), Offset(w * 0.78f, h), strokeWidth = 18f)
            // مسار التوصيل
            val path = Path().apply {
                moveTo(w * 0.14f, h * 0.84f)
                cubicTo(w * 0.3f, h * 0.6f, w * 0.56f, h * 0.58f, w * 0.84f, h * 0.18f)
            }
            drawPath(path, VelvetSheen, style = Stroke(width = 9f, cap = StrokeCap.Round))
            drawPath(path, Color.White, style = Stroke(width = 3f, cap = StrokeCap.Round))
            // نقاط
            drawCircle(Velvet, radius = 15f, center = Offset(w * 0.14f, h * 0.84f))
            drawCircle(Color.White, radius = 6f, center = Offset(w * 0.14f, h * 0.84f))
            drawCircle(AquaAccent, radius = 15f, center = Offset(w * 0.84f, h * 0.18f))
            drawCircle(Color.White, radius = 6f, center = Offset(w * 0.84f, h * 0.18f))
            drawCircle(VelvetSheen.copy(alpha = 0.18f), radius = 28f, center = Offset(w * 0.5f, h * 0.58f))
            drawCircle(VelvetSheen, radius = 12f, center = Offset(w * 0.5f, h * 0.58f))
            drawCircle(Color.White, radius = 4f, center = Offset(w * 0.5f, h * 0.58f))
        }
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            MapPill("موقعك الحالي")
            MapPill(caption)
        }
    }
}

@Composable
private fun MapPill(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = Ink,
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.92f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

@Composable
fun OrderTimeline(stage: Int, modifier: Modifier = Modifier) {
    val steps = listOf("تم الاستلام", "قيد التجهيز", "في الطريق", "تم التسليم")
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        steps.forEachIndexed { index, label ->
            val done = index < stage
            val now = index == stage
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                if (index == 0) Color.Transparent
                                else if (index <= stage) VelvetSheen
                                else GlassBorderAqua
                            )
                    )
                    Box(
                        Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    done -> Velvet
                                    now -> AquaCyan
                                    else -> WaterMist
                                }
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (done) {
                            Icon(AppIcons.check, null, tint = Color.White, modifier = Modifier.size(13.dp))
                        } else {
                            Text(
                                "${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (now) VelvetDeep else IconInactive,
                            )
                        }
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                if (index == steps.lastIndex) Color.Transparent
                                else if (index < stage) VelvetSheen
                                else GlassBorderAqua
                            )
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (done || now) Ink else IconInactive,
                    textAlign = TextAlign.Center,
                    fontWeight = if (done || now) FontWeight.W700 else FontWeight.W600,
                )
            }
        }
    }
}

@Composable
fun RouteStops(
    pickupDone: Boolean,
    dropoffDone: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        StopRow(
            title = "استلام من: مطعم البيت الشامي",
            subtitle = "شارع الأمير سلطان · 1.2 كم · ${if (pickupDone) "تم الاستلام" else "بانتظار الوصول"}",
            dropoff = false,
            done = pickupDone,
            last = false,
        )
        StopRow(
            title = "التسليم إلى: محمد العتيبي",
            subtitle = "حي النرجس، مبنى 14، الدور 2 · 2.4 كم · ${if (dropoffDone) "تم التسليم" else "في الطريق"}",
            dropoff = true,
            done = dropoffDone,
            last = true,
        )
    }
}

@Composable
private fun StopRow(title: String, subtitle: String, dropoff: Boolean, done: Boolean, last: Boolean) {
    Row(Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(if (done) Success else if (dropoff) AquaCyan else Velvet)
            )
            if (!last) {
                Box(Modifier.width(2.dp).height(28.dp).background(GlassBorderAqua))
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.padding(bottom = if (last) 0.dp else 10.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

// ------------------------------------------------------------------ inputs

@Composable
fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    ltr: Boolean = false,
    singleLine: Boolean = true,
    password: Boolean = false,
) {
    Column(modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Ink, modifier = Modifier.padding(bottom = 7.dp))
        val field: @Composable () -> Unit = {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(placeholder, color = IconInactive) },
                singleLine = singleLine,
                shape = RoundedCornerShape(15.dp),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    textAlign = if (ltr) TextAlign.Left else TextAlign.Start,
                ),
                visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = if (password) KeyboardType.Password else keyboardType,
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VelvetSheen,
                    unfocusedBorderColor = GlassBorderAqua,
                    focusedContainerColor = Color.White.copy(alpha = 0.8f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.65f),
                    cursorColor = Velvet,
                ),
            )
        }
        if (ltr) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { field() }
        } else {
            field()
        }
    }
}

@Composable
fun PhoneField(
    value: String,
    onValueChange: (String) -> Unit,
    countryCode: String,
    onCountryCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Column(modifier.fillMaxWidth()) {
        Text("رقم الجوال", style = MaterialTheme.typography.labelMedium, color = Ink, modifier = Modifier.padding(bottom = 7.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("05X XXX XXXX", color = IconInactive) },
                prefix = {
                    Box {
                        Row(
                            Modifier.clickable { menuOpen = true }.padding(horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(countryCode, style = MaterialTheme.typography.labelLarge, color = Velvet)
                            Icon(AppIcons.arrowDown, null, tint = Velvet, modifier = Modifier.size(16.dp))
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            listOf("+967", "+966", "+971", "+20").forEach { code ->
                                DropdownMenuItem(
                                    text = { Text(code) },
                                    onClick = {
                                        onCountryCodeChange(code)
                                        menuOpen = false
                                    },
                                )
                            }
                        }
                    }
                },
                leadingIcon = { Icon(AppIcons.phone, null, tint = IconInactive) },
                isError = isError,
                singleLine = true,
                shape = RoundedCornerShape(15.dp),
                textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Left),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (isError) ErrorRed else VelvetSheen,
                    unfocusedBorderColor = if (isError) ErrorRed else GlassBorderAqua,
                    focusedContainerColor = Color.White.copy(alpha = 0.8f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.65f),
                    cursorColor = Velvet,
                ),
            )
        }
        if (isError) {
            Text(
                "تحقق من رقم الجوال ورمز الدولة.",
                style = MaterialTheme.typography.bodySmall,
                color = ErrorRed,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color = Ink) {
    Row(
        modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = valueColor, fontWeight = FontWeight.W700)
    }
}

@Composable
fun ListRow(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: String? = null,
    iconTint: Color = Velvet,
    iconBackground: Color = WaterMist,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(iconBackground),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Ink)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
        if (trailing != null) {
            Text(trailing, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        if (onClick != null) {
            Spacer(Modifier.width(6.dp))
            Text("‹", style = MaterialTheme.typography.titleMedium, color = IconInactive)
        }
    }
}

@Composable
fun EmptyCard(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.6f))
            .border(1.dp, GlassBorderAqua, RoundedCornerShape(18.dp))
            .padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)
    }
}
