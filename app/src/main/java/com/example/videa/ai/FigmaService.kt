package com.example.videa.ai

import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class FigmaDocumentSummary(
    val fileKey: String,
    val name: String,
    val lastModified: String?,
    val componentNames: List<String>,
    val colorValues: List<String>,
    val textStyles: List<String>,
    val sourceUrl: String,
)

/**
 * Klient oficjalnego Figma REST API. Token przekazuj z bezpiecznego mechanizmu
 * autoryzacji; nie wpisuj go na stałe w kodzie. Nie obchodzi uprawnień Figmy.
 * Uruchamiaj poza głównym wątkiem.
 */
class FigmaService(
    private val apiBaseUrl: String = "https://api.figma.com/v1",
) {
    fun fetchFileSummary(fileKey: String, accessToken: String): FigmaDocumentSummary {
        require(fileKey.matches(Regex("[A-Za-z0-9_-]{5,150}"))) { "Nieprawidłowy identyfikator pliku Figmy." }
        require(accessToken.isNotBlank()) { "Brak tokenu Figmy." }
        require(apiBaseUrl.startsWith("https://")) { "API musi używać HTTPS." }

        val connection = (URL("$apiBaseUrl/files/$fileKey").openConnection() as HttpURLConnection)
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 20_000
            connection.setRequestProperty("X-Figma-Token", accessToken)
            connection.setRequestProperty("Accept", "application/json")
            val status = connection.responseCode
            val stream = if (status in (200..299)) connection.inputStream else connection.errorStream
            val body = stream?.use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { it.readText() }
            }.orEmpty()
            when (status) {
                401, 403 -> error("Figma odmówiła dostępu. Sprawdź token i uprawnienia.")
                404 -> error("Nie znaleziono pliku Figmy.")
                429 -> error("Figma ograniczyła liczbę zapytań. Spróbuj później.")
                !in 200..299 -> error("Figma API zwróciła błąd HTTP $status.")
            }
            require(body.length <= MAX_RESPONSE_CHARS) { "Odpowiedź Figmy jest za duża." }

            val root = JSONObject(body)
            val colors = linkedSetOf<String>()
            val texts = linkedSetOf<String>()
            val components = linkedSetOf<String>()
            walk(root.optJSONObject("document"), colors, texts, components, 0)
            return FigmaDocumentSummary(
                fileKey = fileKey,
                name = root.optString("name", "Plik Figma").take(200),
                lastModified = root.optString("lastModified").takeIf { it.isNotBlank() },
                componentNames = components.take(100).toList(),
                colorValues = colors.take(100).toList(),
                textStyles = texts.take(100).toList(),
                sourceUrl = "https://www.figma.com/design/$fileKey",
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun walk(
        node: JSONObject?,
        colors: MutableSet<String>,
        texts: MutableSet<String>,
        components: MutableSet<String>,
        depth: Int,
    ) {
        if (node == null || depth > MAX_DEPTH) return
        val name = node.optString("name")
        when (node.optString("type")) {
            "COMPONENT", "COMPONENT_SET" -> if (name.isNotBlank()) components += name.take(200)
        }
        val fills = node.optJSONArray("fills")
        if (fills != null) for (i in 0 until minOf(fills.length(), 20)) {
            val fill = fills.optJSONObject(i) ?: continue
            val color = fill.optJSONObject("color") ?: continue
            val r = (color.optDouble("r") * 255).toInt().coerceIn(0, 255)
            val g = (color.optDouble("g") * 255).toInt().coerceIn(0, 255)
            val b = (color.optDouble("b") * 255).toInt().coerceIn(0, 255)
            colors += "#%02X%02X%02X".format(r, g, b)
        }
        node.optJSONObject("style")?.let { style ->
            style.optString("fontFamily").takeIf { it.isNotBlank() }?.let(texts::add)
            style.optString("fontPostScriptName").takeIf { it.isNotBlank() }?.let(texts::add)
        }
        val children = node.optJSONArray("children") ?: return
        for (i in 0 until minOf(children.length(), MAX_CHILDREN)) {
            walk(children.optJSONObject(i), colors, texts, components, depth + 1)
        }
    }

    companion object {
        private const val MAX_RESPONSE_CHARS = 5_000_000
        private const val MAX_DEPTH = 40
        private const val MAX_CHILDREN = 2_000
    }
}