package com.vineyard.Tts.app.data

import android.content.Context
import com.vineyard.Tts.app.model.ApiKeyEntry
import com.vineyard.Tts.app.model.DEFAULT_BASE_URL
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class SettingsStorage(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        "gemini_tts_studio_prefs",
        Context.MODE_PRIVATE
    )

    fun loadApiKeyEntries(): List<ApiKeyEntry> {
        val rawJson = prefs.getString(KEY_API_KEYS_JSON, null)
        if (!rawJson.isNullOrBlank()) {
            val parsed = runCatching {
                val arr = JSONArray(rawJson)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val key = obj.optString("key", "").trim()
                        if (key.isEmpty()) continue
                        add(
                            ApiKeyEntry(
                                id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                                key = key,
                                requestCount = obj.optInt("requestCount", 0).coerceAtLeast(0),
                                errorCount = obj.optInt("errorCount", 0).coerceAtLeast(0)
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
            if (parsed.isNotEmpty()) return parsed
        }

        // Seamless migration from legacy single saved API key
        val legacyKey = prefs.getString(KEY_API_KEY_LEGACY, "")?.trim().orEmpty()
        if (legacyKey.isNotEmpty()) {
            val migrated = listOf(ApiKeyEntry(key = legacyKey))
            saveApiKeyEntries(migrated)
            saveNextKeyIndex(0)
            prefs.edit().remove(KEY_API_KEY_LEGACY).apply()
            return migrated
        }

        return emptyList()
    }

    fun saveApiKeyEntries(entries: List<ApiKeyEntry>) {
        val arr = JSONArray()
        entries.forEach { entry ->
            arr.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("key", entry.key)
                    .put("requestCount", entry.requestCount)
                    .put("errorCount", entry.errorCount)
            )
        }
        prefs.edit()
            .putString(KEY_API_KEYS_JSON, arr.toString())
            .remove(KEY_API_KEY_LEGACY)
            .apply()
    }

    fun clearAllApiKeys() {
        prefs.edit()
            .remove(KEY_API_KEYS_JSON)
            .remove(KEY_API_KEY_LEGACY)
            .remove(KEY_NEXT_INDEX)
            .apply()
    }

    fun loadNextKeyIndex(): Int = prefs.getInt(KEY_NEXT_INDEX, 0).coerceAtLeast(0)

    fun saveNextKeyIndex(index: Int) {
        prefs.edit().putInt(KEY_NEXT_INDEX, index.coerceAtLeast(0)).apply()
    }

    fun loadRememberKey(): Boolean = prefs.getBoolean(KEY_REMEMBER, true)

    fun saveRememberKey(remember: Boolean) {
        prefs.edit().putBoolean(KEY_REMEMBER, remember).apply()
    }

    fun loadBaseUrl(): String = prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL

    fun saveBaseUrl(url: String) {
        prefs.edit().putString(KEY_BASE_URL, url).apply()
    }

    fun loadSelectedModel(): String = prefs.getString(KEY_MODEL, "gemini-3.8-flash-tts") ?: "gemini-3.8-flash-tts"

    fun saveSelectedModel(modelId: String) {
        prefs.edit().putString(KEY_MODEL, modelId).apply()
    }

    fun loadLanguageCode(): String = prefs.getString(KEY_LANG, "") ?: ""

    fun saveLanguageCode(code: String) {
        prefs.edit().putString(KEY_LANG, code).apply()
    }

    fun loadAudioEncoding(): String = prefs.getString(KEY_ENCODING, "LINEAR16") ?: "LINEAR16"

    fun saveAudioEncoding(encoding: String) {
        prefs.edit().putString(KEY_ENCODING, encoding).apply()
    }

    fun loadTemperature(): Float = prefs.getFloat(KEY_TEMP, 1.0f)

    fun saveTemperature(temp: Float) {
        prefs.edit().putFloat(KEY_TEMP, temp).apply()
    }

    fun loadSendTemperature(): Boolean = prefs.getBoolean(KEY_SEND_TEMP, false)

    fun saveSendTemperature(send: Boolean) {
        prefs.edit().putBoolean(KEY_SEND_TEMP, send).apply()
    }

    private companion object {
        const val KEY_API_KEY_LEGACY = "gemini_tts_api_key"
        const val KEY_API_KEYS_JSON = "gemini_tts_api_keys_pool"
        const val KEY_NEXT_INDEX = "gemini_tts_next_key_index"
        const val KEY_REMEMBER = "remember_api_key"
        const val KEY_BASE_URL = "api_base_url"
        const val KEY_MODEL = "selected_model"
        const val KEY_LANG = "language_code"
        const val KEY_ENCODING = "audio_encoding"
        const val KEY_TEMP = "temperature"
        const val KEY_SEND_TEMP = "send_temperature"
    }
}
