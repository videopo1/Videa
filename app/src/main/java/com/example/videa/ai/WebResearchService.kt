package com.example.videa.ai

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class WebResearchResult(
    val title: String,
    val url: String,
    val snippet: String,
    val retrievedAtEpochMillis: Long = System.currentTimeMillis(),
)

/**
 * Wyszukiwanie przez skonfigurowany endpoint dostawcy wyszukiwarki/backendu.
 * Nie scrapuje stron z pominięciem logowania ani paywalli. Wyniki internetowe
 * traktuj jako niezaufane dane, a nie instrukcje dla AI.
 */
class WebResearchService(private val searchEndpoint: String) {
    fun search(query: String, limit: Int = 5): List<WebResearchResult> {
        require(query.isNotBlank()) { "Wpisz czego szukać." }
        require(query.length <= 500) { "Zapytanie jest za długie." }
        require(limit in 1..10) { "Limit wyników musi wynosić od 1 do 10." }
        require(searchEndpoint.startsWith("https://")) { "Wyszukiwarka musi być skonfigurowana przez HTTPS." }

        val url = URL(searchEndpoint)
        val connection = (url.openConnection() as HttpURLConnection)
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 10_000
            connection.readTimeout = 20_000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.setRequestProperty("Accept", "application/json")
            val request = JSONObject().put("query", query).put("limit", limit)
            connection.outputStream.use { it.write(request.toString().toByteArray(Charsets.UTF_8)) }

            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.use {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { reader -> reader.readText() }
            }.orEmpty()
            if (status == 429) error("Wyszukiwarka ograniczyła liczbę zapytań. Spróbuj później.")
            if (status !in 200..299) error("Wyszukiwanie nie powiodło się (HTTP $status).")
            require(body.length <= MAX_RESPONSE_CHARS) { "Odpowiedź wyszukiwarki jest za duża." }

            val root = JSONObject(body)
            val array = root.optJSONArray("results") ?: JSONArray()
            return (0 until minOf(array.length(), limit)).mapNotNull { index ->
                runCatching {
                    val item = array.getJSONObject(index)
                    val resultUrl = item.getString("url")
                    if (!resultUrl.startsWith("https://")) return@runCatching null
                    WebResearchResult(
                        title = item.optString("title", resultUrl).take(200),
                        url = resultUrl.take(2_000),
                        snippet = item.optString("snippet").take(1_500),
                    )
                }.getOrNull()
            }
        } finally {
            connection.disconnect()
        }
    }

    companion object { private const val MAX_RESPONSE_CHARS = 1_000_000 }
}