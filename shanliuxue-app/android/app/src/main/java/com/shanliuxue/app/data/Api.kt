package com.shanliuxue.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

const val CLIENT_ID = "e5cd7e4891bf95d1d19206ce24a7b32e"

object SlxSession {
    private const val PREFS = "slx_native_session"
    @Volatile var token: String = ""
    @Volatile var phone: String = ""
    @Volatile var apiBase: String = "http://172.16.30.94:8086"

    fun setApiBase(context: Context, base: String) {
        val normalized = base.trim().trimEnd('/')
        if (normalized.isEmpty()) return
        apiBase = normalized
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("apiBase", normalized).apply()
    }

    fun init(context: Context) {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        token = sp.getString("token", "") ?: ""
        phone = sp.getString("phone", "") ?: ""
        apiBase = sp.getString("apiBase", apiBase) ?: apiBase
    }

    fun save(context: Context, newToken: String, newPhone: String) {
        token = newToken
        phone = newPhone
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("token", newToken).putString("phone", newPhone).apply()
    }

    fun logout(context: Context) {
        token = ""
        phone = ""
        // 仅清除登录态，保留 apiBase（真机/模拟器联调地址）与已保存的服务地址
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove("token").remove("phone").apply()
    }

    val isLoggedIn: Boolean get() = token.isNotEmpty()
}

data class ApiResult(val code: Int, val msg: String, val data: Any?) {
    val ok: Boolean get() = code == 200
    val obj: JSONObject get() = data as? JSONObject ?: JSONObject()
    val items: List<JSONObject>
        get() {
            val d = data as? JSONObject ?: return emptyList()
            for (key in listOf("items", "list")) {
                val arr = d.optJSONArray(key)
                if (arr != null) return arr.objects()
            }
            return emptyList()
        }
}

fun JSONArray.objects(): List<JSONObject> {
    val out = ArrayList<JSONObject>()
    for (i in 0 until length()) {
        val o = optJSONObject(i)
        if (o != null) out.add(o)
    }
    return out
}

fun JSONObject.obj(key: String): JSONObject = optJSONObject(key) ?: JSONObject()
fun JSONObject.arr(key: String): List<JSONObject> = optJSONArray(key)?.objects() ?: emptyList()
fun JSONObject.str(key: String, def: String = ""): String {
    if (isNull(key)) return def
    val v = opt(key)
    return when (v) {
        null, JSONObject.NULL -> def
        is String -> v
        is Number, is Boolean -> v.toString()
        else -> def
    }
}
fun JSONObject.int(key: String, def: Int = 0): Int {
    if (isNull(key)) return def
    return when (val v = opt(key)) {
        is Number -> v.toInt()
        is String -> v.toIntOrNull() ?: def
        else -> def
    }
}
fun JSONObject.dbl(key: String, def: Double = 0.0): Double {
    if (isNull(key)) return def
    return when (val v = opt(key)) {
        is Number -> v.toDouble()
        is String -> v.toDoubleOrNull() ?: def
        else -> def
    }
}
fun JSONObject.bool(key: String, def: Boolean = false): Boolean {
    if (isNull(key)) return def
    return when (val v = opt(key)) {
        is Boolean -> v
        is Number -> v.toInt() != 0
        is String -> v.equals("true", true) || v == "1"
        else -> def
    }
}
fun JSONObject.strList(key: String): List<String> {
    val arr = optJSONArray(key) ?: return emptyList()
    val out = ArrayList<String>()
    for (i in 0 until arr.length()) {
        val s = arr.optString(i, "")
        if (s.isNotEmpty() && s != "null") out.add(s)
    }
    return out
}

object SlxApi {
    suspend fun get(path: String, auth: Boolean = true): ApiResult = request("GET", path, null, auth)
    suspend fun post(path: String, body: JSONObject = JSONObject(), auth: Boolean = true, headers: Map<String, String> = emptyMap()): ApiResult = request("POST", path, body, auth, headers)
    suspend fun put(path: String, body: JSONObject = JSONObject(), auth: Boolean = true): ApiResult = request("PUT", path, body, auth)
    suspend fun delete(path: String, auth: Boolean = true): ApiResult = request("DELETE", path, null, auth)

