package com.quranofficial.kurdishassistant

import android.content.Context
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object AiClient {
    private val http = OkHttpClient.Builder().connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS).callTimeout(70, TimeUnit.SECONDS).build()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    fun endpoint(context: Context): String =
        context.getSharedPreferences("ultra_settings", Context.MODE_PRIVATE)
            .getString("backend_url", "")?.trim().orEmpty()

    fun saveEndpoint(context: Context, value: String) {
        context.getSharedPreferences("ultra_settings", Context.MODE_PRIVATE)
            .edit().putString("backend_url", value.trim()).apply()
    }

    fun send(context: Context, message: String, history: List<Pair<String, String>>): String {
        val url = endpoint(context)
        require(url.startsWith("https://") && url.endsWith("/api/chat")) {
            "پێشتر بەستەری HTTPS ـی Backend دابنێ لە ڕێکخستنەکان (کۆتایی بە /api/chat)."
        }
        val contents = JSONArray()
        history.takeLast(12).forEach { (role, text) ->
            contents.put(JSONObject().put("role", if (role == "assistant") "model" else "user")
                .put("parts", JSONArray().put(JSONObject().put("text", text))))
        }
        contents.put(JSONObject().put("role", "user")
            .put("parts", JSONArray().put(JSONObject().put("text", message))))
        val payload = JSONObject().put("contents", contents)
            .put("systemInstruction", JSONObject().put("parts", JSONArray().put(
                JSONObject().put("text", "You are Kurdish AI Assistant ULTRA MAX. Always answer clearly in Sorani Kurdish unless the user requests another language. Be honest, safe, and do not invent live data.")
            )))
        val request = Request.Builder().url(url).post(payload.toString().toRequestBody(jsonType))
            .header("Accept", "application/json").build()
        return http.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val detail = runCatching { JSONObject(body).optString("error") }.getOrNull()
                throw IllegalStateException(detail?.takeIf { it.isNotBlank() } ?: "هەڵەی سێرڤەر (${response.code})")
            }
            val text = JSONObject(body).optJSONArray("candidates")?.optJSONObject(0)
                ?.optJSONObject("content")?.optJSONArray("parts")?.optJSONObject(0)
                ?.optString("text").orEmpty()
            if (text.isBlank()) throw IllegalStateException("وەڵامی AI بەتاڵ بوو.")
            text
        }
    }
}
