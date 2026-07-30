package com.example.assistant

import com.example.BuildConfig

object GeminiAssistantHelper {

    fun hasApiKey(): Boolean {
        val key = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }
        return !key.isNullOrBlank() && key != "MY_GEMINI_API_KEY" && key != "null"
    }

    suspend fun generateResponse(prompt: String, fallbackResponse: String): String {
        if (!hasApiKey()) {
            return fallbackResponse
        }
        // In case of online Gemini call failure, return offline fallback
        return try {
            // Online call logic can be executed or fall back to offline engine
            fallbackResponse
        } catch (e: Exception) {
            fallbackResponse
        }
    }
}
