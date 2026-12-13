package com.arrivingnow.app.data

import org.json.JSONObject

/**
 * نماذج قراءة حقيقية لجداول Supabase في supabase/schema.sql.
 * تُستخدم عند توفر الجداول في المشروع، مع رجوع للتجربة المحلية إن لم تُنشر بعد.
 */
data class ProfileRecord(
    val id: String,
    val fullName: String,
    val phone: String,
    val role: String,
    val approved: Boolean,
    val avatarUrl: String?,
) {
    companion object {
        fun fromJson(json: JSONObject) = ProfileRecord(
            id = json.optString("id"),
            fullName = json.optString("full_name"),
            phone = json.optString("phone"),
            role = json.optString("role", "customer"),
            approved = json.optBoolean("approved"),
            avatarUrl = json.optString("avatar_url").takeIf { it.isNotBlank() && it != "null" },
        )
    }
}

data class StoreRecord(
    val id: String,
    val ownerId: String,
    val name: String,
    val description: String,
    val phone: String,
    val address: String,
    val open: Boolean,
    val hours: String,
    val logoUrl: String?,
) {
    companion object {
        fun fromJson(json: JSONObject) = StoreRecord(
            id = json.optString("id"),
            ownerId = json.optString("owner_id"),
            name = json.optString("name"),
            description = json.optString("description"),
            phone = json.optString("phone"),
            address = json.optString("address"),
            open = json.optBoolean("open", true),
            hours = json.optString("hours"),
            logoUrl = json.optString("logo_url").takeIf { it.isNotBlank() && it != "null" },
        )
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("owner_id", ownerId)
        put("name", name)
        put("description", description)
        put("phone", phone)
        put("address", address)
        put("open", open)
        put("hours", hours)
        put("logo_url", logoUrl)
    }
}

data class MenuItemRecord(
    val id: String,
    val storeId: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: String,
    val available: Boolean,
    val imageUrl: String?,
) {
    companion object {
        fun fromJson(json: JSONObject) = MenuItemRecord(
            id = json.optString("id"),
            storeId = json.optString("store_id"),
            name = json.optString("name"),
            description = json.optString("description"),
            price = json.optDouble("price"),
            category = json.optString("category", "عام"),
            available = json.optBoolean("available", true),
            imageUrl = json.optString("image_url").takeIf { it.isNotBlank() && it != "null" },
        )
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("store_id", storeId)
        put("name", name)
        put("description", description)
        put("price", price)
        put("category", category)
        put("available", available)
        put("image_url", imageUrl)
    }
}

data class OrderRecord(
    val id: String,
    val number: Int,
    val status: String,
    val payment: String,
    val itemsTotal: Double,
    val deliveryFee: Double,
    val merchantCommission: Double,
    val driverCommission: Double,
    val address: String,
) {
    companion object {
        fun fromJson(json: JSONObject) = OrderRecord(
            id = json.optString("id"),
            number = json.optInt("number"),
            status = json.optString("status", "new"),
            payment = json.optString("payment", "cash"),
            itemsTotal = json.optDouble("items_total"),
            deliveryFee = json.optDouble("delivery_fee"),
            merchantCommission = json.optDouble("merchant_commission"),
            driverCommission = json.optDouble("driver_commission"),
            address = json.optString("address"),
        )
    }
}

data class WalletRecord(
    val id: String,
    val profileId: String?,
    val role: String,
    val balance: Double,
    val creditLimit: Double,
) {
    companion object {
        fun fromJson(json: JSONObject) = WalletRecord(
            id = json.optString("id"),
            profileId = json.optString("profile_id").takeIf { it.isNotBlank() && it != "null" },
            role = json.optString("role"),
            balance = json.optDouble("balance"),
            creditLimit = json.optDouble("credit_limit"),
        )
    }
}
