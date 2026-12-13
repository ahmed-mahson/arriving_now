package com.arrivingnow.app.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/** كتالوج المتاجر والأصناف القادم من Supabase. */
data class CatalogSnapshot(
    val stores: List<StoreRecord>,
    val menu: List<MenuItemRecord>,
)

object SupabaseRepository {
    suspend fun fetchCatalog(): SupaResult<CatalogSnapshot> {
        val storesResult = SupabaseClient.select("stores", "select=*&order=created_at.asc")
        val storesJson = when (storesResult) {
            is SupaResult.Success -> storesResult.value
            is SupaResult.Failure -> return SupaResult.Failure(storesResult.message, storesResult.status)
        }
        val stores = storesJson.toRecords { StoreRecord.fromJson(it) }
        if (stores.isEmpty()) return SupaResult.Success(CatalogSnapshot(emptyList(), emptyList()))

        val menuResult = SupabaseClient.select(
            "menu_items",
            "select=*&store_id=eq.${stores.first().id}&order=created_at.asc",
        )
        val menuJson = when (menuResult) {
            is SupaResult.Success -> menuResult.value
            is SupaResult.Failure -> return SupaResult.Failure(menuResult.message, menuResult.status)
        }
        return SupaResult.Success(CatalogSnapshot(stores, menuJson.toRecords { MenuItemRecord.fromJson(it) }))
    }

    private inline fun <T> JSONArray.toRecords(transform: (JSONObject) -> T): List<T> =
        (0 until length()).map { transform(getJSONObject(it)) }
}

/** تخزين مؤقت لآخر كتالوج حتى يعمل التطبيق دون إنترنت. */
object CatalogCache {
    private const val PREFS = "arriving_now_catalog"
    private const val KEY = "catalog"
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    fun save(snapshot: CatalogSnapshot) {
        val root = JSONObject().apply {
            put("stores", JSONArray().apply { snapshot.stores.forEach { put(it.toJson()) } })
            put("menu", JSONArray().apply { snapshot.menu.forEach { put(it.toJson()) } })
        }
        prefs?.edit()?.putString(KEY, root.toString())?.apply()
    }

    fun load(): CatalogSnapshot? {
        val raw = prefs?.getString(KEY, null) ?: return null
        return runCatching {
            val root = JSONObject(raw)
            val stores = root.optJSONArray("stores")?.let { arr ->
                (0 until arr.length()).map { StoreRecord.fromJson(arr.getJSONObject(it)) }
            }.orEmpty()
            val menu = root.optJSONArray("menu")?.let { arr ->
                (0 until arr.length()).map { MenuItemRecord.fromJson(arr.getJSONObject(it)) }
            }.orEmpty()
            CatalogSnapshot(stores, menu)
        }.getOrNull()
    }
}

/** حفظ الحسابات المنشأة محليًا (تسجيل/موافقات/كلمات مرور) لتبقى بعد إغلاق التطبيق. */
object AccountsCache {
    private const val PREFS = "arriving_now_accounts"
    private const val KEY = "accounts"
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    fun save(accounts: List<PendingAccount>) {
        val array = JSONArray().apply { accounts.forEach { put(it.toJson()) } }
        prefs?.edit()?.putString(KEY, array.toString())?.apply()
    }

    fun load(): List<PendingAccount> {
        val raw = prefs?.getString(KEY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { PendingAccount.fromJson(array.getJSONObject(it)) }
        }.getOrDefault(emptyList())
    }

    fun clear() {
        prefs?.edit()?.clear()?.apply()
    }
}
