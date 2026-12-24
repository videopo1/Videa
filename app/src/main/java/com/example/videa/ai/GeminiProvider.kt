package com.example.videa.ai

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class GeminiProvider(
    private val config: AIProviderConfig,
) : AIProvider {
    override val id = AIProviderId.GEMINI

    override fun validateApiKey(apiKey: String): String? {
        if (apiKey.isBlank()) return "Wklej klucz Google Gemini API."
        val response = executeHttp(
            apiKey = apiKey,
            url = "https://generativelanguage.googleapis.com/v1beta/models",
            method = "GET",
        )
        return if (response.status in (200..299)) null
        else AIResponseHandler.apiError(response.body, "Nie udało się zweryfikować klucza Gemini (HTTP ${response.status}).")
    }

    override fun generate(apiKey: String, request: AIChatRequest): String {
        require(apiKey.isNotBlank()) { "Brak klucza Gemini API." }
        val model = config.model.ifBlank { "gemini-2.5-flash" }
        val systemPart = JSONObject().put("parts", JSONArray().put(JSONObject().put("text", request.systemInstruction)))
        val userContent = JSONObject().put("role", "user").put("parts", JSONArray().put(JSONObject().put("text", request.prompt)))
        val genConfig = JSONObject().put("temperature", request.temperature).put("maxOutputTokens", request.maxOutputTokens)

        val body = JSONObject()
            .put("systemInstruction", systemPart)
            .put("contents", JSONArray().put(userContent))
            .put("generationConfig", genConfig)

        val result = executeHttp(
            apiKey = apiKey,
            url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent",
            method = "POST",
            body = body.toString(),
        )
        if (result.status !in (200..299)) AIResponseHandler.httpError("Gemini", result.status, result.body)
        return AIResponseHandler.parseGemini(result.body)
    }

    private data class HttpResult(val status: Int, val body: String)

    private fun executeHttp(apiKey: String, url: String, method: String, body: String? = null): HttpResult {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = config.connectTimeoutMs
                readTimeout = config.readTimeoutMs
                setRequestProperty("x-goog-api-key", apiKey)
                setRequestProperty("Accept", "application/json")
                if (body != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                }
            }
            if (body != null) connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            val stream = if (status in (200..299)) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            return HttpResult(status, text)
        } catch (e: Exception) {
            throw IllegalStateException("Nie udało się połączyć z Gemini: ${e.message ?: "błąd sieci"}.", e)
        } finally {
            connection?.disconnect()
        }
    }
}