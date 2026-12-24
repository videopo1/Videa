package com.example.videa.ai

import org.json.JSONObject

/** Wspólne parsowanie odpowiedzi i błędów różnych API. */
object AIResponseHandler {
    fun parseOpenAI(body: String): String {
        val root = JSONObject(body)
        val choices = root.optJSONArray("choices")
            ?: throw IllegalStateException(apiError(body, "OpenAI nie zwróciło listy odpowiedzi."))
        val message = choices.optJSONObject(0)?.optJSONObject("message")
            ?: throw IllegalStateException(apiError(body, "OpenAI nie zwróciło treści wiadomości."))
        return message.optString("content").trim().ifBlank {
            throw IllegalStateException("OpenAI zwróciło pustą odpowiedź.")
        }
    }

    fun parseGemini(body: String): String {
        val root = JSONObject(body)
        val candidates = root.optJSONArray("candidates")
            ?: throw IllegalStateException(apiError(body, "Gemini nie zwróciło kandydatów odpowiedzi."))
        val parts = candidates.optJSONObject(0)
            ?.optJSONObject("content")
            ?.optJSONArray("parts")
            ?: throw IllegalStateException(apiError(body, "Gemini nie zwróciło treści odpowiedzi."))
        val answer = buildString {
            for (i in 0 until parts.length()) {
                val text = parts.optJSONObject(i)?.optString("text").orEmpty()
                if (text.isNotBlank()) {
                    if (isNotEmpty()) append('\n')
                    append(text)
                }
            }
        }.trim()
        return answer.ifBlank { throw IllegalStateException("Gemini zwróciło pustą odpowiedź.") }
    }

    fun parseAnthropic(body: String): String {
        val root = JSONObject(body)
        val content = root.optJSONArray("content")
            ?: throw IllegalStateException(apiError(body, "Anthropic nie zwrócił treści odpowiedzi."))
        val answer = buildString {
            for (i in 0 until content.length()) {
                val item = content.optJSONObject(i) ?: continue
                if (item.optString("type") == "text") {
                    val text = item.optString("text")
                    if (text.isNotBlank()) {
                        if (isNotEmpty()) append('\n')
                        append(text)
                    }
                }
            }
        }.trim()
        return answer.ifBlank { throw IllegalStateException("Anthropic zwrócił pustą odpowiedź.") }
    }

    fun apiError(body: String, fallback: String): String {
        return runCatching {
            val root = JSONObject(body)
            root.optJSONObject("error")?.let { error ->
                error.optString("message").takeIf(String::isNotBlank)
                    ?: error.optString("type").takeIf(String::isNotBlank)
            } ?: root.optString("message").takeIf(String::isNotBlank)
        }.getOrNull() ?: fallback
    }

    fun httpError(provider: String, status: Int, body: String): Nothing {
        val detail = apiError(body, "Brak dodatkowych informacji.")
        throw IllegalStateException("$provider zwrócił HTTP $status: $detail")
    }
}