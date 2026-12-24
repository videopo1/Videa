package com.example.videa.ai

import com.example.videa.style.StylePreset
import com.example.videa.style.VideaStyle

data class VideaAIRequest(
    val prompt: String,
    val task: VideaAITask = VideaAITask.CREATE_STYLE,
    val referenceUrl: String? = null,
    val figmaFileKey: String? = null,
    /** Token podany przez użytkownika; używany wyłącznie do Figma API i nigdy nie wysyłany do usługi AI. */
    val figmaAccessToken: String? = null,
    val researchQuery: String? = null,
    val includeCurrentStyle: Boolean = true,
    val userApprovedExternalProcessing: Boolean = false,
    val designPreset: StylePreset? = null,
) {
    fun validated(): VideaAIRequest {
        require(prompt.isNotBlank()) { "Wpisz polecenie dla Videa AI." }
        require(prompt.length <= 8_000) { "Polecenie jest za długie (maks. 8000 znaków)." }
        require(referenceUrl == null || referenceUrl.startsWith("https://")) {
            "Adres referencji musi zaczynać się od https://."
        }
        require(figmaFileKey == null || figmaFileKey.matches(Regex("[A-Za-z0-9_-]{5,150}"))) {
            "Nieprawidłowy identyfikator pliku Figmy."
        }
        require(figmaFileKey == null || !figmaAccessToken.isNullOrBlank()) {
            "Podaj token Figmy, aby odczytać wskazany plik."
        }
        require(researchQuery == null || researchQuery.length <= 500) {
            "Zapytanie do wyszukiwarki jest za długie."
        }
        return this
    }
}

enum class VideaAITask { CREATE_STYLE, ANALYZE_REFERENCE, EXPLAIN_ERROR }

data class VideaSourceReference(
    val title: String,
    val url: String,
    val retrievedAtEpochMillis: Long = System.currentTimeMillis(),
    val summary: String = "",
)

data class VideaStyleProposal(
    val style: VideaStyle,
    val summary: String,
    val sources: List<VideaSourceReference> = emptyList(),
    val limitations: List<String> = emptyList()
)

data class VideaChangeItem(
    val field: String,
    val before: String,
    val after: String,
    val risk: ChangeRisk = ChangeRisk.LOW
)

enum class ChangeRisk { LOW, MEDIUM, HIGH }

data class VideaValidationResult(
    val valid: Boolean,
    val errors: List<String> = emptyList(),
    val warnings: List<String> = emptyList()
)

data class VideaAIResult(
    val proposal: VideaStyleProposal? = null,
    val validation: VideaValidationResult,
    val userMessage: String,
    val changes: List<VideaChangeItem> = emptyList()
)

sealed class VideaAIException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class NotConfigured : VideaAIException("Videa AI nie jest skonfigurowane. Ustaw adres bezpiecznego backendu.")
    class Network(cause: Throwable? = null) : VideaAIException("Nie udało się połączyć z usługą. Sprawdź internet i spróbuj ponownie.", cause)
    class Http(val status: Int) : VideaAIException("Usługa Videa AI zwróciła błąd HTTP $status.")
    class InvalidResponse(cause: Throwable? = null) : VideaAIException("Usługa zwróciła nieprawidłową odpowiedź.", cause)
    class ApprovalRequired : VideaAIException("Propozycja wymaga zatwierdzenia użytkownika.")
}