package com.example.videa.style

import android.content.Context
import android.util.AtomicFile
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID

/**
 * Lokalny magazyn stylów. Dane są zapisywane do pliku tymczasowego, a potem
 * atomowo podmieniane, żeby przerwanie zapisu nie uszkodziło poprzedniego pliku.
 */
class VideaStyleManager(context: Context) {
    private val appContext = context.applicationContext
    private val stylesFile: File
        get() = File(appContext.filesDir, "videa-styles.json")
    private val activePrefs = appContext.getSharedPreferences("videa_style_state", Context.MODE_PRIVATE)

    @Synchronized
    fun getStyles(): List<VideaStyle> {
        val builtIns = listOf(
            VideaStyle.Default,
            VideaStyle.JellyfinLike,
            VideaStyle.StreamingLike,
            VideaStyle.AppleTvLike,
            VideaStyle.NetflixLike,
            VideaStyle.PeacockLike,
            VideaStyle.PrimeVideoLike,
            VideaStyle.ParamountPlusLike,
        )
        val custom = runCatching {
            val file = stylesFile
            if (!file.exists()) emptyList()
            else {
                val root = JSONObject(AtomicFile(file).openRead().bufferedReader(Charsets.UTF_8).use { it.readText() })
                val array = root.optJSONArray("styles") ?: JSONArray()
                (0 until array.length()).mapNotNull { index ->
                    runCatching { VideaStyle.fromJson(array.getJSONObject(index)) }.getOrNull()
                }.filter { it.source != "builtin" }
            }
        }.getOrDefault(emptyList())
        return (builtIns + custom).distinctBy { it.id }
    }

    fun getActiveStyle(): VideaStyle {
        val id = activePrefs.getString(KEY_ACTIVE_ID, VideaStyle.Default.id)
        return getStyles().firstOrNull { it.id == id } ?: VideaStyle.Default
    }

    @Synchronized
    @Throws(IOException::class)
    fun saveStyle(style: VideaStyle): VideaStyle {
        val candidate = style.validated()
        val builtInIds = setOf(
            VideaStyle.Default.id,
            VideaStyle.JellyfinLike.id,
            VideaStyle.StreamingLike.id,
            VideaStyle.AppleTvLike.id,
            VideaStyle.NetflixLike.id,
            VideaStyle.PeacockLike.id,
            VideaStyle.PrimeVideoLike.id,
            VideaStyle.ParamountPlusLike.id
        )
        // Edycja stylu wbudowanego tworzy kopię, nie nadpisuje stylu bazowego.
        val safe = candidate.copy(
            id = if (candidate.id in builtInIds) UUID.randomUUID().toString() else candidate.id,
            source = "user",
            updatedAtEpochMillis = System.currentTimeMillis()
        )
        val current = getStyles().filter { it.id != safe.id }
        val custom = current.filter { it.source != "builtin" } + safe
        val root = JSONObject().put("version", 1).put(
            "styles",
            JSONArray().apply {
                custom.distinctBy { it.id }.forEach { put(it.toJson()) }
            }
        )
        writeAtomically(stylesFile, root.toString(2))
        return safe
    }

    @Synchronized
    fun activateStyle(id: String): Boolean {
        if (getStyles().none { it.id == id }) return false
        activePrefs.edit(commit = true) { putString(KEY_ACTIVE_ID, id) }
        return true
    }

    fun resetToDefault(): Boolean = activateStyle(VideaStyle.Default.id)

    @Synchronized
    @Throws(IOException::class)
    fun exportStyles(): String = JSONObject()
        .put("format", "videa-styles")
        .put("version", 1)
        .put("activeStyleId", getActiveStyle().id)
        .put("styles", JSONArray().apply {
            getStyles().filter { it.source != "builtin" }.forEach { put(it.toJson()) }
        })
        .toString(2)

    @Synchronized
    @Throws(IOException::class)
    fun importStyles(jsonText: String): Int {
        require(jsonText.length <= MAX_IMPORT_CHARS) { "Plik stylów jest za duży." }
        val root = JSONObject(jsonText)
        require(root.optString("format") == "videa-styles") { "To nie jest eksport stylów Videa." }
        require(root.optInt("version") == 1) { "Nieobsługiwana wersja eksportu." }
        val array = root.optJSONArray("styles") ?: JSONArray()
        require(array.length() <= MAX_STYLES) { "Za dużo stylów w pliku." }

        // Najpierw weryfikujemy cały plik, dopiero potem zapisujemy.
        val imported = (0 until array.length()).map { VideaStyle.fromJson(array.getJSONObject(it)) }
            .map { it.copy(source = "user") }
        val existing = getStyles().filter { it.source != "builtin" }.associateBy { it.id }.toMutableMap()
        imported.forEach { existing[it.id] = it }
        val output = JSONObject().put("version", 1).put(
            "styles",
            JSONArray().apply {
                existing.values.forEach { put(it.toJson()) }
            }
        )
        writeAtomically(stylesFile, output.toString(2))
        root.optString("activeStyleId").takeIf { id -> getStyles().any { it.id == id } }?.let(::activateStyle)
        return imported.size
    }

    private fun writeAtomically(target: File, content: String) {
        val atomicFile = AtomicFile(target)
        var output: FileOutputStream? = null
        try {
            output = atomicFile.startWrite()
            output.write(content.toByteArray(Charsets.UTF_8))
            output.fd.sync()
            atomicFile.finishWrite(output)
            output = null
        } catch (error: Exception) {
            atomicFile.failWrite(output)
            throw IOException("Nie udało się bezpiecznie zapisać stylów Videa.", error)
        }
    }

    companion object {
        private const val KEY_ACTIVE_ID = "active_style_id"
        private const val MAX_IMPORT_CHARS = 1_000_000
        private const val MAX_STYLES = 200
    }
}