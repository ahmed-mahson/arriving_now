package com.arrivingnow.app.data

import java.util.Locale

/** أسماء الأدوار ثابتة في كل الشاشات. */
enum class UserRole(val label: String) {
    Merchant("صاحب متجر أو مطعم"),
    Courier("مندوب توصيل"),
    Customer("عميل"),
}

enum class OrderStatus(val label: String) {
    New("جديد"),
    Preparing("قيد التجهيز"),
    OnWay("في الطريق"),
    Done("تم التسليم"),
}

enum class PaymentChannel(val label: String) {
    Cash("نقدًا عند الاستلام"),
    Wallet("محفظة إلكترونية"),
}

data class DemoOrder(
    val id: String,
    val title: String,
    val customer: String,
    val phone: String,
    val address: String,
    val itemsCount: Int,
    val itemsTotal: Double,
    val deliveryFee: Double,
    val distanceKm: Double,
    val status: OrderStatus,
    val note: String = "",
    val courier: String = "المندوب",
    val paymentChannel: PaymentChannel = PaymentChannel.Cash,
    val settled: Boolean = false,
) {
    val total: Double get() = itemsTotal + deliveryFee
}

data class MenuItem(
    val id: String,
    val name: String,
    val price: Double,
    val category: String,
    val description: String,
    val available: Boolean,
    val imageUri: String? = null,
)

data class Offer(
    val id: String,
    val title: String,
    val description: String,
    val active: Boolean,
)

data class AppNotification(
    val id: String,
    val title: String,
    val text: String,
    val time: String,
    val kind: NotificationKind,
    val read: Boolean = false,
)

enum class NotificationKind { NewOrder, OnTheWay, Delivered, Info }

data class CourierDocument(
    val id: String,
    val name: String,
    val hint: String,
    val verified: Boolean,
)

/** حساب جديد ينتظر موافقة مدير النظام قبل تفعيل الدخول. */
data class PendingAccount(
    val id: String,
    val name: String,
    val phone: String,
    val role: UserRole,
    val approved: Boolean = false,
    val password: String = "",
    val username: String = "",
    val email: String = "",
    val active: Boolean = true,
) {
    fun toJson(): org.json.JSONObject = org.json.JSONObject().apply {
        put("id", id)
        put("name", name)
        put("phone", phone)
        put("role", role.name)
        put("approved", approved)
        put("password", password)
        put("username", username)
        put("email", email)
        put("active", active)
    }

    companion object {
        fun fromJson(json: org.json.JSONObject): PendingAccount? = runCatching {
            PendingAccount(
                id = json.optString("id"),
                name = json.optString("name"),
                phone = json.optString("phone"),
                role = UserRole.valueOf(json.optString("role", UserRole.Customer.name)),
                approved = json.optBoolean("approved"),
                password = json.optString("password"),
                username = json.optString("username"),
                email = json.optString("email"),
                active = json.optBoolean("active", true),
            )
        }.getOrNull()
    }
}

/** مساعد مدير نظام بصلاحيات محددة. */
data class Assistant(
    val id: String,
    val name: String,
    val phone: String,
    val password: String,
    val permissions: Set<String>,
)

/** إعدادات التسعيرة والعمولات. */
data class PricingConfig(
    val baseDeliveryFee: Double = 500.0,
    val perKmFee: Double = 200.0,
    val driverCommission: Double = 0.80,
    val storeCommission: Double = 0.10,
)

data class CategoryItem(val id: String, val name: String)

data class BannerItem(val id: String, val title: String, val imageUri: String? = null)

data class CouponItem(val id: String, val code: String, val value: Double, val active: Boolean = true)

data class DeliveryOpportunity(
    val id: String,
    val from: String,
    val to: String,
    val fee: Double,
    val distanceKm: Double,
    val minutes: Int,
    val items: String,
) {
    // أسماء عرض مختصرة تستخدمها الشاشات
    val title: String get() = from
    val pickup: String get() = from
    val dropoff: String get() = to
    val earnings: Double get() = fee
    val etaMinutes: Int get() = minutes
    val note: String get() = items
}

fun Double.money(): String =
    String.format(Locale.US, "%,.2f", this).trimEnd('0').trimEnd('.')
