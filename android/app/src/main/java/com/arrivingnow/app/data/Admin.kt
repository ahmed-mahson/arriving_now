package com.arrivingnow.app.data

/** صلاحيات لوحة الإدارة (تُمنح كاملة لمدير النظام وتُخصص للمساعدين). */
object AdminPermissions {
    const val OVERVIEW = "overview"
    const val USERS = "users"
    const val ASSISTANTS = "assistants"
    const val FINANCIALS = "financials"
    const val PRICING = "pricing"
    const val CONTENT = "content"

    val all = listOf(OVERVIEW, USERS, ASSISTANTS, FINANCIALS, PRICING, CONTENT)

    fun label(permission: String): String = when (permission) {
        OVERVIEW -> "الرئيسية والخريطة الحية"
        USERS -> "إدارة المستخدمين والوثائق"
        ASSISTANTS -> "المساعدون والصلاحيات"
        FINANCIALS -> "التسويات وتصفية العهد"
        PRICING -> "التسعيرة والعمولات"
        CONTENT -> "الأقسام والبنرات والكوبونات"
        else -> permission
    }
}
