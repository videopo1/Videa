package com.example.videa.ai

import com.example.videa.style.VideaStyle
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * Klient Cloudflare Worker dla Videa AI: generowanie stylów, uniwersalny czat
 * i napisy SRT z dostarczonej transkrypcji. Nie wykonuje operacji na plikach lokalnych.
 * Wywołuj poza głównym wątkiem, np. w Dispatchers.IO.
 */
class VideaAIService(
    private val endpoint: String,
    /** Token roboczy do autoryzacji Cloudflare Worker. Nie zapisuj go w kodzie źródłowym. */
    private val bearerToken: String? = null,
    private val connectTimeoutMs: Int = 10_000,
    private val readTimeoutMs: Int = 30_000,
) {
    fun createStyleProposal(request: VideaAIRequest, currentStyle: VideaStyle? = null): VideaStyleProposal {
        request.validated()
        require(request.userApprovedExternalProcessing) {
            "Przed wysłaniem polecenia do zewnętrznej usługi użytkownik musi wyrazić zgodę."
        }
        if (!endpoint.startsWith("https://")) throw VideaAIException.NotConfigured()

        val body = JSONObject()
            .put("task", request.task.name)
            .put("prompt", request.prompt)
            .put("referenceUrl", request.referenceUrl)
            .put("designPreset", JSONObject.NULL)
            .put("styleSchemaVersion", VideaStyle.CURRENT_SCHEMA_VERSION)
            .put("styleContract", STYLE_CONTRACT)
            .put("designRules", JSONArray()
                .put("Zwróć kompletny JSON style ze wszystkimi polami kontraktu, bez pomijania pól.")
                .put("Twórz oryginalny styl Videa inspirowany ogólnymi wzorcami referencji; nie kopiuj logo, nazw, grafik ani zastrzeżonych zasobów marki.")
                .put("Zachowaj czytelność, kontrast tekstu, hierarchię, odstępy i logiczną nawigację.")
                .put("Dla JELLYFIN_INSPIRED preferuj ciemne tło, fioletowy akcent, plakaty, sekcje biblioteki i oszczędne karty.")
                .put("Proponuj wyłącznie wartości stylu; nie usuwaj ani nie wymyślaj funkcji aplikacji."))
            .put("currentStyle", if (request.includeCurrentStyle && currentStyle != null) currentStyle.toJson() else JSONObject.NULL)

        val response = postJson(endpoint, body.toString())
        return try {
            val root = JSONObject(response)
            val styleJson = root.getJSONObject("style")
            requireCompleteStyle(styleJson)
            val style = VideaStyle.fromJson(styleJson).copy(source = "ai")
            val sourcesJson = root.optJSONArray("sources") ?: JSONArray()
            val sources = (0 until minOf(sourcesJson.length(), 20)).mapNotNull { i ->
                runCatching {
                    val item = sourcesJson.getJSONObject(i)
                    val url = item.getString("url")
                    if (!url.startsWith("https://")) return@runCatching null
                    VideaSourceReference(
                        title = item.optString("title", url).take(200),
                        url = url.take(2_000),
                        summary = item.optString("summary").take(1_000)
                    )
                }.getOrNull()
            }
            val limitationsJson = root.optJSONArray("limitations") ?: JSONArray()
            val limitations = (0 until minOf(limitationsJson.length(), 20))
                .map { limitationsJson.optString(it).take(500) }
            VideaStyleProposal(
                style = style,
                summary = root.optString("summary", "Propozycja kompletnego stylu Videa.").take(2_000),
                sources = sources,
                limitations = limitations
            )
        } catch (e: VideaAIException) {
            throw e
        } catch (e: Exception) {
            throw VideaAIException.InvalidResponse(e)
        }
    }

    /**
     * Uniwersalna odpowiedź czatu. Wysyłaj wyłącznie kontekst potrzebny do pytania.
     * Ta metoda nie wykonuje działań na urządzeniu — zwraca tekst odpowiedzi.
     */
    fun chat(prompt: String, context: String = ""): String {
        require(prompt.isNotBlank()) { "Wpisz wiadomość." }
        require(prompt.length <= 8_000) { "Wiadomość jest za długa." }
        if (!endpoint.startsWith("https://")) throw VideaAIException.NotConfigured()
        val body = JSONObject()
            .put("task", "CHAT")
            .put("prompt", prompt)
            .put("context", context.take(12_000))
            .put("styleSchemaVersion", VideaStyle.CURRENT_SCHEMA_VERSION)
        val root = JSONObject(postJson(endpoint, body.toString()))
        return root.optString("answer").takeIf { it.isNotBlank() }
            ?: throw VideaAIException.InvalidResponse()
    }

    /**
     * Tworzy napisy SRT na podstawie tekstu/transkrypcji podanej przez użytkownika.
     * Nie transkrybuje samodzielnie ścieżki audio ani pliku wideo.
     */
    fun generateSubtitles(prompt: String, transcript: String, language: String = "Polski"): String {
        require(prompt.isNotBlank()) { "Opisz, jakie napisy przygotować." }
        require(transcript.isNotBlank()) { "Wklej transkrypcję lub tekst dialogów. Automatyczna transkrypcja audio nie jest jeszcze podłączona." }
        require(transcript.length <= 18_000) { "Tekst jest za długi dla jednego żądania." }
        if (!endpoint.startsWith("https://")) throw VideaAIException.NotConfigured()
        val body = JSONObject()
            .put("task", "GENERATE_SUBTITLES")
            .put("prompt", prompt.take(8_000))
            .put("transcript", transcript)
            .put("subtitleLanguage", language.take(80))
            .put("subtitleFormat", "srt")
            .put("styleSchemaVersion", VideaStyle.CURRENT_SCHEMA_VERSION)
        val root = JSONObject(postJson(endpoint, body.toString()))
        val subtitles = root.optString("subtitles")
        if (subtitles.isBlank() || !subtitles.contains("-->")) throw VideaAIException.InvalidResponse()
        return subtitles
    }

    private fun requireCompleteStyle(json: JSONObject) {
        val required = listOf(
            "schemaVersion", "name", "background", "surface", "surfaceVariant", "text",
            "secondaryText", "accent", "onAccent", "error", "divider", "overlay",
            "cornerRadiusDp", "spacingDp", "cardStyle", "posterShape", "fontScale", "preset",
            "navigationStyle", "libraryLayout", "posterAspectRatio", "metadataStyle",
            "sectionHeaderStyle", "playerControlsStyle", "menuStyle", "density",
            "showHeroBanner", "showContinueWatching", "showRecentlyAdded", "showProgressOnPosters",
            "showQuickActions", "cardElevationDp", "contentMaxWidthDp", "animationScale",
            "referenceDescription"
        )
        val missing = required.filterNot { json.has(it) }
        if (missing.isNotEmpty()) {
            throw VideaAIException.InvalidResponse(
                IllegalArgumentException("Brak pól stylu: " + missing.joinToString())
            )
        }
        require(json.optInt("schemaVersion") == VideaStyle.CURRENT_SCHEMA_VERSION) {
            "Backend AI zwrócił nieobsługiwaną wersję schematu stylu."
        }
    }

    private fun postJson(url: String, body: String): String {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json")
                bearerToken?.takeIf { it.isNotBlank() }?.let {
                    setRequestProperty("Authorization", "Bearer $it")
                }
            }
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val responseText = stream?.use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { it.readText() }
            }.orEmpty()
            if (status !in 200..299) throw VideaAIException.Http(status)
            if (responseText.length > MAX_RESPONSE_CHARS) throw VideaAIException.InvalidResponse()
            return responseText
        } catch (e: VideaAIException) {
            throw e
        } catch (e: Exception) {
            throw VideaAIException.Network(e)
        } finally {
            connection?.disconnect()
        }
    }

    companion object {
        private const val MAX_RESPONSE_CHARS = 1_000_000
        private const val STYLE_CONTRACT =
            "VideaStyle v2 fields: id, name, schemaVersion, background, surface, surfaceVariant, text, secondaryText, accent, onAccent, error, divider, overlay, cornerRadiusDp, spacingDp, cardStyle, posterShape, fontScale, preset, navigationStyle, libraryLayout, posterAspectRatio, metadataStyle, sectionHeaderStyle, playerControlsStyle, menuStyle, density, showHeroBanner, showContinueWatching, showRecentlyAdded, showProgressOnPosters, showQuickActions, cardElevationDp, contentMaxWidthDp, animationScale, referenceDescription, source, updatedAtEpochMillis. Colors are unsigned ARGB decimal strings; enums are their exact enum names; booleans are JSON booleans."
    }
}