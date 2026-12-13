package com.arrivingnow.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

/** إعدادات مشروع Supabase (المفتاح العام publishable آمن للتضمين في التطبيق). */
object SupabaseConfig {
    const val URL = "https://fndyygmbwutomxxnbjly.supabase.co"
    const val PUBLISHABLE_KEY = "sb_publishable_TEHiRPehA5f8Hq0Yem3MCA_8crClLbo"
}

sealed interface SupaResult<out T> {
    data class Success<T>(val value: T) : SupaResult<T>
    data class Failure(val message: String, val status: Int = 0) : SupaResult<Nothing>
}

data class SupaSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String,
    val role: String?,
    val fullName: String?,
)

/**
 * عميل Supabase خفيف عبر REST (بدون مكتبات إضافية):
 * المصادقة على /auth/v1 والبيانات على /rest/v1.
 */
object SupabaseClient {

    private data class Response(val code: Int, val body: String)

    private fun request(
        path: String,
        method: String = "GET",
        body: String? = null,
        token: String? = null,
        extraHeaders: Map<String, String> = emptyMap(),
    ): Response {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(SupabaseConfig.URL + path).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 20_000
                readTimeout = 20_000
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer ${token ?: SupabaseConfig.PUBLISHABLE_KEY}")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
                extraHeaders.forEach { (key, value) -> setRequestProperty(key, value) }
                if (body != null) doOutput = true
            }
            if (body != null) connection.outputStream.use { it.write(body.toByteArray()) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
            Response(code, text)
        } catch (_: Throwable) {
            // فشل الشبكة أو العنوان: لا نُسقط التطبيق، ونبقي البيانات المخزنة محليًا.
            Response(0, "")
        } finally {
            runCatching { connection?.disconnect() }
        }
    }

    private fun errorMessage(response: Response): String {
        if (response.code == 0) return "تعذر الاتصال بالإنترنت"
        val parsed = runCatching {
            val json = JSONObject(response.body)
            json.optString("msg")
                .ifBlank { json.optString("error_description") }
                .ifBlank { json.optString("message") }
                .ifBlank { json.optString("error") }
        }.getOrDefault("")
        return arabicAuthError(parsed.ifBlank { "تعذر الاتصال (${response.code})" })
    }

    suspend fun signUp(
        email: String,
        password: String,
        fullName: String,
        phone: String,
        role: String,
    ): SupaResult<String> = withContext(Dispatchers.IO) {
        val body = JSONObject().apply {
            put("email", email)
            put("password", password)
            put(
                "data",
                JSONObject().apply {
                    put("full_name", fullName)
                    put("phone", phone)
                    put("role", role)
                },
            )
        }
        val response = request("/auth/v1/signup", "POST", body.toString())
        if (response.code in 200..299) {
            val token = runCatching { JSONObject(response.body).optString("access_token") }.getOrDefault("")
            SupaResult.Success(
                if (token.isBlank()) "تم إنشاء الحساب. أكد بريدك الإلكتروني ثم سجّل الدخول."
                else "تم إنشاء الحساب وتسجيل الدخول."
            )
        } else {
            SupaResult.Failure(errorMessage(response), response.code)
        }
    }

    suspend fun signIn(email: String, password: String): SupaResult<SupaSession> = withContext(Dispatchers.IO) {
        val body = JSONObject().put("email", email).put("password", password).toString()
        val response = request("/auth/v1/token?grant_type=password", "POST", body)
        if (response.code in 200..299) {
            val json = JSONObject(response.body)
            val user = json.optJSONObject("user")
            val metadata = user?.optJSONObject("user_metadata")
            SupaResult.Success(
                SupaSession(
                    accessToken = json.optString("access_token"),
                    refreshToken = json.optString("refresh_token"),
                    userId = user?.optString("id").orEmpty(),
                    email = user?.optString("email").orEmpty(),
                    role = metadata?.optString("role")?.takeIf { it.isNotBlank() && it != "null" },
                    fullName = metadata?.optString("full_name")?.takeIf { it.isNotBlank() && it != "null" },
                )
            )
        } else {
            SupaResult.Failure(errorMessage(response), response.code)
        }
    }

    suspend fun select(table: String, query: String, token: String? = null): SupaResult<JSONArray> =
        withContext(Dispatchers.IO) {
            val response = request("/rest/v1/$table?$query", token = token)
            if (response.code in 200..299) SupaResult.Success(JSONArray(response.body))
            else SupaResult.Failure(errorMessage(response), response.code)
        }

    suspend fun insert(table: String, json: JSONObject, token: String? = null): SupaResult<JSONArray> =
        withContext(Dispatchers.IO) {
            val response = request(
                "/rest/v1/$table",
                "POST",
                json.toString(),
                token,
                mapOf("Prefer" to "return=representation"),
            )
            if (response.code in 200..299) {
                SupaResult.Success(runCatching { JSONArray(response.body) }.getOrElse { JSONArray() })
            } else {
                SupaResult.Failure(errorMessage(response), response.code)
            }
        }

    suspend fun update(table: String, filter: String, json: JSONObject, token: String? = null): SupaResult<JSONArray> =
        withContext(Dispatchers.IO) {
            val response = request(
                "/rest/v1/$table?$filter",
                "PATCH",
                json.toString(),
                token,
                mapOf("Prefer" to "return=representation"),
            )
            if (response.code in 200..299) {
                SupaResult.Success(runCatching { JSONArray(response.body) }.getOrElse { JSONArray() })
            } else {
                SupaResult.Failure(errorMessage(response), response.code)
            }
        }

    suspend fun authSettings(): SupaResult<JSONObject> = withContext(Dispatchers.IO) {
        val response = request("/auth/v1/settings")
        if (response.code in 200..299) SupaResult.Success(JSONObject(response.body))
        else SupaResult.Failure(errorMessage(response), response.code)
    }

    private fun arabicAuthError(message: String): String = when {
        message.contains("Invalid login credentials", true) -> "البريد أو كلمة المرور غير صحيحة"
        message.contains("Email not confirmed", true) -> "يجب تأكيد البريد الإلكتروني أولًا"
        message.contains("already registered", true) || message.contains("already been registered", true) ->
            "هذا البريد مسجل مسبقًا"
        message.contains("Password should be", true) -> "كلمة المرور ضعيفة (6 أحرف على الأقل)"
        message.contains("rate limit", true) -> "محاولات كثيرة، انتظر قليلًا"
        message.contains("Unable to validate email", true) -> "البريد الإلكتروني غير صحيح"
        else -> message
    }
}