    /** 文件直传：对 upload-url 返回的地址 PUT 原始字节（用于社区发帖图片上传）。 */
    suspend fun putRaw(url: String, bytes: ByteArray, contentType: String): ApiResult = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val target = if (url.startsWith("http://") || url.startsWith("https://")) url
            else SlxSession.apiBase.trimEnd('/') + (if (url.startsWith("/")) url else "/$url")
            conn = (URL(target).openConnection() as HttpURLConnection).apply {
                requestMethod = "PUT"
                connectTimeout = 20000
                readTimeout = 30000
                doOutput = true
                setRequestProperty("clientid", CLIENT_ID)
                setRequestProperty("Content-Type", contentType)
                if (SlxSession.token.isNotEmpty()) setRequestProperty("Authorization", "Bearer ${SlxSession.token}")
                outputStream.use { it.write(bytes) }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else (conn.errorStream ?: conn.inputStream)
            val text = stream?.let { BufferedReader(it.reader(Charsets.UTF_8)).use { r -> r.readText() } } ?: ""
            if (code in 200..299) {
                if (text.trim().startsWith("{")) {
                    val json = JSONObject(text)
                    ApiResult(json.optInt("code", 200), json.optString("msg", "ok"), json.opt("data"))
                } else ApiResult(200, "ok", null)
            } else {
                val msg = try { JSONObject(text).optString("msg", "上传失败 HTTP $code") } catch (e: Exception) { "上传失败 HTTP $code" }
                ApiResult(0, msg, null)
            }
        } catch (e: Exception) {
            ApiResult(0, "上传失败：${e.message ?: "网络异常"}", null)
        } finally {
            conn?.disconnect()
        }
    }

    private suspend fun request(method: String, path: String, body: JSONObject?, auth: Boolean, headers: Map<String, String> = emptyMap()): ApiResult = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val url = URL(SlxSession.apiBase.trimEnd('/') + path)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 15000
                readTimeout = 15000
                setRequestProperty("clientid", CLIENT_ID)
                setRequestProperty("Accept", "application/json")
                headers.forEach { (k, v) -> setRequestProperty(k, v) }
                if (auth && SlxSession.token.isNotEmpty()) {
                    setRequestProperty("Authorization", "Bearer ${SlxSession.token}")
                }
                if (body != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                }
            }
            val stream = if (conn.responseCode in 200..299) conn.inputStream else (conn.errorStream ?: conn.inputStream)
            val text = BufferedReader(stream.reader(Charsets.UTF_8)).use { it.readText() }
            val json = JSONObject(text)
            val code = json.optInt("code", -1)
            if (code == 401 && auth) SlxSession.token = ""
            ApiResult(code, json.optString("msg", "请求失败"), json.opt("data"))
        } catch (e: Exception) {
            ApiResult(0, "无法连接后端：${e.message ?: "网络异常"}", null)
        } finally {
            conn?.disconnect()
        }
    }
}

fun slxCountry(code: String): String = when (code) {
    "AU" -> "澳大利亚"; "US" -> "美国"; "GB", "UK" -> "英国"; "HK" -> "中国香港"
    "CA" -> "加拿大"; "SG" -> "新加坡"; "NZ" -> "新西兰"; "JP" -> "日本"; "MY" -> "马来西亚"
    else -> if (code.isEmpty()) "海外" else code
}

fun slxIdentity(code: String): String = when (code) {
    "HIGH_SCHOOL" -> "高中生"; "UNDERGRADUATE" -> "大学生"; "OVERSEAS_STUDENT" -> "留学生"
    "EMPLOYED" -> "在职人员"; "OTHER" -> "其他"; "EDUCATOR" -> "教育从业者"
    else -> code
}

fun slxStatus(code: String): String = when (code) {
    "APPROVED" -> "已通过"; "PENDING" -> "审核中"; "REJECTED" -> "已驳回"; "NONE" -> "未认证"
    "PUBLISHED" -> "已发布"; "COMPLETED" -> "已完成"; "PENDING_CONFIRM" -> "待确认"
    "ACCEPTED" -> "已接受"; "CANCELLED" -> "已取消"
    "PENDING_PAYMENT" -> "待支付"; "PAID" -> "已支付"; "DELIVERED" -> "已发货"; "SHIPPED" -> "已发货"; "REFUNDED" -> "已退款"
    else -> code
}

fun slxDate(raw: String): String = if (raw.length >= 10) raw.substring(0, 10) else raw
