package com.example.videa.ai

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class AnthropicProvider(
    private val config: AIProviderConfig,
) : AIProvider {
    override val id = AIProviderId.ANTHROPIC

    override fun validateApiKey(apiKey: String): String? {
        if (apiKey.isBlank()) return "Wklej klucz Anthropic API."
        // API Anthropic nie udostępnia prostego, neutralnego kosztowo endpointu walidacyjnego.
        // Weryfikacja odbywa się przy pierwszym żądaniu wiadomości.
        return if (apiKey.trim().length >= 20) null else "Klucz Anthropic wygląda na niekompletny."
    }

    override fun generate(apiKey: String, request: AIChatRequest): String {
        require(apiKey.isNotBlank()) { "Brak klucza Anthropic API." }
        val message = JSONObject()
            .put("role", "user")
            .put("content", request.prompt)
        val body = JSONObject()
            .put("model", config.model.ifBlank { "claude-3-5-haiku-latest" })
            .put("max_tokens", request.maxOutputTokens)
            .put("temperature", request.temperature)
            .put("system", request.systemInstruction)
            .put("messages", JSONArray().put(message))
        var connection: HttpURLConnection? = null
        try {
            connection = (URL((config.baseUrl ?: "https://api.anthropic.com/v1").trimEnd('/') + "/messages")
                .openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = config.connectTimeoutMs
                readTimeout = config.readTimeoutMs
                doOutput = true
                setRequestProperty("x-api-key", apiKey)
                setRequestProperty("anthropic-version", "2023-06-01")
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json")
            }
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            val stream = if (status in (200..299)) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (status !in (200..299)) AIResponseHandler.httpError("Anthropic", status, response)
            return AIResponseHandler.parseAnthropic(response)
        } catch (e: Exception) {
            (e as? IllegalStateException)?.let { throw it }
            throw IllegalStateException("Nie udało się połączyć z Anthropic: ${e.message ?: "błąd sieci"}.", e)
        } finally {
            connection?.disconnect()
        }
    }
}