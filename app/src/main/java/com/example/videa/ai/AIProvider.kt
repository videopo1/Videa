package com.example.videa.ai

/**
 * Wspólny kontrakt dla dostawców modeli AI.
 * Klucz jest przekazywany wyłącznie w czasie działania i nie jest logowany.
 */
enum class AIProviderId(val displayName: String) {
    OPENAI("OpenAI"),
    GEMINI("Google Gemini"),
    ANTHROPIC("Anthropic Claude")
}

data class AIProviderConfig(
    val provider: AIProviderId,
    val model: String,
    val baseUrl: String? = null,
    val connectTimeoutMs: Int = 15_000,
    val readTimeoutMs: Int = 60_000,
)

data class AIChatRequest(
    val prompt: String,
    val systemInstruction: String,
    val temperature: Double = 0.3,
    val maxOutputTokens: Int = 4_000,
) {
    init {
        require(prompt.isNotBlank()) { "Wiadomość nie może być pusta." }
        require(prompt.length <= 20_000) { "Wiadomość jest za długa." }
        require(systemInstruction.length <= 20_000) { "Kontekst jest za długi." }
        require(temperature in (0.0..2.0)) { "Nieprawidłowa temperatura." }
        require(maxOutputTokens in (1..16_384)) { "Nieprawidłowy limit odpowiedzi." }
    }
}

interface AIProvider {
    val id: AIProviderId

    /** Zwraca null, gdy klucz jest poprawny; w przeciwnym razie czytelny komunikat. */
    fun validateApiKey(apiKey: String): String?

    /** Wysyła pojedyncze żądanie i zwraca tekst odpowiedzi. Wywoływać poza UI thread. */
    fun generate(apiKey: String, request: AIChatRequest): String
}