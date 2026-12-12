package com.arrivingnow.app.data

import android.content.Context
import android.content.SharedPreferences

/** حفظ جلسة الدخول (اختياري) لدعم «حفظ تسجيل الدخول» و«الدخول بالبصمة». */
object SessionStore {
    private const val PREFS = "arriving_now_session"
    private const val KEY_ID = "identifier"
    private const val KEY_TARGET = "target"
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    fun save(identifier: String, target: String) {
        prefs?.edit()?.putString(KEY_ID, identifier)?.putString(KEY_TARGET, target)?.apply()
    }

    fun clear() {
        prefs?.edit()?.clear()?.apply()
    }

    fun savedIdentifier(): String? = prefs?.getString(KEY_ID, null)

    fun savedTarget(): String? = prefs?.getString(KEY_TARGET, null)

    fun hasSaved(): Boolean = savedTarget() != null
}
