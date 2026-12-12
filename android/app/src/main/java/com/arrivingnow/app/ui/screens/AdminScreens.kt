package com.arrivingnow.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.arrivingnow.app.AppViewModel
import com.arrivingnow.app.data.money
import com.arrivingnow.app.navigation.Screen
import com.arrivingnow.app.ui.components.AppIcons
import com.arrivingnow.app.ui.components.AppTopBar
import com.arrivingnow.app.ui.components.GhostButton
import com.arrivingnow.app.ui.components.GlassCard
import com.arrivingnow.app.ui.components.InfoRow
import com.arrivingnow.app.ui.components.KpiCard
import com.arrivingnow.app.ui.components.LabeledField
import com.arrivingnow.app.ui.components.ListRow
import com.arrivingnow.app.ui.components.OrderCard
import com.arrivingnow.app.ui.components.PrimaryButton
import com.arrivingnow.app.ui.components.ScreenColumn
import com.arrivingnow.app.ui.components.SecondaryButton
import com.arrivingnow.app.ui.components.SectionTitle
import com.arrivingnow.app.ui.theme.AquaAccent
import com.arrivingnow.app.ui.theme.Ink
import com.arrivingnow.app.ui.theme.Success
import com.arrivingnow.app.ui.theme.TextSecondary
import com.arrivingnow.app.ui.theme.Velvet
import com.arrivingnow.app.ui.theme.Warning
import com.arrivingnow.app.ui.theme.WaterMist

/** لوحة الإدارة: نظرة مالية على المنصة، العمولات، الطلبات، والمحافظ. */
@Composable
fun AdminHomeScreen(vm: AppViewModel) {
    val context = LocalContext.current
    var merchantRate by remember { mutableStateOf((vm.commission.merchantRate * 100).toInt().toString()) }
    var driverRate by remember { mutableStateOf((vm.commission.driverRate * 100).toInt().toString()) }

    ScreenColumn {
        AppTopBar(
            title = "الإدارة",
            subtitle = "مدير النظام · احمد محسون",
            onBack = { vm.adminLogout() },
            onNotifications = { vm.navigate(Screen.Notifications) },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiCard(vm.adminWallet.balance.money(), "محفظة المنصة", Modifier.weight(1f), highlight = true, tag = "ر.ي")
            KpiCard(vm.orders.size.toString(), "الطلبات", Modifier.weight(1f), tag = "الكل")
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiCard(vm.merchantWallet.balance.money(), "محفظة المتجر", Modifier.weight(1f))
            KpiCard(vm.driverWallet.balance.money(), "محفظة المندوب", Modifier.weight(1f))
        }

        SectionTitle("العمولات")
        GlassCard {
            Text(
                "نسبة المنصة من قيمة المنتجات ومن رسوم التوصيل. التغيير يطبق على الطلبات الجديدة.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            Spacer(Modifier.height(10.dp))
            LabeledField("عمولة المتجر %", merchantRate, { merchantRate = it.filter { c -> c.isDigit() } }, placeholder = "15")
            Spacer(Modifier.height(8.dp))
            LabeledField("عمولة المندوب %", driverRate, { driverRate = it.filter { c -> c.isDigit() } }, placeholder = "20")
            Spacer(Modifier.height(10.dp))
            PrimaryButton("حفظ العمولات", onClick = {
                vm.setCommission((merchantRate.toDoubleOrNull() ?: 15.0) / 100.0, (driverRate.toDoubleOrNull() ?: 20.0) / 100.0)
            })
        }

        SectionTitle("الطلبات الجارية", actionLabel = "عرض الكل") { vm.navigate(Screen.MerchantOrders) }
        vm.orders.take(3).forEach { order ->
            OrderCard(order = order, onClick = { vm.selectOrder(order.id) })
            Spacer(Modifier.height(10.dp))
        }

        SectionTitle("المحافظ الخارجية")
        GlassCard(padding = 0.dp) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                (vm.paymentMethodsFor("merchant") + vm.paymentMethodsFor("courier")).forEach { method ->
                    ListRow(
                        icon = AppIcons.wallet,
                        title = method.provider,
                        subtitle = "${method.accountNumber} · ${method.holderName}",
                        trailing = if (method.isDefault) "افتراضية" else null,
                    )
                }
                if (vm.paymentMethodsFor("merchant").isEmpty() && vm.paymentMethodsFor("courier").isEmpty()) {
                    ListRow(icon = AppIcons.wallet, title = "لا توجد محافظ مضافة", subtitle = "تُضاف من شاشة المحفظة لكل حساب")
                }
            }
        }

        SectionTitle("طلبات الحسابات الجديدة")
        GlassCard(padding = 12.dp) {
            if (vm.pendingAccounts.isEmpty()) {
                Text("لا توجد طلبات جديدة.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            } else {
                vm.pendingAccounts.forEach { account ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(account.name, style = MaterialTheme.typography.titleSmall, color = Ink)
                            Text("${account.phone} · ${account.role.label}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text(
                                if (account.approved) "معتمد" else "بانتظار الموافقة",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (account.approved) Success else Warning,
                            )
                        }
                        if (!account.approved) {
                            GhostButton("اعتماد", icon = AppIcons.check, onClick = { vm.approveAccount(account.id) })
                            Spacer(Modifier.width(6.dp))
                            GhostButton("رفض", icon = AppIcons.close, onClick = { vm.rejectAccount(account.id) })
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        SectionTitle("قاعدة البيانات")
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(AppIcons.store, null, tint = Velvet, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Supabase · PostgreSQL", style = MaterialTheme.typography.titleSmall, color = Ink)
            }
            Spacer(Modifier.height(6.dp))
            InfoRow("المشروع", "fndyygmbwutomxxnbjly")
            InfoRow("حالة الربط", "بانتظار مفاتيح الوصول", valueColor = Warning)
            Spacer(Modifier.height(8.dp))
            GhostButton("فتح لوحة Supabase", icon = AppIcons.card, onClick = {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://supabase.com/dashboard/project/fndyygmbwutomxxnbjly"))
                )
            })
        }

        SectionTitle("حساب مدير النظام")
        GlassCard {
            InfoRow("الاسم", "احمد محسون")
            InfoRow("الصلاحية", "مدير النظام (Super Admin)", valueColor = Success)
            InfoRow("المصادقة", "محلية الآن · Supabase Auth لاحقًا")
        }

        Spacer(Modifier.height(16.dp))
        SecondaryButton("تسجيل الخروج", onClick = { vm.adminLogout() }, icon = AppIcons.logout)
        Spacer(Modifier.height(18.dp))
    }
}
