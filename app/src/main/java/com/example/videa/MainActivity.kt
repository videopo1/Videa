@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class
)
package com.example.videa

import android.content.Context
import androidx.mediarouter.app.MediaRouteButton
import com.google.android.gms.cast.CastMediaControlIntent
import com.google.android.gms.cast.MediaInfo
import com.google.android.gms.cast.MediaLoadRequestData
import com.google.android.gms.cast.MediaMetadata
import com.google.android.gms.common.images.WebImage
import com.google.android.gms.cast.framework.CastButtonFactory
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.cast.framework.CastOptions
import com.google.android.gms.cast.framework.CastSession
import com.google.android.gms.cast.framework.OptionsProvider
import com.google.android.gms.cast.framework.SessionManagerListener
import com.google.android.gms.cast.framework.SessionProvider

import android.app.DownloadManager
import android.os.Environment
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.focusable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.platform.LocalConfiguration
import android.content.res.Configuration
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlin.math.log10
import kotlin.math.pow
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalContext
import com.example.videa.ui.theme.VideaAccent
import com.example.videa.ui.theme.videaDpadFocusable
import com.example.videa.ui.theme.VideaSwitch
import com.example.videa.ui.theme.VideaTheme
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.session.MediaSession
import android.app.PictureInPictureParams
import android.util.Rational
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.PlayerView
import androidx.media3.ui.CaptionStyleCompat
import android.util.TypedValue
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlin.concurrent.thread

import android.view.InputDevice


import java.security.MessageDigest
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

import java.text.SimpleDateFormat
import java.util.Date

const val SOURCE_LOCAL = "LOCAL"
const val SOURCE_NETFLIX = "Netflix"
const val SOURCE_WP_PILOT = "WP Pilot"
const val SOURCE_PRIME = "Prime Video"
const val SOURCE_DISNEY = "Disney+"
const val SOURCE_MAX = "Max"
const val SOURCE_YOUTUBE = "YouTube"
const val SOURCE_POLSAT_BOX_GO = "Polsat Box Go"
const val SOURCE_OTHER = "Inna aplikacja"
const val PREF_ASK = "ASK"
const val PREF_ONLINE = "ONLINE"
const val PREF_OFFLINE = "OFFLINE"
private const val VIDEA_TV_BUILD = false
val QUALITY_OPTIONS = listOf(
    "Auto",
    "144p",
    "240p",
    "360p",
    "480p",
    "720p",
    "1080p",
    "1440p",
    "2160p"
)
data class SubtitleTrack(
    val id: String = UUID.randomUUID().toString(),
    val filePath: String,
    val language: String = "Polski"
)
data class HistoryEntry(
    val itemId: String,
    val title: String,
    val profileId: String = "default",
    val timestamp: Long = System.currentTimeMillis(),
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val episodeInfo: String? = null
)
data class Episode(
    val id: String,
    val season: Int,
    val episode: Int,
    var title: String,
    val url: String? = null,
    val description: String? = null,
    val thumbnailUri: String? = null,
    val subtitleTracks: List<SubtitleTrack> = emptyList(),
    val introStartMs: Long? = null,
    val introEndMs: Long? = null,
    val outroStartMs: Long? = null,
    val outroEndMs: Long? = null
)
data class DownloadRecord(val id: Long, val title: String, val status: Int, val downloaded: Long, val total: Long, val reason: Int)

fun hashParentalPin(pin: String): String = MessageDigest.getInstance("SHA-256")
    .digest(pin.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }

fun hashProfilePin(pin: String, salt: String): String {
    val spec = PBEKeySpec(pin.toCharArray(), salt.toByteArray(Charsets.UTF_8), 120_000, 256)
    return try {
        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec).encoded.joinToString("") { "%02x".format(it) }
    } finally {
        spec.clearPassword()
    }
}

fun enqueueDirectMediaDownload(context: Context, item: LibraryItem): Boolean {
    val rawUrl = item.streamUrl?.takeIf { it.isNotBlank() }
        ?: item.uri.takeIf { item.source != SOURCE_LOCAL && it.isNotBlank() }
        ?: return false
    val parsed = runCatching { rawUrl.toUri() }.getOrNull() ?: return false
    if (parsed.scheme !in listOf("http", "https")) return false
    val path = parsed.lastPathSegment.orEmpty().lowercase()
    if (path.endsWith(".m3u8") || path.endsWith(".mpd") || path.endsWith(".m3u")) return false
    return runCatching {
        val safeName = (item.name.ifBlank { "Videa_download" })
            .replace(Regex("[^A-Za-z0-9._ -]"), "_").take(80)
        val extension = path.substringAfterLast('.', "").takeIf { it.matches(Regex("[a-z0-9]{2,5}")) }
            ?: "mp4"
        val request = DownloadManager.Request(parsed)
            .setTitle("[Videa] ${item.name}")
            .setDescription("Pobieranie pliku wideo przez Videa")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_MOVIES, "$safeName-${System.currentTimeMillis()}.$extension")
        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val id = manager.enqueue(request)
        val prefs = context.getSharedPreferences("videa_preferences", Context.MODE_PRIVATE)
        val ids = runCatching {
            val arr = JSONArray(prefs.getString("videa_download_ids", "[]") ?: "[]")
            (0 until arr.length()).map { arr.optLong(it) }.filter { it > 0L }.toMutableSet()
        }.getOrDefault(mutableSetOf())
        ids.add(id)
        prefs.edit { putString("videa_download_ids", JSONArray(ids.toList()).toString()) }
        true
    }.getOrDefault(false)
}

data class LibraryItem(
    val id: String,
    var name: String,
    val uri: String,
    val folderId: String?,
    val source: String = SOURCE_LOCAL,
    val streamUrl: String? = null,
    val appPackage: String? = null,
    val isSeries: Boolean = false,
    val season: Int? = null,
    val episode: Int? = null,
    val seasonCount: Int = 0,
    val episodesPerSeason: List<Int> = emptyList(),
    val episodeTitles: List<String> = emptyList(),
    val episodeUrls: List<String> = emptyList(),
    val subtitleUrl: String? = null,
    val localSubtitlePath: String? = null,
    val isFavorite: Boolean = false,
    val isHidden: Boolean = false,
    val addedTimestamp: Long = System.currentTimeMillis(),
    val lastWatchedTimestamp: Long = 0L,
    val lastWatchedEpisodeId: String? = null,
    val description: String? = null,
    val posterUri: String? = null,
    val subtitleTracks: List<SubtitleTrack> = emptyList(),
    val tagIds: List<String> = emptyList(),
    val collectionIds: List<String> = emptyList(),
    val introStartMs: Long? = null,
    val introEndMs: Long? = null,
    val outroStartMs: Long? = null,
    val outroEndMs: Long? = null,
    val fileSizeFormatted: String? = null,
    val resolutionFormatted: String? = null,
    val durationFormatted: String? = null,
    val formatName: String? = null,
    val episodesData: List<Episode> = emptyList()
)

/**
 * Usuwa wyłącznie końcowy identyfikator w nawiasach kwadratowych, np.
 * "Film [u74huf_834hu].mp4" -> "Film.mp4".
 * Wymagany jest co najmniej jeden podkreślnik, żeby nie usuwać np. [1080p].
 */
fun cleanTrailingFileIdentifier(name: String): String {
    val pattern = Regex("""\s+\[[A-Za-z0-9]{3,}(?:_[A-Za-z0-9]{3,})+\](?=\.[^.]+$|$)""")
    return pattern.replace(name.trim(), "").trim()
}

data class VideaTag(val id: String = UUID.randomUUID().toString(), var name: String)
data class VideaCollection(
    val id: String = UUID.randomUUID().toString(),
    var name: String
)
data class VideaProfile(
    val id: String = UUID.randomUUID().toString(),
    var name: String,
    val avatar: String = "👤",
    val pinHash: String = "",
    val pinSalt: String = "",
    val failedPinAttempts: Int = 0,
    val lockedUntil: Long = 0L
)
class HomeSectionConfig(
    val id: String,
    visible: Boolean = true,
    size: Float = 1f,
    x: Float = 0f,
    y: Float = 0f,
    width: Float = 1f,
    height: Float = 1f,
    val children: List<HomeSectionConfig> = emptyList()
) {
    private val visibleState = mutableStateOf(visible)
    private val sizeState = mutableFloatStateOf(size)
    private val xState = mutableFloatStateOf(x)
    private val yState = mutableFloatStateOf(y)
    private val widthState = mutableFloatStateOf(width)
    private val heightState = mutableFloatStateOf(height)
    var visible: Boolean
        get() = visibleState.value
        set(value) {
            visibleState.value = value
        }
    var size: Float
        get() = sizeState.floatValue
        set(value) {
            sizeState.floatValue = value
        }
    var x: Float
        get() = xState.floatValue
        set(value) {
            xState.floatValue = value
        }
    var y: Float
        get() = yState.floatValue
        set(value) {
            yState.floatValue = value
        }
    var width: Float
        get() = widthState.floatValue
        set(value) {
            widthState.floatValue = value
        }
    var height: Float
        get() = heightState.floatValue
        set(value) {
            heightState.floatValue = value
        }
}
fun Modifier.homeSectionLayout(section: HomeSectionConfig): Modifier = this
    .fillMaxWidth(section.width.coerceIn(0.2f, 1f))
    .heightIn(min = 80.dp * section.height.coerceIn(0.2f, 1f))
    .offset(
        x = (section.x.coerceIn(0f, 1f) * 320f).dp,
        y = (section.y.coerceIn(0f, 1f) * 600f).dp
    )
    .scale(section.size.coerceIn(0.7f, 1.5f))

val DEFAULT_HOME_SECTIONS = listOf(
    "search", "filters", "actions", "collections", "tags", "continue", "smart_stack", "recommendations", "library"
)
fun wczytajHomeSections(preferences: SharedPreferences, isLandscape: Boolean = false): MutableList<HomeSectionConfig> {
    val defaults = DEFAULT_HOME_SECTIONS.map { HomeSectionConfig(it) }
    val orientationKey = if (isLandscape) "home_sections_landscape" else "home_sections_portrait"
    return try {
        val raw = preferences.getString(orientationKey, null)
            ?: preferences.getString("home_sections", null)
            ?: return defaults.toMutableList()
        val loaded = homeSectionsFromJson(JSONArray(raw)).toMutableList()
        val nestedIds = mutableSetOf<String>()
        fun collectIds(section: HomeSectionConfig) {
            if (!section.id.startsWith("stack:")) nestedIds.add(section.id)
            section.children.forEach(::collectIds)
        }
        loaded.forEach(::collectIds)
        DEFAULT_HOME_SECTIONS.forEach { id ->
            if (id !in nestedIds) loaded.add(HomeSectionConfig(id))
        }
        loaded
    } catch (_: Exception) {
        defaults.toMutableList()
    }
}
fun zapiszHomeSections(preferences: SharedPreferences, sections: List<HomeSectionConfig>, isLandscape: Boolean = false) {
    val orientationKey = if (isLandscape) "home_sections_landscape" else "home_sections_portrait"
    val array = homeSectionsToJson(sections)
    preferences.edit {
        putString(orientationKey, array.toString())
        putString("home_sections", array.toString()) // zachowaj kopię zgodności ze starszymi wersjami
    }
}

private fun homeSectionsToJson(sections: List<HomeSectionConfig>): JSONArray =
    JSONArray().apply {
        sections.forEach { section ->
            put(JSONObject().apply {
                put("id", section.id)
                put("visible", section.visible)
                put("size", section.size)
                put("x", section.x)
                put("y", section.y)
                put("width", section.width)
                put("height", section.height)
                put("children", homeSectionsToJson(section.children))
            })
        }
    }

private fun homeSectionsFromJson(array: JSONArray, stackDepth: Int = 0): List<HomeSectionConfig> =
    buildList {
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optString("id")
            val isStack = id.startsWith("stack:")
            if (!isStack && id !in DEFAULT_HOME_SECTIONS) continue
            if (isStack && stackDepth >= 3) continue
            val childrenArray = obj.optJSONArray("children") ?: JSONArray()
            val children = if (isStack) homeSectionsFromJson(childrenArray, stackDepth + 1) else emptyList()
            if (isStack && children.isEmpty()) continue
            add(HomeSectionConfig(
                id = id,
                visible = obj.optBoolean("visible", true),
                size = obj.optDouble("size", 1.0).toFloat().coerceIn(0.7f, 1.5f),
                x = obj.optDouble("x", 0.0).toFloat().coerceIn(0f, 1f),
                y = obj.optDouble("y", 0.0).toFloat().coerceIn(0f, 1f),
                width = obj.optDouble("width", 1.0).toFloat().coerceIn(0.2f, 1f),
                height = obj.optDouble("height", 1.0).toFloat().coerceIn(0.2f, 1f),
                children = children
            ))
        }
    }

private data class SavedHomeLayout(
    val name: String,
    val sections: List<HomeSectionConfig>
)

private fun wczytajZapisaneUkladyHome(preferences: SharedPreferences): List<SavedHomeLayout> =
    runCatching {
        val array = JSONArray(preferences.getString("home_named_layouts", "[]") ?: "[]")
        buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val name = obj.optString("name").trim()
                val sectionArray = obj.optJSONArray("sections") ?: continue
                if (name.isNotBlank()) add(SavedHomeLayout(name, homeSectionsFromJson(sectionArray)))
            }
        }
    }.getOrDefault(emptyList())

private fun zapiszNazwaneUkladyHome(
    preferences: SharedPreferences,
    layouts: List<SavedHomeLayout>
) {
    val array = JSONArray()
    layouts.forEach { layout ->
        array.put(JSONObject().apply {
            put("name", layout.name)
            put("sections", homeSectionsToJson(layout.sections))
        })
    }
    preferences.edit { putString("home_named_layouts", array.toString()) }
}
data class LibraryFolder(
    val id: String,
    var name: String,
    val parentId: String?,
    val source: String = SOURCE_LOCAL
)
data class TvChannel(
    val id: String = UUID.randomUUID().toString(),
    var name: String,
    val folderId: String? = null,
    val itemIds: List<String> = emptyList()
)
fun wczytajTvChannels(preferences: SharedPreferences): List<TvChannel> = runCatching {
    val array = JSONArray(preferences.getString("videa_tv_channels", "[]") ?: "[]")
    buildList {
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val ids = obj.optJSONArray("itemIds") ?: JSONArray()
            add(TvChannel(
                id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                name = obj.optString("name", "Kanał TV"),
                folderId = obj.optString("folderId").ifBlank { null },
                itemIds = (0 until ids.length()).map { ids.optString(it) }.filter { it.isNotBlank() }
            ))
        }
    }
}.getOrDefault(emptyList())
fun zapiszTvChannels(preferences: SharedPreferences, channels: List<TvChannel>) {
    val array = JSONArray()
    channels.forEach { channel ->
        array.put(JSONObject().apply {
            put("id", channel.id)
            put("name", channel.name)
            put("folderId", channel.folderId ?: "")
            put("itemIds", JSONArray(channel.itemIds))
        })
    }
    preferences.edit { putString("videa_tv_channels", array.toString()) }
}
fun tvItemsForChannel(channel: TvChannel, files: List<LibraryItem>): List<LibraryItem> =
    files.filter { item ->
        item.source == SOURCE_LOCAL && !item.isSeries &&
                (if (channel.folderId != null) item.folderId == channel.folderId
                else channel.itemIds.contains(item.id))
    }
data class InstalledApp(
    val packageName: String,
    val label: String
)
data class VideaStylePreset(
    val name: String,
    val themeMode: String,
    val accentColor: String,
    val viewMode: String = "Lista",
    val showPosters: Boolean = true,
    val cardStyle: String = "Zaokrąglone",
    val navigationStyle: String = "Klasyczna",
    val navigationPosition: String = "Góra",
    val playerLayout: String = "Standardowy",
    val backgroundStyle: String = "Jednolite tło",
    val typographyScale: Float = 1f,
    val cardRadiusDp: Int = 16,
    val cardMinSizeDp: Int = 160,
    val showHero: Boolean = false,
    val remoteFocus: String = "Wyraźne obramowanie",

    )

private fun wykryjTrybWejsciaVidea(): String {
    val ids = android.view.InputDevice.getDeviceIds()
    val hasDpad = ids.any { id ->
        val device = android.view.InputDevice.getDevice(id) ?: return@any false
        (device.sources and android.view.InputDevice.SOURCE_DPAD) == android.view.InputDevice.SOURCE_DPAD ||
                (device.sources and android.view.InputDevice.SOURCE_GAMEPAD) == android.view.InputDevice.SOURCE_GAMEPAD ||
                (device.sources and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
    }
    return if (hasDpad) "pilot" else "dotyk"
}

private fun domyslnyStylDlaTrybu(tryb: String): VideaStylePreset =
    if (tryb == "pilot") {
        VideaStylePreset(
            name = "Videa Pilot — domyślny",
            themeMode = "Ciemny",
            accentColor = "Morski",
            viewMode = "Siatka",
            showPosters = true,
            cardStyle = "Zaokrąglone",
            navigationStyle = "Boczna",
            navigationPosition = "Lewa strona",
            playerLayout = "Duże przyciski",
            backgroundStyle = "Jednolite tło",
            typographyScale = 1.12f,
            cardRadiusDp = 18,
            cardMinSizeDp = 180,
            showHero = true,
            remoteFocus = "Wyraźne obramowanie",
        )
    } else {
        VideaStylePreset(
            name = "Videa Dotyk — domyślny",
            themeMode = "Systemowy",
            accentColor = "Morski",
            viewMode = "Siatka",
            showPosters = true,
            cardStyle = "Zaokrąglone",
            navigationStyle = "Klasyczna",
            navigationPosition = "Góra",
            playerLayout = "Standardowy",
            backgroundStyle = "Jednolite tło",
            typographyScale = 1f,
            cardRadiusDp = 14,
            cardMinSizeDp = 160,
            showHero = false,
            remoteFocus = "Wyraźne obramowanie",
        )
    }

private fun zapiszAktywnyStylVidea(
    preferences: SharedPreferences,
    style: VideaStylePreset,
    trybWejscia: String
) {
    preferences.edit {
        putString("videa_style_active_name", style.name)
        putString(if (trybWejscia == "pilot") "videa_style_active_pilot" else "videa_style_active_dotyk", style.name)
        putString("videa_navigation_position", style.navigationPosition)
        putString("videa_style_navigation_style", style.navigationStyle)
        putString("videa_style_player_layout", style.playerLayout)
        putString("videa_style_remote_focus", style.remoteFocus)
        putString("videa_style_card_style", style.cardStyle)
        putString("videa_style_background_style", style.backgroundStyle)
        putInt("videa_style_card_radius", style.cardRadiusDp)
        putInt("videa_style_card_min_size", style.cardMinSizeDp.coerceIn(120, 240))
        putFloat("videa_style_typography_scale", style.typographyScale)
        putBoolean("videa_style_show_hero", style.showHero)
        putString("videa_style_name", style.name)
    }
}

private fun wczytajUstawieniaProfiluZAutoStyle(
    preferences: SharedPreferences,
    profileId: String
): VideaSettings {
    val base = wczytajUstawieniaProfilu(preferences, profileId)
    if (!preferences.getBoolean("videa_auto_style_by_device", true)) return base
    val inputMode = when (preferences.getString("videa_interface_mode", "Automatyczny")) {
        "Pilot (TV)" -> "pilot"
        "Dotyk" -> "dotyk"
        else -> wykryjTrybWejsciaVidea()
    }
    val activeKey = if (inputMode == "pilot") "videa_style_active_pilot" else "videa_style_active_dotyk"
    val savedName = preferences.getString(activeKey, null)
    val savedStyles = wczytajStyleVidea(preferences)
    val style = savedName?.let { name -> savedStyles.firstOrNull { it.name == name } }
        ?: domyslnyStylDlaTrybu(inputMode)
    if (savedName == null || savedStyles.none { it.name == savedName }) {
        zapiszAktywnyStylVidea(preferences, style, inputMode)
    } else {
        preferences.edit { putString("videa_style_active_name", style.name) }
    }
    return base.copy(
        themeMode = style.themeMode,
        accentColor = style.accentColor,
        viewMode = style.viewMode,
        showPosters = style.showPosters
    )
}

fun wczytajStyleVidea(preferences: SharedPreferences): List<VideaStylePreset> = runCatching {
    val array = JSONArray(preferences.getString("videa_custom_styles", "[]") ?: "[]")
    (0 until array.length()).mapNotNull { index ->
        val obj = array.optJSONObject(index) ?: return@mapNotNull null
        val name = obj.optString("name").trim()
        if (name.isBlank()) null else VideaStylePreset(
            name = name,
            themeMode = obj.optString("themeMode", "Systemowy"),
            accentColor = obj.optString("accentColor", "Niebieski"),
            viewMode = obj.optString("viewMode", "Lista"),
            showPosters = obj.optBoolean("showPosters", true),
            cardStyle = obj.optString("cardStyle", "Zaokrąglone"),
            navigationStyle = obj.optString("navigationStyle", "Klasyczna"),
            navigationPosition = obj.optString("navigationPosition", "Góra").takeIf { it in setOf("Góra", "Lewa strona") } ?: "Góra",
            playerLayout = obj.optString("playerLayout", "Standardowy"),
            backgroundStyle = obj.optString("backgroundStyle", "Jednolite tło"),
            typographyScale = obj.optDouble("typographyScale", 1.0).toFloat().coerceIn(0.8f, 1.3f),
            cardRadiusDp = obj.optInt("cardRadiusDp", 16).coerceIn(0, 32),
            cardMinSizeDp = obj.optInt("cardMinSizeDp", 160).coerceIn(120, 240),
            showHero = obj.optBoolean("showHero", false),
            remoteFocus = obj.optString("remoteFocus", "Wyraźne obramowanie"),

            )
    }
}.getOrDefault(emptyList())
fun zapiszStyleVidea(preferences: SharedPreferences, styles: List<VideaStylePreset>) {
    val array = JSONArray()
    styles.forEach { style ->
        array.put(JSONObject().apply {
            put("name", style.name)
            put("themeMode", style.themeMode)
            put("accentColor", style.accentColor)
            put("viewMode", style.viewMode)
            put("showPosters", style.showPosters)
            put("cardStyle", style.cardStyle)
            put("navigationStyle", style.navigationStyle)
            put("navigationPosition", style.navigationPosition)
            put("playerLayout", style.playerLayout)
            put("backgroundStyle", style.backgroundStyle)
            put("typographyScale", style.typographyScale.toDouble())
            put("cardRadiusDp", style.cardRadiusDp)
            put("cardMinSizeDp", style.cardMinSizeDp)
            put("showHero", style.showHero)
            put("remoteFocus", style.remoteFocus)

        })
    }
    preferences.edit { putString("videa_custom_styles", array.toString()) }
}


private fun stylePresetToJson(style: VideaStylePreset): JSONObject = JSONObject().apply {
    put("name", style.name)
    put("themeMode", style.themeMode)
    put("accentColor", style.accentColor)
    put("viewMode", style.viewMode)
    put("showPosters", style.showPosters)
    put("cardStyle", style.cardStyle)
    put("navigationStyle", style.navigationStyle)
    put("navigationPosition", style.navigationPosition)
    put("playerLayout", style.playerLayout)
    put("backgroundStyle", style.backgroundStyle)
    put("typographyScale", style.typographyScale.toDouble())
    put("cardRadiusDp", style.cardRadiusDp)
    put("cardMinSizeDp", style.cardMinSizeDp)
    put("showHero", style.showHero)
    put("remoteFocus", style.remoteFocus)
}

fun buildVideaStylePresetsExport(styles: List<VideaStylePreset>): String =
    JSONObject().apply {
        put("format", "videa-style-presets")
        put("version", 1)
        put("styles", JSONArray().apply {
            styles.take(200).forEach { put(stylePresetToJson(it)) }
        })
    }.toString(2)

private fun stylePresetFromJson(obj: JSONObject): VideaStylePreset {
    val name = obj.optString("name").trim()
    require(name.isNotBlank()) { "Styl nie ma nazwy." }
    return VideaStylePreset(
        name = name.take(60),
        themeMode = obj.optString("themeMode", "Systemowy").takeIf { it in setOf("Systemowy", "Jasny", "Ciemny") } ?: "Systemowy",
        accentColor = obj.optString("accentColor", "Niebieski").takeIf {
            it in setOf("Niebieski", "Fioletowy", "Zielony", "Pomarańczowy", "Różowy", "Czerwony", "Morski")
        } ?: "Niebieski",
        viewMode = obj.optString("viewMode", "Siatka").takeIf { it in setOf("Lista", "Siatka") } ?: "Siatka",
        showPosters = obj.optBoolean("showPosters", true),
        cardStyle = obj.optString("cardStyle", "Zaokrąglone"),
        navigationStyle = obj.optString("navigationStyle", "Klasyczna"),
        navigationPosition = obj.optString("navigationPosition", "Góra").takeIf { it in setOf("Góra", "Lewa strona") } ?: "Góra",
        playerLayout = obj.optString("playerLayout", "Standardowy"),
        backgroundStyle = obj.optString("backgroundStyle", "Jednolite tło"),
        typographyScale = obj.optDouble("typographyScale", 1.0).toFloat().coerceIn(0.8f, 1.3f),
        cardRadiusDp = obj.optInt("cardRadiusDp", 16).coerceIn(0, 32),
        cardMinSizeDp = obj.optInt("cardMinSizeDp", 160).coerceIn(120, 240),
        showHero = obj.optBoolean("showHero", false),
        remoteFocus = obj.optString("remoteFocus", "Wyraźne obramowanie")
    )
}

private fun collectDesignTokens(value: Any?, path: String, output: MutableMap<String, String>) {
    when (value) {
        is JSONObject -> {
            val tokenValueKey = when {
                value.has("\$value") -> "\$value"
                value.has("value") && (value.has("\$type") || value.has("type")) -> "value"
                else -> null
            }
            if (tokenValueKey != null) {
                output[path.lowercase()] = value.opt(tokenValueKey)?.toString().orEmpty()
            } else {
                val keys = value.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    if (key == "\$type" || key == "type" || key == "description" || key == "extensions") continue
                    val childPath = if (path.isBlank()) key else "$path.$key"
                    collectDesignTokens(value.opt(key), childPath, output)
                }
            }
        }
        is JSONArray -> {
            for (index in 0 until value.length()) {
                collectDesignTokens(value.opt(index), "$path.$index", output)
            }
        }
        else -> if (path.isNotBlank() && value != null && value != JSONObject.NULL) {
            output[path.lowercase()] = value.toString()
        }
    }
}

private fun extractHexColor(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    val found = Regex("#[0-9a-fA-F]{6}(?:[0-9a-fA-F]{2})?").find(raw)?.value ?: return null
    return if (found.length == 9) found.takeLast(7) else found
}

private data class ColorPaletteEntry(val name: String, val r: Int, val g: Int, val b: Int)

private fun mapImportedAccent(raw: String?): String {
    val hex = extractHexColor(raw) ?: return "Niebieski"
    val value = hex.removePrefix("#").toLongOrNull(16) ?: return "Niebieski"
    val r = ((value shr 16) and 0xFF).toInt()
    val g = ((value shr 8) and 0xFF).toInt()
    val b = (value and 0xFF).toInt()
    val palette = listOf(
        ColorPaletteEntry("Niebieski", 0x34, 0x78, 0xF6),
        ColorPaletteEntry("Fioletowy", 0x7C, 0x4D, 0xFF),
        ColorPaletteEntry("Zielony", 0x34, 0xC7, 0x59),
        ColorPaletteEntry("Pomarańczowy", 0xFF, 0x95, 0x00),
        ColorPaletteEntry("Różowy", 0xFF, 0x2D, 0x55),
        ColorPaletteEntry("Czerwony", 0xFF, 0x3B, 0x30),
        ColorPaletteEntry("Morski", 0x00, 0xA7, 0xA0)
    )
    return palette.minByOrNull { (_, pr, pg, pb) ->
        (r - pr) * (r - pr) + (g - pg) * (g - pg) + (b - pb) * (b - pb)
    }?.name ?: "Niebieski"
}

private fun importedPresetFromTokens(tokens: Map<String, String>, name: String): VideaStylePreset {
    fun pick(vararg fragments: String): String? =
        tokens.entries.firstOrNull { (key, _) -> fragments.any { key.contains(it) } }?.value

    val backgroundToken = pick("background", "canvas", "app-bg")
    val accentToken = pick("accent", "primary", "brand")
    val backgroundHex = extractHexColor(backgroundToken)
    val isDark = backgroundHex?.let { hex ->
        val value = hex.removePrefix("#").toLongOrNull(16) ?: 0L
        val r = (value shr 16) and 0xFF
        val g = (value shr 8) and 0xFF
        val b = value and 0xFF
        (0.2126 * r + 0.7152 * g + 0.0722 * b) < 145.0
    } ?: true

    val radiusRaw = pick("radius", "corner")
    val radius = Regex("""-?\d+(?:\.\d+)?""").find(radiusRaw.orEmpty())?.value
        ?.toFloatOrNull()?.toInt()?.coerceIn(0, 32) ?: 16
    val fontRaw = pick("font-scale", "typography-scale", "font-size-scale")
    val fontScale = Regex("""\d+(?:\.\d+)?""").find(fontRaw.orEmpty())?.value
        ?.toFloatOrNull()?.let { value ->
            if (fontRaw.orEmpty().contains("px", true)) value / 16f else value
        }?.coerceIn(0.8f, 1.3f) ?: 1f
    val navRaw = pick("navigation-position", "navigation-layout", "sidebar", "navigation")
        .orEmpty().lowercase()
    val viewRaw = pick("view-mode", "library-layout", "layout").orEmpty().lowercase()
    val cardRaw = pick("card-style", "card-variant").orEmpty().lowercase()
    val backgroundStyle = when {
        backgroundToken.orEmpty().contains("gradient", true) -> "Gradient"
        backgroundToken.orEmpty().contains("blur", true) -> "Rozmyte"
        else -> "Jednolite tło"
    }

    return VideaStylePreset(
        name = name.take(60).ifBlank { "Zaimportowany styl" },
        themeMode = if (isDark) "Ciemny" else "Jasny",
        accentColor = mapImportedAccent(accentToken),
        viewMode = if (viewRaw.contains("grid") || viewRaw.contains("poster")) "Siatka" else "Lista",
        showPosters = !tokens.keys.any { it.contains("show-posters") && tokens[it].equals("false", true) },
        cardStyle = when {
            cardRaw.contains("flat") -> "Płaskie"
            cardRaw.contains("border") || cardRaw.contains("outline") -> "Obramowane"
            cardRaw.contains("compact") -> "Kompaktowe"
            else -> "Zaokrąglone"
        },
        navigationStyle = if (navRaw.contains("side") || navRaw.contains("rail")) "Boczna" else "Klasyczna",
        navigationPosition = if (navRaw.contains("side") || navRaw.contains("left")) "Lewa strona" else "Góra",
        playerLayout = if (tokens.keys.any { it.contains("player") && it.contains("minimal") }) "Minimalistyczny" else "Standardowy",
        backgroundStyle = backgroundStyle,
        typographyScale = fontScale,
        cardRadiusDp = radius,
        showHero = tokens.keys.any { it.contains("hero") || it.contains("banner") },
        remoteFocus = "Wyraźne obramowanie"
    )
}

fun parseVideaStylePresetsImport(text: String, fallbackName: String): List<VideaStylePreset> {
    require(text.length in 1..1_000_000) { "Plik stylu jest pusty lub przekracza limit 1 MB." }
    val trimmed = text.trim()
    val root = if (trimmed.startsWith("{")) runCatching { JSONObject(trimmed) }.getOrNull() else null
    if (root != null && root.optString("format") == "videa-style-presets") {
        require(root.optInt("version", -1) == 1) { "Nieobsługiwana wersja eksportu stylów." }
        val array = root.optJSONArray("styles") ?: JSONArray()
        require(array.length() in 1..200) { "Eksport nie zawiera stylów lub przekracza limit 200." }
        return (0 until array.length()).map { stylePresetFromJson(array.getJSONObject(it)) }
    }

    val tokens = linkedMapOf<String, String>()
    if (root != null) {
        collectDesignTokens(root, "", tokens)
    } else {
        Regex("""(?im)--([a-z0-9_-]+)\s*:\s*([^;}{]+)""").findAll(text).forEach { match ->
            tokens[match.groupValues[1].lowercase()] = match.groupValues[2].trim()
        }
        Regex("""(?im)(background-color|background|color|border-radius|font-size)\s*:\s*([^;}{]+)""")
            .findAll(text).forEach { match ->
                tokens[match.groupValues[1].lowercase()] = match.groupValues[2].trim()
            }
    }
    require(tokens.isNotEmpty()) {
        "Nie znaleziono tokenów Figma ani zmiennych CSS. Wybierz eksport JSON lub arkusz CSS."
    }
    return listOf(importedPresetFromTokens(tokens, fallbackName))
}

/**
 * Downloads a user-approved HTTPS CSS/JSON source. HTML pages are accepted only
 * when they contain inline <style> blocks; scripts are never executed.
 */
fun downloadApprovedStyleSource(rawUrl: String): String {
    val parsed = URL(rawUrl.trim())
    require(parsed.protocol.equals("https", ignoreCase = true)) { "Import ze strony wymaga adresu HTTPS." }
    require(parsed.userInfo == null && parsed.host.isNotBlank()) { "Nieprawidłowy adres strony." }
    val host = parsed.host.lowercase()
    require(host != "localhost" && host != "127.0.0.1" && !host.endsWith(".local")) {
        "Adres lokalny nie jest obsługiwany."
    }
    val connection = parsed.openConnection() as? HttpURLConnection
        ?: throw IOException("Nieobsługiwany typ adresu.")
    try {
        connection.connectTimeout = 8_000
        connection.readTimeout = 8_000
        connection.instanceFollowRedirects = false
        connection.requestMethod = "GET"
        connection.setRequestProperty("Accept", "text/css, application/json, text/plain, text/html;q=0.8")
        val response = connection.responseCode
        require(response in 200..299) { "Strona zwróciła kod HTTP $response. Użyj bezpośredniego adresu CSS lub JSON." }
        require(connection.contentLengthLong <= 1_000_000L || connection.contentLengthLong < 0L) {
            "Plik stylu przekracza limit 1 MB."
        }
        val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        require(body.length <= 1_000_000) { "Pobrany plik stylu przekracza limit 1 MB." }
        val contentType = connection.contentType.orEmpty().lowercase()
        if (contentType.contains("html") || body.contains("<style", ignoreCase = true)) {
            val inlineStyles = Regex("""(?is)<style\b[^>]*>(.*?)</style>""")
                .findAll(body).joinToString("\n") { it.groupValues[1] }
            require(inlineStyles.isNotBlank()) {
                "Strona nie zawiera stylów inline. Wklej bezpośredni adres pliku CSS."
            }
            return inlineStyles
        }
        return body
    } finally {
        connection.disconnect()
    }
}


data class VideaSettings(
    val quality: String = "Auto",
    val playbackSpeed: Float = 1f,
    val autoNextEpisode: Boolean = true,
    val autoSkipIntroOutro: Boolean = false,
    val rememberPosition: Boolean = true,
    val doubleTapSeek: Boolean = true,
    val seekIntervalSeconds: Int = 10,
    val autoHidePlayerControls: Boolean = true,
    val playerControlsHideSeconds: Int = 15,
    val keepScreenOn: Boolean = true,
    val pictureInPicture: Boolean = true,
    val frameByFrame: Boolean = false,
    val pinchToZoom: Boolean = false,
    val subtitleLanguage: String = "Auto",
    val hearingImpaired: Boolean = false,
    val subtitleSize: String = "Normalny",
    val subtitleTextColor: String = "Biały",
    val subtitleOutline: String = "Czarny kontur",
    val subtitleBackground: Boolean = true,
    val downloadSubtitles: Boolean = true,
    val streamingMode: String = PREF_ASK,
    val wifiOnlyStreaming: Boolean = false,
    val openServiceAppAutomatically: Boolean = true,
    val viewMode: String = "Lista",
    val showPosters: Boolean = true,
    val showDescriptions: Boolean = true,
    val sorting: String = "Nazwa",
    val descending: Boolean = false,
    val foldersFirst: Boolean = true,
    val confirmDelete: Boolean = true,
    val themeMode: String = "Systemowy",
    val accentColor: String = "Morski",
    val recommendationsEnabled: Boolean = true,
    val statisticsEnabled: Boolean = true
)
data class DetectedMetadata(
    val fileSizeFormatted: String? = null,
    val resolutionFormatted: String? = null,
    val durationFormatted: String? = null,
    val formatName: String? = null,
    val durationMs: Long? = null,
    val title: String? = null,
    val description: String? = null,
    val posterUri: String? = null
)
data class FileCenterEntry(val itemId: String, val episodeId: String? = null, val title: String, val detail: String, val uri: String, val isAvailable: Boolean)
data class BackupImportResult(val success: Boolean, val message: String)

/**
 * Local playback marker. Bookmarks and user-defined chapters are stored per media item,
 * independently of Videa Account and Videa Cloud.
 */
data class PlaybackMarker(
    val id: String = UUID.randomUUID().toString(),
    val positionMs: Long,
    val title: String,
    val isChapter: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class ResumePoint(
    val id: String = UUID.randomUUID().toString(),
    val positionMs: Long,
    val durationMs: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
)

fun wczytajPunktyWznowienia(
    preferences: SharedPreferences,
    itemId: String
): List<ResumePoint> = runCatching {
    val json = JSONArray(preferences.getString("resume_points_$itemId", "[]") ?: "[]")
    buildList {
        for (index in 0 until json.length()) {
            val entry = json.optJSONObject(index) ?: continue
            val position = entry.optLong("positionMs", -1L)
            if (position >= 0L) {
                add(
                    ResumePoint(
                        id = entry.optString("id").ifBlank { UUID.randomUUID().toString() },
                        positionMs = position,
                        durationMs = entry.optLong("durationMs", 0L).coerceAtLeast(0L),
                        updatedAt = entry.optLong("updatedAt", 0L)
                    )
                )
            }
        }
    }.sortedByDescending { it.updatedAt }.take(10)
}.getOrDefault(emptyList())

fun zapiszPunktyWznowienia(
    preferences: SharedPreferences,
    itemId: String,
    points: List<ResumePoint>
) {
    val json = JSONArray()
    points.sortedByDescending { it.updatedAt }.take(10).forEach { point ->
        json.put(
            JSONObject().apply {
                put("id", point.id)
                put("positionMs", point.positionMs.coerceAtLeast(0L))
                put("durationMs", point.durationMs.coerceAtLeast(0L))
                put("updatedAt", point.updatedAt)
            }
        )
    }
    preferences.edit { putString("resume_points_$itemId", json.toString()) }
}

fun wczytajZnacznikiOdtwarzania(
    preferences: SharedPreferences,
    itemId: String
): List<PlaybackMarker> = runCatching {
    val json = JSONArray(preferences.getString("playback_markers_$itemId", "[]") ?: "[]")
    buildList {
        for (index in 0 until json.length()) {
            val entry = json.optJSONObject(index) ?: continue
            val position = entry.optLong("positionMs", -1L)
            val title = entry.optString("title").trim()
            if (position >= 0L && title.isNotBlank()) {
                add(
                    PlaybackMarker(
                        id = entry.optString("id").ifBlank { UUID.randomUUID().toString() },
                        positionMs = position,
                        title = title.take(100),
                        isChapter = entry.optBoolean("isChapter", false),
                        createdAt = entry.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }
    }.sortedBy { it.positionMs }
}.getOrDefault(emptyList())

fun zapiszZnacznikiOdtwarzania(
    preferences: SharedPreferences,
    itemId: String,
    markers: List<PlaybackMarker>
) {
    val json = JSONArray()
    markers.sortedBy { it.positionMs }.take(500).forEach { marker ->
        json.put(
            JSONObject().apply {
                put("id", marker.id)
                put("positionMs", marker.positionMs.coerceAtLeast(0L))
                put("title", marker.title.take(100))
                put("isChapter", marker.isChapter)
                put("createdAt", marker.createdAt)
            }
        )
    }
    preferences.edit { putString("playback_markers_$itemId", json.toString()) }
}
fun createEpisodeItem(series: LibraryItem, episode: Episode): LibraryItem {
    val episodeUrl = episode.url?.takeIf { it.isNotBlank() } ?: series.streamUrl?.takeIf { it.isNotBlank() }
    val episodeSubtitles = episode.subtitleTracks.ifEmpty { series.subtitleTracks }
    return LibraryItem(
        id = "${series.id}_s${episode.season}e${episode.episode}",
        name = "${series.name} — S${episode.season.toString().padStart(2, '0')}E${episode.episode.toString().padStart(2, '0')}: ${episode.title}",
        uri = episodeUrl.orEmpty(), folderId = series.folderId, source = series.source, streamUrl = episodeUrl,
        appPackage = series.appPackage, isSeries = false, addedTimestamp = series.addedTimestamp,
        lastWatchedTimestamp = series.lastWatchedTimestamp, isFavorite = series.isFavorite, isHidden = series.isHidden,
        tagIds = series.tagIds, collectionIds = series.collectionIds, season = episode.season, episode = episode.episode,
        subtitleUrl = series.subtitleUrl, localSubtitlePath = series.localSubtitlePath,
        description = episode.description ?: series.description, posterUri = episode.thumbnailUri ?: series.posterUri,
        subtitleTracks = episodeSubtitles, introStartMs = episode.introStartMs ?: series.introStartMs,
        introEndMs = episode.introEndMs ?: series.introEndMs, outroStartMs = episode.outroStartMs ?: series.outroStartMs,
        outroEndMs = episode.outroEndMs ?: series.outroEndMs
    )
}
fun seriesEpisodes(series: LibraryItem): List<Episode> {
    if (series.episodesData.isNotEmpty()) {
        return series.episodesData.filter { it.season > 0 && it.episode > 0 }
            .distinctBy { it.season to it.episode }
            .sortedWith(compareBy<Episode> { it.season }.thenBy { it.episode })
            .mapIndexed { index, episode ->
                val stableId = "${series.id}_s${episode.season}e${episode.episode}"
                val fallbackUrl = series.episodeUrls.getOrNull(index)?.takeIf { it.isNotBlank() }
                val effectiveUrl = episode.url?.takeIf { it.isNotBlank() } ?: fallbackUrl
                if (episode.id != stableId || episode.url != effectiveUrl) episode.copy(id = stableId, url = effectiveUrl) else episode
            }
    }
    val result = mutableListOf<Episode>()
    var index = 0
    for (season in 1..series.seasonCount.coerceAtLeast(0)) {
        val count = series.episodesPerSeason.getOrNull(season - 1)?.coerceAtLeast(0) ?: 0
        for (episodeNumber in 1..count) {
            val title = series.episodeTitles.getOrNull(index)?.takeIf { it.isNotBlank() } ?: "Odcinek $episodeNumber"
            val url = series.episodeUrls.getOrNull(index)?.ifBlank { null }
            result += Episode(id = "${series.id}_s${season}e${episodeNumber}", season = season, episode = episodeNumber, title = title, url = url)
            index++
        }
    }
    return result
}
fun normalizeSeriesItem(series: LibraryItem): LibraryItem {
    if (!series.isSeries) return series
    val episodes = seriesEpisodes(series)
    if (episodes.isEmpty()) return series.copy(seasonCount = 0, episodesPerSeason = emptyList(), episodeTitles = emptyList(), episodeUrls = emptyList(), episodesData = emptyList())
    val maxSeason = episodes.maxOf { it.season }
    val counts = (1..maxSeason).map { season -> episodes.count { it.season == season } }
    return series.copy(seasonCount = maxSeason, episodesPerSeason = counts, episodeTitles = episodes.map { it.title }, episodeUrls = episodes.map { it.url.orEmpty() }, episodesData = episodes)
}
fun calculateEpisodeTitleIndex(series: LibraryItem, season: Int, episode: Int): Int =
    seriesEpisodes(series).indexOfFirst { it.season == season && it.episode == episode }.takeIf { it >= 0 } ?: 0

fun formatPosition(positionMs: Long): String {
    val totalSeconds = positionMs / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds) else "%d:%02d".format(minutes, seconds)
}
fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    val digitGroups = (log10(bytes.toDouble()) / log10(1024.0)).toInt().coerceIn(0, units.size - 1)
    return "%.1f %s".format(bytes / 1024.0.pow(digitGroups.toDouble()), units[digitGroups])
}

/**
 * Finds conservative duplicate candidates. A match requires either the same local URI
 * or the same normalized title, byte-size label and media duration. Nothing is deleted
 * automatically; the user reviews candidates in the library.
 */
fun findLikelyDuplicateItemIds(items: List<LibraryItem>): Set<String> {
    val localItems = items.filter {
        !it.isSeries && it.source == SOURCE_LOCAL && it.uri.isNotBlank()
    }
    val duplicateIds = linkedSetOf<String>()

    localItems.groupBy { item ->
        runCatching {
            Uri.parse(item.uri).buildUpon().clearQuery().fragment(null).build().toString().trimEnd('/')
        }.getOrDefault(item.uri.trim())
    }.values.filter { it.size > 1 }.forEach { group ->
        duplicateIds += group.map { it.id }
    }

    fun normalizedTitle(raw: String): String {
        val filename = raw.substringAfterLast('/').substringBeforeLast('.', raw)
        return filename.lowercase()
            .replace(Regex("""\s*\((?:copy|kopia)?\s*\d+\)$"""), "")
            .replace(Regex("""\s+(?:copy|kopia)\s*\d*$"""), "")
            .filter { it.isLetterOrDigit() }
    }

    localItems.filter {
        !it.fileSizeFormatted.isNullOrBlank() && !it.durationFormatted.isNullOrBlank()
    }.groupBy { item ->
        listOf(
            normalizedTitle(item.name),
            item.fileSizeFormatted.orEmpty().trim().lowercase(),
            item.durationFormatted.orEmpty().trim().lowercase()
        ).joinToString("|")
    }.values.filter { group ->
        group.size > 1 && group.first().let { normalizedTitle(it.name).isNotBlank() }
    }.forEach { group ->
        duplicateIds += group.map { it.id }
    }

    return duplicateIds
}

data class LibraryStorageSummary(
    val mediaBytes: Long = 0L,
    val measuredMediaFiles: Int = 0,
    val unknownMediaFiles: Int = 0,
    val appDataBytes: Long = 0L,
    val cacheBytes: Long = 0L
)

private fun directorySizeBytes(directory: File): Long = runCatching {
    if (!directory.exists()) 0L
    else directory.walkTopDown().filter { it.isFile }.sumOf { it.length().coerceAtLeast(0L) }
}.getOrDefault(0L)

/**
 * Measures only local media references accessible to Android plus Videa's own
 * internal data/cache folders. It never scans or deletes external media folders.
 */
fun measureLibraryStorage(context: Context, items: List<LibraryItem>): LibraryStorageSummary {
    val localUris = linkedSetOf<String>()
    items.forEach { item ->
        if (item.source == SOURCE_LOCAL) {
            if (item.isSeries) {
                seriesEpisodes(item).forEach { episode ->
                    episode.url?.takeIf { it.isNotBlank() }?.let(localUris::add)
                }
            } else {
                item.uri.takeIf { it.isNotBlank() }?.let(localUris::add)
            }
        }
    }

    var mediaBytes = 0L
    var measuredFiles = 0
    var unknownFiles = 0
    localUris.forEach { rawUri ->
        val size = runCatching {
            val uri = Uri.parse(rawUri)
            when (uri.scheme?.lowercase()) {
                "file" -> uri.path?.let { File(it).takeIf(File::exists)?.length() }
                "content" -> context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length }
                else -> null
            }
        }.getOrNull()
        if (size != null && size >= 0L) {
            mediaBytes += size
            measuredFiles++
        } else {
            unknownFiles++
        }
    }

    return LibraryStorageSummary(
        mediaBytes = mediaBytes,
        measuredMediaFiles = measuredFiles,
        unknownMediaFiles = unknownFiles,
        appDataBytes = directorySizeBytes(context.filesDir),
        cacheBytes = directorySizeBytes(context.cacheDir)
    )
}
fun detectFileMetadata(context: Context, uri: Uri): DetectedMetadata {
    var sizeStr: String? = null
    var resStr: String? = null
    var durStr: String? = null
    var fmtStr: String? = null
    var durationMs: Long? = null
    var embeddedTitle: String? = null
    var embeddedDescription: String? = null
    var posterUri: String? = null

    try {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)
                if (sizeIndex != -1) sizeStr = formatBytes(it.getLong(sizeIndex))
                val displayNameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (displayNameIndex != -1) {
                    val displayName = it.getString(displayNameIndex)
                    if (!displayName.isNullOrBlank() && fmtStr == null && displayName.contains(".")) {
                        fmtStr = displayName.substringAfterLast(".").uppercase()
                    }
                }
            }
        }

        val name = uri.lastPathSegment?.substringAfterLast("/")
        if (name != null && name.contains(".")) fmtStr = fmtStr ?: name.substringAfterLast(".").uppercase()

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
            val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
            if (width != null && height != null) {
                val w = width.toIntOrNull()
                val h = height.toIntOrNull()
                if (w != null && h != null) {
                    resStr = when {
                        h >= 2160 || w >= 3840 -> "${w}×${h} (4K)"
                        h >= 1440 || w >= 2560 -> "${w}×${h} (1440p)"
                        h >= 1080 || w >= 1920 -> "${w}×${h} (1080p)"
                        h >= 720 || w >= 1280 -> "${w}×${h} (720p)"
                        else -> "${w}×${h}"
                    }
                }
            }

            val dur = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            if (dur != null) dur.toLongOrNull()?.takeIf { it > 0 }?.let { ms ->
                durationMs = ms
                durStr = formatPosition(ms)
            }

            embeddedTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                ?.trim()?.takeIf { it.isNotBlank() }
            val details = listOf(
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST),
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM),
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DATE),
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE)
            ).mapNotNull { it?.trim()?.takeIf(String::isNotBlank) }.distinct()
            embeddedDescription = details.joinToString(" • ").takeIf { it.isNotBlank() }

            val posterDirectory = File(context.filesDir, "posters")
            if (posterDirectory.exists() || posterDirectory.mkdirs()) {
                val digest = MessageDigest.getInstance("SHA-256")
                    .digest(uri.toString().toByteArray(Charsets.UTF_8))
                    .joinToString("") { "%02x".format(it) }
                val posterFile = File(posterDirectory, "$digest.img")
                if (!posterFile.exists()) {
                    val temporaryFile = File(posterDirectory, "$digest.tmp")
                    val artwork = retriever.embeddedPicture
                    val saved = runCatching {
                        when {
                            artwork != null && artwork.isNotEmpty() && artwork.size <= 12 * 1024 * 1024 -> {
                                temporaryFile.writeBytes(artwork)
                                true
                            }
                            else -> {
                                val frame = retriever.getFrameAtTime(
                                    1_000_000L,
                                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                                )
                                if (frame == null) {
                                    false
                                } else {
                                    try {
                                        FileOutputStream(temporaryFile).use { output ->
                                            frame.compress(android.graphics.Bitmap.CompressFormat.JPEG, 88, output)
                                        }
                                    } finally {
                                        frame.recycle()
                                    }
                                    temporaryFile.isFile && temporaryFile.length() > 0L
                                }
                            }
                        }
                    }.getOrDefault(false)
                    if (saved && !temporaryFile.renameTo(posterFile)) {
                        temporaryFile.delete()
                    }
                }
                if (posterFile.isFile && posterFile.length() > 0L) {
                    posterUri = Uri.fromFile(posterFile).toString()
                }
            }
        } finally {
            runCatching { retriever.release() }
        }
    } catch (_: Exception) {
    }

    return DetectedMetadata(
        fileSizeFormatted = sizeStr,
        resolutionFormatted = resStr,
        durationFormatted = durStr,
        formatName = fmtStr,
        durationMs = durationMs,
        title = embeddedTitle,
        description = embeddedDescription,
        posterUri = posterUri
    )
}
fun sortFolders(folders: List<LibraryFolder>, settings: VideaSettings): List<LibraryFolder> {
    val sorted = folders.sortedBy { it.name.lowercase() }
    return if (settings.descending) sorted.reversed() else sorted
}

private fun parseBytesLabel(value: String?): Long? {
    if (value.isNullOrBlank()) return null
    val match = Regex("""([0-9]+(?:[.,][0-9]+)?)\s*(B|KB|MB|GB|TB)""", RegexOption.IGNORE_CASE)
        .find(value.trim()) ?: return null
    val amount = match.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
    val multiplier = when (match.groupValues[2].uppercase()) {
        "KB" -> 1024.0
        "MB" -> 1024.0.pow(2.0)
        "GB" -> 1024.0.pow(3.0)
        "TB" -> 1024.0.pow(4.0)
        else -> 1.0
    }
    return (amount * multiplier).toLong().takeIf { it >= 0L }
}

private fun parseDurationLabel(value: String?): Long? {
    if (value.isNullOrBlank()) return null
    val parts = value.trim().split(":")
    if (parts.size !in 2..3) return null
    val numbers = parts.map { it.toLongOrNull() ?: return null }
    if (numbers.any { it < 0L }) return null
    val totalSeconds = if (numbers.size == 3) {
        numbers[0] * 3600L + numbers[1] * 60L + numbers[2]
    } else {
        numbers[0] * 60L + numbers[1]
    }
    return totalSeconds * 1000L
}

private fun parseResolutionPixels(value: String?): Long? {
    if (value.isNullOrBlank()) return null
    val match = Regex("""(\d{2,5})\s*[×xX]\s*(\d{2,5})""").find(value) ?: return null
    val width = match.groupValues[1].toLongOrNull() ?: return null
    val height = match.groupValues[2].toLongOrNull() ?: return null
    return width * height
}

fun sortFiles(files: List<LibraryItem>, settings: VideaSettings): List<LibraryItem> {
    val sorted = when (settings.sorting) {
        "Typ" -> files.sortedWith(compareBy<LibraryItem> { it.source }.thenBy { it.name.lowercase() })
        "Data dodania" -> files.sortedWith(compareBy<LibraryItem> { it.addedTimestamp }.thenBy { it.name.lowercase() })
        "Ostatnio oglądane" -> files.sortedWith(compareBy<LibraryItem> { it.lastWatchedTimestamp }.thenBy { it.name.lowercase() })
        "Rozmiar" -> files.sortedWith(compareBy<LibraryItem> { parseBytesLabel(it.fileSizeFormatted) ?: -1L }.thenBy { it.name.lowercase() })
        "Długość" -> files.sortedWith(compareBy<LibraryItem> { parseDurationLabel(it.durationFormatted) ?: -1L }.thenBy { it.name.lowercase() })
        "Rozdzielczość" -> files.sortedWith(compareBy<LibraryItem> { parseResolutionPixels(it.resolutionFormatted) ?: -1L }.thenBy { it.name.lowercase() })
        else -> files.sortedBy { it.name.lowercase() }
    }
    return if (settings.descending) sorted.reversed() else sorted
}
fun subtitleExtension(url: String): String {
    val clean = url.substringBefore("?").lowercase()
    return when {
        clean.endsWith(".vtt") -> "vtt"
        clean.endsWith(".ttml") -> "ttml"
        clean.endsWith(".xml") -> "xml"
        else -> "srt"
    }
}
fun subtitleLanguageTag(language: String?): String? {
    val value = language?.trim()?.takeIf { it.isNotBlank() } ?: return null
    return when (value.lowercase()) {
        "auto" -> null
        "polski", "polish" -> "pl"
        "english" -> "en"
        "deutsch", "german" -> "de"
        "francais", "français", "french" -> "fr"
        "español", "espanol", "spanish" -> "es"
        else -> value
    }
}
fun subtitleMimeType(filename: String): String = when {
    filename.lowercase().endsWith(".vtt") -> MimeTypes.TEXT_VTT
    filename.lowercase().endsWith(".ttml") -> MimeTypes.APPLICATION_TTML
    else -> MimeTypes.APPLICATION_SUBRIP
}
fun LibraryItem.withAutomaticTags(tags: MutableList<VideaTag>): LibraryItem {
    val detectedNames = buildList {
        val resolution = resolutionFormatted?.lowercase().orEmpty()
        if (resolution.contains("3840") || resolution.contains("2160") || resolution.contains("4k")) add("4K")
        else if (resolution.contains("1920") || resolution.contains("1080")) add("1080p")
    }
    val detectedIds = detectedNames.map { name ->
        tags.firstOrNull { it.name.equals(name, ignoreCase = true) }?.id
            ?: VideaTag(name = name).also { tags.add(it) }.id
    }
    return copy(tagIds = (tagIds + detectedIds).distinct())
}
fun canReadLocalUri(context: Context, uriString: String): Boolean {
    if (uriString.isBlank()) return false
    return try {
        val uri = uriString.toUri()
        context.contentResolver.openFileDescriptor(uri, "r")?.use { true } ?: false
    } catch (_: Exception) { false }
}
fun zapiszNapisyZUri(
    context: Context,
    itemId: String,
    uri: Uri
): String? {
    return try {
        val subtitleDirectory =
            File(
                context.filesDir,
                "subtitles"
            )
        if (!subtitleDirectory.exists()) {
            subtitleDirectory.mkdirs()
        }
        val fileName =
            uri.lastPathSegment
                ?.substringAfterLast("/")
                ?: "napisy.srt"
        val extension =
            if (fileName.contains(".")) {
                fileName.substringAfterLast(".").lowercase()
                    .takeIf { it.matches(Regex("[a-z0-9]{1,8}")) }
                    ?: "srt"
            } else {
                "srt"
            }
        val outputFile =
            File(
                subtitleDirectory,
                "${itemId}_local.$extension"
            )
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: return null
        inputStream.use { input ->
            FileOutputStream(outputFile).use { output ->
                input.copyTo(output)
            }
        }
        outputFile.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun pobierzNapisy(
    context: Context,
    item: LibraryItem,
    onFinished: (String) -> Unit
) {
    val subtitleUrl =
        item.subtitleUrl
    if (
        subtitleUrl.isNullOrBlank()
    ) {
        Toast.makeText(
            context,
            "Nie podano adresu napisów.",
            Toast.LENGTH_LONG
        ).show()
        return
    }
    thread {
        try {
            val connection =
                URL(
                    subtitleUrl
                ).openConnection()
                        as HttpURLConnection
            connection.connectTimeout =
                15000
            connection.readTimeout =
                30000
            connection.requestMethod =
                "GET"
            connection.connect()
            if (
                connection.responseCode !in
                200..299
            ) {
                throw Exception(
                    "HTTP ${connection.responseCode}"
                )
            }
            val extension =
                subtitleExtension(
                    subtitleUrl
                )
            val subtitleDirectory =
                File(
                    context.filesDir,
                    "subtitles"
                )
            if (
                !subtitleDirectory.exists()
            ) {
                subtitleDirectory.mkdirs()
            }
            val outputFile =
                File(
                    subtitleDirectory,
                    "${item.id}.$extension"
                )
            connection.inputStream.use { input ->
                FileOutputStream(
                    outputFile
                ).use { output ->
                    input.copyTo(
                        output
                    )
                }
            }
            connection.disconnect()
            ContextCompat.getMainExecutor(context).execute {
                Toast.makeText(
                    context,
                    "Napisy zapisane offline.",
                    Toast.LENGTH_SHORT
                ).show()
                onFinished(
                    outputFile.absolutePath
                )
            }
        } catch (
            error: Exception
        ) {
            ContextCompat.getMainExecutor(context).execute {
                Toast.makeText(
                    context,
                    "Nie udało się pobrać napisów: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
// subtitleExtension is defined at file scope.
// subtitleLanguageTag is defined at file scope.

// subtitleMimeType is defined at file scope.
/* ========================================================= */
/*                       JSON                                */
/* ========================================================= */

fun parseSubtitleTracks(jsonArray: JSONArray?): List<SubtitleTrack> {
    if (jsonArray == null) return emptyList()
    val list = mutableListOf<SubtitleTrack>()
    for (i in 0 until jsonArray.length()) {
        val obj = jsonArray.optJSONObject(i) ?: continue
        list.add(
            SubtitleTrack(
                id = obj.optString("id", UUID.randomUUID().toString()),
                filePath = obj.optString("filePath"),
                language = obj.optString("language", "Polski")
            )
        )
    }
    return list
}

fun serializeSubtitleTracks(tracks: List<SubtitleTrack>): JSONArray {
    val array = JSONArray()
    tracks.forEach { track ->
        val obj = JSONObject()
        obj.put("id", track.id)
        obj.put("filePath", track.filePath)
        obj.put("language", track.language)
        array.put(obj)
    }
    return array
}

fun parseStringList(jsonArray: JSONArray?): List<String> {
    if (jsonArray == null) return emptyList()
    val list = mutableListOf<String>()
    for (i in 0 until jsonArray.length()) {
        val str = jsonArray.optString(i)
        if (str.isNotBlank()) list.add(str)
    }
    return list
}

fun serializeStringList(list: List<String>): JSONArray {
    val array = JSONArray()
    list.forEach { array.put(it) }
    return array
}

fun wczytajTagi(preferences: SharedPreferences): List<VideaTag> {
    return try {
        val stored = preferences.getString("videa_tagi", null) ?: return emptyList()
        val array = JSONArray(stored)
        val result = mutableListOf<VideaTag>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val name = obj.optString("name").trim()
            if (name.isNotBlank()) {
                result.add(
                    VideaTag(
                        id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                        name = name
                    )
                )
            }
        }
        result
    } catch (_: Exception) {
        emptyList()
    }
}

fun zapiszTagi(preferences: SharedPreferences, tags: List<VideaTag>) {
    val array = JSONArray()
    tags.forEach { tag ->
        val obj = JSONObject()
        obj.put("id", tag.id)
        obj.put("name", tag.name)
        array.put(obj)
    }
    preferences.edit {
        putString("videa_tagi", array.toString())
    }
}

fun wczytajKolekcje(preferences: SharedPreferences): List<VideaCollection> {
    return try {
        val stored = preferences.getString("videa_kolekcje", null) ?: return emptyList()
        val array = JSONArray(stored)
        val result = mutableListOf<VideaCollection>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val name = obj.optString("name").trim()
            if (name.isNotBlank()) {
                result.add(
                    VideaCollection(
                        id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                        name = name
                    )
                )
            }
        }
        result
    } catch (_: Exception) {
        emptyList()
    }
}

fun zapiszKolekcje(
    preferences: SharedPreferences,
    collections: List<VideaCollection>
) {
    val array = JSONArray()
    collections.forEach { collection ->
        val obj = JSONObject()
        obj.put("id", collection.id)
        obj.put("name", collection.name)
        array.put(obj)
    }
    preferences.edit {
        putString("videa_kolekcje", array.toString())
    }
}

fun wczytajProfile(preferences: SharedPreferences): List<VideaProfile> {
    return try {
        val stored = preferences.getString("videa_profile", null)
        if (stored.isNullOrBlank()) listOf(VideaProfile(id = "default", name = "Główny"))
        else {
            val array = JSONArray(stored)
            val result = mutableListOf<VideaProfile>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val name = obj.optString("name").trim()
                if (name.isNotBlank()) result.add(VideaProfile(
                    id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                    name = name, avatar = obj.optString("avatar").ifBlank { "" },
                    pinHash = obj.optString("pinHash"), pinSalt = obj.optString("pinSalt"),
                    failedPinAttempts = obj.optInt("failedPinAttempts", 0).coerceIn(0, 5),
                    lockedUntil = obj.optLong("lockedUntil", 0L).coerceAtLeast(0L)
                ))
            }
            result.ifEmpty { listOf(VideaProfile(id = "default", name = "Główny")) }
        }
    } catch (_: Exception) { listOf(VideaProfile(id = "default", name = "Główny")) }
}

fun zapiszProfile(preferences: SharedPreferences, profiles: List<VideaProfile>) {
    val array = JSONArray()
    profiles.forEach { p -> array.put(JSONObject().apply {
        put("id", p.id); put("name", p.name); put("avatar", p.avatar)
        put("pinHash", p.pinHash); put("pinSalt", p.pinSalt)
        put("failedPinAttempts", p.failedPinAttempts.coerceIn(0, 5)); put("lockedUntil", p.lockedUntil.coerceAtLeast(0L))
    }) }
    preferences.edit { putString("videa_profile", array.toString()) }
}

fun wczytajAktywnyProfilId(preferences: SharedPreferences, profiles: List<VideaProfile>): String =
    profiles.firstOrNull { it.id == preferences.getString("activeProfileId", null) }?.id ?: profiles.first().id

fun wczytajUstawieniaProfilu(preferences: SharedPreferences, profileId: String): VideaSettings {
    val key = "videa_settings_profile_$profileId"
    if (!preferences.contains(key)) return wczytajUstawienia(preferences)
    return try {
        val o = JSONObject(preferences.getString(key, "{}") ?: "{}")
        VideaSettings(
            quality = o.optString("quality", "Auto"), playbackSpeed = o.optDouble("playbackSpeed", 1.0).toFloat().coerceIn(0.25f, 3f),
            autoNextEpisode = o.optBoolean("autoNextEpisode", true), autoSkipIntroOutro = o.optBoolean("autoSkipIntroOutro", false),
            rememberPosition = o.optBoolean("rememberPosition", true), doubleTapSeek = o.optBoolean("doubleTapSeek", true),
            seekIntervalSeconds = o.optInt("seekIntervalSeconds", 10).coerceIn(5, 60),
            autoHidePlayerControls = o.optBoolean("autoHidePlayerControls", true),
            playerControlsHideSeconds = o.optInt("playerControlsHideSeconds", 15).coerceIn(5, 60),
            keepScreenOn = o.optBoolean("keepScreenOn", true), pictureInPicture = o.optBoolean("pictureInPicture", true),
            frameByFrame = o.optBoolean("frameByFrame", false), pinchToZoom = o.optBoolean("pinchToZoom", false),
            subtitleLanguage = o.optString("subtitleLanguage", "Auto"), hearingImpaired = o.optBoolean("hearingImpaired", false),
            subtitleSize = o.optString("subtitleSize", "Normalny").let { if (it == "Normal") "Normalny" else it },
            subtitleTextColor = o.optString("subtitleTextColor", "Biały"),
            subtitleOutline = o.optString("subtitleOutline", "Czarny kontur"),
            subtitleBackground = o.optBoolean("subtitleBackground", true),
            downloadSubtitles = o.optBoolean("downloadSubtitles", true), streamingMode = o.optString("streamingMode", PREF_ASK),
            wifiOnlyStreaming = o.optBoolean("wifiOnlyStreaming", false),
            openServiceAppAutomatically = o.optBoolean("openServiceAppAutomatically", true), viewMode = o.optString("viewMode", "Lista"),
            showPosters = o.optBoolean("showPosters", true), showDescriptions = o.optBoolean("showDescriptions", true),
            sorting = o.optString("sorting", "Nazwa"), descending = o.optBoolean("descending", false),
            foldersFirst = o.optBoolean("foldersFirst", true), confirmDelete = o.optBoolean("confirmDelete", true),
            themeMode = o.optString("themeMode", "Systemowy"), accentColor = o.optString("accentColor", "Morski"),
            recommendationsEnabled = o.optBoolean("recommendationsEnabled", true),
            statisticsEnabled = o.optBoolean("statisticsEnabled", true)
        )
    } catch (_: Exception) { VideaSettings() }
}

fun zapiszUstawieniaProfilu(preferences: SharedPreferences, profileId: String, s: VideaSettings) {
    val o = JSONObject().apply {
        put("quality",s.quality); put("playbackSpeed",s.playbackSpeed); put("autoNextEpisode",s.autoNextEpisode)
        put("autoSkipIntroOutro",s.autoSkipIntroOutro); put("rememberPosition",s.rememberPosition); put("doubleTapSeek",s.doubleTapSeek)
        put("seekIntervalSeconds", s.seekIntervalSeconds.coerceIn(5, 60))
        put("autoHidePlayerControls",s.autoHidePlayerControls)
        put("playerControlsHideSeconds", s.playerControlsHideSeconds.coerceIn(5, 60))
        put("keepScreenOn",s.keepScreenOn); put("pictureInPicture",s.pictureInPicture); put("frameByFrame",s.frameByFrame)
        put("pinchToZoom",s.pinchToZoom); put("subtitleLanguage",s.subtitleLanguage); put("hearingImpaired",s.hearingImpaired)
        put("subtitleSize",s.subtitleSize); put("subtitleTextColor",s.subtitleTextColor); put("subtitleOutline",s.subtitleOutline)
        put("subtitleBackground",s.subtitleBackground); put("downloadSubtitles",s.downloadSubtitles)
        put("streamingMode",s.streamingMode); put("wifiOnlyStreaming",s.wifiOnlyStreaming); put("openServiceAppAutomatically",s.openServiceAppAutomatically); put("viewMode",s.viewMode)
        put("showPosters",s.showPosters); put("showDescriptions",s.showDescriptions); put("sorting",s.sorting); put("descending",s.descending)
        put("foldersFirst",s.foldersFirst); put("confirmDelete",s.confirmDelete); put("themeMode",s.themeMode); put("accentColor",s.accentColor)
        put("recommendationsEnabled",s.recommendationsEnabled); put("statisticsEnabled",s.statisticsEnabled)
    }
    preferences.edit { putString("videa_settings_profile_$profileId", o.toString()) }
}

fun parseEpisodesData(jsonArray: JSONArray?): List<Episode> {
    if (jsonArray == null) return emptyList()
    val list = mutableListOf<Episode>()
    for (i in 0 until jsonArray.length()) {
        val obj = jsonArray.optJSONObject(i) ?: continue
        list.add(
            Episode(
                id = obj.optString("id"),
                season = obj.optInt("season", 1),
                episode = obj.optInt("episode", 1),
                title = obj.optString("title", "Odcinek"),
                url = obj.optString("url").ifBlank { null },
                description = obj.optString("description").ifBlank { null },
                thumbnailUri = obj.optString("thumbnailUri").ifBlank { null },
                subtitleTracks = parseSubtitleTracks(obj.optJSONArray("subtitleTracks")),
                introStartMs = if (obj.has("introStartMs")) obj.optLong("introStartMs") else null,
                introEndMs = if (obj.has("introEndMs")) obj.optLong("introEndMs") else null,
                outroStartMs = if (obj.has("outroStartMs")) obj.optLong("outroStartMs") else null,
                outroEndMs = if (obj.has("outroEndMs")) obj.optLong("outroEndMs") else null
            )
        )
    }
    return list
}

fun serializeEpisodesData(episodes: List<Episode>): JSONArray {
    val array = JSONArray()
    episodes.forEach { ep ->
        val obj = JSONObject()
        obj.put("id", ep.id)
        obj.put("season", ep.season)
        obj.put("episode", ep.episode)
        obj.put("title", ep.title)
        obj.put("url", ep.url ?: "")
        obj.put("description", ep.description ?: "")
        obj.put("thumbnailUri", ep.thumbnailUri ?: "")
        obj.put("subtitleTracks", serializeSubtitleTracks(ep.subtitleTracks))
        if (ep.introStartMs != null) obj.put("introStartMs", ep.introStartMs)
        if (ep.introEndMs != null) obj.put("introEndMs", ep.introEndMs)
        if (ep.outroStartMs != null) obj.put("outroStartMs", ep.outroStartMs)
        if (ep.outroEndMs != null) obj.put("outroEndMs", ep.outroEndMs)
        array.put(obj)
    }
    return array
}

fun wczytajWszystkieHistorie(preferences: SharedPreferences): MutableList<HistoryEntry> {
    return try {
        val stored = preferences.getString("historie_odtwarzania", null) ?: return mutableListOf()
        val array = JSONArray(stored)
        val list = mutableListOf<HistoryEntry>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list += HistoryEntry(
                itemId = obj.optString("itemId"),
                title = obj.optString("title"),
                profileId = obj.optString("profileId", "default"),
                timestamp = obj.optLong("timestamp"),
                positionMs = obj.optLong("positionMs"),
                durationMs = obj.optLong("durationMs"),
                episodeInfo = obj.optString("episodeInfo").ifBlank { null }
            )
        }
        list
    } catch (_: Exception) {
        mutableListOf()
    }
}

fun wczytajHistorie(preferences: SharedPreferences, profileId: String): List<HistoryEntry> =
    wczytajWszystkieHistorie(preferences).filter { it.profileId == profileId }

fun zapiszHistorie(preferences: SharedPreferences, history: List<HistoryEntry>, profileId: String) {
    val all = wczytajWszystkieHistorie(preferences)
    all.removeAll { it.profileId == profileId }
    all.addAll(history.map { if (it.profileId == profileId) it else it.copy(profileId = profileId) })
    val array = JSONArray()
    all.sortedByDescending { it.timestamp }.forEach { h ->
        array.put(JSONObject().apply {
            put("itemId", h.itemId); put("title", h.title); put("profileId", h.profileId)
            put("timestamp", h.timestamp); put("positionMs", h.positionMs); put("durationMs", h.durationMs)
            put("episodeInfo", h.episodeInfo ?: "")
        })
    }
    preferences.edit { putString("historie_odtwarzania", array.toString()) }
}

fun upsertHistorie(history: MutableList<HistoryEntry>, entry: HistoryEntry) {
    val index = history.indexOfFirst { it.itemId == entry.itemId && it.profileId == entry.profileId }
    if (index >= 0) history[index] = entry else history.add(0, entry)
    history.sortByDescending { it.timestamp }
}

fun wczytajPliki(
    preferences: SharedPreferences
): List<LibraryItem> {
    return try {
        val storedValue =
            preferences.all["pliki"]
        if (
            storedValue !is String
        ) {
            return emptyList()
        }
        val array =
            JSONArray(storedValue)
        val result =
            mutableListOf<LibraryItem>()
        for (
        i in 0 until array.length()
        ) {
            val obj =
                array.getJSONObject(i)
            val episodes =
                mutableListOf<Int>()
            val episodeArray =
                obj.optJSONArray(
                    "episodesPerSeason"
                )
            if (
                episodeArray != null
            ) {
                for (
                j in 0 until
                        episodeArray.length()
                ) {
                    episodes.add(
                        episodeArray.optInt(j)
                    )
                }
            }
            val titles =
                mutableListOf<String>()
            val titlesArray =
                obj.optJSONArray(
                    "episodeTitles"
                )
            if (
                titlesArray != null
            ) {
                for (
                j in 0 until
                        titlesArray.length()
                ) {
                    titles.add(
                        titlesArray.optString(j)
                    )
                }
            }
            val urls =
                mutableListOf<String>()
            val urlsArray =
                obj.optJSONArray(
                    "episodeUrls"
                )
            if (
                urlsArray != null
            ) {
                for (
                j in 0 until
                        urlsArray.length()
                ) {
                    urls.add(
                        urlsArray.optString(j)
                    )
                }
            }
            result.add(
                LibraryItem(
                    id =
                        obj.optString(
                            "id"
                        ),
                    name =
                        obj.optString(
                            "name"
                        ),
                    uri =
                        obj.optString(
                            "uri"
                        ),
                    folderId =
                        obj.optString(
                            "folderId"
                        ).ifBlank {
                            null
                        },
                    source =
                        obj.optString(
                            "source",
                            SOURCE_LOCAL
                        ),
                    streamUrl =
                        obj.optString(
                            "streamUrl"
                        ).ifBlank {
                            null
                        },
                    appPackage =
                        obj.optString(
                            "appPackage"
                        ).ifBlank {
                            null
                        },
                    isSeries =
                        obj.optBoolean(
                            "isSeries",
                            false
                        ),
                    season =
                        if (
                            obj.has("season")
                        ) {
                            obj.optInt(
                                "season"
                            )
                        } else {
                            null
                        },
                    episode =
                        if (
                            obj.has("episode")
                        ) {
                            obj.optInt(
                                "episode"
                            )
                        } else {
                            null
                        },
                    seasonCount =
                        obj.optInt(
                            "seasonCount",
                            0
                        ),
                    episodesPerSeason =
                        episodes,
                    episodeTitles =
                        titles,
                    episodeUrls =
                        urls,
                    subtitleUrl =
                        obj.optString(
                            "subtitleUrl"
                        ).ifBlank {
                            null
                        },
                    localSubtitlePath =
                        obj.optString(
                            "localSubtitlePath"
                        ).ifBlank {
                            null
                        },
                    isFavorite =
                        obj.optBoolean(
                            "isFavorite",
                            false
                        ),
                    isHidden =
                        obj.optBoolean(
                            "isHidden",
                            false
                        ),
                    addedTimestamp =
                        if (obj.has("addedTimestamp")) {
                            obj.optLong("addedTimestamp")
                        } else {
                            System.currentTimeMillis()
                        },
                    lastWatchedTimestamp =
                        obj.optLong(
                            "lastWatchedTimestamp",
                            0L
                        ),
                    lastWatchedEpisodeId =
                        obj.optString(
                            "lastWatchedEpisodeId"
                        ).ifBlank {
                            null
                        },
                    description =
                        obj.optString("description").ifBlank { null },
                    posterUri =
                        obj.optString("posterUri").ifBlank { null },
                    subtitleTracks =
                        parseSubtitleTracks(obj.optJSONArray("subtitleTracks")),
                    tagIds =
                        parseStringList(obj.optJSONArray("tagIds")),
                    collectionIds =
                        parseStringList(obj.optJSONArray("collectionIds")),
                    introStartMs =
                        if (obj.has("introStartMs")) obj.optLong("introStartMs") else null,
                    introEndMs =
                        if (obj.has("introEndMs")) obj.optLong("introEndMs") else null,
                    outroStartMs =
                        if (obj.has("outroStartMs")) obj.optLong("outroStartMs") else null,
                    outroEndMs =
                        if (obj.has("outroEndMs")) obj.optLong("outroEndMs") else null,
                    fileSizeFormatted =
                        obj.optString("fileSizeFormatted").ifBlank { null },
                    resolutionFormatted =
                        obj.optString("resolutionFormatted").ifBlank { null },
                    durationFormatted =
                        obj.optString("durationFormatted").ifBlank { null },
                    formatName =
                        obj.optString("formatName").ifBlank { null },
                    episodesData =
                        parseEpisodesData(obj.optJSONArray("episodesData"))
                )
            )
        }
        result
    } catch (_: Exception) {
        emptyList()
    }
}

fun zapiszPliki(
    preferences: SharedPreferences,
    files: List<LibraryItem>
) {
    val array =
        JSONArray()
    files.forEach { item ->
        val obj =
            JSONObject()
        obj.put(
            "id",
            item.id
        )
        obj.put(
            "name",
            item.name
        )
        obj.put(
            "uri",
            item.uri
        )
        obj.put(
            "folderId",
            item.folderId ?: ""
        )
        obj.put(
            "source",
            item.source
        )
        obj.put(
            "streamUrl",
            item.streamUrl ?: ""
        )
        obj.put(
            "appPackage",
            item.appPackage ?: ""
        )
        obj.put(
            "isSeries",
            item.isSeries
        )
        if (
            item.season != null
        ) {
            obj.put(
                "season",
                item.season
            )
        }
        if (
            item.episode != null
        ) {
            obj.put(
                "episode",
                item.episode
            )
        }
        obj.put(
            "seasonCount",
            item.seasonCount
        )
        val episodes =
            JSONArray()
        item.episodesPerSeason
            .forEach {
                episodes.put(it)
            }
        obj.put(
            "episodesPerSeason",
            episodes
        )
        val titles =
            JSONArray()
        item.episodeTitles
            .forEach {
                titles.put(it)
            }
        obj.put(
            "episodeTitles",
            titles
        )
        val urls =
            JSONArray()
        item.episodeUrls
            .forEach {
                urls.put(it)
            }
        obj.put(
            "episodeUrls",
            urls
        )
        obj.put(
            "subtitleUrl",
            item.subtitleUrl ?: ""
        )
        obj.put(
            "localSubtitlePath",
            item.localSubtitlePath ?: ""
        )
        obj.put("isFavorite", item.isFavorite)
        obj.put("isHidden", item.isHidden)
        obj.put("addedTimestamp", item.addedTimestamp)
        obj.put("lastWatchedTimestamp", item.lastWatchedTimestamp)
        obj.put("lastWatchedEpisodeId", item.lastWatchedEpisodeId ?: "")
        obj.put("description", item.description ?: "")
        obj.put("posterUri", item.posterUri ?: "")
        obj.put("subtitleTracks", serializeSubtitleTracks(item.subtitleTracks))
        obj.put("tagIds", serializeStringList(item.tagIds))
        obj.put("collectionIds", serializeStringList(item.collectionIds))
        if (item.introStartMs != null) obj.put("introStartMs", item.introStartMs)
        if (item.introEndMs != null) obj.put("introEndMs", item.introEndMs)
        if (item.outroStartMs != null) obj.put("outroStartMs", item.outroStartMs)
        if (item.outroEndMs != null) obj.put("outroEndMs", item.outroEndMs)
        obj.put("fileSizeFormatted", item.fileSizeFormatted ?: "")
        obj.put("resolutionFormatted", item.resolutionFormatted ?: "")
        obj.put("durationFormatted", item.durationFormatted ?: "")
        obj.put("formatName", item.formatName ?: "")
        obj.put("episodesData", serializeEpisodesData(item.episodesData))
        array.put(obj)
    }
    preferences.edit {
        putString(
            "pliki",
            array.toString()
        )
    }
}

fun wczytajFoldery(
    preferences: SharedPreferences
): List<LibraryFolder> {
    return try {
        val storedValue =
            preferences.all["foldery"]
        if (
            storedValue !is String
        ) {
            return emptyList()
        }
        val array =
            JSONArray(storedValue)
        val result =
            mutableListOf<LibraryFolder>()
        for (
        i in 0 until array.length()
        ) {
            val obj =
                array.getJSONObject(i)
            result.add(
                LibraryFolder(
                    id =
                        obj.optString(
                            "id"
                        ),
                    name =
                        obj.optString(
                            "name"
                        ),
                    parentId =
                        obj.optString(
                            "parentId"
                        ).ifBlank {
                            null
                        },
                    source =
                        obj.optString(
                            "source",
                            SOURCE_LOCAL
                        )
                )
            )
        }
        result
    } catch (_: Exception) {
        emptyList()
    }
}

fun zapiszFoldery(
    preferences: SharedPreferences,
    folders: List<LibraryFolder>
) {
    val array =
        JSONArray()
    folders.forEach { folder ->
        val obj =
            JSONObject()
        obj.put(
            "id",
            folder.id
        )
        obj.put(
            "name",
            folder.name
        )
        obj.put(
            "parentId",
            folder.parentId ?: ""
        )
        obj.put(
            "source",
            folder.source
        )
        array.put(obj)
    }
    preferences.edit {
        putString(
            "foldery",
            array.toString()
        )
    }
}
/* ========================================================= */
/*                     USTAWIENIA JSON                       */
/* ========================================================= */

fun wczytajUstawienia(
    preferences: SharedPreferences
): VideaSettings {
    return try {
        VideaSettings(
            quality = runCatching {
                preferences.getString("quality", "Auto")
            }.getOrDefault("Auto") ?: "Auto",
            playbackSpeed = runCatching {
                preferences.getFloat("playbackSpeed", 1f)
            }.getOrDefault(1f).coerceIn(0.25f, 3f),
            autoNextEpisode = runCatching {
                preferences.getBoolean("autoNextEpisode", true)
            }.getOrDefault(true),
            autoSkipIntroOutro = runCatching {
                preferences.getBoolean("autoSkipIntroOutro", false)
            }.getOrDefault(false),
            rememberPosition = runCatching {
                preferences.getBoolean("rememberPosition", true)
            }.getOrDefault(true),
            doubleTapSeek = runCatching {
                preferences.getBoolean("doubleTapSeek", true)
            }.getOrDefault(true),
            seekIntervalSeconds = runCatching {
                preferences.getInt("seekIntervalSeconds", 10)
            }.getOrDefault(10).coerceIn(5, 60),
            autoHidePlayerControls = runCatching {
                preferences.getBoolean("autoHidePlayerControls", true)
            }.getOrDefault(true),
            playerControlsHideSeconds = runCatching {
                preferences.getInt("playerControlsHideSeconds", 15)
            }.getOrDefault(15).coerceIn(5, 60),
            keepScreenOn = runCatching {
                preferences.getBoolean("keepScreenOn", true)
            }.getOrDefault(true),
            pictureInPicture = runCatching {
                preferences.getBoolean("pictureInPicture", true)
            }.getOrDefault(true),
            frameByFrame = runCatching {
                preferences.getBoolean("frameByFrame", false)
            }.getOrDefault(false),
            pinchToZoom = runCatching {
                preferences.getBoolean("pinchToZoom", false)
            }.getOrDefault(false),
            subtitleLanguage = runCatching {
                preferences.getString("subtitleLanguage", "Auto")
            }.getOrDefault("Auto") ?: "Auto",
            hearingImpaired = runCatching {
                preferences.getBoolean("hearingImpaired", false)
            }.getOrDefault(false),
            subtitleSize = runCatching {
                preferences.getString("subtitleSize", "Normalny")
            }.getOrDefault("Normalny")?.let { if (it == "Normal") "Normalny" else it } ?: "Normalny",
            subtitleTextColor = runCatching {
                preferences.getString("subtitleTextColor", "Biały")
            }.getOrDefault("Biały") ?: "Biały",
            subtitleOutline = runCatching {
                preferences.getString("subtitleOutline", "Czarny kontur")
            }.getOrDefault("Czarny kontur") ?: "Czarny kontur",
            subtitleBackground = runCatching {
                preferences.getBoolean("subtitleBackground", true)
            }.getOrDefault(true),
            downloadSubtitles = runCatching {
                preferences.getBoolean("downloadSubtitles", true)
            }.getOrDefault(true),
            streamingMode = runCatching {
                preferences.getString("streamingMode", PREF_ASK)
            }.getOrDefault(PREF_ASK) ?: PREF_ASK,
            wifiOnlyStreaming = runCatching { preferences.getBoolean("wifiOnlyStreaming", false) }.getOrDefault(false),
            openServiceAppAutomatically = runCatching {
                preferences.getBoolean("openServiceAppAutomatically", true)
            }.getOrDefault(true),
            viewMode = runCatching {
                preferences.getString("viewMode", "Lista")
            }.getOrDefault("Lista") ?: "Lista",
            showPosters = runCatching {
                preferences.getBoolean("showPosters", true)
            }.getOrDefault(true),
            showDescriptions = runCatching {
                preferences.getBoolean("showDescriptions", true)
            }.getOrDefault(true),
            sorting = runCatching {
                preferences.getString("sorting", "Nazwa")
            }.getOrDefault("Nazwa") ?: "Nazwa",
            descending = runCatching {
                preferences.getBoolean("descending", false)
            }.getOrDefault(false),
            foldersFirst = runCatching {
                preferences.getBoolean("foldersFirst", true)
            }.getOrDefault(true),
            confirmDelete = runCatching {
                preferences.getBoolean("confirmDelete", true)
            }.getOrDefault(true),
            themeMode = runCatching {
                preferences.getString("themeMode", "Systemowy")
            }.getOrDefault("Systemowy") ?: "Systemowy",
            accentColor = runCatching {
                preferences.getString("accentColor", "Morski")
            }.getOrDefault("Morski") ?: "Morski",
            recommendationsEnabled = runCatching {
                preferences.getBoolean("recommendationsEnabled", true)
            }.getOrDefault(true),
            statisticsEnabled = runCatching {
                preferences.getBoolean("statisticsEnabled", true)
            }.getOrDefault(true)
        )
    } catch (_: Exception) {
        VideaSettings()
    }
}

fun zapiszUstawienia(
    preferences: SharedPreferences,
    settings: VideaSettings
) {
    preferences.edit {
        putString(
            "quality",
            settings.quality
        )
        putFloat(
            "playbackSpeed",
            settings.playbackSpeed
        )
        putBoolean(
            "autoNextEpisode",
            settings.autoNextEpisode
        )
        putBoolean(
            "autoSkipIntroOutro",
            settings.autoSkipIntroOutro
        )
        putBoolean(
            "rememberPosition",
            settings.rememberPosition
        )
        putBoolean("doubleTapSeek", settings.doubleTapSeek)
        putInt("seekIntervalSeconds", settings.seekIntervalSeconds.coerceIn(5, 60))
        putBoolean("autoHidePlayerControls", settings.autoHidePlayerControls)
        putInt("playerControlsHideSeconds", settings.playerControlsHideSeconds.coerceIn(5, 60))
        putBoolean("keepScreenOn", settings.keepScreenOn)
        putBoolean("pictureInPicture", settings.pictureInPicture)
        putBoolean("frameByFrame", settings.frameByFrame)
        putBoolean("pinchToZoom", settings.pinchToZoom)
        putString(
            "subtitleLanguage",
            settings.subtitleLanguage
        )
        putBoolean(
            "hearingImpaired",
            settings.hearingImpaired
        )
        putString(
            "subtitleSize",
            settings.subtitleSize
        )
        putString("subtitleTextColor", settings.subtitleTextColor)
        putString("subtitleOutline", settings.subtitleOutline)
        putBoolean(
            "subtitleBackground",
            settings.subtitleBackground
        )
        putBoolean(
            "downloadSubtitles",
            settings.downloadSubtitles
        )
        putString(
            "streamingMode",
            settings.streamingMode
        )
        putBoolean(
            "wifiOnlyStreaming",
            settings.wifiOnlyStreaming
        )
        putBoolean(
            "openServiceAppAutomatically",
            settings.openServiceAppAutomatically
        )
        putString(
            "viewMode",
            settings.viewMode
        )
        putBoolean(
            "showPosters",
            settings.showPosters
        )
        putBoolean(
            "showDescriptions",
            settings.showDescriptions
        )
        putString(
            "sorting",
            settings.sorting
        )
        putBoolean(
            "descending",
            settings.descending
        )
        putBoolean(
            "foldersFirst",
            settings.foldersFirst
        )
        putBoolean(
            "confirmDelete",
            settings.confirmDelete
        )
        putString(
            "themeMode",
            settings.themeMode
        )
        putString(
            "accentColor",
            settings.accentColor
        )
        putBoolean("recommendationsEnabled", settings.recommendationsEnabled)
        putBoolean("statisticsEnabled", settings.statisticsEnabled)
    }
}
/* ========================================================= */
/*                     SORTOWANIE                            */
/* ========================================================= */
// sortFolders is defined at file scope.
// sortFiles is defined at file scope.
/* ========================================================= */
/*                     FOLDERY – USUWANIE                    */
/* ========================================================= */

fun usunFolderRekurencyjnie(
    folderId: String,
    folders: MutableList<LibraryFolder>,
    files: MutableList<LibraryItem>
) {
    val childIds =
        folders
            .filter {
                it.parentId == folderId
            }
            .map {
                it.id
            }
    childIds.forEach { childId ->
        usunFolderRekurencyjnie(
            childId,
            folders,
            files
        )
    }
    files.removeAll {
        it.folderId == folderId
    }
    folders.removeAll {
        it.id == folderId
    }
}

fun przeniesZawartoscFolderuDoRodzica(
    folderId: String,
    parentId: String?,
    folders: MutableList<LibraryFolder>,
    files: MutableList<LibraryItem>
) {
    files.forEachIndexed { index, item ->
        if (
            item.folderId == folderId
        ) {
            files[index] =
                item.copy(
                    folderId = parentId
                )
        }
    }
    folders.forEachIndexed { index, folder ->
        if (
            folder.parentId == folderId
        ) {
            folders[index] =
                folder.copy(
                    parentId = parentId
                )
        }
    }
}
/* ========================================================= */
/*                      POMOCNICZE                           */
/* ========================================================= */

fun MutableList<LibraryItem>.replaceItem(
    id: String,
    transform: (LibraryItem) -> LibraryItem
) {
    val index =
        indexOfFirst {
            it.id == id
        }
    if (
        index >= 0
    ) {
        this[index] =
            transform(
                this[index]
            )
    }
}
// formatPosition is defined at file scope.
// detectFileMetadata is defined at file scope.
// formatBytes is defined at file scope.

data class UndoAction(
    val message: String,
    val onUndo: () -> Unit
)

fun buildVideaBackup(preferences: SharedPreferences): String {
    val root = JSONObject()
    root.put("format", "videa-backup")
    root.put("version", 1)
    root.put("createdAt", System.currentTimeMillis())
    val values = JSONObject()
    preferences.all.toSortedMap().forEach { (key, value) ->
        val entry = JSONObject()
        when (value) {
            is String -> {
                entry.put("type", "string")
                entry.put("value", value)
            }
            is Boolean -> {
                entry.put("type", "boolean")
                entry.put("value", value)
            }
            is Int -> {
                entry.put("type", "int")
                entry.put("value", value)
            }
            is Long -> {
                entry.put("type", "long")
                entry.put("value", value)
            }
            is Float -> {
                entry.put("type", "float")
                entry.put("value", value.toDouble())
            }
            is Set<*> -> {
                entry.put("type", "stringSet")
                val array = JSONArray()
                value.filterIsInstance<String>().sorted().forEach { array.put(it) }
                entry.put("value", array)
            }
            else -> return@forEach
        }
        values.put(key, entry)
    }
    root.put("preferences", values)
    return root.toString(2)
}

fun writeBackupToUri(
    context: Context,
    uri: Uri,
    preferences: SharedPreferences
): Boolean {
    return try {
        context.contentResolver.openOutputStream(uri, "wt")?.bufferedWriter()?.use {
            it.write(buildVideaBackup(preferences))
        } ?: return false
        true
    } catch (_: Exception) {
        false
    }
}

fun restoreVideaBackupText(
    backupText: String,
    preferences: SharedPreferences
): BackupImportResult {
    return try {
        val root = JSONObject(backupText)
        if (root.optString("format") != "videa-backup") {
            return BackupImportResult(false, "To nie jest plik backupu Videa.")
        }
        val version = root.optInt("version", -1)
        if (version != 1) {
            return BackupImportResult(false, "Nieobsługiwana wersja backupu: $version")
        }
        val values = root.optJSONObject("preferences")
            ?: return BackupImportResult(false, "Backup nie zawiera danych aplikacji.")
        data class PendingValue(val key: String, val type: String, val value: Any)
        val parsed = mutableListOf<PendingValue>()
        val keys = values.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val entry = values.optJSONObject(key)
                ?: return BackupImportResult(false, "Uszkodzony wpis backupu: $key")
            when (val type = entry.optString("type")) {
                "string" -> parsed += PendingValue(key, type, entry.optString("value"))
                "boolean" -> parsed += PendingValue(key, type, entry.optBoolean("value"))
                "int" -> parsed += PendingValue(key, type, entry.optInt("value"))
                "long" -> parsed += PendingValue(key, type, entry.optLong("value"))
                "float" -> parsed += PendingValue(key, type, entry.optDouble("value").toFloat())
                "stringSet" -> {
                    val array = entry.optJSONArray("value")
                        ?: return BackupImportResult(false, "Uszkodzony zestaw w backupie: $key")
                    val set = linkedSetOf<String>()
                    for (i in 0 until array.length()) set += array.optString(i)
                    parsed += PendingValue(key, type, set)
                }
                else -> return BackupImportResult(false, "Nieznany typ danych w backupie: $type")
            }
        }
        if (parsed.isEmpty()) {
            return BackupImportResult(false, "Backup nie zawiera żadnych ustawień ani danych do przywrócenia.")
        }
        val editor = preferences.edit().clear()
        parsed.forEach { pending ->
            when (pending.type) {
                "string" -> editor.putString(pending.key, pending.value as String)
                "boolean" -> editor.putBoolean(pending.key, pending.value as Boolean)
                "int" -> editor.putInt(pending.key, pending.value as Int)
                "long" -> editor.putLong(pending.key, pending.value as Long)
                "float" -> editor.putFloat(pending.key, pending.value as Float)
                "stringSet" -> {
                    @Suppress("UNCHECKED_CAST")
                    editor.putStringSet(pending.key, pending.value as Set<String>)
                }
            }
        }
        if (!editor.commit()) {
            BackupImportResult(false, "Android nie zapisał przywróconych danych.")
        } else {
            BackupImportResult(true, "Backup przywrócony.")
        }
    } catch (_: Exception) {
        BackupImportResult(false, "Nie udało się odczytać backupu. Plik może być uszkodzony.")
    }
}

fun writeLocalRecoveryBackup(
    context: Context,
    preferences: SharedPreferences
): Boolean {
    return try {
        File(context.filesDir, "videa-recovery-backup.json")
            .writeText(buildVideaBackup(preferences))
        true
    } catch (_: Exception) {
        false
    }
}

fun importBackupFromUri(
    context: Context,
    uri: Uri,
    preferences: SharedPreferences
): BackupImportResult {
    return try {
        val text = context.contentResolver.openInputStream(uri)
            ?.bufferedReader()
            ?.use { it.readText() }
            ?: return BackupImportResult(false, "Nie udało się otworzyć pliku backupu.")
        val root = JSONObject(text)
        if (root.optString("format") != "videa-backup" || root.optInt("version", -1) != 1) {
            return BackupImportResult(false, "Wybrany plik nie jest zgodnym backupem Videa.")
        }
        if (!writeLocalRecoveryBackup(context, preferences)) {
            return BackupImportResult(
                false,
                "Nie udało się utworzyć kopii ratunkowej. Import przerwano, a obecne dane nie zostały zmienione."
            )
        }
        restoreVideaBackupText(text, preferences)
    } catch (_: Exception) {
        BackupImportResult(false, "Nie udało się zaimportować backupu.")
    }
}

fun restoreLocalRecoveryBackup(
    context: Context,
    preferences: SharedPreferences
): BackupImportResult {
    val file = File(context.filesDir, "videa-recovery-backup.json")
    if (!file.exists()) {
        return BackupImportResult(false, "Brak lokalnej kopii ratunkowej.")
    }
    return try {
        restoreVideaBackupText(file.readText(), preferences)
    } catch (_: Exception) {
        BackupImportResult(false, "Lokalna kopia ratunkowa jest uszkodzona.")
    }
}

fun pobierzZainstalowaneAplikacje(
    context: Context
): List<InstalledApp> {
    val packageManager =
        context.packageManager
    val intent =
        Intent(
            Intent.ACTION_MAIN
        ).apply {
            addCategory(
                Intent.CATEGORY_LAUNCHER
            )
        }
    return try {
        packageManager
            .queryIntentActivities(
                intent,
                PackageManager.MATCH_DEFAULT_ONLY
            )
            .mapNotNull { resolveInfo ->
                val packageName =
                    resolveInfo
                        .activityInfo
                        .packageName
                if (
                    packageName ==
                    context.packageName
                ) {
                    return@mapNotNull null
                }
                val appInfo =
                    resolveInfo
                        .activityInfo
                        .applicationInfo
                val label =
                    packageManager
                        .getApplicationLabel(
                            appInfo
                        )
                        .toString()
                        .trim()
                if (label.isBlank()) {
                    null
                } else {
                    InstalledApp(
                        packageName =
                            packageName,
                        label = label
                    )
                }
            }
            .distinctBy {
                it.packageName
            }
            .sortedBy {
                it.label.lowercase()
            }
    } catch (_: Exception) {
        emptyList()
    }
}

fun domyslnyPakiet(
    source: String
): String {
    return when (source) {
        SOURCE_NETFLIX ->
            "com.netflix.mediaclient"
        SOURCE_WP_PILOT ->
            "pl.videostar"
        SOURCE_PRIME ->
            "com.amazon.avod.thirdpartyclient"
        SOURCE_DISNEY ->
            "com.disney.disneyplus"
        SOURCE_MAX ->
            "com.wbd.stream"
        SOURCE_YOUTUBE ->
            "com.google.android.youtube"
        SOURCE_POLSAT_BOX_GO ->
            "pl.cyfrowypolsat.cpgo"
        SOURCE_OTHER ->
            ""
        else ->
            ""
    }
}
/* ========================================================= */
/*                       NAPISY                              */
/* ========================================================= */

fun otworzUrlLubPokazBlad(
    context: Context,
    item: LibraryItem
) {
    val url =
        item.streamUrl
    if (
        !url.isNullOrBlank()
    ) {
        try {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    url.toUri()
                )
            )
            return
        } catch (_: Exception) {
        }
    }
    Toast.makeText(
        context,
        "Brak prawidłowego URL dla ${item.source}",
        Toast.LENGTH_LONG
    ).show()
}

fun buildFileCenterEntries(
    context: Context,
    files: List<LibraryItem  >
): List<FileCenterEntry> {
    val result = mutableListOf<FileCenterEntry  >()
    files.filter { it.source == SOURCE_LOCAL }.forEach { item ->
        if (item.isSeries) {
            seriesEpisodes(item).forEach { episode ->
                val uri = episode.url.orEmpty()
                result += FileCenterEntry(
                    itemId = item.id,
                    episodeId = episode.id,
                    title = item.name,
                    detail = "S${episode.season}E${episode.episode} • ${episode.title}",
                    uri = uri,
                    isAvailable = canReadLocalUri(context, uri)
                )
            }
        } else {
            result += FileCenterEntry(
                itemId = item.id,
                title = item.name,
                detail = listOfNotNull(
                    item.formatName,
                    item.resolutionFormatted,
                    item.fileSizeFormatted,
                    item.durationFormatted
                ).joinToString(" • ").ifBlank { "Plik lokalny" },
                uri = item.uri,
                isAvailable = canReadLocalUri(context, item.uri)
            )
        }
    }
    return result.sortedWith(
        compareBy<FileCenterEntry> { it.isAvailable }
            .thenBy { it.title.lowercase() }
            .thenBy { it.detail.lowercase() }
    )
}

fun parseVideaAccent(value: String): VideaAccent = when (value.trim().lowercase()) {
    "fioletowy", "purple" -> VideaAccent.Purple
    "zielony", "green" -> VideaAccent.Green
    "pomarańczowy", "pomaranczowy", "orange" -> VideaAccent.Orange
    "różowy", "rozowy", "pink" -> VideaAccent.Pink
    "czerwony", "red" -> VideaAccent.Red
    "morski", "teal" -> VideaAccent.Teal
    else -> VideaAccent.Blue
}


private fun Context.findVideaMainActivity(): MainActivity? {
    var current: Context = this
    while (current is android.content.ContextWrapper) {
        if (current is MainActivity) return current
        val next = current.baseContext
        if (next === current) break
        current = next
    }
    return current as? MainActivity
}

class VideaCastOptionsProvider : OptionsProvider {
    override fun getCastOptions(context: Context): CastOptions {
        return CastOptions.Builder()
            .setReceiverApplicationId(CastMediaControlIntent.DEFAULT_MEDIA_RECEIVER_APPLICATION_ID)
            .build()
    }

    override fun getAdditionalSessionProviders(context: Context): List<SessionProvider>? = null
}

private fun loadLibraryItemToCast(
    session: CastSession,
    item: LibraryItem,
    positionMs: Long
): Boolean {
    val mediaUrl = item.streamUrl?.takeIf { it.isNotBlank() } ?: item.uri
    val uri = runCatching { Uri.parse(mediaUrl) }.getOrNull() ?: return false
    if (uri.scheme !in listOf("http", "https") || uri.host.isNullOrBlank()) return false

    val extension = uri.lastPathSegment?.substringAfterLast('.', "")?.lowercase().orEmpty()
    val contentType = when (extension) {
        "mp4", "m4v", "mov" -> "video/mp4"
        "m3u8" -> "application/x-mpegURL"
        "mpd" -> "application/dash+xml"
        "webm" -> "video/webm"
        "mp3" -> "audio/mpeg"
        "m4a" -> "audio/mp4"
        "aac" -> "audio/aac"
        "wav" -> "audio/wav"
        "ogg", "oga" -> "audio/ogg"
        else -> return false
    }

    val remoteMediaClient = session.remoteMediaClient ?: return false
    val metadata = MediaMetadata(
        if (contentType.startsWith("audio/")) {
            MediaMetadata.MEDIA_TYPE_MUSIC_TRACK
        } else {
            MediaMetadata.MEDIA_TYPE_MOVIE
        }
    ).apply {
        putString(MediaMetadata.KEY_TITLE, item.name)
        putString(MediaMetadata.KEY_SUBTITLE, item.source)
        item.posterUri?.let { poster ->
            val posterUri = runCatching { Uri.parse(poster) }.getOrNull()
            if (posterUri != null && (posterUri.scheme == "http" || posterUri.scheme == "https")) {
                addImage(WebImage(posterUri))
            }
        }
    }

    val mediaInfo = MediaInfo.Builder(mediaUrl)
        .setStreamType(MediaInfo.STREAM_TYPE_BUFFERED)
        .setContentType(contentType)
        .setMetadata(metadata)
        .build()
    val request = MediaLoadRequestData.Builder()
        .setMediaInfo(mediaInfo)
        .setAutoplay(true)
        .setCurrentTime(positionMs.coerceAtLeast(0L))
        .build()

    remoteMediaClient.load(request)
    return true
}

class MainActivity : ComponentActivity() {
    private var pipPlaybackActive = false
    private var pipSourceRectHint: android.graphics.Rect? = null

    var isInPipMode by mutableStateOf(false)
        private set

    fun updatePipPlaybackState(
        isPlaying: Boolean,
        sourceView: android.view.View? = null
    ) {
        val enabled = isPlaying &&
                getSharedPreferences("videa_preferences", MODE_PRIVATE)
                    .getBoolean("pictureInPicture", true) &&
                android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O

        pipPlaybackActive = enabled
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.O) return

        val sourceRect = android.graphics.Rect()
        if (sourceView?.getGlobalVisibleRect(sourceRect) == true && !sourceRect.isEmpty) {
            pipSourceRectHint = android.graphics.Rect(sourceRect)
        }

        val paramsBuilder = PictureInPictureParams.Builder()
            .setAspectRatio(Rational(16, 9))

        pipSourceRectHint?.let { paramsBuilder.setSourceRectHint(android.graphics.Rect(it)) }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            paramsBuilder
                .setAutoEnterEnabled(enabled)
                .setSeamlessResizeEnabled(true)
        }

        runCatching { setPictureInPictureParams(paramsBuilder.build()) }
            .onFailure { error ->
                android.util.Log.w("VideaPiP", "Nie udało się zaktualizować parametrów PiP.", error)
            }
    }

    private var selectedFileUri by mutableStateOf<String?>(null)
    private var showOpenFileDialog by mutableStateOf(false)
    private val openFileLauncher =
        registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {
                }
                selectedFileUri = uri.toString()
                showOpenFileDialog = true
            }
        }
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (!pipPlaybackActive || android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.O) return

        // Android 12+ korzysta z setAutoEnterEnabled; starsze wersje wchodzą ręcznie.
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S) {
            runCatching { enterPictureInPictureMode() }
                .onFailure { error ->
                    android.util.Log.w("VideaPiP", "Nie udało się wejść w PiP po opuszczeniu aplikacji.", error)
                }
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: android.content.res.Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipMode = isInPictureInPictureMode
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val incomingUri = intent.data ?: return
        try {
            contentResolver.takePersistableUriPermission(
                incomingUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) {
        }
        selectedFileUri = incomingUri.toString()
        showOpenFileDialog = true
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching { CastContext.getSharedInstance(this) }
            .onFailure { error -> android.util.Log.w("VideaCast", "Nie udało się zainicjalizować Google Cast.", error) }
        val incomingUri = intent?.data
        if (incomingUri != null) {
            try {
                contentResolver.takePersistableUriPermission(
                    incomingUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            selectedFileUri = incomingUri.toString()
            showOpenFileDialog = true
        }
        setContent {
            VideaApp(
                openFile = {
                    openFileLauncher.launch(
                        arrayOf(
                            "video/*",
                            "audio/*"
                        )
                    )
                }
            )
        }
    }
    @Composable
    fun VideaApp(
        openFile: () -> Unit
    ) {
        val context = LocalContext.current
        val appCoroutineScope = rememberCoroutineScope()
        val preferences =
            remember {
                getSharedPreferences(
                    "videa_preferences",
                    MODE_PRIVATE
                )
            }
        val files =
            remember {
                mutableStateListOf<LibraryItem>().apply {
                    addAll(
                        wczytajPliki(preferences)
                    )
                }
            }
        val profiles = remember {
            mutableStateListOf<VideaProfile>().apply { addAll(wczytajProfile(preferences)) }
        }
        var activeProfileId by rememberSaveable { mutableStateOf(wczytajAktywnyProfilId(preferences, profiles)) }
        val folders =
            remember {
                mutableStateListOf<LibraryFolder>().apply {
                    addAll(
                        wczytajFoldery(preferences)
                    )
                }
            }
        val tags =
            remember {
                mutableStateListOf<VideaTag>().apply {
                    addAll(wczytajTagi(preferences))
                }
            }
        val selectedTagIds = remember { mutableStateListOf<String>() }
        var tagFilterMode by rememberSaveable { mutableStateOf("OR") }
        val collections = remember {
            mutableStateListOf<VideaCollection>().apply {
                addAll(wczytajKolekcje(preferences))
            }
        }
        var selectedCollectionId by rememberSaveable {
            mutableStateOf(
                preferences.getString("lastCollectionId", "")?.ifBlank { null }
            )
        }
        val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
        val homeSections = remember(isLandscape) {
            mutableStateListOf<HomeSectionConfig>().apply {
                addAll(wczytajHomeSections(preferences, isLandscape))
            }
        }
        val homeSearchSection = homeSections.firstOrNull { it.id == "search" }
        val homeContinueSection = homeSections.firstOrNull { it.id == "continue" }
        var currentFolderId by rememberSaveable {
            mutableStateOf(
                preferences.getString("lastFolderId", null)
            )
        }
        var selectedFilter by rememberSaveable {
            mutableStateOf(
                preferences.getString("lastFilter", "Wszystkie") ?: "Wszystkie"
            )
        }
        var searchQuery by rememberSaveable {
            mutableStateOf("")
        }
        var smartStackMode by rememberSaveable {
            mutableStateOf(preferences.getString("smart_stack_mode", "Kontynuuj") ?: "Kontynuuj")
        }
        val selectedItemIds = remember { mutableStateListOf<String>() }
        fun toggleSelection(id: String) {
            if (selectedItemIds.contains(id)) selectedItemIds.remove(id)
            else selectedItemIds.add(id)
        }
        fun clearSelection() = selectedItemIds.clear()
        var undoAction by remember {
            mutableStateOf<UndoAction?>(null)
        }
        fun updateCurrentFolder(id: String?) {
            currentFolderId = id
            preferences.edit {
                putString("lastFolderId", id ?: "")
            }
        }
        fun updateSelectedFilter(filterName: String) {
            selectedFilter = filterName
            preferences.edit {
                putString("lastFilter", filterName)
            }
        }
        fun updateSelectedCollection(collectionId: String?) {
            selectedCollectionId = collectionId
            preferences.edit {
                putString("lastCollectionId", collectionId ?: "")
            }
        }
        var showOpenFileWorkflowDialog by remember { mutableStateOf(false) }
        var showAddFilmWizardDialog by remember { mutableStateOf(false) }
        var pendingFilmUri by remember { mutableStateOf<String?>(null) }
        var pendingFilmMetadata by remember { mutableStateOf<DetectedMetadata?>(null) }
        var showAddSeriesWizardDialog by remember { mutableStateOf(false) }
        var showHistoryScreen by remember { mutableStateOf(false) }
        var showStatisticsScreen by remember { mutableStateOf(false) }
        var showRecommendationsScreen by remember { mutableStateOf(false) }
        var showFileCenterScreen by remember { mutableStateOf(false) }
        var showBackupsScreen by remember { mutableStateOf(false) }
        var fileCenterItem by remember { mutableStateOf<LibraryItem?>(null) }
        var pendingFileCenterRelink by remember { mutableStateOf<FileCenterEntry?>(null) }
        var showBulkMoveDialog by remember { mutableStateOf(false) }
        var showBulkTagDialog by remember { mutableStateOf(false) }
        var showBulkCollectionDialog by remember { mutableStateOf(false) }
        var showCollectionManager by remember { mutableStateOf(false) }
        var showHomeEditor by remember { mutableStateOf(false) }
        val historyList = remember(activeProfileId) {
            mutableStateListOf<HistoryEntry>().apply { addAll(wczytajHistorie(preferences, activeProfileId)) }
        }
        val addFilmPickerLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                try {
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) {}
                pendingFilmUri = uri.toString()
                pendingFilmMetadata = detectFileMetadata(context, uri)
                showAddFilmWizardDialog = true
            }
        }
        var showNewFolderDialog by remember {
            mutableStateOf(false)
        }
        var showStreamingDialog by remember {
            mutableStateOf(false)
        }
        var showOtherAppPicker by remember {
            mutableStateOf(false)
        }
        var selectedOtherApp by remember {
            mutableStateOf<InstalledApp?>(null)
        }
        var showSettings by remember { mutableStateOf(false) }

        var showTvModeScreen by remember { mutableStateOf(false) }

        var activeTvChannelId by rememberSaveable { mutableStateOf<String?>(null) }
        var showProfileManager by remember { mutableStateOf(false) }
        var showParentalControls by remember { mutableStateOf(false) }
        var showDiagnosticsDialog by remember { mutableStateOf(false) }
        var showDownloadsDialog by remember { mutableStateOf(false) }
        var pendingServiceUnlock by remember { mutableStateOf(false) }
        var pendingParentalAdminUnlock by remember { mutableStateOf(false) }
        var serviceShortcutsUnlocked by remember { mutableStateOf(false) }
        var blockServiceShortcuts by remember { mutableStateOf(preferences.getBoolean("parental_block_services", false)) }
        var pendingUnlockItem by remember { mutableStateOf<LibraryItem?>(null) }
        val unlockedParentalIds = remember { mutableStateListOf<String>() }
        val lockedParentalIds = remember {
            mutableStateListOf<String>().apply {
                runCatching {
                    val arr = JSONArray(preferences.getString("parental_locked_ids", "[]") ?: "[]")
                    for (i in 0 until arr.length()) arr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                }
            }
        }
        var selectedSeries by remember {
            mutableStateOf<LibraryItem?>(null)
        }
        var editEpisodesSeries by remember { mutableStateOf<LibraryItem?>(null) }
        var playerItem by remember {
            mutableStateOf<LibraryItem?>(null)
        }
        var renameItem by remember {
            mutableStateOf<LibraryItem?>(null)
        }
        var editMetadataItem by remember { mutableStateOf<LibraryItem?>(null) }
        var moveItem by remember {
            mutableStateOf<LibraryItem?>(null)
        }
        var renameFolder by remember {
            mutableStateOf<LibraryFolder?>(null)
        }
        var folderToDelete by remember {
            mutableStateOf<LibraryFolder?>(null)
        }
        var itemToDelete by remember {
            mutableStateOf<LibraryItem?>(null)
        }
        var streamingChoiceItem by remember {
            mutableStateOf<LibraryItem?>(null)
        }
        var itemForSubtitlePicker by remember {
            mutableStateOf<LibraryItem?>(null)
        }
        var settings by remember { mutableStateOf(wczytajUstawieniaProfiluZAutoStyle(preferences, activeProfileId)) }
        DisposableEffect(context, activeProfileId) {
            val inputManager = context.getSystemService(Context.INPUT_SERVICE) as? android.hardware.input.InputManager
            fun refreshStyleForCurrentDevice() {
                if (preferences.getBoolean("videa_auto_style_by_device", true)) {
                    settings = wczytajUstawieniaProfiluZAutoStyle(preferences, activeProfileId)
                }
            }
            val listener = object : android.hardware.input.InputManager.InputDeviceListener {
                override fun onInputDeviceAdded(deviceId: Int) = refreshStyleForCurrentDevice()
                override fun onInputDeviceRemoved(deviceId: Int) = refreshStyleForCurrentDevice()
                override fun onInputDeviceChanged(deviceId: Int) = refreshStyleForCurrentDevice()
            }
            inputManager?.registerInputDeviceListener(listener, android.os.Handler(android.os.Looper.getMainLooper()))
            onDispose { inputManager?.unregisterInputDeviceListener(listener) }
        }
        val darkTheme = when (settings.themeMode) {
            "Jasny" -> false
            "Ciemny" -> true
            else -> isSystemInDarkTheme()
        }
        val accent = parseVideaAccent(settings.accentColor)
        VideaTheme(
            darkTheme = darkTheme,
            accent = accent,
            backgroundStyle = preferences.getString("videa_style_background_style", "Jednolite tło") ?: "Jednolite tło",
            cornerRadiusDp = preferences.getInt("videa_style_card_radius", 18),
            typographyScale = preferences.getFloat("videa_style_typography_scale", 1f),
            remoteFocus = preferences.getString("videa_style_remote_focus", "Wyraźne obramowanie") ?: "Wyraźne obramowanie"
        ) {
            fun saveEverything() {
                zapiszPliki(
                    preferences,
                    files
                )
                zapiszFoldery(
                    preferences,
                    folders
                )
                zapiszTagi(
                    preferences,
                    tags
                )
                zapiszKolekcje(
                    preferences,
                    collections
                )
                zapiszHomeSections(
                    preferences,
                    homeSections,
                    isLandscape
                )
                zapiszUstawieniaProfilu(preferences, activeProfileId, settings)
                zapiszUstawienia(preferences, settings)
                writeLocalRecoveryBackup(context, preferences)
            }
            val fileCenterRelinkLauncher =
                rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocument()
                ) { uri ->
                    val entry = pendingFileCenterRelink
                    if (uri != null && entry != null) {
                        try {
                            context.contentResolver.takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        } catch (_: Exception) {}
                        val itemIndex = files.indexOfFirst { it.id == entry.itemId }
                        if (itemIndex >= 0) {
                            val oldItem = files[itemIndex]
                            if (entry.episodeId == null) {
                                val metadata = detectFileMetadata(context, uri)
                                files[itemIndex] = oldItem.copy(
                                    uri = uri.toString(),
                                    fileSizeFormatted = metadata.fileSizeFormatted,
                                    resolutionFormatted = metadata.resolutionFormatted,
                                    durationFormatted = metadata.durationFormatted,
                                    formatName = metadata.formatName
                                )
                            } else {
                                val updatedEpisodes = seriesEpisodes(oldItem).map { episode ->
                                    if (episode.id == entry.episodeId) episode.copy(url = uri.toString()) else episode
                                }
                                files[itemIndex] = normalizeSeriesItem(oldItem.copy(episodesData = updatedEpisodes))
                            }
                            saveEverything()
                            Toast.makeText(context, "Naprawiono odwołanie do pliku", Toast.LENGTH_SHORT).show()
                        }
                    }
                    pendingFileCenterRelink = null
                }
            val backupExportLauncher =
                rememberLauncherForActivityResult(
                    ActivityResultContracts.CreateDocument("application/json")
                ) { uri ->
                    if (uri != null) {
                        val ok = writeBackupToUri(context, uri, preferences)
                        Toast.makeText(
                            context,
                            if (ok) "Backup Videa zapisany" else "Nie udało się zapisać backupu",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            val backupImportLauncher =
                rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocument()
                ) { uri ->
                    if (uri != null) {
                        val result = importBackupFromUri(context, uri, preferences)
                        if (result.success) {
                            Toast.makeText(context, "Backup przywrócony. Videa uruchamia dane ponownie.", Toast.LENGTH_LONG).show()
                            (context as? ComponentActivity)?.recreate()
                        } else {
                            Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            val itemSubtitlePickerLauncher =
                rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocument()
                ) { uri ->
                    val targetItem = itemForSubtitlePicker
                    if (uri != null && targetItem != null) {
                        val savedPath =
                            zapiszNapisyZUri(context, targetItem.id, uri)
                        if (savedPath != null) {
                            files.replaceItem(targetItem.id) { old ->
                                old.copy(localSubtitlePath = savedPath)
                            }
                            saveEverything()
                            Toast.makeText(
                                context,
                                "Dodano napisy dla ${targetItem.name}",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                context,
                                "Nie udało się wczytać pliku napisów",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    itemForSubtitlePicker = null
                }
            if (playerItem != null) {
                LocalPlayerScreen(
                    item = playerItem!!,
                    settings = settings,
                    preferences = preferences,
                    allFiles = files,
                    profileId = activeProfileId,
                    onHistoryUpdate = { entry ->
                        upsertHistorie(historyList, entry)
                        zapiszHistorie(preferences, historyList, activeProfileId)
                    },
                    onSettingsChange = { updatedSettings ->
                        settings = updatedSettings
                        saveEverything()
                    },
                    tvModeActive = activeTvChannelId != null,
                    tvStartAtRandomPosition = activeTvChannelId != null &&
                            preferences.getBoolean("videa_tv_random_start", false),
                    tvChannels = wczytajTvChannels(preferences),
                    onChangeTvChannel = { channel ->
                        val candidates = tvItemsForChannel(channel, files)
                        if (candidates.isEmpty()) {
                            Toast.makeText(context, "Ten kanał nie ma dostępnych lokalnych filmów.", Toast.LENGTH_LONG).show()
                        } else {
                            activeTvChannelId = channel.id
                            playerItem = candidates.random()
                        }
                    },
                    onPlaybackEnded = {
                        val channel = activeTvChannelId?.let { id ->
                            wczytajTvChannels(preferences).firstOrNull { it.id == id }
                        }
                        val candidates = channel?.let { tvItemsForChannel(it, files) }.orEmpty()
                        val nextCandidates = candidates.filterNot { it.id == playerItem?.id }.ifEmpty { candidates }
                        if (nextCandidates.isNotEmpty()) {
                            playerItem = nextCandidates.random()
                        } else {
                            playerItem = null
                            activeTvChannelId = null
                            Toast.makeText(context, "Kanał TV nie ma już dostępnych materiałów.", Toast.LENGTH_LONG).show()
                        }
                    },
                    onBack = {
                        if (activeTvChannelId != null) {
                            playerItem = null
                            activeTvChannelId = null
                            showTvModeScreen = true
                        } else {
                            playerItem = null
                        }
                    },
                    onPlayNext = { nextItem ->
                        val parentSeriesId = nextItem.id.substringBefore("_s", missingDelimiterValue = nextItem.id)
                        val idx = files.indexOfFirst {
                            it.id == nextItem.id || (it.isSeries && it.id == parentSeriesId)
                        }
                        if (idx >= 0) {
                            val oldItem = files[idx]
                            files[idx] = if (oldItem.isSeries) {
                                oldItem.copy(lastWatchedTimestamp = System.currentTimeMillis(), lastWatchedEpisodeId = nextItem.id)
                            } else {
                                oldItem.copy(lastWatchedTimestamp = System.currentTimeMillis())
                            }
                            saveEverything()
                            if (selectedSeries?.id == parentSeriesId && files[idx].isSeries) selectedSeries = files[idx]
                        }
                        playerItem = nextItem
                    }
                )
            } else if (showBackupsScreen) {
                BackupScreen(
                    onExportBackup = { saveEverything(); backupExportLauncher.launch("Videa-backup.json") },
                    onImportBackup = { backupImportLauncher.launch(arrayOf("application/json", "text/json", "text/plain")) },
                    onRestoreRecovery = {
                        val result = restoreLocalRecoveryBackup(context, preferences)
                        if (result.success) {
                            Toast.makeText(context, "Przywrócono lokalną kopię ratunkową", Toast.LENGTH_LONG).show()
                            (context as? ComponentActivity)?.recreate()
                        } else Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
                    },
                    onBack = { showBackupsScreen = false }
                )
            } else if (showFileCenterScreen) {
                FileCenterScreen(
                    files = files,
                    onRelink = { entry ->
                        pendingFileCenterRelink = entry
                        fileCenterRelinkLauncher.launch(arrayOf("video/*", "audio/*"))
                    },
                    onRemoveBroken = { entry ->
                        val itemIndex = files.indexOfFirst { it.id == entry.itemId }
                        if (itemIndex >= 0) {
                            val item = files[itemIndex]
                            if (entry.episodeId == null) {
                                files.removeAt(itemIndex)
                            } else {
                                val updatedEpisodes = seriesEpisodes(item).filterNot { episode ->
                                    episode.id == entry.episodeId
                                }
                                files[itemIndex] = normalizeSeriesItem(item.copy(episodesData = updatedEpisodes))
                            }
                            saveEverything()
                        }
                    },
                    onOpenBackups = { showBackupsScreen = true },
                    onRefreshMetadata = {
                        val candidates = files.filter { item ->
                            item.source == SOURCE_LOCAL && !item.isSeries && item.uri.isNotBlank() &&
                                    (
                                            item.description.isNullOrBlank() ||
                                                    item.posterUri.isNullOrBlank() ||
                                                    item.fileSizeFormatted.isNullOrBlank() ||
                                                    item.resolutionFormatted.isNullOrBlank() ||
                                                    item.durationFormatted.isNullOrBlank() ||
                                                    item.formatName.isNullOrBlank()
                                            )
                        }
                        if (candidates.isEmpty()) {
                            Toast.makeText(context, "Brak lokalnych plików z brakującymi metadanymi.", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Skanuję ${candidates.size} lokalnych plików…", Toast.LENGTH_SHORT).show()
                            appCoroutineScope.launch {
                                val scanned = withContext(Dispatchers.IO) {
                                    candidates.mapNotNull { candidate ->
                                        val mediaUri = runCatching { Uri.parse(candidate.uri) }.getOrNull()
                                            ?: return@mapNotNull null
                                        candidate.id to detectFileMetadata(context, mediaUri)
                                    }
                                }
                                var updatedCount = 0
                                scanned.forEach { (itemId, metadata) ->
                                    val index = files.indexOfFirst { it.id == itemId }
                                    if (index >= 0) {
                                        val oldItem = files[index]
                                        val updatedItem = oldItem.copy(
                                            description = oldItem.description?.takeIf { it.isNotBlank() } ?: metadata.description,
                                            posterUri = oldItem.posterUri?.takeIf { it.isNotBlank() } ?: metadata.posterUri,
                                            fileSizeFormatted = oldItem.fileSizeFormatted?.takeIf { it.isNotBlank() } ?: metadata.fileSizeFormatted,
                                            resolutionFormatted = oldItem.resolutionFormatted?.takeIf { it.isNotBlank() } ?: metadata.resolutionFormatted,
                                            durationFormatted = oldItem.durationFormatted?.takeIf { it.isNotBlank() } ?: metadata.durationFormatted,
                                            formatName = oldItem.formatName?.takeIf { it.isNotBlank() } ?: metadata.formatName
                                        ).withAutomaticTags(tags)
                                        if (updatedItem != oldItem) {
                                            files[index] = updatedItem
                                            updatedCount++
                                        }
                                    }
                                }
                                saveEverything()
                                Toast.makeText(
                                    context,
                                    if (updatedCount > 0) "Uzupełniono metadane dla $updatedCount plików."
                                    else "Skanowanie zakończone. Nie znaleziono nowych danych.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    },
                    onBack = { showFileCenterScreen = false }
                )
            } else if (showHistoryScreen) {
                HistoryScreen(
                    history = historyList,
                    onPlayEntry = { entry ->
                        val directTarget = files.firstOrNull { it.id == entry.itemId }
                        val episodeMatch = Regex("^(.+)_s(\\d+)e(\\d+)$").matchEntire(entry.itemId)
                        val episodeTarget = if (directTarget == null && episodeMatch != null) {
                            val seriesId = episodeMatch.groupValues[1]
                            val seasonNumber = episodeMatch.groupValues[2].toIntOrNull()
                            val episodeNumber = episodeMatch.groupValues[3].toIntOrNull()
                            val series = files.firstOrNull { it.id == seriesId && it.isSeries }
                            val episode = if (series != null && seasonNumber != null && episodeNumber != null) {
                                seriesEpisodes(series).firstOrNull { it.season == seasonNumber && it.episode == episodeNumber }
                            } else null
                            if (series != null && episode != null) createEpisodeItem(series, episode) else null
                        } else null
                        val target = directTarget ?: episodeTarget
                        if (target != null) {
                            playerItem = target
                            showHistoryScreen = false
                        } else {
                            Toast.makeText(context, "Nie znaleziono już tego filmu lub odcinka w bibliotece.", Toast.LENGTH_LONG).show()
                        }
                    },
                    onDeleteEntry = { entry ->
                        historyList.remove(entry)
                        zapiszHistorie(preferences, historyList, activeProfileId)
                    },
                    onClearAll = {
                        historyList.clear()
                        zapiszHistorie(preferences, historyList, activeProfileId)
                    },
                    onBack = { showHistoryScreen = false }
                )
            } else if (showStatisticsScreen && settings.statisticsEnabled) {
                StatisticsScreen(files = files, history = historyList, onBack = { showStatisticsScreen = false })
            } else if (showRecommendationsScreen && settings.recommendationsEnabled) {
                RecommendationsScreen(
                    files = files,
                    history = historyList,
                    tags = tags,
                    collections = collections,
                    preferences = preferences,
                    onPlay = { item ->
                        showRecommendationsScreen = false
                        val parentalId = if (item.season != null && item.episode != null) item.id.substringBefore("_s", missingDelimiterValue = item.id) else item.id
                        if (lockedParentalIds.contains(parentalId) && !unlockedParentalIds.contains(parentalId)) {
                            pendingUnlockItem = item
                        } else if (item.isSeries) {
                            selectedSeries = item
                        } else if (item.source == SOURCE_LOCAL) {
                            playerItem = item
                        } else if (settings.streamingMode == PREF_ASK && settings.openServiceAppAutomatically) {
                            streamingChoiceItem = item
                        } else {
                            uruchomStreaming(context, item, settings)?.let { playerItem = it }
                        }
                    },
                    onBack = { showRecommendationsScreen = false }
                )
            } else if (selectedSeries != null) {
                SeriesPage(
                    series = selectedSeries!!,
                    onEditEpisodes = { editEpisodesSeries = selectedSeries },
                    onBack = {
                        selectedSeries = null
                    },
                    onEpisodeClick = { episode ->
                        val parentSeries = selectedSeries!!
                        val episodeItem = createEpisodeItem(parentSeries, episode)
                        if (lockedParentalIds.contains(parentSeries.id) && !unlockedParentalIds.contains(parentSeries.id)) {
                            pendingUnlockItem = episodeItem
                        } else {
                            val parentIndex = files.indexOfFirst { it.id == parentSeries.id }
                            if (parentIndex >= 0) {
                                files[parentIndex] = files[parentIndex].copy(
                                    lastWatchedTimestamp = System.currentTimeMillis(),
                                    lastWatchedEpisodeId = episodeItem.id
                                )
                                saveEverything()
                                selectedSeries = files[parentIndex]
                            }
                            if (
                                episodeItem.source ==
                                SOURCE_LOCAL
                            ) {
                                playerItem = episodeItem
                            } else if (
                                settings.streamingMode ==
                                PREF_ASK &&
                                settings.openServiceAppAutomatically
                            ) {
                                streamingChoiceItem =
                                    episodeItem
                            } else {
                                val streamingPlayerItem =
                                    uruchomStreaming(
                                        context,
                                        episodeItem,
                                        settings
                                    )
                                if (streamingPlayerItem != null) {
                                    playerItem =
                                        streamingPlayerItem
                                }
                            }
                        }
                    }
                )
                if (streamingChoiceItem != null) {
                    StreamingChoiceDialog(
                        item = streamingChoiceItem!!,
                        onDismiss = {
                            streamingChoiceItem = null
                        },
                        onDownload = {
                            val target = streamingChoiceItem!!
                            val queued = enqueueDirectMediaDownload(context, target)
                            Toast.makeText(context, if (queued) "Dodano plik do pobierania" else "Nie można pobrać tego adresu jako pojedynczego pliku (np. HLS)", Toast.LENGTH_LONG).show()
                            streamingChoiceItem = null
                        },
                        onUrl = {
                            val streamingPlayerItem =
                                uruchomStreaming(
                                    context,
                                    streamingChoiceItem!!,
                                    settings.copy(
                                        streamingMode = PREF_ONLINE
                                    )
                                )
                            if (streamingPlayerItem != null) {
                                playerItem =
                                    streamingPlayerItem
                            }
                            streamingChoiceItem = null
                        },
                        onApp = {
                            if (
                                !otworzAplikacjeStreamingowa(
                                    context,
                                    streamingChoiceItem!!.appPackage
                                )
                            ) {
                                val streamingPlayerItem =
                                    uruchomStreaming(
                                        context,
                                        streamingChoiceItem!!,
                                        settings.copy(
                                            streamingMode = PREF_ONLINE
                                        )
                                    )
                                if (streamingPlayerItem != null) {
                                    playerItem =
                                        streamingPlayerItem
                                }
                            }
                            streamingChoiceItem = null
                        }
                    )
                }
            } else if (showTvModeScreen) {
                TvModeScreen(
                    preferences = preferences,
                    files = files,
                    folders = folders,
                    onBack = { showTvModeScreen = false },
                    onPlayChannel = { channel ->
                        val candidates = tvItemsForChannel(channel, files)
                        if (candidates.isEmpty()) {
                            Toast.makeText(context, "Ten kanał nie ma dostępnych lokalnych filmów.", Toast.LENGTH_LONG).show()
                        } else {
                            activeTvChannelId = channel.id
                            playerItem = candidates.random()
                            showTvModeScreen = false
                        }
                    }
                )
            } else if (showSettings) {
                SettingsScreen(
                    settings = settings,
                    preferences = preferences,
                    libraryItems = files.toList(),

                    onSettingsChange = {
                        settings = it
                        saveEverything()
                    },
                    onCleanFileIdentifiers = { cleanedItems ->
                        cleanedItems.forEach { cleaned ->
                            val index = files.indexOfFirst { it.id == cleaned.id }
                            if (index >= 0 && files[index].name != cleaned.name) files[index] = cleaned
                        }
                        saveEverything()
                    },
                    onOpenTvMode = {
                        showSettings = false
                        showTvModeScreen = true
                    },
                    onBack = {
                        showSettings = false
                    }
                )
            } else {
                BackHandler(
                    enabled = currentFolderId != null
                ) {
                    updateCurrentFolder(
                        folders.firstOrNull { it.id == currentFolderId }?.parentId
                    )
                }
                val currentFolders = folders
                    .filter { it.parentId == currentFolderId }
                    .let { sortFolders(it, settings) }
                val duplicateLibraryItemIds = remember(files.toList()) {
                    findLikelyDuplicateItemIds(files.toList())
                }
                val currentFiles = remember(files.toList(), duplicateLibraryItemIds, currentFolderId, selectedFilter, selectedCollectionId, searchQuery, selectedTagIds.toList(), tagFilterMode, historyList.toList(), settings) {
                    files
                        .filter { item ->
                            val inFolder = item.folderId == currentFolderId
                            val matchesCollection =
                                selectedCollectionId == null ||
                                        item.collectionIds.contains(selectedCollectionId)
                            val matchesTags = if (selectedTagIds.isEmpty()) {
                                true
                            } else if (tagFilterMode == "AND") {
                                selectedTagIds.all { tagId -> item.tagIds.contains(tagId) }
                            } else {
                                selectedTagIds.any { tagId -> item.tagIds.contains(tagId) }
                            }
                            val watchCount = historyList.count { it.itemId == item.id }
                            val missingMetadata = item.description.isNullOrBlank() ||
                                    item.posterUri.isNullOrBlank() ||
                                    item.durationFormatted.isNullOrBlank() ||
                                    item.resolutionFormatted.isNullOrBlank() ||
                                    item.formatName.isNullOrBlank()
                            val matchesCategory = when (selectedFilter) {
                                "Filmy" -> !item.isSeries
                                "Seriale" -> item.isSeries
                                "Ulubione" -> item.isFavorite
                                "Ostatnio dodane" -> true
                                "Ostatnio oglądane" -> item.lastWatchedTimestamp > 0L
                                "Najczęściej oglądane" -> watchCount > 0
                                "Pobrane / Offline" -> !item.localSubtitlePath.isNullOrBlank() || item.source == SOURCE_LOCAL
                                "Duplikaty" -> duplicateLibraryItemIds.contains(item.id)
                                "Brak metadanych" -> missingMetadata
                                "Bez plakatu" -> item.posterUri.isNullOrBlank()
                                "Nieukończone" -> historyList.firstOrNull { it.itemId == item.id }?.let { entry ->
                                    entry.positionMs > 0L && (entry.durationMs <= 0L || entry.positionMs < entry.durationMs - 20_000L)
                                } == true
                                else -> true
                            }
                            val matchesQuery = if (searchQuery.isBlank()) {
                                true
                            } else {
                                val q = searchQuery.trim().lowercase()
                                item.name.lowercase().contains(q) ||
                                        item.source.lowercase().contains(q) ||
                                        item.episodeTitles.any { it.lowercase().contains(q) } ||
                                        item.tagIds.any { tagId ->
                                            tags.firstOrNull { it.id == tagId }?.name?.lowercase()?.contains(q) == true
                                        } ||
                                        item.collectionIds.any { collectionId ->
                                            collections.firstOrNull { it.id == collectionId }?.name?.lowercase()?.contains(q) == true
                                        } ||
                                        (item.streamUrl?.lowercase()?.contains(q) == true) ||
                                        (item.appPackage?.lowercase()?.contains(q) == true)
                            }
                            inFolder && matchesCategory && matchesCollection && matchesTags && matchesQuery
                        }
                        .let { list ->
                            when (selectedFilter) {
                                "Ostatnio dodane" -> list.sortedByDescending { it.addedTimestamp }
                                "Ostatnio oglądane" -> list.sortedByDescending { it.lastWatchedTimestamp }
                                "Najczęściej oglądane" -> list.sortedByDescending { item ->
                                    historyList.count { it.itemId == item.id }
                                }
                                else -> sortFiles(list, settings)
                            }
                        }
                }
                val onPlayItem: (LibraryItem) -> Unit = { item ->
                    val parentalId = if (item.season != null && item.episode != null) item.id.substringBefore("_s", missingDelimiterValue = item.id) else item.id
                    if (lockedParentalIds.contains(parentalId) && !unlockedParentalIds.contains(parentalId)) {
                        pendingUnlockItem = item
                    } else {
                        val parentSeriesId = if (item.season != null && item.episode != null) {
                            item.id.substringBefore("_s", missingDelimiterValue = "")
                        } else ""
                        val parentIndex = if (parentSeriesId.isNotBlank()) {
                            files.indexOfFirst { it.id == parentSeriesId && it.isSeries }
                        } else -1
                        if (parentIndex >= 0) {
                            files[parentIndex] = files[parentIndex].copy(
                                lastWatchedTimestamp = System.currentTimeMillis(),
                                lastWatchedEpisodeId = item.id
                            )
                            saveEverything()
                            if (selectedSeries?.id == parentSeriesId) selectedSeries = files[parentIndex]
                        } else {
                            val idx = files.indexOfFirst { it.id == item.id }
                            if (idx >= 0) {
                                files[idx] = files[idx].copy(lastWatchedTimestamp = System.currentTimeMillis())
                                saveEverything()
                            }
                        }
                        if (item.isSeries) {
                            selectedSeries = item
                        } else if (item.source == SOURCE_LOCAL) {
                            playerItem = item
                        } else if (settings.streamingMode == PREF_ASK && settings.openServiceAppAutomatically) {
                            streamingChoiceItem = item
                        } else {
                            val streamingPlayerItem = uruchomStreaming(context, item, settings)
                            if (streamingPlayerItem != null) {
                                playerItem = streamingPlayerItem
                            }
                        }
                    }
                }
                val onDeleteItem: (LibraryItem) -> Unit = { item ->
                    val index = files.indexOfFirst { it.id == item.id }
                    if (index >= 0) {
                        files.removeAt(index)
                        saveEverything()
                        undoAction = UndoAction(
                            message = "Usunięto „${item.name}”",
                            onUndo = {
                                files.add(index.coerceIn(0, files.size), item)
                                saveEverything()
                            }
                        )
                    }
                }
                val onToggleFavoriteItem: (LibraryItem) -> Unit = { item ->
                    val oldFav = item.isFavorite
                    val newFav = !oldFav
                    files.replaceItem(item.id) { old -> old.copy(isFavorite = newFav) }
                    saveEverything()
                    undoAction = UndoAction(
                        message = if (newFav) "Dodano „${item.name}” do ulubionych" else "Usunięto „${item.name}” z ulubionych",
                        onUndo = {
                            files.replaceItem(item.id) { old -> old.copy(isFavorite = oldFav) }
                            saveEverything()
                        }
                    )
                }
                Scaffold(
                    topBar = {
                        Column {
                            TopAppBar(
                                title = {
                                    if (selectedItemIds.isNotEmpty()) {
                                        Text("Zaznaczono: ${selectedItemIds.size}")
                                    } else {
                                        Text("Videa")
                                    }
                                },
                                navigationIcon = {
                                    if (selectedItemIds.isNotEmpty()) {
                                        TextButton(onClick = { clearSelection() }) {
                                            Text("✕")
                                        }
                                    }
                                }
                            )
                            if (
                                preferences.getString("videa_navigation_position", "Góra") != "Lewa strona" &&
                                preferences.getString("videa_style_navigation_style", "Klasyczna") != "Boczna biblioteka"
                            ) LazyRow(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                item {
                                    TextButton(onClick = { showTvModeScreen = true }) {
                                        Text("TV")
                                    }
                                }
                                item {
                                    TextButton(onClick = { showSettings = true }) {
                                        Text("Ustawienia")
                                    }
                                }

                                item {
                                    TextButton(onClick = { showHistoryScreen = true }) {
                                        Text("Historia")
                                    }
                                }
                                item {
                                    TextButton(onClick = { showStatisticsScreen = true }) {
                                        Text("Statystyki")
                                    }
                                }
                                item {
                                    TextButton(onClick = { showRecommendationsScreen = true }) {
                                        Text("Polecane")
                                    }
                                }
                                item {
                                    TextButton(onClick = { showFileCenterScreen = true }) {
                                        Text("Centrum plików")
                                    }
                                }
                                item {
                                    TextButton(onClick = { showHomeEditor = true }) {
                                        Text("Edytor ekranu")
                                    }
                                }
                                item {
                                    TextButton(onClick = { showProfileManager = true }) {
                                        Text("Profile")
                                    }
                                }
                                item {
                                    TextButton(onClick = {
                                        if ((preferences.getString("parental_pin_hash", "") ?: "").isBlank()) {
                                            showParentalControls = true
                                        } else {
                                            pendingParentalAdminUnlock = true
                                        }
                                    }) { Text("Kontrola rodzicielska") }
                                }
                                item { TextButton(onClick = { showDiagnosticsDialog = true }) { Text("Diagnostyka") } }
                                item { TextButton(onClick = { showDownloadsDialog = true }) { Text("Pobrane") } }
                                item {
                                    TextButton(onClick = { showHomeEditor = false; showFileCenterScreen = false; showRecommendationsScreen = false; showStatisticsScreen = false; showHistoryScreen = false; showSettings = false }) {
                                        Text("Główna")
                                    }
                                }
                            }
                        }
                    }
                ) { padding ->
                    Row(modifier = Modifier.fillMaxSize().padding(padding)) {
                        if (
                            preferences.getString("videa_navigation_position", "Góra") == "Lewa strona" ||
                            preferences.getString("videa_style_navigation_style", "Klasyczna") == "Boczna biblioteka"
                        ) {
                            Column(
                                modifier = Modifier.width(88.dp).fillMaxHeight().verticalScroll(rememberScrollState()).padding(vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                TextButton(onClick = { showTvModeScreen = true }) { Text("TV") }
                                TextButton(onClick = { showSettings = true }) { Text("Ustaw.") }

                                TextButton(onClick = { showHistoryScreen = true }) { Text("Historia") }
                                TextButton(onClick = { showStatisticsScreen = true }) { Text("Stat.") }
                                TextButton(onClick = { showRecommendationsScreen = true }) { Text("Polec.") }
                                TextButton(onClick = { showFileCenterScreen = true }) { Text("Pliki") }
                                TextButton(onClick = { showHomeEditor = true }) { Text("Edytor") }
                                TextButton(onClick = { showProfileManager = true }) { Text("Profile") }
                                TextButton(onClick = {
                                    if ((preferences.getString("parental_pin_hash", "") ?: "").isBlank()) showParentalControls = true
                                    else pendingParentalAdminUnlock = true
                                }) { Text("Rodz.") }
                                TextButton(onClick = { showDiagnosticsDialog = true }) { Text("Diag.") }
                                TextButton(onClick = { showDownloadsDialog = true }) { Text("Pobrane") }
                                TextButton(onClick = {
                                    showHomeEditor = false; showFileCenterScreen = false; showRecommendationsScreen = false
                                    showStatisticsScreen = false; showHistoryScreen = false; showSettings = false
                                }) { Text("Główna") }
                            }
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .padding(12.dp)
                                .then(
                                    if (isLandscape) Modifier.verticalScroll(rememberScrollState()) else Modifier
                                )
                        ) {
                            val activeHeroItem = files.firstOrNull { !it.isSeries && it.source == SOURCE_LOCAL }
                            if (preferences.getBoolean("videa_style_show_hero", false) && activeHeroItem != null && !showSettings) {
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                    colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("POLECANE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                            Text(activeHeroItem.name, style = MaterialTheme.typography.titleLarge, maxLines = 2)
                                            Text("Kontynuuj odkrywanie swojej biblioteki", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Button(onClick = { onPlayItem(activeHeroItem) }) { Text("Odtwórz") }
                                    }
                                }
                            }
                            undoAction?.let { action ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                    colors = androidx.compose.material3.CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            action.message,
                                            modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        TextButton(
                                            onClick = {
                                                action.onUndo()
                                                undoAction = null
                                            }
                                        ) {
                                            Text("Cofnij")
                                        }
                                        TextButton(onClick = { undoAction = null }) {
                                            Text("✕")
                                        }
                                    }
                                }
                            }
                            val renderLibrarySection: @Composable (HomeSectionConfig, Boolean) -> Unit = { section, insideStack ->
                                val sectionModifier = if (insideStack) Modifier.fillMaxWidth() else Modifier.homeSectionLayout(section)
                                val libraryGridState = rememberLazyGridState()
                                LaunchedEffect(section.x, section.y, section.visible, currentFolderId, settings.viewMode, currentFiles.size, currentFolders.size) {
                                    libraryGridState.scrollToItem(0)
                                }
                                Column(
                                    modifier = sectionModifier,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (currentFolderId != null) {
                                        TextButton(
                                            onClick = {
                                                updateCurrentFolder(
                                                    folders.firstOrNull { it.id == currentFolderId }?.parentId
                                                )
                                            }
                                        ) {
                                            Text("← Wróć")
                                        }
                                    }
                                    if (homeSections.firstOrNull { it.id == "library" }?.visible != false) {
                                        if (isLandscape && settings.viewMode != "Siatka") {
                                            LandscapeLibraryContent(
                                                currentFolders = currentFolders,
                                                currentFiles = currentFiles,
                                                settings = settings,
                                                selectedItemIds = selectedItemIds,
                                                updateCurrentFolder = ::updateCurrentFolder,
                                                toggleSelection = ::toggleSelection,
                                                onPlayItem = onPlayItem,
                                                setFileCenterItem = { fileCenterItem = it },
                                                setEditMetadataItem = { editMetadataItem = it },
                                                setRenameItem = { renameItem = it },
                                                setMoveItem = { moveItem = it },
                                                setFolderToDelete = { folderToDelete = it },
                                                setRenameFolder = { renameFolder = it },
                                                onDeleteItem = onDeleteItem,
                                                onDownloadSubtitle = { item ->
                                                    pobierzNapisy(context, item) { path ->
                                                        files.replaceItem(item.id) { old -> old.copy(localSubtitlePath = path) }
                                                        saveEverything()
                                                    }
                                                },
                                                onAddLocalSubtitle = { item ->
                                                    itemForSubtitlePicker = item
                                                    itemSubtitlePickerLauncher.launch(arrayOf("*/*", "text/*", "application/x-subrip", "application/vtt"))
                                                },
                                                onRemoveSubtitle = { item ->
                                                    files.replaceItem(item.id) { old -> old.copy(localSubtitlePath = null) }
                                                    saveEverything()
                                                    Toast.makeText(context, "Usunięto napisy", Toast.LENGTH_SHORT).show()
                                                },
                                                onToggleFavorite = onToggleFavoriteItem
                                            )
                                        }
                                        if (settings.viewMode == "Siatka") {
                                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                                val gridColumnCount = when {
                                                    maxWidth >= 900.dp -> 4
                                                    maxWidth >= 600.dp -> 3
                                                    else -> 2
                                                }
                                                LazyVerticalGrid(
                                                    state = libraryGridState,
                                                    columns = GridCells.Fixed(gridColumnCount),
                                                    contentPadding = PaddingValues(top = 0.dp, bottom = 8.dp),
                                                    modifier = Modifier.fillMaxWidth().heightIn(min = 280.dp, max = 520.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    if (settings.foldersFirst) {
                                                        items(
                                                            items = currentFolders,
                                                            key = { it.id }
                                                        ) { folder ->
                                                            FolderCardGrid(
                                                                folder = folder,
                                                                onClick = { updateCurrentFolder(folder.id) },
                                                                onRename = { renameFolder = folder },
                                                                onDelete = { folderToDelete = folder }
                                                            )
                                                        }
                                                        items(
                                                            items = currentFiles,
                                                            key = { it.id }
                                                        ) { item ->
                                                            FileCardGrid(
                                                                item = item,
                                                                settings = settings,
                                                                onClick = {
                                                                    if (selectedItemIds.isNotEmpty()) {
                                                                        toggleSelection(item.id)
                                                                    } else {
                                                                        onPlayItem(item)
                                                                    }
                                                                },
                                                                onLongClick = { toggleSelection(item.id) },
                                                                onDoubleClick = { fileCenterItem = item },
                                                                onEditMetadata = { editMetadataItem = item },
                                                                isSelected = selectedItemIds.contains(item.id),
                                                                onDelete = { onDeleteItem(item) },
                                                                onRename = { renameItem = item },
                                                                onMove = { moveItem = item },
                                                                onDownloadSubtitle = {
                                                                    pobierzNapisy(context, item) { path ->
                                                                        files.replaceItem(item.id) { old ->
                                                                            old.copy(localSubtitlePath = path)
                                                                        }
                                                                        saveEverything()
                                                                    }
                                                                },
                                                                onAddLocalSubtitle = {
                                                                    itemForSubtitlePicker = item
                                                                    itemSubtitlePickerLauncher.launch(
                                                                        arrayOf("*/*", "text/*", "application/x-subrip", "application/vtt")
                                                                    )
                                                                },
                                                                onRemoveSubtitle = {
                                                                    files.replaceItem(item.id) { old ->
                                                                        old.copy(localSubtitlePath = null)
                                                                    }
                                                                    saveEverything()
                                                                    Toast.makeText(context, "Usunięto napisy", Toast.LENGTH_SHORT).show()
                                                                },
                                                                onToggleFavorite = { onToggleFavoriteItem(item) }
                                                            )
                                                        }
                                                    } else {
                                                        items(
                                                            items = currentFiles,
                                                            key = { it.id }
                                                        ) { item ->
                                                            FileCardGrid(
                                                                item = item,
                                                                settings = settings,
                                                                onClick = {
                                                                    if (selectedItemIds.isNotEmpty()) {
                                                                        toggleSelection(item.id)
                                                                    } else {
                                                                        onPlayItem(item)
                                                                    }
                                                                },
                                                                onLongClick = { toggleSelection(item.id) },
                                                                onDoubleClick = { fileCenterItem = item },
                                                                onEditMetadata = { editMetadataItem = item },
                                                                isSelected = selectedItemIds.contains(item.id),
                                                                onDelete = { onDeleteItem(item) },
                                                                onRename = { renameItem = item },
                                                                onMove = { moveItem = item },
                                                                onDownloadSubtitle = {
                                                                    pobierzNapisy(context, item) { path ->
                                                                        files.replaceItem(item.id) { old ->
                                                                            old.copy(localSubtitlePath = path)
                                                                        }
                                                                        saveEverything()
                                                                    }
                                                                },
                                                                onAddLocalSubtitle = {
                                                                    itemForSubtitlePicker = item
                                                                    itemSubtitlePickerLauncher.launch(
                                                                        arrayOf("*/*", "text/*", "application/x-subrip", "application/vtt")
                                                                    )
                                                                },
                                                                onRemoveSubtitle = {
                                                                    files.replaceItem(item.id) { old ->
                                                                        old.copy(localSubtitlePath = null)
                                                                    }
                                                                    saveEverything()
                                                                    Toast.makeText(context, "Usunięto napisy", Toast.LENGTH_SHORT).show()
                                                                },
                                                                onToggleFavorite = { onToggleFavoriteItem(item) }
                                                            )
                                                        }
                                                        items(
                                                            items = currentFolders,
                                                            key = { it.id }
                                                        ) { folder ->
                                                            FolderCardGrid(
                                                                folder = folder,
                                                                onClick = { updateCurrentFolder(folder.id) },
                                                                onRename = { renameFolder = folder },
                                                                onDelete = { folderToDelete = folder }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            if (!isLandscape) LazyColumn(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                if (settings.foldersFirst) {
                                                    items(
                                                        items = currentFolders,
                                                        key = { it.id }
                                                    ) { folder ->
                                                        FolderCard(
                                                            folder = folder,
                                                            onClick = { updateCurrentFolder(folder.id) },
                                                            onRename = { renameFolder = folder },
                                                            onDelete = { folderToDelete = folder }
                                                        )
                                                    }
                                                    items(
                                                        items = currentFiles,
                                                        key = { it.id }
                                                    ) { item ->
                                                        FileCard(
                                                            item = item,
                                                            settings = settings,
                                                            onClick = {
                                                                if (selectedItemIds.isNotEmpty()) {
                                                                    toggleSelection(item.id)
                                                                } else {
                                                                    onPlayItem(item)
                                                                }
                                                            },
                                                            onLongClick = { toggleSelection(item.id) },
                                                            onDoubleClick = { fileCenterItem = item },
                                                            onEditMetadata = { editMetadataItem = item },
                                                            isSelected = selectedItemIds.contains(item.id),
                                                            onDelete = { onDeleteItem(item) },
                                                            onRename = { renameItem = item },
                                                            onMove = { moveItem = item },
                                                            onDownloadSubtitle = {
                                                                pobierzNapisy(context, item) { path ->
                                                                    files.replaceItem(item.id) { old ->
                                                                        old.copy(localSubtitlePath = path)
                                                                    }
                                                                    saveEverything()
                                                                }
                                                            },
                                                            onAddLocalSubtitle = {
                                                                itemForSubtitlePicker = item
                                                                itemSubtitlePickerLauncher.launch(
                                                                    arrayOf("*/*", "text/*", "application/x-subrip", "application/vtt")
                                                                )
                                                            },
                                                            onRemoveSubtitle = {
                                                                files.replaceItem(item.id) { old ->
                                                                    old.copy(localSubtitlePath = null)
                                                                }
                                                                saveEverything()
                                                                Toast.makeText(context, "Usunięto napisy", Toast.LENGTH_SHORT).show()
                                                            },
                                                            onToggleFavorite = { onToggleFavoriteItem(item) }
                                                        )
                                                    }
                                                } else {
                                                    items(
                                                        items = currentFiles,
                                                        key = { it.id }
                                                    ) { item ->
                                                        FileCard(
                                                            item = item,
                                                            settings = settings,
                                                            onClick = {
                                                                if (selectedItemIds.isNotEmpty()) {
                                                                    toggleSelection(item.id)
                                                                } else {
                                                                    onPlayItem(item)
                                                                }
                                                            },
                                                            onLongClick = { toggleSelection(item.id) },
                                                            onDoubleClick = { fileCenterItem = item },
                                                            onEditMetadata = { editMetadataItem = item },
                                                            isSelected = selectedItemIds.contains(item.id),
                                                            onDelete = { onDeleteItem(item) },
                                                            onRename = { renameItem = item },
                                                            onMove = { moveItem = item },
                                                            onDownloadSubtitle = {
                                                                pobierzNapisy(context, item) { path ->
                                                                    files.replaceItem(item.id) { old ->
                                                                        old.copy(localSubtitlePath = path)
                                                                    }
                                                                    saveEverything()
                                                                }
                                                            },
                                                            onAddLocalSubtitle = {
                                                                itemForSubtitlePicker = item
                                                                itemSubtitlePickerLauncher.launch(
                                                                    arrayOf("*/*", "text/*", "application/x-subrip", "application/vtt")
                                                                )
                                                            },
                                                            onRemoveSubtitle = {
                                                                files.replaceItem(item.id) { old ->
                                                                    old.copy(localSubtitlePath = null)
                                                                }
                                                                saveEverything()
                                                                Toast.makeText(context, "Usunięto napisy", Toast.LENGTH_SHORT).show()
                                                            },
                                                            onToggleFavorite = { onToggleFavoriteItem(item) }
                                                        )
                                                    }
                                                    items(
                                                        items = currentFolders,
                                                        key = { it.id }
                                                    ) { folder ->
                                                        FolderCard(
                                                            folder = folder,
                                                            onClick = { updateCurrentFolder(folder.id) },
                                                            onRename = { renameFolder = folder },
                                                            onDelete = { folderToDelete = folder }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            val filterOptions = listOf(
                                "Wszystkie",
                                "Filmy",
                                "Seriale",
                                "Ulubione",
                                "Ostatnio dodane",
                                "Ostatnio oglądane",
                                "Najczęściej oglądane",
                                "Pobrane / Offline",
                                "Duplikaty",
                                "Brak metadanych",
                                "Bez plakatu",
                                "Nieukończone"
                            )
                            @Composable
                            fun renderHomeSection(section: HomeSectionConfig, insideStack: Boolean = false) {
                                if (!section.visible) return
                                val sectionModifier = if (insideStack) Modifier.fillMaxWidth() else Modifier.homeSectionLayout(section)
                                if (section.id.startsWith("stack:")) {
                                    Card(
                                        modifier = sectionModifier
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text("Stack", style = MaterialTheme.typography.titleMedium)
                                            section.children.forEach { child -> renderHomeSection(child, insideStack = true) }
                                        }
                                    }
                                    return
                                }
                                when (section.id) {
                                    "search" -> {
                                        Box(
                                            modifier = Modifier
                                                .homeSectionLayout(section)
                                        ) {
                                            if (homeSearchSection?.visible != false) {
                                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    OutlinedTextField(
                                                        value = searchQuery,
                                                        onValueChange = { searchQuery = it },
                                                        placeholder = { Text("Wyszukaj w bibliotece...") },
                                                        singleLine = true,
                                                        modifier = Modifier.fillMaxWidth(),
                                                        trailingIcon = {
                                                            if (searchQuery.isNotBlank()) {
                                                                TextButton(onClick = { searchQuery = "" }) {
                                                                    Text("✕")
                                                                }
                                                            }
                                                        }
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                        }
                                    }
                                    "filters" -> {
                                        Box(
                                            modifier = Modifier
                                                .homeSectionLayout(section)
                                        ) {
                                            LazyRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                            ) {
                                                items(filterOptions) { filterName ->
                                                    FilterChip(
                                                        selected = selectedFilter == filterName,
                                                        onClick = { updateSelectedFilter(filterName) },
                                                        label = { Text(filterName) }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    "collections" -> {
                                        Box(modifier = sectionModifier) {
                                            Column {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("Kolekcje", style = MaterialTheme.typography.labelLarge)
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    TextButton(onClick = { showCollectionManager = true }) {
                                                        Text("Zarządzaj")
                                                    }
                                                    if (selectedCollectionId != null) {
                                                        TextButton(onClick = { updateSelectedCollection(null) }) {
                                                            Text("Wyczyść")
                                                        }
                                                    }
                                                }
                                                LazyRow(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                                ) {
                                                    item {
                                                        FilterChip(
                                                            selected = selectedCollectionId == null,
                                                            onClick = { updateSelectedCollection(null) },
                                                            label = { Text("Wszystkie") }
                                                        )
                                                    }
                                                    items(collections, key = { it.id }) { collection ->
                                                        FilterChip(
                                                            selected = selectedCollectionId == collection.id,
                                                            onClick = { updateSelectedCollection(collection.id) },
                                                            label = { Text(collection.name) }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    "tags" -> {
                                        Box(modifier = sectionModifier) {
                                            if (tags.isNotEmpty()) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("Tagi", style = MaterialTheme.typography.labelLarge)
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    FilterChip(
                                                        selected = tagFilterMode == "AND",
                                                        onClick = {
                                                            tagFilterMode = if (tagFilterMode == "AND") "OR" else "AND"
                                                        },
                                                        label = { Text(if (tagFilterMode == "AND") "AND" else "OR") }
                                                    )
                                                    if (selectedTagIds.isNotEmpty()) {
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        TextButton(onClick = { selectedTagIds.clear() }) {
                                                            Text("Wyczyść")
                                                        }
                                                    }
                                                }
                                                LazyRow(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                                ) {
                                                    items(tags, key = { it.id }) { tag ->
                                                        FilterChip(
                                                            selected = selectedTagIds.contains(tag.id),
                                                            onClick = {
                                                                if (selectedTagIds.contains(tag.id)) {
                                                                    selectedTagIds.remove(tag.id)
                                                                } else {
                                                                    selectedTagIds.add(tag.id)
                                                                }
                                                            },
                                                            label = { Text(tag.name) }
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                        }
                                    }
                                    "continue" -> {
                                        Box(modifier = sectionModifier) {
                                            if (homeContinueSection?.visible != false) {
                                                ContinueWatchingSection(
                                                    files = files,
                                                    preferences = preferences,
                                                    onPlay = onPlayItem,
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                            }
                                        }
                                    }
                                    "smart_stack" -> {
                                        val stackOptions = listOf(
                                            "Kontynuuj", "Ostatnio dodane", "Ulubione", "Polecane",
                                            "Najczęściej oglądane", "Brak metadanych", "Bez plakatu",
                                            "Duplikaty", "Nieukończone"
                                        )
                                        val visibleStackFiles = files.filter { !it.isHidden }
                                        val stackItems = when (smartStackMode) {
                                            "Ostatnio dodane" -> visibleStackFiles.sortedByDescending { it.addedTimestamp }
                                            "Ulubione" -> visibleStackFiles.filter { it.isFavorite }.sortedByDescending { it.lastWatchedTimestamp }
                                            "Polecane" -> visibleStackFiles.sortedWith(compareByDescending<LibraryItem> {
                                                (if (it.isFavorite) 4 else 0) +
                                                        (if (it.lastWatchedTimestamp > 0L) 2 else 0) +
                                                        it.tagIds.size + it.collectionIds.size
                                            })
                                            "Najczęściej oglądane" -> visibleStackFiles.sortedByDescending { item ->
                                                historyList.count { entry -> entry.itemId == item.id }
                                            }.filter { item -> historyList.any { it.itemId == item.id } }
                                            "Brak metadanych" -> visibleStackFiles.filter { item ->
                                                !item.isSeries && (
                                                        item.description.isNullOrBlank() ||
                                                                item.posterUri.isNullOrBlank() ||
                                                                item.durationFormatted.isNullOrBlank() ||
                                                                item.resolutionFormatted.isNullOrBlank() ||
                                                                item.formatName.isNullOrBlank()
                                                        )
                                            }.sortedBy { it.name.lowercase() }
                                            "Bez plakatu" -> visibleStackFiles.filter { it.posterUri.isNullOrBlank() }
                                                .sortedByDescending { it.addedTimestamp }
                                            "Duplikaty" -> visibleStackFiles.filter { duplicateLibraryItemIds.contains(it.id) }
                                                .sortedBy { it.name.lowercase() }
                                            "Nieukończone" -> visibleStackFiles.filter { item ->
                                                !item.isSeries && historyList.firstOrNull { it.itemId == item.id }?.let { entry ->
                                                    entry.positionMs > 0L &&
                                                            (entry.durationMs <= 0L || entry.positionMs < entry.durationMs - 20_000L)
                                                } == true
                                            }.sortedByDescending { it.lastWatchedTimestamp }
                                            else -> visibleStackFiles.filter { it.lastWatchedTimestamp > 0L }
                                                .sortedByDescending { it.lastWatchedTimestamp }
                                        }.take(5)
                                        Box(
                                            modifier = Modifier
                                                .homeSectionLayout(section)
                                        ) {
                                            Card(modifier = Modifier.fillMaxWidth()) {
                                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text("Smart Stack", style = MaterialTheme.typography.titleMedium)
                                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        items(stackOptions) { option ->
                                                            FilterChip(
                                                                selected = smartStackMode == option,
                                                                onClick = {
                                                                    smartStackMode = option
                                                                    preferences.edit { putString("smart_stack_mode", option) }
                                                                },
                                                                label = { Text(option) }
                                                            )
                                                        }
                                                    }
                                                    if (stackItems.isEmpty()) {
                                                        Text("Brak pozycji w tej sekcji.")
                                                    } else {
                                                        stackItems.forEach { stackItem ->
                                                            TextButton(onClick = { onPlayItem(stackItem) }, modifier = Modifier.fillMaxWidth()) {
                                                                Text("▶  ${stackItem.name}", maxLines = 1)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    "actions" -> {
                                        Box(
                                            modifier = sectionModifier
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Button(
                                                        onClick = { showOpenFileWorkflowDialog = true },
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text("Otwórz plik")
                                                    }
                                                    Button(
                                                        onClick = { showNewFolderDialog = true },
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text("Nowy folder")
                                                    }
                                                }
                                                Button(
                                                    onClick = {
                                                        if (blockServiceShortcuts && !serviceShortcutsUnlocked) {
                                                            pendingServiceUnlock = true
                                                        } else {
                                                            showStreamingDialog = true
                                                        }
                                                    },
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text("Dodaj z serwisu streamingowego")
                                                }
                                            }
                                        }
                                    }
                                    "recommendations" -> {
                                        Box(
                                            modifier = Modifier
                                                .homeSectionLayout(section)
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text("Polecane dla Ciebie", style = MaterialTheme.typography.titleLarge)
                                                val recommendations = files
                                                    .filter { !it.isHidden }
                                                    .sortedWith(
                                                        compareByDescending {
                                                            (if (it.isFavorite) 10 else 0) +
                                                                    it.tagIds.size.coerceAtMost(5) +
                                                                    it.collectionIds.size.coerceAtMost(3) -
                                                                    historyList.count { h -> h.itemId == it.id } * 2
                                                        }
                                                    )
                                                    .take(12)
                                                if (recommendations.isEmpty()) {
                                                    Text(
                                                        "Dodaj kilka pozycji do biblioteki, aby Videa mogła przygotować polecenia.",
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                } else {
                                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        items(recommendations, key = { it.id }) { item ->
                                                            Card(
                                                                modifier = Modifier
                                                                    .width(220.dp)
                                                                    .clickable { onPlayItem(item) }
                                                            ) {
                                                                Column(modifier = Modifier.padding(12.dp)) {
                                                                    Text(
                                                                        item.name,
                                                                        style = MaterialTheme.typography.titleMedium,
                                                                        maxLines = 2
                                                                    )
                                                                    Text(
                                                                        if (item.isSeries) "Serial" else "Film",
                                                                        style = MaterialTheme.typography.bodySmall
                                                                    )
                                                                    TextButton(onClick = { onPlayItem(item) }) {
                                                                        Text("▶ Odtwórz")
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    "library" -> {
                                        renderLibrarySection(section, insideStack)
                                    }
                                }
                            }
                            homeSections.forEach { section -> renderHomeSection(section) }
                            Spacer(modifier = Modifier.height(12.dp))
                            if (fileCenterItem != null) {
                                val target = fileCenterItem!!
                                val latest = files.firstOrNull { it.id == target.id } ?: target
                                FileCenterDialog(
                                    libraryItem = latest,
                                    preferences = preferences,
                                    onDismiss = { fileCenterItem = null },
                                    onPlayFromStart = {
                                        preferences.edit {
                                            remove(positionKey(latest))
                                            remove(durationKey(latest))
                                        }
                                        fileCenterItem = null
                                        onPlayItem(latest)
                                    },
                                    onContinue = {
                                        fileCenterItem = null
                                        onPlayItem(latest)
                                    },
                                    onOpenSeries = {
                                        fileCenterItem = null
                                        selectedSeries = latest
                                    },
                                    onRename = {
                                        fileCenterItem = null
                                        renameItem = latest
                                    },
                                    onEditMetadata = {
                                        fileCenterItem = null
                                        editMetadataItem = latest
                                    },
                                    onMove = {
                                        fileCenterItem = null
                                        moveItem = latest
                                    },
                                    onToggleFavorite = {
                                        fileCenterItem = null
                                        onToggleFavoriteItem(latest)
                                    },
                                    onAddSubtitle = {
                                        fileCenterItem = null
                                        itemForSubtitlePicker = latest
                                        itemSubtitlePickerLauncher.launch(
                                            arrayOf("*/*", "text/*", "application/x-subrip", "application/vtt")
                                        )
                                    },
                                    onDelete = {
                                        fileCenterItem = null
                                        onDeleteItem(latest)
                                    }
                                )
                            }
                            if (pendingParentalAdminUnlock) {
                                ParentalUnlockDialog(
                                    itemName = "ustawień kontroli rodzicielskiej",
                                    expectedPinHash = preferences.getString("parental_pin_hash", "") ?: "",
                                    onSubmit = { pin: String ->
                                        val savedHash = preferences.getString("parental_pin_hash", "") ?: ""
                                        if (savedHash.isNotBlank() && hashParentalPin(pin) == savedHash) {
                                            pendingParentalAdminUnlock = false
                                            showParentalControls = true
                                            true
                                        } else false
                                    },
                                    onDismiss = { pendingParentalAdminUnlock = false }
                                )
                            }
                            if (showParentalControls) {
                                ParentalControlsDialog(
                                    items = files.toList(),
                                    lockedIds = lockedParentalIds.toSet(),
                                    existingPinHash = preferences.getString("parental_pin_hash", "") ?: "",
                                    onSavePin = { hash: String -> preferences.edit { putString("parental_pin_hash", hash) } },
                                    onToggleLock = { id: String, locked: Boolean ->
                                        if (locked) { if (!lockedParentalIds.contains(id)) lockedParentalIds.add(id) }
                                        else lockedParentalIds.remove(id)
                                        preferences.edit { putString("parental_locked_ids", JSONArray(lockedParentalIds.toList()).toString()) }
                                    },
                                    blockServiceShortcuts = blockServiceShortcuts,
                                    onBlockServiceShortcutsChange = { blocked: Boolean ->
                                        blockServiceShortcuts = blocked
                                        preferences.edit { putBoolean("parental_block_services", blocked) }
                                        if (!blocked) serviceShortcutsUnlocked = false
                                    },
                                    onDismiss = { showParentalControls = false }
                                )
                            }
                            if (pendingServiceUnlock) {
                                ParentalUnlockDialog(
                                    itemName = "skrótów do serwisów streamingowych",
                                    expectedPinHash = preferences.getString("parental_pin_hash", "") ?: "",
                                    onSubmit = { pin: String ->
                                        val hash = preferences.getString("parental_pin_hash", "") ?: ""
                                        if (hash.isNotBlank() && hashParentalPin(pin) == hash) {
                                            serviceShortcutsUnlocked = true
                                            pendingServiceUnlock = false
                                            showStreamingDialog = true
                                            true
                                        } else false
                                    },
                                    onDismiss = { pendingServiceUnlock = false }
                                )
                            }
                            if (pendingUnlockItem != null) {
                                ParentalUnlockDialog(
                                    itemName = pendingUnlockItem!!.name,
                                    expectedPinHash = preferences.getString("parental_pin_hash", "") ?: "",
                                    onSubmit = { pin: String ->
                                        val target = pendingUnlockItem
                                        val id = target?.let { if (it.season != null && it.episode != null) it.id.substringBefore("_s", missingDelimiterValue = it.id) else it.id }
                                        if (target != null && id != null && hashParentalPin(pin) == (preferences.getString("parental_pin_hash", "") ?: "")) {
                                            if (!unlockedParentalIds.contains(id)) unlockedParentalIds.add(id)
                                            pendingUnlockItem = null
                                            onPlayItem(target)
                                            true
                                        } else false
                                    },
                                    onDismiss = { pendingUnlockItem = null }
                                )
                            }
                            if (showDiagnosticsDialog) {
                                DiagnosticsDialog(items = files.toList(), onDismiss = { showDiagnosticsDialog = false })
                            }
                            if (showDownloadsDialog) {
                                DownloadsDialog(onDismiss = { showDownloadsDialog = false })
                            }

                            if (streamingChoiceItem != null) {
                                StreamingChoiceDialog(
                                    item = streamingChoiceItem!!,
                                    onDismiss = {
                                        streamingChoiceItem = null
                                    },
                                    onDownload = {
                                        val target = streamingChoiceItem!!
                                        val queued = enqueueDirectMediaDownload(context, target)
                                        Toast.makeText(context, if (queued) "Dodano plik do pobierania" else "Nie można pobrać tego adresu jako pojedynczego pliku (np. HLS)", Toast.LENGTH_LONG).show()
                                        streamingChoiceItem = null
                                    },
                                    onUrl = {
                                        otworzUrlLubPokazBlad(
                                            context,
                                            streamingChoiceItem!!
                                        )
                                        streamingChoiceItem = null
                                    },
                                    onApp = {
                                        if (
                                            !otworzAplikacjeStreamingowa(
                                                context,
                                                streamingChoiceItem!!.appPackage
                                            )
                                        ) {
                                            otworzUrlLubPokazBlad(
                                                context,
                                                streamingChoiceItem!!
                                            )
                                        }
                                        streamingChoiceItem = null
                                    }
                                )
                            }
                            if (showOpenFileDialog) {
                                OpenFileDialog(
                                    onDismiss = {
                                        showOpenFileDialog = false
                                        selectedFileUri = null
                                    },
                                    onPlay = { localSubtitlePath ->
                                        val uri = selectedFileUri
                                        if (uri != null) {
                                            val temporaryItem =
                                                LibraryItem(
                                                    id =
                                                        UUID.randomUUID()
                                                            .toString(),
                                                    name =
                                                        uri.toUri()
                                                            .lastPathSegment
                                                            ?.substringAfterLast("/")
                                                            ?.ifBlank {
                                                                null
                                                            }
                                                            ?: "Plik",
                                                    uri = uri,
                                                    folderId = currentFolderId,
                                                    localSubtitlePath = localSubtitlePath
                                                )
                                            playerItem = temporaryItem
                                        }
                                        showOpenFileDialog = false
                                        selectedFileUri = null
                                    },
                                    onAdd = { localSubtitlePath ->
                                        val uri = selectedFileUri
                                        if (uri != null) {
                                            val name =
                                                uri.toUri()
                                                    .lastPathSegment
                                                    ?.substringAfterLast("/")
                                                    ?.ifBlank {
                                                        null
                                                    }
                                                    ?: "Nowy plik"
                                            files.add(
                                                LibraryItem(
                                                    id =
                                                        UUID.randomUUID()
                                                            .toString(),
                                                    name = name,
                                                    uri = uri,
                                                    folderId = currentFolderId,
                                                    localSubtitlePath = localSubtitlePath
                                                )
                                            )
                                            saveEverything()
                                        }
                                        showOpenFileDialog = false
                                        selectedFileUri = null
                                    }
                                )
                            }
                            if (showNewFolderDialog) {
                                NewFolderDialog(
                                    onDismiss = {
                                        showNewFolderDialog = false
                                    },
                                    onCreate = { name ->
                                        if (name.isNotBlank()) {
                                            folders.add(
                                                LibraryFolder(
                                                    id =
                                                        UUID.randomUUID()
                                                            .toString(),
                                                    name = name.trim(),
                                                    parentId = currentFolderId
                                                )
                                            )
                                            saveEverything()
                                        }
                                        showNewFolderDialog = false
                                    }
                                )
                            }
                            if (showStreamingDialog) {
                                DodajStreamingDialog(
                                    selectedOtherApp = selectedOtherApp,
                                    onChooseOtherApp = {
                                        showOtherAppPicker = true
                                    },
                                    onDismiss = {
                                        showStreamingDialog = false
                                        selectedOtherApp = null
                                    },
                                    onAdd = { item ->
                                        files.add(
                                            item.copy(
                                                folderId =
                                                    currentFolderId
                                            )
                                        )
                                        saveEverything()
                                        if (
                                            settings.downloadSubtitles &&
                                            !item.subtitleUrl.isNullOrBlank()
                                        ) {
                                            pobierzNapisy(
                                                context,
                                                item
                                            ) { path ->
                                                files.replaceItem(
                                                    item.id
                                                ) { old ->
                                                    old.copy(
                                                        localSubtitlePath =
                                                            path
                                                    )
                                                }
                                                saveEverything()
                                            }
                                        }
                                        showStreamingDialog = false
                                        selectedOtherApp = null
                                    }
                                )
                            }
                            if (showOtherAppPicker) {
                                OtherAppPickerDialog(
                                    preferences = preferences,
                                    onDismiss = {
                                        showOtherAppPicker = false
                                    },
                                    onAppSelected = { app ->
                                        selectedOtherApp = app
                                        showOtherAppPicker = false
                                    }
                                )
                            }
                            if (renameItem != null) {
                                RenameDialog(
                                    currentName = renameItem!!.name,
                                    onDismiss = {
                                        renameItem = null
                                    },
                                    onRename = { newName: String ->
                                        val index =
                                            files.indexOfFirst {
                                                it.id == renameItem!!.id
                                            }
                                        if (index >= 0) {
                                            files[index] =
                                                files[index].copy(
                                                    name = newName
                                                )
                                        }
                                        saveEverything()
                                        renameItem = null
                                    }
                                )
                            }
                            if (editEpisodesSeries != null) {
                                EditEpisodesDialog(
                                    series = editEpisodesSeries!!,
                                    onDismiss = { editEpisodesSeries = null },
                                    onSave = { updated ->
                                        val index = files.indexOfFirst { it.id == updated.id }
                                        if (index >= 0) {
                                            files[index] = normalizeSeriesItem(updated)
                                            selectedSeries = files[index]
                                        }
                                        saveEverything()
                                        editEpisodesSeries = null
                                        Toast.makeText(context, "Zapisano odcinki serialu", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                            if (editMetadataItem != null) {
                                EditMetadataDialog(
                                    item = editMetadataItem!!,
                                    onDismiss = { editMetadataItem = null },
                                    onSave = { updated ->
                                        val index = files.indexOfFirst { it.id == updated.id }
                                        if (index >= 0) files[index] = updated
                                        saveEverything()
                                        editMetadataItem = null
                                        Toast.makeText(context, "Zapisano metadane", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                            if (renameFolder != null) {
                                RenameDialog(
                                    currentName = renameFolder!!.name,
                                    onDismiss = {
                                        renameFolder = null
                                    },
                                    onRename = { newName: String ->
                                        val index =
                                            folders.indexOfFirst {
                                                it.id ==
                                                        renameFolder!!.id
                                            }
                                        if (index >= 0) {
                                            folders[index] =
                                                folders[index].copy(
                                                    name = newName
                                                )
                                        }
                                        saveEverything()
                                        renameFolder = null
                                    }
                                )
                            }
                            if (showBulkMoveDialog) {
                                MoveFileDialog(
                                    folders = folders,
                                    currentFolderId = currentFolderId,
                                    onDismiss = { showBulkMoveDialog = false },
                                    onMove = { destinationFolderId ->
                                        val selectedIds = selectedItemIds.toSet()
                                        files.forEachIndexed { index, item ->
                                            if (selectedIds.contains(item.id)) {
                                                files[index] = item.copy(folderId = destinationFolderId)
                                            }
                                        }
                                        saveEverything()
                                        clearSelection()
                                        showBulkMoveDialog = false
                                    }
                                )
                            }
                            if (showHomeEditor) {
                                HomeLayoutEditorDialog(
                                    sections = homeSections,
                                    preferences = preferences,
                                    onSave = { saveEverything() },
                                    onDismiss = { showHomeEditor = false }
                                )
                            }
                            if (showProfileManager) {
                                ProfileManagerDialog(
                                    profiles=profiles, activeProfileId=activeProfileId,
                                    onSelect={id->
                                        if(id!=activeProfileId){
                                            zapiszUstawieniaProfilu(preferences,activeProfileId,settings)
                                            activeProfileId=id
                                            preferences.edit{putString("activeProfileId",id)}
                                            settings=wczytajUstawieniaProfiluZAutoStyle(preferences,id)
                                            zapiszUstawienia(preferences,settings)
                                        }
                                        showProfileManager=false
                                    },
                                    onCreate={name: String, avatar: String->
                                        val p=VideaProfile(name=name,avatar=avatar)
                                        profiles.add(p);zapiszUstawieniaProfilu(preferences,p.id,VideaSettings());zapiszProfile(preferences,profiles)
                                        activeProfileId=p.id;preferences.edit{putString("activeProfileId",p.id)};settings=wczytajUstawieniaProfiluZAutoStyle(preferences,p.id);zapiszUstawienia(preferences,settings);showProfileManager=false
                                    },
                                    onRename={id: String,name: String->
                                        val n=name.trim()
                                        if(n.isNotBlank()&&profiles.none{it.id!=id&&it.name.equals(n,ignoreCase=true)}){
                                            val i=profiles.indexOfFirst{it.id==id}
                                            if(i>=0){profiles[i]=profiles[i].copy(name=n);zapiszProfile(preferences,profiles)}
                                        }
                                    },
                                    onDelete={id->
                                        if(profiles.size>1){
                                            val active=id==activeProfileId
                                            profiles.removeAll{it.id==id}
                                            preferences.edit{remove("videa_settings_profile_$id")}
                                            zapiszProfile(preferences,profiles)
                                            if(active){
                                                activeProfileId=profiles.first().id
                                                preferences.edit{putString("activeProfileId",activeProfileId)}
                                                settings=wczytajUstawieniaProfiluZAutoStyle(preferences,activeProfileId)
                                                zapiszUstawienia(preferences,settings)
                                            }
                                        }
                                    },
                                    onPinChanged={id,hash,salt,attempts,lockedUntil ->
                                        val index=profiles.indexOfFirst{it.id==id}
                                        if(index>=0){
                                            profiles[index]=profiles[index].copy(pinHash=hash,pinSalt=salt,failedPinAttempts=attempts,lockedUntil=lockedUntil)
                                            zapiszProfile(preferences,profiles)
                                        }
                                    },
                                    onDismiss={showProfileManager=false}
                                )
                            }
                            if (showBulkCollectionDialog) {
                                BulkCollectionDialog(
                                    collections = collections,
                                    selectedCount = selectedItemIds.size,
                                    selectedItemIds = selectedItemIds.toSet(),
                                    files = files,
                                    onDismiss = { showBulkCollectionDialog = false },
                                    onCreateCollection = { name ->
                                        val cleanName = name.trim()
                                        val existing = collections.firstOrNull {
                                            it.name.equals(cleanName, ignoreCase = true)
                                        }
                                        existing?.id ?: if (cleanName.isNotBlank()) {
                                            val created = VideaCollection(name = cleanName)
                                            collections.add(created)
                                            saveEverything()
                                            created.id
                                        } else {
                                            null
                                        }
                                    },
                                    onApply = { collectionId: String, add: Boolean ->
                                        val selectedIds = selectedItemIds.toSet()
                                        files.forEachIndexed { index, item ->
                                            if (selectedIds.contains(item.id)) {
                                                val newCollectionIds = if (add) {
                                                    (item.collectionIds + collectionId).distinct()
                                                } else {
                                                    item.collectionIds.filterNot { it == collectionId }
                                                }
                                                files[index] = item.copy(collectionIds = newCollectionIds)
                                            }
                                        }
                                        saveEverything()
                                        showBulkCollectionDialog = false
                                    }
                                )
                            }
                            if (showCollectionManager) {
                                CollectionManagerDialog(
                                    collections = collections,
                                    onDismiss = { showCollectionManager = false },
                                    onCreate = { name ->
                                        val cleanName = name.trim()
                                        if (cleanName.isNotBlank() &&
                                            collections.none { it.name.equals(cleanName, ignoreCase = true) }
                                        ) {
                                            collections.add(VideaCollection(name = cleanName))
                                            saveEverything()
                                        }
                                    },
                                    onRename = { id, name ->
                                        val cleanName = name.trim()
                                        if (cleanName.isNotBlank() &&
                                            collections.none {
                                                it.id != id && it.name.equals(cleanName, ignoreCase = true)
                                            }
                                        ) {
                                            val index = collections.indexOfFirst { it.id == id }
                                            if (index >= 0) {
                                                collections[index] = collections[index].copy(name = cleanName)
                                                saveEverything()
                                            }
                                        }
                                    },
                                    onDelete = { id ->
                                        collections.removeAll { it.id == id }
                                        files.forEachIndexed { index, item ->
                                            if (item.collectionIds.contains(id)) {
                                                files[index] = item.copy(
                                                    collectionIds = item.collectionIds.filterNot { it == id }
                                                )
                                            }
                                        }
                                        if (selectedCollectionId == id) {
                                            updateSelectedCollection(null)
                                        }
                                        saveEverything()
                                    }
                                )
                            }
                            if (showBulkTagDialog) {
                                BulkTagDialog(
                                    tags = tags,
                                    selectedCount = selectedItemIds.size,
                                    onDismiss = { showBulkTagDialog = false },
                                    onCreateTag = { name ->
                                        val cleanName = name.trim()
                                        val existing = tags.firstOrNull { it.name.equals(cleanName, ignoreCase = true) }
                                        existing?.id ?: if (cleanName.isNotBlank()) {
                                            val created = VideaTag(name = cleanName)
                                            tags.add(created)
                                            saveEverything()
                                            created.id
                                        } else {
                                            null
                                        }
                                    },
                                    onApply = { tagId: String, add: Boolean ->
                                        val selectedIds = selectedItemIds.toSet()
                                        files.forEachIndexed { index, item ->
                                            if (selectedIds.contains(item.id)) {
                                                val newTagIds = if (add) {
                                                    (item.tagIds + tagId).distinct()
                                                } else {
                                                    item.tagIds.filterNot { it == tagId }
                                                }
                                                files[index] = item.copy(tagIds = newTagIds)
                                            }
                                        }
                                        saveEverything()
                                        showBulkTagDialog = false
                                    }
                                )
                            }
                            if (moveItem != null) {
                                MoveFileDialog(
                                    folders = folders,
                                    currentFolderId = moveItem!!.folderId,
                                    onDismiss = {
                                        moveItem = null
                                    },
                                    onMove = { destinationFolderId ->
                                        val index =
                                            files.indexOfFirst {
                                                it.id == moveItem!!.id
                                            }
                                        if (index >= 0) {
                                            files[index] =
                                                files[index].copy(
                                                    folderId =
                                                        destinationFolderId
                                                )
                                            saveEverything()
                                        }
                                        moveItem = null
                                    }
                                )
                            }
                            if (itemToDelete != null) {
                                ConfirmDeleteDialog(
                                    title = "Usuń element",
                                    message =
                                        "Czy na pewno chcesz usunąć „${itemToDelete!!.name}”?",
                                    onDismiss = {
                                        itemToDelete = null
                                    },
                                    onConfirm = {
                                        val deleteIndex = files.indexOfFirst {
                                            it.id == itemToDelete!!.id
                                        }
                                        if (deleteIndex >= 0) {
                                            // Mutate SnapshotStateList directly so Compose invalidates the
                                            // library immediately, without needing an unrelated UI action.
                                            files.removeAt(deleteIndex)
                                        }
                                        saveEverything()
                                        itemToDelete = null
                                    }
                                )
                            }
                            if (folderToDelete != null) {
                                DeleteFolderDialog(
                                    folder = folderToDelete!!,
                                    onDismiss = {
                                        folderToDelete = null
                                    },
                                    onDeleteContents = {
                                        usunFolderRekurencyjnie(
                                            folderToDelete!!.id,
                                            folders,
                                            files
                                        )
                                        saveEverything()
                                        if (
                                            currentFolderId ==
                                            folderToDelete!!.id
                                        ) {
                                            currentFolderId =
                                                folderToDelete!!.parentId
                                        }
                                        folderToDelete = null
                                    },
                                    onMoveContentsToParent = {
                                        przeniesZawartoscFolderuDoRodzica(
                                            folderToDelete!!.id,
                                            folderToDelete!!.parentId,
                                            folders,
                                            files
                                        )
                                        folders.removeAll {
                                            it.id ==
                                                    folderToDelete!!.id
                                        }
                                        saveEverything()
                                        if (
                                            currentFolderId ==
                                            folderToDelete!!.id
                                        ) {
                                            currentFolderId =
                                                folderToDelete!!.parentId
                                        }
                                        folderToDelete = null
                                    }
                                )
                            }
                            if (showOpenFileWorkflowDialog) {
                                OpenFileWorkflowDialog(
                                    onDismiss = { showOpenFileWorkflowDialog = false },
                                    onPlayOnly = openFile,
                                    onAddFilm = {
                                        addFilmPickerLauncher.launch(arrayOf("video/*", "audio/*"))
                                    },
                                    onAddSeries = {
                                        showAddSeriesWizardDialog = true
                                    }
                                )
                            }
                            if (showAddFilmWizardDialog && pendingFilmUri != null) {
                                AddFilmWizardDialog(
                                    initialUri = pendingFilmUri!!,
                                    metadata = pendingFilmMetadata ?: DetectedMetadata(),
                                    onDismiss = { showAddFilmWizardDialog = false },
                                    onSave = { newFilm: LibraryItem ->
                                        // A film added from inside a folder belongs to that folder.
                                        files.add(newFilm.copy(folderId = currentFolderId).withAutomaticTags(tags))
                                        saveEverything()
                                        showAddFilmWizardDialog = false
                                    }
                                )
                            }
                            if (showAddSeriesWizardDialog) {
                                AddSeriesWizardDialog(
                                    folderId = currentFolderId,
                                    onDismiss = { showAddSeriesWizardDialog = false },
                                    onSave = { newSeries: LibraryItem ->
                                        files.add(newSeries.withAutomaticTags(tags))
                                        saveEverything()
                                        showAddSeriesWizardDialog = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    /* ========================================================= */
    /*                       PLAYER                              */
    /* ========================================================= */
    fun durationKey(
        item: LibraryItem
    ): String {
        return "duration_${item.id}"
    }
    fun findNextEpisodeItem(
        currentEpisodeItem: LibraryItem,
        allFiles: List<LibraryItem  >
    ): LibraryItem? {
        val season = currentEpisodeItem.season ?: return null
        val episode = currentEpisodeItem.episode ?: return null
        val seriesId = currentEpisodeItem.id.substringBefore("_s", missingDelimiterValue = "")
            .ifBlank { return null }
        val seriesItem = allFiles.firstOrNull { it.id == seriesId && it.isSeries } ?: return null
        val episodes = seriesEpisodes(seriesItem)
        val currentIndex = episodes.indexOfFirst { it.season == season && it.episode == episode }
        if (currentIndex < 0) return null
        val nextEpisode = episodes.getOrNull(currentIndex + 1) ?: return null
        return createEpisodeItem(seriesItem, nextEpisode)
    }
    @androidx.annotation.OptIn(UnstableApi::class)
    @Composable
    fun LocalPlayerScreen(
        item: LibraryItem,
        settings: VideaSettings,
        preferences: SharedPreferences,
        allFiles: List<LibraryItem> = emptyList(),
        profileId: String = "default",
        onHistoryUpdate: (HistoryEntry) -> Unit = {},
        onBack: () -> Unit,
        onPlayNext: ((LibraryItem) -> Unit)? = null,
        onSettingsChange: (VideaSettings) -> Unit = {},
        tvModeActive: Boolean = false,
        tvStartAtRandomPosition: Boolean = false,
        tvChannels: List<TvChannel> = emptyList(),
        onChangeTvChannel: ((TvChannel) -> Unit)? = null,
        onPlaybackEnded: (() -> Unit)? = null
    ) {
        val context = LocalContext.current
        val isPipMode = context.findVideaMainActivity()?.isInPipMode == true
        val playbackQueueCandidates = buildList {
            allFiles.forEach { libraryItem ->
                if (libraryItem.isSeries) {
                    seriesEpisodes(libraryItem).forEach { episode ->
                        add(createEpisodeItem(libraryItem, episode))
                    }
                } else {
                    add(libraryItem)
                }
            }
        }.filter { !it.isHidden && (it.uri.isNotBlank() || !it.streamUrl.isNullOrBlank()) }
        val playerLayoutStyle = preferences.getString("videa_style_player_layout", "Standardowy") ?: "Standardowy"
        val playerMotionMode = preferences.getString("videa_motion_mode", "Pełne") ?: "Pełne"
        DisposableEffect(settings.keepScreenOn) {
            val window = (context as? ComponentActivity)?.window
            if (settings.keepScreenOn) {
                window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            onDispose {
                window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
        var currentItem by remember(item) {
            mutableStateOf(item)
        }
        var fullscreen by remember {
            mutableStateOf(false)
        }
        var isPlaying by remember {
            mutableStateOf(true)
        }
        var currentPos by remember {
            mutableLongStateOf(0L)
        }
        var videoDuration by remember {
            mutableLongStateOf(0L)
        }
        var isControlsLocked by remember {
            mutableStateOf(false)
        }
        var showControls by remember {
            mutableStateOf(true)
        }
        var autoNextCancelled by remember(currentItem.id) {
            mutableStateOf(false)
        }
        var controlsInteractionVersion by remember(currentItem.id) {
            mutableIntStateOf(0)
        }
        var zoom by remember(currentItem.id) {
            mutableFloatStateOf(1f)
        }
        var showQualityDialog by remember {
            mutableStateOf(false)
        }
        var showTracksDialog by remember {
            mutableStateOf(false)
        }
        var showTvChannelMenu by remember {
            mutableStateOf(false)
        }
        var showVolumeDialog by remember { mutableStateOf(false) }
        var playerVolume by remember {
            mutableFloatStateOf(preferences.getFloat("player_volume", 1f).coerceIn(0f, 1f))
        }
        var selectedQuality by remember {
            mutableStateOf(settings.quality)
        }
        var showMarkersDialog by remember { mutableStateOf(false) }
        var showChapterNameDialog by remember { mutableStateOf(false) }
        var showSleepTimerDialog by remember { mutableStateOf(false) }
        var showPlaybackInfoDialog by remember { mutableStateOf(false) }
        var chapterTitle by remember { mutableStateOf("") }
        var playbackMarkers by remember(currentItem.id) {
            mutableStateOf(wczytajZnacznikiOdtwarzania(preferences, currentItem.id))
        }
        var resumePoints by remember(currentItem.id) {
            mutableStateOf(wczytajPunktyWznowienia(preferences, currentItem.id))
        }
        var activeResumePointId by remember(currentItem.id) {
            mutableStateOf(UUID.randomUUID().toString())
        }
        var showResumePointsDialog by remember { mutableStateOf(false) }
        var playbackQueueIds by remember(profileId) {
            mutableStateOf(
                runCatching {
                    val savedQueue = JSONArray(
                        preferences.getString("videa_playback_queue_$profileId", "[]") ?: "[]"
                    )
                    buildList {
                        for (index in 0 until savedQueue.length()) {
                            savedQueue.optString(index).takeIf { it.isNotBlank() }?.let(::add)
                        }
                    }
                }.getOrDefault(emptyList())
            )
        }
        var showPlaybackQueueDialog by remember { mutableStateOf(false) }
        var showQueuePickerDialog by remember { mutableStateOf(false) }
        val playbackQueueItems = playbackQueueIds.mapNotNull { queuedId ->
            playbackQueueCandidates.firstOrNull { it.id == queuedId }
        }
        var sleepTimerEndAt by remember(currentItem.id) { mutableLongStateOf(0L) }
        var sleepTimerRemainingMs by remember { mutableLongStateOf(0L) }
        var seekPreviewTargetMs by remember(currentItem.id) { mutableStateOf<Long?>(null) }
        var seekPreviewBitmap by remember(currentItem.id) { mutableStateOf<android.graphics.Bitmap?>(null) }
        var abLoopStartMs by remember(currentItem.id) { mutableLongStateOf(-1L) }
        var abLoopEndMs by remember(currentItem.id) { mutableLongStateOf(-1L) }
        var tapNotice by remember {
            mutableStateOf<String?  >(null)
        }
        var playerViewRef by remember {
            mutableStateOf<PlayerView?  >(null)
        }
        var tracksRevision by remember(currentItem.id) {
            mutableIntStateOf(0)
        }
        LaunchedEffect(isPipMode) {
            if (isPipMode) {
                showControls = false
                showQualityDialog = false
                showTracksDialog = false
                showTvChannelMenu = false
                showVolumeDialog = false
                showMarkersDialog = false
                showChapterNameDialog = false
                showSleepTimerDialog = false
                showPlaybackInfoDialog = false
                showResumePointsDialog = false
                showPlaybackQueueDialog = false
                showQueuePickerDialog = false
            }
        }
        val playerSubtitleLauncher =
            rememberLauncherForActivityResult(
                ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    val savedPath =
                        zapiszNapisyZUri(context, currentItem.id, uri)
                    if (savedPath != null) {
                        preferences.edit { putBoolean("textTrackDisabled", false) }
                        val updatedItem =
                            currentItem.copy(localSubtitlePath = savedPath)
                        currentItem = updatedItem
                        val storedValue = preferences.all["pliki"]
                        if (storedValue is String) {
                            val currentFiles =
                                wczytajPliki(preferences).toMutableList()
                            currentFiles.replaceItem(updatedItem.id) { old ->
                                old.copy(localSubtitlePath = savedPath)
                            }
                            zapiszPliki(preferences, currentFiles)
                        }
                        Toast.makeText(
                            context,
                            "Załadowano napisy",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            context,
                            "Błąd podczas ładowania napisów",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        val exoPlayer =
            remember(currentItem.id, currentItem.uri, currentItem.localSubtitlePath) {
                val trackSelector =
                    DefaultTrackSelector(context)
                val player =
                    ExoPlayer.Builder(context)
                        .setTrackSelector(trackSelector)
                        .build()
                if (preferences.getBoolean("textTrackDisabled", false)) {
                    player.trackSelectionParameters = player.trackSelectionParameters
                        .buildUpon()
                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                        .build()
                }
// Jakość zostanie dobrana po poznaniu rzeczywiście dostępnych ścieżek.
// Dzięki temu np. wybór 1080p nie psuje odtwarzania, gdy źródło ma tylko 720p/1440p.
                val playbackUri =
                    currentItem.uri.ifBlank {
                        currentItem.streamUrl ?: ""
                    }
                val builder =
                    MediaItem.Builder()
                        .setMediaId(currentItem.id)
                        .setUri(
                            playbackUri.toUri()
                        )
                        .setMediaMetadata(
                            androidx.media3.common.MediaMetadata.Builder()
                                .setTitle(currentItem.name)
                                .build()
                        )
                val subtitleCandidates = mutableListOf<Pair<File, String?>>()
                val seenSubtitlePaths = mutableSetOf<String>()
                currentItem.subtitleTracks.forEach { track ->
                    val subtitleFile = File(track.filePath)
                    if (subtitleFile.isFile && seenSubtitlePaths.add(subtitleFile.absolutePath)) {
                        subtitleCandidates.add(subtitleFile to track.language)
                    }
                }
                val manualSubtitleFile = currentItem.localSubtitlePath
                    ?.takeIf { it.isNotBlank() }
                    ?.let { File(it) }
                    ?.takeIf { it.isFile }
                if (manualSubtitleFile != null && seenSubtitlePaths.add(manualSubtitleFile.absolutePath)) {
                    subtitleCandidates.add(0, manualSubtitleFile to null)
                }
                val manualSubtitlePath = manualSubtitleFile?.absolutePath
                val requestedSubtitleLanguage = subtitleLanguageTag(settings.subtitleLanguage)
                val preferredSubtitlePath = manualSubtitlePath ?: subtitleCandidates.firstOrNull { (_, language) ->
                    requestedSubtitleLanguage != null && subtitleLanguageTag(language) == requestedSubtitleLanguage
                }?.first?.absolutePath ?: subtitleCandidates.firstOrNull()?.first?.absolutePath
                if (subtitleCandidates.isNotEmpty()) {
                    builder.setSubtitleConfigurations(
                        subtitleCandidates.map { (subtitleFile, language) ->
                            val languageTag = subtitleLanguageTag(language)
                                ?: if (subtitleFile.absolutePath == manualSubtitlePath) requestedSubtitleLanguage else null
                            MediaItem.SubtitleConfiguration.Builder(Uri.fromFile(subtitleFile))
                                .setMimeType(subtitleMimeType(subtitleFile.name))
                                .setLanguage(languageTag)
                                .setSelectionFlags(
                                    if (subtitleFile.absolutePath == preferredSubtitlePath) C.SELECTION_FLAG_DEFAULT else 0
                                )
                                .build()
                        }
                    )
                }
                player.setMediaItem(
                    builder.build()
                )
                val audioLanguage = preferences.getString("audioTrackLanguage", null)
                val textLanguage = preferences.getString("textTrackLanguage", null)
                    ?: subtitleLanguageTag(settings.subtitleLanguage)
                if (!audioLanguage.isNullOrBlank() || !textLanguage.isNullOrBlank() || settings.hearingImpaired) {
                    val params = player.trackSelectionParameters.buildUpon()
                    if (!audioLanguage.isNullOrBlank()) params.setPreferredAudioLanguage(audioLanguage)
                    if (!textLanguage.isNullOrBlank()) params.setPreferredTextLanguage(textLanguage)
                    if (settings.hearingImpaired) params.setPreferredTextRoleFlags(C.ROLE_FLAG_CAPTION)
                    player.trackSelectionParameters = params.build()
                }
                player.prepare()
                if (settings.rememberPosition && !tvModeActive) {
                    val savedPosition =
                        preferences.getLong(
                            positionKey(currentItem),
                            0L
                        )
                    if (savedPosition > 0L) {
                        player.seekTo(
                            savedPosition
                        )
                    }
                }
                player.playWhenReady = true
                player.setPlaybackSpeed(
                    settings.playbackSpeed.coerceIn(0.25f, 3f)
                )
                player
            }
        fun savePlaybackMarkers(updated: List<PlaybackMarker>) {
            playbackMarkers = updated.sortedBy { it.positionMs }
            zapiszZnacznikiOdtwarzania(preferences, currentItem.id, playbackMarkers)
        }
        fun saveResumePoint(positionMs: Long, durationMs: Long) {
            if (positionMs < 5_000L) return
            val checkpoint = ResumePoint(
                id = activeResumePointId,
                positionMs = positionMs.coerceAtLeast(0L),
                durationMs = durationMs.coerceAtLeast(0L),
                updatedAt = System.currentTimeMillis()
            )
            resumePoints = (
                    resumePoints.filterNot { it.id == checkpoint.id } + checkpoint
                    ).sortedByDescending { it.updatedAt }.take(10)
            zapiszPunktyWznowienia(preferences, currentItem.id, resumePoints)
        }
        fun removeResumePoint(pointId: String) {
            resumePoints = resumePoints.filterNot { it.id == pointId }
            zapiszPunktyWznowienia(preferences, currentItem.id, resumePoints)
        }
        fun addPlaybackMarker(isChapter: Boolean, title: String? = null) {
            val cleanTitle = title?.trim().orEmpty().ifBlank {
                if (isChapter) "Rozdział ${playbackMarkers.count { it.isChapter } + 1}"
                else "Zakładka ${playbackMarkers.count { !it.isChapter } + 1}"
            }.take(100)
            val duplicate = playbackMarkers.any {
                it.isChapter == isChapter && kotlin.math.abs(it.positionMs - exoPlayer.currentPosition) < 3_000L
            }
            if (duplicate) {
                Toast.makeText(context, "W tym miejscu istnieje już taki znacznik.", Toast.LENGTH_SHORT).show()
                return
            }
            savePlaybackMarkers(
                playbackMarkers + PlaybackMarker(
                    positionMs = exoPlayer.currentPosition.coerceAtLeast(0L),
                    title = cleanTitle,
                    isChapter = isChapter
                )
            )
            Toast.makeText(
                context,
                if (isChapter) "Dodano rozdział." else "Dodano zakładkę.",
                Toast.LENGTH_SHORT
            ).show()
        }
        fun removePlaybackMarker(markerId: String) {
            savePlaybackMarkers(playbackMarkers.filterNot { it.id == markerId })
        }
        fun toggleAbLoop() {
            val position = exoPlayer.currentPosition.coerceAtLeast(0L)
            when {
                abLoopStartMs < 0L -> {
                    abLoopStartMs = position
                    abLoopEndMs = -1L
                    Toast.makeText(
                        context,
                        "Punkt A ustawiony: ${formatPosition(position)}. Ustaw punkt B.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                abLoopEndMs < 0L -> {
                    if (position < abLoopStartMs + 1_000L) {
                        Toast.makeText(
                            context,
                            "Punkt B musi być co najmniej sekundę za punktem A.",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        abLoopEndMs = position
                        Toast.makeText(
                            context,
                            "Zapętlanie A–B: ${formatPosition(abLoopStartMs)} – ${formatPosition(position)}.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                else -> {
                    abLoopStartMs = -1L
                    abLoopEndMs = -1L
                    Toast.makeText(context, "Wyłączono zapętlanie A–B.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        fun savePlaybackQueue(updatedIds: List<String>) {
            val cleaned = updatedIds.filter { it.isNotBlank() }.distinct().take(100)
            playbackQueueIds = cleaned
            preferences.edit {
                putString("videa_playback_queue_$profileId", JSONArray(cleaned).toString())
            }
        }
        fun addToPlaybackQueue(itemToAdd: LibraryItem) {
            if (playbackQueueIds.contains(itemToAdd.id)) {
                Toast.makeText(context, "Ta pozycja jest już w kolejce.", Toast.LENGTH_SHORT).show()
                return
            }
            if (playbackQueueIds.size >= 100) {
                Toast.makeText(context, "Kolejka może zawierać maksymalnie 100 pozycji.", Toast.LENGTH_SHORT).show()
                return
            }
            savePlaybackQueue(playbackQueueIds + itemToAdd.id)
            Toast.makeText(context, "Dodano do kolejki: ${itemToAdd.name}", Toast.LENGTH_SHORT).show()
        }
        fun movePlaybackQueueItem(itemId: String, offset: Int) {
            val oldIndex = playbackQueueIds.indexOf(itemId)
            if (oldIndex < 0) return
            val newIndex = (oldIndex + offset).coerceIn(0, playbackQueueIds.lastIndex)
            if (newIndex == oldIndex) return
            val reordered = playbackQueueIds.toMutableList()
            val movedId = reordered.removeAt(oldIndex)
            reordered.add(newIndex, movedId)
            savePlaybackQueue(reordered)
        }
        fun takeNextPlaybackQueueItem(): LibraryItem? {
            while (playbackQueueIds.isNotEmpty()) {
                val nextId = playbackQueueIds.first()
                savePlaybackQueue(playbackQueueIds.drop(1))
                val nextItem = playbackQueueCandidates.firstOrNull { it.id == nextId }
                if (nextItem != null && (nextItem.source != SOURCE_LOCAL || canReadLocalUri(context, nextItem.uri))) {
                    return nextItem
                }
            }
            return null
        }
        val mediaSession = remember(exoPlayer) {
            MediaSession.Builder(context, exoPlayer).build()
        }
        DisposableEffect(exoPlayer) {
            val activity = context.findVideaMainActivity()
            val listener = object : Player.Listener {
                override fun onTracksChanged(tracks: androidx.media3.common.Tracks) {
                    tracksRevision++
                }
                override fun onIsPlayingChanged(isPlayingNow: Boolean) {
                    activity?.updatePipPlaybackState(isPlayingNow, playerViewRef)
                }
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED && tvModeActive) {
                        onPlaybackEnded?.invoke()
                    }
                    if (playbackState == Player.STATE_IDLE || playbackState == Player.STATE_ENDED) {
                        activity?.updatePipPlaybackState(false)
                    }
                }
            }
            exoPlayer.addListener(listener)
            activity?.updatePipPlaybackState(exoPlayer.isPlaying && settings.pictureInPicture, playerViewRef)
            onDispose {
                exoPlayer.removeListener(listener)
                activity?.updatePipPlaybackState(false)
                mediaSession.release()
            }
        }
        LaunchedEffect(exoPlayer, settings.pictureInPicture) {
            context.findVideaMainActivity()?.updatePipPlaybackState(
                exoPlayer.isPlaying && settings.pictureInPicture,
                playerViewRef
            )
        }
        DisposableEffect(exoPlayer, currentItem.id) {
            val activity = context.findVideaMainActivity()
            val castContext = activity?.let {
                runCatching { CastContext.getSharedInstance(it) }.getOrNull()
            }
            if (castContext == null) {
                onDispose { }
            } else {
                val sessionManager = castContext.sessionManager
                fun loadOnCastSession(session: CastSession?) {
                    if (session == null) return
                    val loaded = loadLibraryItemToCast(
                        session = session,
                        item = currentItem,
                        positionMs = exoPlayer.currentPosition
                    )
                    if (loaded) {
                        exoPlayer.pause()
                        Toast.makeText(context, "Wysyłanie na urządzenie Cast: ${currentItem.name}", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(
                            context,
                            "Nie można przesłać tego adresu. Wymagany jest bezpośredni adres HTTP/HTTPS w obsługiwanym formacie.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
                val sessionListener = object : SessionManagerListener<CastSession> {
                    override fun onSessionStarting(session: CastSession) {}
                    override fun onSessionStarted(session: CastSession, sessionId: String) {
                        loadOnCastSession(session)
                    }
                    override fun onSessionStartFailed(session: CastSession, error: Int) {
                        Toast.makeText(context, "Nie udało się połączyć z urządzeniem Cast.", Toast.LENGTH_SHORT).show()
                    }
                    override fun onSessionSuspended(session: CastSession, reason: Int) {}
                    override fun onSessionResuming(session: CastSession, sessionId: String) {}
                    override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) {
                        loadOnCastSession(session)
                    }
                    override fun onSessionResumeFailed(session: CastSession, error: Int) {
                        Toast.makeText(context, "Nie udało się wznowić sesji Cast.", Toast.LENGTH_SHORT).show()
                    }
                    override fun onSessionEnding(session: CastSession) {}
                    override fun onSessionEnded(session: CastSession, error: Int) {}
                }
                sessionManager.addSessionManagerListener(sessionListener, CastSession::class.java)
                sessionManager.currentCastSession?.let { loadOnCastSession(it) }
                onDispose {
                    sessionManager.removeSessionManagerListener(sessionListener, CastSession::class.java)
                }
            }
        }
        LaunchedEffect(exoPlayer, currentItem.id, tvModeActive, tvStartAtRandomPosition) {
            if (tvModeActive && tvStartAtRandomPosition) {
                repeat(100) {
                    val duration = exoPlayer.duration
                    if (exoPlayer.playbackState == Player.STATE_READY && duration > 1_000L) {
                        exoPlayer.seekTo(kotlin.random.Random.nextLong(0L, duration))
                        return@LaunchedEffect
                    }
                    delay(100)
                }
            }
        }
        LaunchedEffect(exoPlayer, selectedQuality, tracksRevision) {
            // Zastosuj także „Auto”, aby usunąć limit jakości pozostawiony przez poprzedni wybór.
            applyRequestedQuality(exoPlayer, selectedQuality)
        }
        LaunchedEffect(exoPlayer, settings.quality) {
            if (selectedQuality != settings.quality) selectedQuality = settings.quality
        }
        LaunchedEffect(exoPlayer, settings.playbackSpeed) {
            exoPlayer.setPlaybackSpeed(settings.playbackSpeed.coerceIn(0.25f, 3f))
        }
        LaunchedEffect(exoPlayer, playerVolume) {
            exoPlayer.volume = playerVolume.coerceIn(0f, 1f)
            preferences.edit { putFloat("player_volume", playerVolume.coerceIn(0f, 1f)) }
        }

        LaunchedEffect(exoPlayer, sleepTimerEndAt) {
            if (sleepTimerEndAt <= 0L) {
                sleepTimerRemainingMs = 0L
                return@LaunchedEffect
            }
            while (sleepTimerEndAt > 0L) {
                val remaining = (sleepTimerEndAt - System.currentTimeMillis()).coerceAtLeast(0L)
                sleepTimerRemainingMs = remaining
                if (remaining == 0L) {
                    exoPlayer.pause()
                    isPlaying = false
                    sleepTimerEndAt = 0L
                    Toast.makeText(context, "Timer usypiania zatrzymał odtwarzanie.", Toast.LENGTH_LONG).show()
                    break
                }
                delay(1_000L)
            }
        }
        LaunchedEffect(exoPlayer, currentItem.id, abLoopStartMs, abLoopEndMs) {
            if (abLoopStartMs < 0L || abLoopEndMs <= abLoopStartMs) {
                return@LaunchedEffect
            }
            while (true) {
                if (
                    exoPlayer.isPlaying &&
                    exoPlayer.playbackState == Player.STATE_READY &&
                    exoPlayer.currentPosition >= abLoopEndMs
                ) {
                    exoPlayer.seekTo(abLoopStartMs)
                    currentPos = abLoopStartMs
                }
                delay(100L)
            }
        }
        LaunchedEffect(exoPlayer, settings.subtitleLanguage, settings.hearingImpaired) {
            val preferredLanguage = subtitleLanguageTag(settings.subtitleLanguage)
            val params = exoPlayer.trackSelectionParameters.buildUpon()
            params.setPreferredTextLanguage(preferredLanguage)
            params.setPreferredTextRoleFlags(
                if (settings.hearingImpaired) C.ROLE_FLAG_CAPTION else 0
            )
            exoPlayer.trackSelectionParameters = params.build()
        }
        LaunchedEffect(showControls, isPlaying, currentItem.id, controlsInteractionVersion, isControlsLocked, playerLayoutStyle) {
            if (
                showControls &&
                isPlaying &&
                settings.autoHidePlayerControls &&
                playerLayoutStyle != "Zawsze widoczne" &&
                !isControlsLocked
            ) {
                delay(settings.playerControlsHideSeconds.coerceIn(5, 60).seconds)
                showControls = false
            }
        }
        LaunchedEffect(currentItem.id, currentItem.uri, seekPreviewTargetMs) {
            val targetMs = seekPreviewTargetMs ?: run {
                seekPreviewBitmap = null
                return@LaunchedEffect
            }
            if (currentItem.source != SOURCE_LOCAL) {
                seekPreviewBitmap = null
                return@LaunchedEffect
            }
            delay(180L)
            val frame = withContext(Dispatchers.IO) {
                runCatching {
                    val retriever = MediaMetadataRetriever()
                    try {
                        retriever.setDataSource(context, Uri.parse(currentItem.uri))
                        retriever.getFrameAtTime(
                            targetMs.coerceAtLeast(0L) * 1_000L,
                            MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                        )
                    } finally {
                        retriever.release()
                    }
                }.getOrNull()
            }
            if (seekPreviewTargetMs == targetMs) seekPreviewBitmap = frame
        }
        val latestCurrentItem by androidx.compose.runtime.rememberUpdatedState(currentItem)
        val latestOnHistoryUpdate by androidx.compose.runtime.rememberUpdatedState(onHistoryUpdate)
        val abLoopActive = abLoopStartMs >= 0L && abLoopEndMs > abLoopStartMs
        LaunchedEffect(exoPlayer, currentItem.id, settings.autoNextEpisode, settings.autoSkipIntroOutro, settings.rememberPosition, abLoopActive) {
            var lastSavedPosition = -1L
            var lastHistorySavedPos = -1L
            var lastHistorySavedTime = 0L
            while (true) {
                val pos = exoPlayer.currentPosition
                val dur = exoPlayer.duration.coerceAtLeast(0L)
                val playingNow = exoPlayer.isPlaying
                if (settings.autoSkipIntroOutro && playingNow) {
                    val introStart = currentItem.introStartMs
                    val introEnd = currentItem.introEndMs
                    val outroStart = currentItem.outroStartMs
                    val outroEnd = currentItem.outroEndMs
                    val skipTarget = when {
                        introStart != null && introEnd != null && introEnd > introStart && pos >= introStart && pos < introEnd -> introEnd
                        outroStart != null && outroEnd != null && outroEnd > outroStart && pos >= outroStart && pos < outroEnd -> outroEnd
                        else -> null
                    }
                    val safeTarget = skipTarget?.let { if (dur > 0L) it.coerceAtMost(dur) else it }
                    if (safeTarget != null && safeTarget > pos) {
                        exoPlayer.seekTo(safeTarget)
                        currentPos = safeTarget
                        videoDuration = dur
                        if (settings.rememberPosition) {
                            preferences.edit { putLong(positionKey(currentItem), safeTarget) }
                            saveResumePoint(safeTarget, dur)
                        }
                        lastSavedPosition = safeTarget
                        delay(500.milliseconds)
                        continue
                    }
                }
                currentPos = pos
                videoDuration = dur
                isPlaying = playingNow

                if (settings.rememberPosition &&
                    pos > 0L &&
                    (lastSavedPosition < 0L || kotlin.math.abs(pos - lastSavedPosition) >= 1500L)
                ) {
                    preferences.edit {
                        putLong(positionKey(currentItem), pos)
                        if (dur > 0L) putLong(durationKey(currentItem), dur)
                    }
                    saveResumePoint(pos, dur)
                    lastSavedPosition = pos
                }
                val now = System.currentTimeMillis()
                if (playingNow && pos > 0L &&
                    (lastHistorySavedPos < 0L || kotlin.math.abs(pos - lastHistorySavedPos) >= 5_000L || now - lastHistorySavedTime >= 10_000L)
                ) {
                    latestOnHistoryUpdate(HistoryEntry(
                        itemId = currentItem.id,
                        title = currentItem.name,
                        profileId = profileId,
                        timestamp = now,
                        positionMs = pos,
                        durationMs = dur,
                        episodeInfo = if (currentItem.season != null && currentItem.episode != null) "S${currentItem.season}E${currentItem.episode}" else null
                    ))
                    lastHistorySavedPos = pos
                    lastHistorySavedTime = now
                }
                if (!abLoopActive && !autoNextCancelled && playingNow && dur > 0L && pos >= dur - 1_500L && onPlayNext != null) {
                    val queuedItem = takeNextPlaybackQueueItem()
                    if (queuedItem != null) {
                        onPlayNext(queuedItem)
                        break
                    }
                    if (settings.autoNextEpisode) {
                        val nextEp = findNextEpisodeItem(currentItem, allFiles)
                        if (nextEp != null) {
                            onPlayNext(nextEp)
                            break
                        }
                    }
                }
                delay(1000.milliseconds)
            }
        }
        DisposableEffect(fullscreen) {
            val activity =
                context as? ComponentActivity
            val window =
                activity?.window
            if (window != null) {
                val controller =
                    WindowCompat.getInsetsController(
                        window,
                        window.decorView
                    )
                if (fullscreen) {
                    controller.hide(
                        WindowInsetsCompat.Type.systemBars()
                    )
                    controller.systemBarsBehavior =
                        androidx.core.view.WindowInsetsControllerCompat
                            .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                } else {
                    controller.show(
                        WindowInsetsCompat.Type.systemBars()
                    )
                }
            }
            onDispose {
            }
        }
        DisposableEffect(exoPlayer) {
            onDispose {
                val finalPos = exoPlayer.currentPosition.coerceAtLeast(0L)
                val finalDur = exoPlayer.duration.coerceAtLeast(0L)
                val finalItem = latestCurrentItem
                if (settings.rememberPosition) {
                    preferences.edit {
                        putLong(
                            positionKey(finalItem),
                            finalPos
                        )
                        if (finalDur > 0L) putLong(durationKey(finalItem), finalDur)
                    }
                }
                if (finalPos > 0L) {
                    latestOnHistoryUpdate(HistoryEntry(
                        itemId = finalItem.id,
                        title = finalItem.name,
                        profileId = profileId,
                        timestamp = System.currentTimeMillis(),
                        positionMs = finalPos,
                        durationMs = finalDur,
                        episodeInfo = if (finalItem.season != null && finalItem.episode != null) "S${finalItem.season}E${finalItem.episode}" else null
                    ))
                }

                val activity =
                    context as? ComponentActivity
                val window =
                    activity?.window
                if (window != null) {
                    val controller =
                        WindowCompat.getInsetsController(
                            window,
                            window.decorView
                        )
                    controller.show(
                        WindowInsetsCompat.Type.systemBars()
                    )
                }
                exoPlayer.release()
            }
        }
        BackHandler {
            if (fullscreen) {
                fullscreen = false
            } else {
                onBack()
            }
        }
        val nextEpisode = remember(currentItem, allFiles) {
            findNextEpisodeItem(currentItem, allFiles)
        }
        Scaffold(
            topBar = {
                if (!fullscreen && !isControlsLocked && !isPipMode) {
                    TopAppBar(
                        title = { Text(currentItem.name) },
                        actions = {
                            if (tvModeActive) {
                                Box {
                                    TextButton(onClick = { showTvChannelMenu = true }) {
                                        Text("Zmień kanał")
                                    }
                                    DropdownMenu(
                                        expanded = showTvChannelMenu,
                                        onDismissRequest = { showTvChannelMenu = false }
                                    ) {
                                        if (tvChannels.isEmpty()) {
                                            DropdownMenuItem(
                                                text = { Text("Brak skonfigurowanych kanałów") },
                                                onClick = { showTvChannelMenu = false }
                                            )
                                        } else {
                                            tvChannels.forEach { channel ->
                                                DropdownMenuItem(
                                                    text = { Text(channel.name) },
                                                    onClick = {
                                                        showTvChannelMenu = false
                                                        onChangeTvChannel?.invoke(channel)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    )
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (fullscreen || isPipMode) PaddingValues(0.dp) else padding)
                    .background(Color.Black)
            ) {
                AndroidView(
                    factory = { ctx ->
                        FrameLayout(ctx).apply {
                            val playerView = PlayerView(ctx).apply {
                                player = exoPlayer
                                useController = VIDEA_TV_BUILD
                                isFocusable = VIDEA_TV_BUILD
                                isFocusableInTouchMode = VIDEA_TV_BUILD
                                subtitleView?.apply {
                                    setApplyEmbeddedStyles(false)
                                    setApplyEmbeddedFontSizes(false)
                                    setFixedTextSize(
                                        TypedValue.COMPLEX_UNIT_SP,
                                        when (settings.subtitleSize) {
                                            "Mały" -> 14f
                                            "Duży" -> 22f
                                            "Bardzo duży" -> 28f
                                            else -> 18f
                                        }
                                    )
                                    val subtitleBackground = if (settings.subtitleBackground) 0x99000000.toInt() else android.graphics.Color.TRANSPARENT
                                    val subtitleTextColor = when (settings.subtitleTextColor) {
                                        "Żółty" -> android.graphics.Color.YELLOW
                                        "Cyjan" -> android.graphics.Color.CYAN
                                        "Zielony" -> android.graphics.Color.GREEN
                                        else -> android.graphics.Color.WHITE
                                    }
                                    val subtitleEdgeType = when (settings.subtitleOutline) {
                                        "Cień" -> CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW
                                        "Brak" -> CaptionStyleCompat.EDGE_TYPE_NONE
                                        else -> CaptionStyleCompat.EDGE_TYPE_OUTLINE
                                    }
                                    setStyle(
                                        CaptionStyleCompat(
                                            subtitleTextColor,
                                            subtitleBackground,
                                            android.graphics.Color.TRANSPARENT,
                                            subtitleEdgeType,
                                            android.graphics.Color.BLACK,
                                            null
                                        )
                                    )
                                }
                            }
                            playerViewRef = playerView
                            playerView.addOnLayoutChangeListener { view, _, _, _, _, _, _, _, _ ->
                                context.findVideaMainActivity()?.updatePipPlaybackState(
                                    exoPlayer.isPlaying && settings.pictureInPicture,
                                    view
                                )
                            }
                            if (VIDEA_TV_BUILD) {
                                playerView.requestFocus()
                            }
                            addView(
                                playerView,
                                FrameLayout.LayoutParams(
                                    FrameLayout.LayoutParams.MATCH_PARENT,
                                    FrameLayout.LayoutParams.MATCH_PARENT
                                )
                            )
                        }
                    },
                    update = { frame ->
                        val playerView = frame.getChildAt(0) as? PlayerView
                        if (playerView != null) {
                            if (playerView.player !== exoPlayer) {
                                playerView.player = exoPlayer
                            }
                            playerView.setOnClickListener {
                                if (!isControlsLocked) {
                                    if (videoDuration > 0L && videoDuration - currentPos <= 15_000L) autoNextCancelled = true
                                    controlsInteractionVersion++
                                    showControls = !showControls
                                }
                            }
                        }
                        playerView?.subtitleView?.apply {
                            setApplyEmbeddedStyles(false)
                            setApplyEmbeddedFontSizes(false)
                            setFixedTextSize(
                                TypedValue.COMPLEX_UNIT_SP,
                                when (settings.subtitleSize) {
                                    "Mały" -> 14f
                                    "Duży" -> 22f
                                    "Bardzo duży" -> 28f
                                    else -> 18f
                                }
                            )
                            val subtitleBackground = if (settings.subtitleBackground) 0x99000000.toInt() else android.graphics.Color.TRANSPARENT
                            val subtitleTextColor = when (settings.subtitleTextColor) {
                                "Żółty" -> android.graphics.Color.YELLOW
                                "Cyjan" -> android.graphics.Color.CYAN
                                "Zielony" -> android.graphics.Color.GREEN
                                else -> android.graphics.Color.WHITE
                            }
                            val subtitleEdgeType = when (settings.subtitleOutline) {
                                "Cień" -> CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW
                                "Brak" -> CaptionStyleCompat.EDGE_TYPE_NONE
                                else -> CaptionStyleCompat.EDGE_TYPE_OUTLINE
                            }
                            setStyle(
                                CaptionStyleCompat(
                                    subtitleTextColor,
                                    subtitleBackground,
                                    android.graphics.Color.TRANSPARENT,
                                    subtitleEdgeType,
                                    android.graphics.Color.BLACK,
                                    null
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = zoom
                            scaleY = zoom
                        }
                        .focusable(VIDEA_TV_BUILD)
                        .onKeyEvent { event ->
                            val nativeEvent = event.nativeKeyEvent
                            if (nativeEvent.action != android.view.KeyEvent.ACTION_DOWN) {
                                false
                            } else if (VIDEA_TV_BUILD && playerViewRef?.dispatchKeyEvent(nativeEvent) == true) {
                                true
                            } else {
                                val seekStep = settings.seekIntervalSeconds.coerceIn(5, 60) * 1_000L
                                when (nativeEvent.keyCode) {
                                    android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                    android.view.KeyEvent.KEYCODE_MEDIA_REWIND -> {
                                        val target = (exoPlayer.currentPosition - seekStep).coerceAtLeast(0L)
                                        exoPlayer.seekTo(target)
                                        currentPos = target
                                        showControls = true
                                        true
                                    }
                                    android.view.KeyEvent.KEYCODE_DPAD_RIGHT,
                                    android.view.KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
                                        val target = (exoPlayer.currentPosition + seekStep).let {
                                            if (exoPlayer.duration > 0L) it.coerceAtMost(exoPlayer.duration) else it
                                        }
                                        exoPlayer.seekTo(target)
                                        currentPos = target
                                        showControls = true
                                        true
                                    }
                                    android.view.KeyEvent.KEYCODE_SPACE,
                                    android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                                        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                        showControls = true
                                        true
                                    }
                                    android.view.KeyEvent.KEYCODE_MEDIA_PLAY -> {
                                        exoPlayer.play()
                                        showControls = true
                                        true
                                    }
                                    android.view.KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                                        exoPlayer.pause()
                                        showControls = true
                                        true
                                    }
                                    android.view.KeyEvent.KEYCODE_F -> {
                                        fullscreen = !fullscreen
                                        showControls = true
                                        true
                                    }
                                    android.view.KeyEvent.KEYCODE_B -> {
                                        addPlaybackMarker(false)
                                        showControls = true
                                        true
                                    }
                                    android.view.KeyEvent.KEYCODE_I -> {
                                        showPlaybackInfoDialog = true
                                        showControls = true
                                        true
                                    }
                                    android.view.KeyEvent.KEYCODE_S -> {
                                        showSleepTimerDialog = true
                                        showControls = true
                                        true
                                    }
                                    else -> false
                                }
                            }
                        }
                        .pointerInput(settings.pinchToZoom) {
                            if (settings.pinchToZoom) {
                                detectTransformGestures { _, _, zoomChange, _ ->
                                    zoom = (zoom * zoomChange).coerceIn(1f, 3f)
                                }
                            }
                        }
                        .pointerInput(isControlsLocked, settings.doubleTapSeek) {
                            if (!isControlsLocked) {
                                detectTapGestures(
                                    onTap = {
                                        // Tap obsługuje natywny PlayerView, bo AndroidView przechwytuje dotyk przed Compose.
                                    },
                                    onDoubleTap = { offset ->
                                        if (videoDuration > 0L && videoDuration - currentPos <= 15_000L) autoNextCancelled = true
                                        controlsInteractionVersion++
                                        showControls = true
                                        if (settings.doubleTapSeek) {
                                            val isLeft = offset.x < size.width / 2
                                            if (isLeft) {
                                                val seekMs = settings.seekIntervalSeconds.coerceIn(5, 60) * 1000L
                                                val newPos = (exoPlayer.currentPosition - seekMs).coerceAtLeast(0L)
                                                exoPlayer.seekTo(newPos)
                                                currentPos = newPos
                                                if (videoDuration > 0L && videoDuration - currentPos <= 15_000L) autoNextCancelled = true
                                                tapNotice = " -${settings.seekIntervalSeconds}s"
                                            } else {
                                                val seekMs = settings.seekIntervalSeconds.coerceIn(5, 60) * 1000L
                                                val newPos = (exoPlayer.currentPosition + seekMs).let {
                                                    if (videoDuration > 0L) it.coerceAtMost(videoDuration) else it
                                                }
                                                exoPlayer.seekTo(newPos)
                                                currentPos = newPos
                                                if (videoDuration > 0L && videoDuration - currentPos <= 15_000L) autoNextCancelled = true
                                                tapNotice = "+${settings.seekIntervalSeconds}s"
                                            }
                                        }
                                    }
                                )
                            }
                        }
                )
                tapNotice?.let { notice ->
                    LaunchedEffect(notice) {
                        delay(800.milliseconds)
                        tapNotice = null
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(notice, color = Color.White, style = MaterialTheme.typography.titleLarge)
                    }
                }
                if (isControlsLocked) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                    ) {
                        Button(
                            onClick = {
                                isControlsLocked = false
                                showControls = true
                                controlsInteractionVersion++
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.6f))
                        ) {
                            Text(" Odblokuj")
                        }
                    }
                } else {
                    AnimatedVisibility(
                        visible = showControls,
                        enter = if (playerMotionMode == "Wyłączone") EnterTransition.None else fadeIn(tween(if (playerMotionMode == "Szybkie") 100 else 180)) + slideInVertically(tween(if (playerMotionMode == "Szybkie") 100 else 180)) { it / 5 },
                        exit = if (playerMotionMode == "Wyłączone") ExitTransition.None else fadeOut(tween(if (playerMotionMode == "Szybkie") 80 else 130)) + slideOutVertically(tween(if (playerMotionMode == "Szybkie") 80 else 130)) { it / 6 }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.5f), androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = onBack) {
                                    Text("← Wróć", color = Color.White)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val castableAddress = currentItem.streamUrl?.takeIf { it.isNotBlank() } ?: currentItem.uri
                                    if (castableAddress.startsWith("http://", ignoreCase = true) ||
                                        castableAddress.startsWith("https://", ignoreCase = true)
                                    ) {
                                        AndroidView(
                                            factory = { viewContext ->
                                                MediaRouteButton(viewContext).apply {
                                                    runCatching { CastButtonFactory.setUpMediaRouteButton(viewContext.applicationContext, this) }
                                                }
                                            },
                                            modifier = Modifier.size(48.dp)
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            playerSubtitleLauncher.launch(
                                                arrayOf(
                                                    "*/*",
                                                    "text/*",
                                                    "application/x-subrip",
                                                    "application/vtt"
                                                )
                                            )
                                        }
                                    ) {
                                        Text(
                                            if (currentItem.localSubtitlePath == null) " Napisy" else " Zmień napisy",
                                            color = Color.White
                                        )
                                    }
                                    TextButton(onClick = {
                                        showControls = true
                                        showTracksDialog = true
                                    }) {
                                        Text("Audio/CC", color = Color.White)
                                    }
                                    TextButton(onClick = {
                                        showControls = true
                                        showVolumeDialog = true
                                    }) {
                                        Text(if (playerVolume <= 0f) "Wyciszono" else "Głośność", color = Color.White)
                                    }
                                    TextButton(onClick = {
                                        showControls = true
                                        showResumePointsDialog = true
                                    }) {
                                        Text("Wznowienia", color = Color.White)
                                    }
                                    TextButton(onClick = {
                                        showControls = true
                                        showMarkersDialog = true
                                    }) {
                                        Text("Znaczniki", color = Color.White)
                                    }
                                    TextButton(onClick = {
                                        showControls = true
                                        showPlaybackInfoDialog = true
                                    }) {
                                        Text("Info", color = Color.White)
                                    }
                                    TextButton(onClick = {
                                        showControls = true
                                        showSleepTimerDialog = true
                                    }) {
                                        Text(
                                            if (sleepTimerEndAt > 0L) "Timer ${formatPosition(sleepTimerRemainingMs)}" else "Timer",
                                            color = Color.White
                                        )
                                    }
                                    TextButton(onClick = {
                                        showControls = true
                                        showQualityDialog = true
                                    }) {
                                        Text(" $selectedQuality", color = Color.White)
                                    }
                                    if (zoom > 1.01f) {
                                        TextButton(onClick = {
                                            zoom = 1f
                                            showControls = true
                                        }) {
                                            Text("1×", color = Color.White)
                                        }
                                    }
                                    TextButton(onClick = { isControlsLocked = true }) {
                                        Text("Zablokuj", color = Color.White)
                                    }
                                    TextButton(onClick = {
                                        showControls = true
                                        fullscreen = !fullscreen
                                    }) {
                                        Text("⛶", color = Color.White)
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        showControls = true
                                        exoPlayer.seekTo(0L)
                                        currentPos = 0L
                                        if (!exoPlayer.isPlaying) exoPlayer.play()
                                    }
                                ) {
                                    Text("↺", color = Color.White, style = MaterialTheme.typography.headlineMedium)
                                }
                                Spacer(modifier = Modifier.width(18.dp))
                                Button(
                                    modifier = Modifier.height(if (playerLayoutStyle == "Duże przyciski") 76.dp else 56.dp),
                                    onClick = {
                                        showControls = true
                                        if (videoDuration > 0L && videoDuration - currentPos <= 15_000L) autoNextCancelled = true
                                        controlsInteractionVersion++
                                        if (exoPlayer.isPlaying) {
                                            exoPlayer.pause()
                                            isPlaying = false
                                        } else {
                                            exoPlayer.play()
                                            isPlaying = true
                                        }
                                    }
                                ) {
                                    Text(
                                        if (isPlaying) "Ⅱ" else "▶",
                                        style = if (playerLayoutStyle == "Duże przyciski") {
                                            MaterialTheme.typography.headlineLarge
                                        } else {
                                            MaterialTheme.typography.headlineMedium
                                        }
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                TextButton(
                                    onClick = {
                                        showControls = true
                                        showPlaybackQueueDialog = true
                                    }
                                ) {
                                    Text("Kolejka", color = Color.White)
                                }
                                if (settings.frameByFrame) {
                                    Spacer(modifier = Modifier.width(18.dp))
                                    TextButton(
                                        onClick = {
                                            showControls = true
                                            val nextFrame = (exoPlayer.currentPosition + 42L)
                                                .coerceAtMost(videoDuration)
                                            exoPlayer.pause()
                                            exoPlayer.seekTo(nextFrame)
                                            currentPos = nextFrame
                                        }
                                    ) {
                                        Text("Klatka +", color = Color.White, style = MaterialTheme.typography.titleLarge)
                                    }
                                }
                                if (settings.pictureInPicture &&
                                    android.os.Build.VERSION.SDK_INT   >= android.os.Build.VERSION_CODES.O
                                ) {
                                    Spacer(modifier = Modifier.width(18.dp))
                                    TextButton(
                                        onClick = {
                                            showControls = true
                                            val activity = context.findVideaMainActivity()
                                            if (activity != null) {
                                                if (!exoPlayer.isPlaying) {
                                                    Toast.makeText(context, "Wznów odtwarzanie, aby włączyć obraz w obrazie.", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    activity.updatePipPlaybackState(true, playerViewRef)
                                                    runCatching {
                                                        activity.enterPictureInPictureMode()
                                                    }.onFailure {
                                                        Toast.makeText(context, "Nie udało się uruchomić trybu obraz w obrazie.", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            }
                                        }
                                    ) {
                                        Text("▣", color = Color.White, style = MaterialTheme.typography.titleLarge)
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.6f), androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                if (nextEpisode != null && videoDuration > 0L && videoDuration - currentPos <= 15000L) {
                                    val secondsRemaining = ((videoDuration - currentPos) / 1000L).coerceAtLeast(0L)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            when {
                                                settings.autoNextEpisode && autoNextCancelled -> "Autoodtwarzanie anulowane: ${nextEpisode.name}"
                                                settings.autoNextEpisode -> "Następny odcinek za ${secondsRemaining}s: ${nextEpisode.name}"
                                                else -> "Następny odcinek: ${nextEpisode.name}"
                                            },
                                            color = Color.Yellow,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (settings.autoNextEpisode && !autoNextCancelled) {
                                            TextButton(onClick = { autoNextCancelled = true }) {
                                                Text("ANULUJ", color = Color.White)
                                            }
                                        }
                                        Button(
                                            onClick = { onPlayNext?.invoke(nextEpisode) }
                                        ) {
                                            Text("ODTWÓRZ TERAZ")
                                        }
                                    }
                                }
                                if (seekPreviewTargetMs != null && seekPreviewBitmap != null) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Image(
                                            bitmap = seekPreviewBitmap!!.asImageBitmap(),
                                            contentDescription = "Podgląd klatki przy przewijaniu",
                                            modifier = Modifier.width(196.dp).height(110.dp).clip(RoundedCornerShape(8.dp))
                                        )
                                        Text(
                                            formatPosition(seekPreviewTargetMs ?: currentPos),
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(formatPosition(currentPos), color = Color.White, style = MaterialTheme.typography.bodySmall)
                                    Slider(
                                        value = currentPos.toFloat(),
                                        onValueChange = { targetPos ->
                                            if (videoDuration > 0L && videoDuration - targetPos.toLong() <= 15_000L) autoNextCancelled = true
                                            controlsInteractionVersion++
                                            currentPos = targetPos.toLong().coerceIn(0L, videoDuration.coerceAtLeast(0L))
                                            seekPreviewTargetMs = currentPos
                                            if (videoDuration > 0L && videoDuration - currentPos <= 15_000L) autoNextCancelled = true
                                        },
                                        onValueChangeFinished = {
                                            exoPlayer.seekTo(currentPos)
                                            seekPreviewTargetMs = null
                                            seekPreviewBitmap = null
                                        },
                                        valueRange = 0f..(videoDuration.toFloat().coerceAtLeast(1f)),
                                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                                    )
                                    Text(formatPosition(videoDuration), color = Color.White, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
                if (showTracksDialog) {
                    val audioGroups = exoPlayer.currentTracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
                    val textGroups = exoPlayer.currentTracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }
                    AlertDialog(
                        onDismissRequest = { showTracksDialog = false },
                        title = { Text("Ścieżki audio i napisy") },
                        text = {
                            LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                                item {
                                    Text("Audio", style = MaterialTheme.typography.titleMedium)
                                }
                                if (audioGroups.isEmpty()) {
                                    item { Text("Brak dodatkowych ścieżek audio.") }
                                } else {
                                    audioGroups.forEach { group ->
                                        for (trackIndex in 0 until group.mediaTrackGroup.length) {
                                            val format = group.getTrackFormat(trackIndex)
                                            item {
                                                TextButton(
                                                    onClick = {
                                                        exoPlayer.trackSelectionParameters =
                                                            exoPlayer.trackSelectionParameters
                                                                .buildUpon()
                                                                .setOverrideForType(
                                                                    TrackSelectionOverride(group.mediaTrackGroup, trackIndex)
                                                                )
                                                                .build()
                                                        preferences.edit {
                                                            putString("audioTrackLanguage", format.language)
                                                        }
                                                        showTracksDialog = false
                                                    },
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(" ${format.language ?: "Audio ${trackIndex + 1}"}")
                                                }
                                            }
                                        }
                                    }
                                }
                                item {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Napisy", style = MaterialTheme.typography.titleMedium)
                                }
                                item {
                                    TextButton(
                                        onClick = {
                                            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                                .buildUpon()
                                                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                                .build()
                                            preferences.edit { putBoolean("textTrackDisabled", true) }
                                            showTracksDialog = false
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text("Wyłącz napisy") }
                                }
                                if (textGroups.isEmpty()) {
                                    item { Text("Brak osadzonych napisów. Możesz dodać plik przyciskiem „Napisy”.") }
                                } else {
                                    textGroups.forEach { group ->
                                        for (trackIndex in 0 until group.mediaTrackGroup.length) {
                                            val format = group.getTrackFormat(trackIndex)
                                            item {
                                                TextButton(
                                                    onClick = {
                                                        exoPlayer.trackSelectionParameters =
                                                            exoPlayer.trackSelectionParameters
                                                                .buildUpon()
                                                                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                                                .setOverrideForType(
                                                                    TrackSelectionOverride(group.mediaTrackGroup, trackIndex)
                                                                )
                                                                .build()
                                                        preferences.edit {
                                                            putString("textTrackLanguage", format.language)
                                                            putBoolean("textTrackDisabled", false)
                                                        }
                                                        showTracksDialog = false
                                                    },
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(" ${format.language ?: "Napisy ${trackIndex + 1}"}")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showTracksDialog = false }) {
                                Text("ZAMKNIJ")
                            }
                        }
                    )
                }
                if (showVolumeDialog) {
                    AlertDialog(
                        onDismissRequest = { showVolumeDialog = false },
                        title = { Text("Głośność odtwarzacza") },
                        text = {
                            Column {
                                Text("${(playerVolume * 100).toInt()}%")
                                Slider(
                                    value = playerVolume,
                                    onValueChange = { playerVolume = it.coerceIn(0f, 1f) },
                                    valueRange = 0f..1f
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { playerVolume = 0f }) { Text("Wycisz") }
                                    OutlinedButton(onClick = { playerVolume = 0.5f }) { Text("50%") }
                                    OutlinedButton(onClick = { playerVolume = 1f }) { Text("100%") }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showVolumeDialog = false }) { Text("Gotowe") }
                        }
                    )
                }
                if (showResumePointsDialog) {
                    val visibleResumePoints = resumePoints.sortedByDescending { it.updatedAt }
                    AlertDialog(
                        onDismissRequest = { showResumePointsDialog = false },
                        title = { Text("Punkty wznowienia") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    "Videa przechowuje do 10 ostatnich sesji dla tego tytułu. Wybierz dowolny zapisany punkt, aby wrócić do innego miejsca."
                                )
                                if (visibleResumePoints.isEmpty()) {
                                    Text("Nie ma jeszcze zapisanych punktów. Videa doda pierwszy po kilku sekundach odtwarzania.")
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.heightIn(max = 360.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        items(visibleResumePoints, key = { it.id }) { point ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                TextButton(
                                                    onClick = {
                                                        activeResumePointId = point.id
                                                        exoPlayer.seekTo(point.positionMs)
                                                        currentPos = point.positionMs
                                                        saveResumePoint(point.positionMs, point.durationMs)
                                                        showResumePointsDialog = false
                                                        showControls = true
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Column(modifier = Modifier.fillMaxWidth()) {
                                                        Text(
                                                            "${formatPosition(point.positionMs)} / ${formatPosition(point.durationMs)}",
                                                            style = MaterialTheme.typography.titleSmall
                                                        )
                                                        Text(
                                                            "Zapis: ${SimpleDateFormat("dd.MM.yyyy HH:mm").format(Date(point.updatedAt))}",
                                                            style = MaterialTheme.typography.bodySmall
                                                        )
                                                    }
                                                }
                                                TextButton(onClick = { removeResumePoint(point.id) }) {
                                                    Text("Usuń")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showResumePointsDialog = false }) { Text("Gotowe") }
                        }
                    )
                }
                if (showPlaybackQueueDialog) {
                    AlertDialog(
                        onDismissRequest = { showPlaybackQueueDialog = false },
                        title = { Text("Kolejka odtwarzania") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "Teraz: ${currentItem.name}",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 2
                                )
                                if (playbackQueueItems.isEmpty()) {
                                    Text("Kolejka jest pusta. Dodaj filmy lub odcinki z biblioteki.")
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.heightIn(max = 320.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        items(playbackQueueItems, key = { it.id }) { queuedItem ->
                                            val queueIndex = playbackQueueIds.indexOf(queuedItem.id)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    "${queueIndex + 1}. ${queuedItem.name}",
                                                    modifier = Modifier.weight(1f),
                                                    maxLines = 2,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                                TextButton(
                                                    enabled = queueIndex > 0,
                                                    onClick = { movePlaybackQueueItem(queuedItem.id, -1) }
                                                ) { Text("↑") }
                                                TextButton(
                                                    enabled = queueIndex < playbackQueueIds.lastIndex,
                                                    onClick = { movePlaybackQueueItem(queuedItem.id, 1) }
                                                ) { Text("↓") }
                                                TextButton(
                                                    onClick = { savePlaybackQueue(playbackQueueIds.filterNot { it == queuedItem.id }) }
                                                ) { Text("×") }
                                            }
                                        }
                                    }
                                }
                                Button(
                                    onClick = {
                                        showPlaybackQueueDialog = false
                                        showQueuePickerDialog = true
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Dodaj z biblioteki")
                                }
                                TextButton(
                                    onClick = { savePlaybackQueue(emptyList()) },
                                    enabled = playbackQueueIds.isNotEmpty(),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Wyczyść kolejkę")
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showPlaybackQueueDialog = false }) { Text("Gotowe") }
                        }
                    )
                }
                if (showQueuePickerDialog) {
                    AlertDialog(
                        onDismissRequest = { showQueuePickerDialog = false },
                        title = { Text("Dodaj do kolejki") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Wybierz film lub odcinek. Kolejka jest zapisywana na tym urządzeniu.")
                                LazyColumn(
                                    modifier = Modifier.heightIn(max = 360.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    items(playbackQueueCandidates.sortedBy { it.name.lowercase() }, key = { it.id }) { candidate ->
                                        val alreadyQueued = candidate.id in playbackQueueIds
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                candidate.name,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 2,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                            TextButton(
                                                enabled = !alreadyQueued && playbackQueueIds.size < 100,
                                                onClick = {
                                                    addToPlaybackQueue(candidate)
                                                    showQueuePickerDialog = false
                                                    showPlaybackQueueDialog = true
                                                }
                                            ) {
                                                Text(if (alreadyQueued) "Dodano" else "Dodaj")
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showQueuePickerDialog = false }) { Text("Gotowe") }
                        }
                    )
                }
                if (showMarkersDialog) {
                    val visibleMarkers = playbackMarkers.sortedBy { it.positionMs }
                    AlertDialog(
                        onDismissRequest = { showMarkersDialog = false },
                        title = { Text("Zakładki i rozdziały") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = {
                                        addPlaybackMarker(false)
                                    }) { Text("Dodaj zakładkę") }
                                    OutlinedButton(onClick = {
                                        chapterTitle = "Rozdział ${playbackMarkers.count { it.isChapter } + 1}"
                                        showMarkersDialog = false
                                        showChapterNameDialog = true
                                    }) { Text("Dodaj rozdział") }
                                }
                                OutlinedButton(
                                    onClick = {
                                        toggleAbLoop()
                                        showControls = true
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        when {
                                            abLoopStartMs < 0L -> "Ustaw punkt A pętli A–B"
                                            abLoopEndMs < 0L -> "Ustaw punkt B (A: ${formatPosition(abLoopStartMs)})"
                                            else -> "Wyłącz pętlę A–B (${formatPosition(abLoopStartMs)}–${formatPosition(abLoopEndMs)})"
                                        }
                                    )
                                }
                                if (visibleMarkers.isEmpty()) {
                                    Text("Nie zapisano jeszcze zakładek ani rozdziałów.")
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.heightIn(max = 360.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        items(visibleMarkers, key = { it.id }) { marker ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                TextButton(
                                                    onClick = {
                                                        exoPlayer.seekTo(marker.positionMs)
                                                        currentPos = marker.positionMs
                                                        showMarkersDialog = false
                                                        showControls = true
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Column(modifier = Modifier.fillMaxWidth()) {
                                                        Text(
                                                            "${if (marker.isChapter) "Rozdział" else "Zakładka"} • ${formatPosition(marker.positionMs)}",
                                                            style = MaterialTheme.typography.labelSmall
                                                        )
                                                        Text(marker.title, style = MaterialTheme.typography.bodyMedium)
                                                    }
                                                }
                                                TextButton(onClick = { removePlaybackMarker(marker.id) }) {
                                                    Text("Usuń")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showMarkersDialog = false }) { Text("Gotowe") }
                        }
                    )
                }
                if (showChapterNameDialog) {
                    AlertDialog(
                        onDismissRequest = { showChapterNameDialog = false },
                        title = { Text("Nowy rozdział") },
                        text = {
                            OutlinedTextField(
                                value = chapterTitle,
                                onValueChange = { chapterTitle = it.take(100) },
                                label = { Text("Nazwa rozdziału") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                if (chapterTitle.isNotBlank()) addPlaybackMarker(true, chapterTitle)
                                showChapterNameDialog = false
                            }) { Text("Dodaj") }
                        },
                        dismissButton = {
                            TextButton(onClick = { showChapterNameDialog = false }) { Text("Anuluj") }
                        }
                    )
                }
                if (showSleepTimerDialog) {
                    AlertDialog(
                        onDismissRequest = { showSleepTimerDialog = false },
                        title = { Text("Timer usypiania") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    if (sleepTimerEndAt > 0L) "Pozostało: ${formatPosition(sleepTimerRemainingMs)}"
                                    else "Wybierz, kiedy Videa ma zatrzymać odtwarzanie."
                                )
                                listOf(15, 30, 45, 60, 90).forEach { minutes ->
                                    TextButton(
                                        onClick = {
                                            sleepTimerEndAt = System.currentTimeMillis() + minutes * 60_000L
                                            showSleepTimerDialog = false
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text("$minutes minut") }
                                }
                                if (sleepTimerEndAt > 0L) {
                                    OutlinedButton(
                                        onClick = {
                                            sleepTimerEndAt = 0L
                                            showSleepTimerDialog = false
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text("Wyłącz timer") }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showSleepTimerDialog = false }) { Text("Zamknij") }
                        }
                    )
                }
                if (showPlaybackInfoDialog) {
                    val videoFormat = exoPlayer.videoFormat
                    val audioFormat = exoPlayer.audioFormat
                    val playbackStateLabel = when (exoPlayer.playbackState) {
                        Player.STATE_IDLE -> "Bezczynny"
                        Player.STATE_BUFFERING -> "Buforowanie"
                        Player.STATE_READY -> if (exoPlayer.isPlaying) "Odtwarzanie" else "Wstrzymano"
                        Player.STATE_ENDED -> "Zakończono"
                        else -> "Nieznany"
                    }
                    AlertDialog(
                        onDismissRequest = { showPlaybackInfoDialog = false },
                        title = { Text("Informacje o odtwarzaniu") },
                        text = {
                            Column(
                                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(currentItem.name, style = MaterialTheme.typography.titleMedium)
                                Text("Źródło: ${currentItem.source}")
                                Text("Stan: $playbackStateLabel")
                                Text("Pozycja: ${formatPosition(exoPlayer.currentPosition)} / ${formatPosition(exoPlayer.duration.coerceAtLeast(0L))}")
                                Text("Bufor: ${formatPosition(exoPlayer.bufferedPosition.coerceAtLeast(0L))}")
                                Text("Prędkość: ${exoPlayer.playbackParameters.speed}×")
                                Text("Obraz: ${videoFormat?.let { "${it.width} × ${it.height}" } ?: "Brak informacji"}")
                                Text("Kodek obrazu: ${videoFormat?.sampleMimeType ?: "—"}")
                                Text("Bitrate obrazu: ${videoFormat?.bitrate?.takeIf { it > 0 }?.let { "${it / 1000} kb/s" } ?: "—"}")
                                Text("Klatkaż: ${videoFormat?.frameRate?.takeIf { it > 0f }?.let { "$it fps" } ?: "—"}")
                                Text("Audio: ${audioFormat?.sampleMimeType ?: "—"}")
                                Text("Kanały audio: ${audioFormat?.channelCount?.takeIf { it > 0 }?.toString() ?: "—"}")
                                Text("Język audio: ${audioFormat?.language ?: "—"}")
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showPlaybackInfoDialog = false }) { Text("Gotowe") }
                        }
                    )
                }
                if (showQualityDialog) {
                    AlertDialog(
                        onDismissRequest = { showQualityDialog = false },
                        title = { Text("Wybierz jakość") },
                        text = {
                            Column {
                                QUALITY_OPTIONS.forEach { q ->
                                    TextButton(
                                        onClick = {
                                            selectedQuality = q
                                            val updatedSettings = settings.copy(quality = q)
                                            onSettingsChange(updatedSettings)
                                            zapiszUstawieniaProfilu(preferences, profileId, updatedSettings)
                                            preferences.edit { putString("quality", q) }
                                            applyRequestedQuality(exoPlayer, q)
                                            showQualityDialog = false
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(if (q == selectedQuality) "✓ $q" else q)
                                    }
                                }
                            }
                        },
                        confirmButton = {},
                        dismissButton = {
                            TextButton(onClick = { showQualityDialog = false }) {
                                Text("ZAMKNIJ")
                            }
                        }
                    )
                }
            }
        }
    }
    @androidx.annotation.OptIn(UnstableApi::class)
    fun applyRequestedQuality(
        player: ExoPlayer,
        quality: String
    ) {
        val requestedHeight = qualityToHeight(quality)
        if (requestedHeight == null) {
            player.trackSelectionParameters =
                player.trackSelectionParameters
                    .buildUpon()
                    .setMinVideoSize(1, 1)
                    .setMaxVideoSize(Int.MAX_VALUE, Int.MAX_VALUE)
                    .build()
            return
        }
        // Traktuj wybraną rozdzielczość jako górny limit, nie jako wymóg
        // znalezienia ścieżki o dokładnie tej wysokości.
        player.trackSelectionParameters =
            player.trackSelectionParameters
                .buildUpon()
                .setMinVideoSize(1, 1)
                .setMaxVideoSize(Int.MAX_VALUE, requestedHeight)
                .build()
    }
    fun qualityToHeight(
        quality: String
    ): Int? {
        return when (quality) {
            "144p" -> 144
            "240p" -> 240
            "360p" -> 360
            "480p" -> 480
            "720p" -> 720
            "1080p" -> 1080
            "1440p" -> 1440
            "2160p" -> 2160
            else -> null
        }
    }
    fun positionKey(
        item: LibraryItem
    ): String {
        return "position_${item.id}"
    }
    /* ========================================================= */
    /*                       FOLDERY                             */
    /* ========================================================= */
    @Composable
    fun FolderCard(
        folder: LibraryFolder,
        onClick: () -> Unit,
        onRename: () -> Unit,
        onDelete: () -> Unit
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .videaDpadFocusable().clickable {
                    onClick()
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Text(
                        "",
                        style =
                            MaterialTheme.typography
                                .headlineSmall
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    ) {
                        Text(
                            folder.name,
                            style =
                                MaterialTheme.typography
                                    .titleMedium
                        )
                        Text(
                            "Folder",
                            style =
                                MaterialTheme.typography
                                    .bodySmall
                        )
                    }
                }
                Row(
                    modifier =
                        Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.End
                ) {
                    TextButton(
                        onClick = onRename
                    ) {
                        Text("Zmień nazwę")
                    }
                    TextButton(
                        onClick = onDelete
                    ) {
                        Text("Usuń")
                    }
                }
            }
        }
    }
    @Composable
    fun ContinueWatchingSection(
        files: List<LibraryItem>,
        preferences: SharedPreferences,
        onPlay: (LibraryItem) -> Unit,
        modifier: Modifier = Modifier
    ) {
        val continueList = remember(files.toList(), preferences) {
            files.mapNotNull { item ->
                val resumeItem = if (item.isSeries) {
                    val episodes = seriesEpisodes(item)
                    val savedEpisode = item.lastWatchedEpisodeId?.let { episodeId ->
                        episodes.firstOrNull { it.id == episodeId }
                    }
                    val episode = savedEpisode?.takeIf { episode ->
                        val position = preferences.getLong("position_${episode.id}", 0L)
                        val duration = preferences.getLong("duration_${episode.id}", 0L)
                        position > 1000L && (duration == 0L || position < duration - 10000L)
                    } ?: episodes.asReversed().firstOrNull { episode ->
                        val position = preferences.getLong("position_${episode.id}", 0L)
                        val duration = preferences.getLong("duration_${episode.id}", 0L)
                        position > 1000L && (duration == 0L || position < duration - 10000L)
                    }
                    episode?.let { createEpisodeItem(item, it) }
                } else {
                    item
                }
                if (resumeItem == null) null else {
                    val pos = preferences.getLong(positionKey(resumeItem), 0L)
                    val dur = preferences.getLong(durationKey(resumeItem), 0L)
                    if (pos > 1000L && (dur == 0L || pos < dur - 10000L)) {
                        val progress = if (dur > 0L) (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f) else 0.1f
                        Triple(resumeItem, pos, progress)
                    } else null
                }
            }.sortedByDescending { (item, _, _) -> item.lastWatchedTimestamp }
        }
        if (continueList.isNotEmpty()) {
            Column(modifier = modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Text("Kontynuuj oglądanie", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items = continueList, key = { (item, _, _) -> item.id }) { (item, pos, progress) ->
                        Card(modifier = Modifier.width(220.dp).videaDpadFocusable().clickable { onPlay(item) }) {
                            Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                Text(item.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Od momentu: ${formatPosition(pos)}", style = MaterialTheme.typography.bodySmall)
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(6.dp))
                            }
                        }
                    }
                }
            }
        }
    }
    @Composable
    fun FolderCardGrid(
        folder: LibraryFolder,
        onClick: () -> Unit,
        onRename: () -> Unit,
        onDelete: () -> Unit
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .videaDpadFocusable()
                .clickable { onClick() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("📁", style = MaterialTheme.typography.displaySmall)
                Text(
                    folder.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextButton(onClick = onRename) { Text("Nazwa") }
                    TextButton(onClick = onDelete) { Text("Usuń") }
                }
            }
        }
    }
    @Composable
    fun FileCard(
        item: LibraryItem,
        settings: VideaSettings,
        onClick: () -> Unit,
        onDoubleClick: () -> Unit,
        onLongClick: () -> Unit,
        isSelected: Boolean,
        onDelete: () -> Unit,
        onRename: () -> Unit,
        onMove: () -> Unit,
        onDownloadSubtitle: () -> Unit,
        onAddLocalSubtitle: () -> Unit,
        onRemoveSubtitle: () -> Unit,
        onToggleFavorite: () -> Unit,
        onEditMetadata: (() -> Unit)? = null
    ) {
        FileCardGrid(
            item = item,
            settings = settings,
            onClick = onClick,
            onDoubleClick = onDoubleClick,
            onLongClick = onLongClick,
            isSelected = isSelected,
            onDelete = onDelete,
            onRename = onRename,
            onMove = onMove,
            onDownloadSubtitle = onDownloadSubtitle,
            onAddLocalSubtitle = onAddLocalSubtitle,
            onRemoveSubtitle = onRemoveSubtitle,
            onToggleFavorite = onToggleFavorite,
            onEditMetadata = onEditMetadata
        )
    }

    @Composable
    fun FileCardGrid(
        item: LibraryItem,
        settings: VideaSettings,
        onClick: () -> Unit,
        onDoubleClick: () -> Unit,
        onLongClick: () -> Unit,
        isSelected: Boolean,
        onDelete: () -> Unit,
        onRename: () -> Unit,
        onMove: () -> Unit,
        onDownloadSubtitle: () -> Unit,
        onAddLocalSubtitle: () -> Unit,
        onRemoveSubtitle: () -> Unit,
        onToggleFavorite: () -> Unit,
        onEditMetadata: (() -> Unit)? = null
    ) {
        var showMenu by remember { mutableStateOf(false) }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .combinedClickable(
                    onClick = onClick,
                    onDoubleClick = onDoubleClick,
                    onLongClick = onLongClick
                )
                .border(
                    width = if (isSelected) 2.dp else 0.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.72f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (settings.showPosters && !item.posterUri.isNullOrBlank()) {
                        AndroidView(
                            factory = { view ->
                                android.widget.ImageView(view).apply {
                                    scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                                    tag = item.posterUri
                                    setImageURI(item.posterUri.toUri())
                                }
                            },
                            update = { imageView ->
                                if (imageView.tag != item.posterUri) {
                                    imageView.tag = item.posterUri
                                    imageView.setImageURI(item.posterUri.toUri())
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            if (item.isSeries) "▤" else "▶",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(onClick = onToggleFavorite) {
                            Text(if (item.isFavorite) "★" else "☆")
                        }
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Text("⋮")
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(text = { Text("▶ Odtwórz") }, onClick = { showMenu = false; onClick() })
                                DropdownMenuItem(text = { Text("ⓘ File Center") }, onClick = { showMenu = false; onDoubleClick() })
                                if (onEditMetadata != null) {
                                    DropdownMenuItem(text = { Text("✎ Edytuj metadane") }, onClick = { showMenu = false; onEditMetadata() })
                                }
                                DropdownMenuItem(text = { Text(if (item.isFavorite) "Usuń z ulubionych" else "Dodaj do ulubionych") }, onClick = { showMenu = false; onToggleFavorite() })
                                DropdownMenuItem(text = { Text("Zmień nazwę") }, onClick = { showMenu = false; onRename() })
                                DropdownMenuItem(text = { Text("Przenieś") }, onClick = { showMenu = false; onMove() })
                                if (!item.subtitleUrl.isNullOrBlank() && item.localSubtitlePath == null) {
                                    DropdownMenuItem(text = { Text("Pobierz napisy") }, onClick = { showMenu = false; onDownloadSubtitle() })
                                }
                                DropdownMenuItem(text = { Text(if (item.localSubtitlePath == null) "Dodaj napisy" else "Zmień napisy") }, onClick = { showMenu = false; onAddLocalSubtitle() })
                                if (item.localSubtitlePath != null) {
                                    DropdownMenuItem(text = { Text("Usuń napisy") }, onClick = { showMenu = false; onRemoveSubtitle() })
                                }
                                DropdownMenuItem(text = { Text("Usuń element") }, onClick = { showMenu = false; onDelete() })
                            }
                        }
                    }
                }
                Text(
                    item.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                if (settings.showDescriptions && !item.description.isNullOrBlank()) {
                    Text(
                        item.description,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text(
                    buildString {
                        if (item.isSeries) append("${item.seasonCount} sezonów")
                        else append(if (item.source == SOURCE_LOCAL) "Plik lokalny" else item.source)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
    @Composable
    fun FileCenterDialog(
        libraryItem: LibraryItem,
        preferences: SharedPreferences,
        onDismiss: () -> Unit,
        onPlayFromStart: () -> Unit,
        onContinue: () -> Unit,
        onOpenSeries: () -> Unit,
        onRename: () -> Unit,
        onEditMetadata: () -> Unit,
        onMove: () -> Unit,
        onToggleFavorite: () -> Unit,
        onAddSubtitle: () -> Unit,
        onDelete: () -> Unit
    ) {
        val context = LocalContext.current
        val locale = LocalConfiguration.current.locales[0]
        val dateFormat = remember(locale) { SimpleDateFormat("dd.MM.yyyy HH:mm", locale) }
        val position = preferences.getLong(positionKey(libraryItem), 0L)
        val duration = preferences.getLong(durationKey(libraryItem), 0L)
        val progress = if (duration > 0L) (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
        val localAvailable = libraryItem.source != SOURCE_LOCAL || canReadLocalUri(context, libraryItem.uri)
        val technicalInfo = listOfNotNull(
            libraryItem.formatName?.let { "Format: $it" },
            libraryItem.resolutionFormatted?.let { "Rozdzielczość: $it" },
            libraryItem.durationFormatted?.let { "Czas trwania: $it" },
            libraryItem.fileSizeFormatted?.let { "Rozmiar: $it" }
        )
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Column {
                    Text("File Center • plik", style = MaterialTheme.typography.titleLarge)
                    Text(libraryItem.name, style = MaterialTheme.typography.bodyMedium)
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 560.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text("Odtwarzanie", style = MaterialTheme.typography.titleMedium)
                                if (libraryItem.isSeries) {
                                    Text("${libraryItem.seasonCount} sezonów • ${libraryItem.episodesPerSeason.sum()} odcinków")
                                    libraryItem.lastWatchedEpisodeId?.let { Text("Ostatni odcinek: $it", style = MaterialTheme.typography.bodySmall) }
                                    Button(onClick = onOpenSeries, modifier = Modifier.fillMaxWidth()) {
                                        Text("Otwórz serial")
                                    }
                                } else {
                                    if (position > 1000L) {
                                        Text("Postęp: ${formatPosition(position)} / ${if (duration > 0L) formatPosition(duration) else "?"}")
                                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(onClick = onContinue, modifier = Modifier.weight(1f)) {
                                                Text("Kontynuuj od ${formatPosition(position)}")
                                            }
                                            OutlinedButton(onClick = onPlayFromStart, modifier = Modifier.weight(1f)) {
                                                Text("Odtwórz od początku")
                                            }
                                        }
                                    } else {
                                        Button(onClick = onPlayFromStart, modifier = Modifier.fillMaxWidth()) {
                                            Text("Odtwórz")
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text("Informacje techniczne", style = MaterialTheme.typography.titleMedium)
                                Text("Ulubione: ${if (libraryItem.isFavorite) "Tak" else "Nie"}")
                                libraryItem.description?.takeIf { it.isNotBlank() }?.let {
                                    Text("Opis", style = MaterialTheme.typography.titleSmall)
                                    Text(it, style = MaterialTheme.typography.bodySmall)
                                }
                                Text("Dodano: ${dateFormat.format(Date(libraryItem.addedTimestamp))}", style = MaterialTheme.typography.bodySmall)
                                if (libraryItem.lastWatchedTimestamp > 0L) {
                                    Text("Ostatnio oglądano: ${dateFormat.format(Date(libraryItem.lastWatchedTimestamp))}", style = MaterialTheme.typography.bodySmall)
                                }
                                Text("Typ: ${if (libraryItem.isSeries) "Serial" else if (libraryItem.source == SOURCE_LOCAL) "Plik lokalny" else "Streaming"}")
                                Text("Źródło: ${libraryItem.source}")
                                Text("Dostęp: ${if (localAvailable) "Dostępny" else "Brak dostępu do pliku"}")
                                technicalInfo.forEach { Text(it) }
                                Text("Napisy offline: ${if (libraryItem.localSubtitlePath != null) "Tak" else "Nie"}")
                                Text("Tagi: ${libraryItem.tagIds.size} • Kolekcje: ${libraryItem.collectionIds.size}")
                                Text("ID: ${libraryItem.id}", style = MaterialTheme.typography.bodySmall)
                                if (libraryItem.uri.isNotBlank()) {
                                    Text("URI: ${libraryItem.uri}", style = MaterialTheme.typography.bodySmall)
                                }
                                libraryItem.streamUrl?.takeIf { it.isNotBlank() }?.let {
                                    Text("URL streamu: $it", style = MaterialTheme.typography.bodySmall)
                                }
                                libraryItem.appPackage?.takeIf { it.isNotBlank() }?.let {
                                    Text("Pakiet aplikacji: $it", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    item {
                        Text("Akcje dla tego pliku", style = MaterialTheme.typography.titleMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item { OutlinedButton(onClick = onRename) { Text("Zmień nazwę") } }
                            item { OutlinedButton(onClick = onEditMetadata) { Text("Edytuj metadane") } }
                            item { OutlinedButton(onClick = onMove) { Text("Przenieś") } }
                            item { OutlinedButton(onClick = onToggleFavorite) { Text(if (libraryItem.isFavorite) "Usuń z ulubionych" else "Dodaj do ulubionych") } }
                            item { OutlinedButton(onClick = onAddSubtitle) { Text(if (libraryItem.localSubtitlePath == null) "Dodaj napisy" else "Zmień napisy") } }
                            item { OutlinedButton(onClick = onDelete) { Text("Usuń") } }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) { Text("Zamknij") }
            }
        )
    }
    /* ========================================================= */
    /*                       DIALOGI                             */
    /* ========================================================= */
    @Composable
    fun EditMetadataDialog(
        item: LibraryItem,
        onDismiss: () -> Unit,
        onSave: (LibraryItem) -> Unit
    ) {
        val context = LocalContext.current
        var name by remember(item.id) { mutableStateOf(item.name) }
        var description by remember(item.id) { mutableStateOf(item.description.orEmpty()) }
        var posterUri by remember(item.id) { mutableStateOf(item.posterUri.orEmpty()) }
        val posterPickerLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {}
                posterUri = uri.toString()
            }
        }
        var introStart by remember(item.id) { mutableStateOf(item.introStartMs?.div(1000L)?.toString().orEmpty()) }
        var introEnd by remember(item.id) { mutableStateOf(item.introEndMs?.div(1000L)?.toString().orEmpty()) }
        var outroStart by remember(item.id) { mutableStateOf(item.outroStartMs?.div(1000L)?.toString().orEmpty()) }
        var outroEnd by remember(item.id) { mutableStateOf(item.outroEndMs?.div(1000L)?.toString().orEmpty()) }
        fun secondsOrNull(value: String): Long? = value.trim().takeIf { it.isNotEmpty() }?.toLongOrNull()?.coerceAtLeast(0L)?.times(1000L)
        val timesInputValid = listOf(introStart, introEnd, outroStart, outroEnd).all { value ->
            value.isBlank() || value.trim().toLongOrNull()?.let { it >= 0L } == true
        }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Edytuj metadane") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nazwa") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Opis") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    OutlinedTextField(value = posterUri, onValueChange = { posterUri = it }, label = { Text("URI plakatu (opcjonalnie)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedButton(
                        onClick = { posterPickerLauncher.launch(arrayOf("image/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (posterUri.isBlank()) "Wybierz plakat z urządzenia" else "Zmień plakat")
                    }
                    if (posterUri.isNotBlank()) {
                        TextButton(onClick = { posterUri = "" }) {
                            Text("Usuń przypisany plakat")
                        }
                    }
                    Text("Początek i koniec pomijanej sceny (sekundy)", style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(value = introStart, onValueChange = { introStart = it }, label = { Text("Początek intro") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = introEnd, onValueChange = { introEnd = it }, label = { Text("Koniec intro") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = outroStart, onValueChange = { outroStart = it }, label = { Text("Początek outro") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = outroEnd, onValueChange = { outroEnd = it }, label = { Text("Koniec outro") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Czasy są podawane w sekundach. Puste pole oznacza brak ustawienia.", style = MaterialTheme.typography.bodySmall)
                    if (!timesInputValid) {
                        Text("Podaj nieujemne liczby całkowite albo pozostaw pole puste.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val introStartMs = secondsOrNull(introStart)
                    val introEndMs = secondsOrNull(introEnd)
                    val outroStartMs = secondsOrNull(outroStart)
                    val outroEndMs = secondsOrNull(outroEnd)
                    val validIntro = introStartMs == null && introEndMs == null || introStartMs != null && introEndMs != null && introEndMs > introStartMs
                    val validOutro = outroStartMs == null && outroEndMs == null || outroStartMs != null && outroEndMs != null && outroEndMs > outroStartMs
                    if (name.isNotBlank() && timesInputValid && validIntro && validOutro) {
                        onSave(item.copy(
                            name = name.trim(),
                            description = description.trim().ifBlank { null },
                            posterUri = posterUri.trim().ifBlank { null },
                            introStartMs = introStartMs,
                            introEndMs = introEndMs,
                            outroStartMs = outroStartMs,
                            outroEndMs = outroEndMs
                        ))
                    }
                }) { Text("ZAPISZ") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("ANULUJ") } }
        )
    }
    @Composable
    fun RenameDialog(
        currentName: String,
        onDismiss: () -> Unit,
        onRename: (String) -> Unit
    ) {
        var name by remember {
            mutableStateOf(currentName)
        }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text("Zmień nazwę")
            },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                    },
                    label = {
                        Text("Nazwa")
                    },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (
                            name.isNotBlank()
                        ) {
                            onRename(
                                name.trim()
                            )
                        }
                    }
                ) {
                    Text("ZAPISZ")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss
                ) {
                    Text("ANULUJ")
                }
            }
        )
    }
    @Composable
    fun ConfirmDeleteDialog(
        title: String,
        message: String,
        onDismiss: () -> Unit,
        onConfirm: () -> Unit
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(title)
            },
            text = {
                Text(message)
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirm
                ) {
                    Text("USUŃ")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss
                ) {
                    Text("ANULUJ")
                }
            }
        )
    }
    @Composable
    fun DeleteFolderDialog(
        folder: LibraryFolder,
        onDismiss: () -> Unit,
        onDeleteContents: () -> Unit,
        onMoveContentsToParent: () -> Unit
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text("Usuń folder")
            },
            text = {
                Text(
                    "Co zrobić z zawartością folderu „${folder.name}”?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onDeleteContents
                ) {
                    Text("USUŃ ZAWARTOŚĆ")
                }
            },
            dismissButton = {
                Column {
                    TextButton(
                        onClick =
                            onMoveContentsToParent
                    ) {
                        Text(
                            "PRZENIEŚ DO RODZICA"
                        )
                    }
                    TextButton(
                        onClick = onDismiss
                    ) {
                        Text("ANULUJ")
                    }
                }
            }
        )
    }
    @Composable
    fun HomeLayoutEditorDialog(
        sections: MutableList<HomeSectionConfig>,
        preferences: SharedPreferences,
        onSave: () -> Unit,
        onDismiss: () -> Unit
    ) {
        val names = mapOf(
            "search" to "Wyszukiwanie",
            "filters" to "Filtry",
            "continue" to "Kontynuuj oglądanie",
            "smart_stack" to "Smart Stack",
            "actions" to "Akcje",
            "collections" to "Kolekcje",
            "tags" to "Tagi",
            "recommendations" to "Polecane",
            "library" to "Biblioteka"
        )
        fun copySection(section: HomeSectionConfig): HomeSectionConfig = HomeSectionConfig(
            id = section.id,
            visible = section.visible,
            size = section.size,
            x = section.x,
            y = section.y,
            width = section.width,
            height = section.height,
            children = section.children.map(::copySection)
        )
        fun stackDepth(section: HomeSectionConfig): Int =
            if (section.id.startsWith("stack:")) 1 + (section.children.maxOfOrNull(::stackDepth) ?: 0) else 0
        val originalSnapshot = remember(sections) { sections.map(::copySection) }
        val draftSections = remember(sections) {
            mutableStateListOf<HomeSectionConfig>().apply {
                addAll(sections.map(::copySection))
            }
        }
        val savedLayouts = remember(preferences) {
            mutableStateListOf<SavedHomeLayout>().apply {
                addAll(wczytajZapisaneUkladyHome(preferences))
            }
        }
        var layoutName by rememberSaveable { mutableStateOf("") }
        var showSavedLayouts by remember { mutableStateOf(false) }
        val selectedStackIds = remember { mutableStateListOf<String>() }
        var draggingIndex by remember { mutableIntStateOf(-1) }

        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Edytuj stronę główną", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                "Zmiany pozostają robocze, dopóki nie zapiszesz układu.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = onDismiss) { Text("✕") }
                    }

                    Card(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(8.dp)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            draftSections.forEachIndexed { index, section ->
                                if (section.visible) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(section.width.coerceIn(0.2f, 1f))
                                            .height((section.height.coerceIn(0.2f, 1f) * 240f).dp)
                                            .offset(
                                                x = (section.x.coerceIn(0f, 1f) * 260f).dp,
                                                y = (section.y.coerceIn(0f, 1f) * 220f).dp
                                            )
                                            .scale(section.size.coerceIn(0.7f, 1.5f))
                                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                                            .border(
                                                2.dp,
                                                if (draggingIndex == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                RoundedCornerShape(10.dp)
                                            )
                                            .pointerInput(section.id) {
                                                detectDragGestures(
                                                    onDragStart = { draggingIndex = index },
                                                    onDragEnd = { draggingIndex = -1 },
                                                    onDragCancel = { draggingIndex = -1 },
                                                    onDrag = { change, dragAmount ->
                                                        change.consume()
                                                        section.x = (section.x + dragAmount.x / 260f)
                                                            .coerceIn(0f, (1f - section.width).coerceAtLeast(0f))
                                                        section.y = (section.y + dragAmount.y / 220f)
                                                            .coerceIn(0f, (1f - section.height).coerceAtLeast(0f))
                                                    }
                                                )
                                            }
                                    ) {
                                        Text(
                                            if (section.id.startsWith("stack:")) "Stack (" + section.children.size + ")" else (names[section.id] ?: section.id),
                                            modifier = Modifier.fillMaxSize().padding(8.dp),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                        Box(
                                            modifier = Modifier.align(Alignment.BottomEnd).size(24.dp)
                                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                                .pointerInput(section.id + "_resize") {
                                                    detectDragGestures(
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            section.width = (section.width + dragAmount.x / 260f)
                                                                .coerceIn(0.2f, (1f - section.x).coerceAtLeast(0.2f))
                                                            section.height = (section.height + dragAmount.y / 220f)
                                                                .coerceIn(0.2f, (1f - section.y).coerceAtLeast(0.2f))
                                                        }
                                                    )
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Zapisane układy", style = MaterialTheme.typography.titleMedium)
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { showSavedLayouts = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = savedLayouts.isNotEmpty()
                                ) {
                                    Text(
                                        if (savedLayouts.isEmpty()) "Brak zapisanych układów"
                                        else "Wybierz układ (" + savedLayouts.size + ")"
                                    )
                                }
                                DropdownMenu(
                                    expanded = showSavedLayouts,
                                    onDismissRequest = { showSavedLayouts = false }
                                ) {
                                    savedLayouts.forEach { saved ->
                                        DropdownMenuItem(
                                            text = { Text(saved.name) },
                                            onClick = {
                                                draftSections.clear()
                                                draftSections.addAll(saved.sections.map(::copySection))
                                                selectedStackIds.clear()
                                                showSavedLayouts = false
                                            }
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = layoutName,
                                    onValueChange = { layoutName = it.take(40) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    label = { Text("Nazwa układu") }
                                )
                                Button(
                                    onClick = {
                                        val normalizedName = layoutName.trim()
                                        if (normalizedName.isNotBlank()) {
                                            val snapshot = draftSections.map(::copySection)
                                            val existingIndex = savedLayouts.indexOfFirst {
                                                it.name.equals(normalizedName, ignoreCase = true)
                                            }
                                            val saved = SavedHomeLayout(normalizedName, snapshot)
                                            if (existingIndex >= 0) savedLayouts[existingIndex] = saved
                                            else savedLayouts.add(saved)
                                            zapiszNazwaneUkladyHome(preferences, savedLayouts)
                                            layoutName = ""
                                        }
                                    },
                                    enabled = layoutName.isNotBlank()
                                ) {
                                    Text("Zapisz układ")
                                }
                            }
                            Text(
                                "Zapisany układ można później wczytać. Zmiany w aktywnym Home zatwierdza osobny przycisk Zapisz na dole.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Sekcje", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        val selectedSections = draftSections.filter { it.id in selectedStackIds }
                        val canCreateStack = selectedSections.size >= 2 &&
                                (selectedSections.maxOfOrNull(::stackDepth) ?: 0) < 3
                        OutlinedButton(
                            onClick = {
                                val selected = draftSections.filter { it.id in selectedStackIds }
                                val insertAt = draftSections.indexOfFirst { it.id in selectedStackIds }.coerceAtLeast(0)
                                if (selected.size >= 2 && (selected.maxOfOrNull(::stackDepth) ?: 0) < 3) {
                                    val stack = HomeSectionConfig(
                                        id = "stack:" + UUID.randomUUID().toString(),
                                        children = selected.map(::copySection)
                                    )
                                    draftSections.removeAll { it.id in selectedStackIds }
                                    draftSections.add(insertAt.coerceAtMost(draftSections.size), stack)
                                    selectedStackIds.clear()
                                }
                            },
                            enabled = canCreateStack
                        ) {
                            Text("Utwórz Stack")
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(draftSections, key = { _, item -> item.id }) { index, section ->
                            Card(
                                modifier = Modifier.fillMaxWidth()
                                    .alpha(if (draggingIndex == index) 0.65f else 1f)
                                    .pointerInput(section.id + "_order") {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = { draggingIndex = index },
                                            onDragEnd = { draggingIndex = -1 },
                                            onDragCancel = { draggingIndex = -1 },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                val target = when {
                                                    dragAmount.y > 24f && index < draftSections.lastIndex -> index + 1
                                                    dragAmount.y < -24f && index > 0 -> index - 1
                                                    else -> index
                                                }
                                                if (target != index) {
                                                    val moved = draftSections.removeAt(index)
                                                    draftSections.add(target, moved)
                                                    draggingIndex = target
                                                }
                                            }
                                        )
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        "☰  " + if (section.id.startsWith("stack:")) "Stack (" + section.children.size + ")" else (names[section.id] ?: section.id),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        FilterChip(
                                            selected = section.id in selectedStackIds,
                                            onClick = {
                                                if (section.id in selectedStackIds) selectedStackIds.remove(section.id)
                                                else selectedStackIds.add(section.id)
                                            },
                                            label = { Text("Do Stacka") }
                                        )
                                        FilterChip(
                                            selected = section.visible,
                                            onClick = { section.visible = !section.visible },
                                            label = { Text(if (section.visible) "Widoczna" else "Ukryta") }
                                        )
                                        if (section.id.startsWith("stack:")) {
                                            TextButton(
                                                onClick = {
                                                    val stackIndex = draftSections.indexOfFirst { it.id == section.id }
                                                    if (stackIndex >= 0) {
                                                        draftSections.removeAt(stackIndex)
                                                        draftSections.addAll(stackIndex, section.children.map(::copySection))
                                                        selectedStackIds.remove(section.id)
                                                    }
                                                }
                                            ) {
                                                Text("Rozpakuj")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                draftSections.clear()
                                draftSections.addAll(originalSnapshot.map(::copySection))
                                selectedStackIds.clear()
                                draggingIndex = -1
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cofnij zmiany")
                        }
                        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                            Text("Anuluj")
                        }
                        Button(
                            onClick = {
                                sections.clear()
                                sections.addAll(draftSections.map(::copySection))
                                onSave()
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Zapisz")
                        }
                    }
                }
            }
        }
    }



    @Composable
    fun BulkTagDialog(
        tags: List<VideaTag>,
        selectedCount: Int,
        onDismiss: () -> Unit,
        onCreateTag: (String) -> String?,
        onApply: (String, Boolean) -> Unit
    ) {
        var selectedTagId by remember { mutableStateOf(tags.firstOrNull()?.id) }
        var addMode by remember { mutableStateOf(true) }
        var newTagName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Tagi") },
            text = {
                Column {
                    Text("Zaznaczono: $selectedCount")
                    Spacer(modifier = Modifier.height(8.dp))
                    if (tags.isEmpty()) {
                        Text("Nie masz jeszcze żadnych tagów.")
                    } else {
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 260.dp)
                        ) {
                            items(tags, key = { it.id }) { tag ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedTagId == tag.id,
                                        onClick = { selectedTagId = tag.id }
                                    )
                                    Text(
                                        tag.name,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = addMode,
                            onClick = { addMode = true },
                            label = { Text("Dodaj") }
                        )
                        FilterChip(
                            selected = !addMode,
                            onClick = { addMode = false },
                            label = { Text("Usuń") }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newTagName,
                        onValueChange = { newTagName = it },
                        singleLine = true,
                        label = { Text("Nowy tag") },
                        trailingIcon = {
                            TextButton(
                                onClick = {
                                    val name = newTagName.trim()
                                    if (name.isNotBlank()) {
                                        selectedTagId = onCreateTag(name) ?: selectedTagId
                                        newTagName = ""
                                    }
                                }
                            ) {
                                Text("Dodaj")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = selectedTagId != null,
                    onClick = {
                        selectedTagId?.let { onApply(it, addMode) }
                    }
                ) {
                    Text("Zastosuj")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Anuluj")
                }
            }
        )
    }
    @Composable
    fun BulkCollectionDialog(
        collections: List<VideaCollection>,
        selectedCount: Int,
        selectedItemIds: Set<String>,
        files: List<LibraryItem>,
        onDismiss: () -> Unit,
        onCreateCollection: (String) -> String?,
        onApply: (String, Boolean) -> Unit
    ) {
        var selectedCollectionId by remember { mutableStateOf(collections.firstOrNull()?.id) }
        var addMode by remember { mutableStateOf(true) }
        var newCollectionName by remember { mutableStateOf("") }
        val selectedItems = files.filter { selectedItemIds.contains(it.id) }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Kolekcje") },
            text = {
                Column {
                    Text("Zaznaczono: $selectedCount")
                    Spacer(modifier = Modifier.height(8.dp))
                    if (collections.isEmpty()) {
                        Text("Nie masz jeszcze żadnych kolekcji.")
                    } else {
                        LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                            items(collections, key = { it.id }) { collection ->
                                val allSelected = selectedItems.isNotEmpty() &&
                                        selectedItems.all { it.collectionIds.contains(collection.id) }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedCollectionId == collection.id,
                                        onClick = { selectedCollectionId = collection.id }
                                    )
                                    Text(collection.name, modifier = Modifier.weight(1f))
                                    if (allSelected) Text("✓")
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(selected = addMode, onClick = { addMode = true }, label = { Text("Dodaj") })
                        FilterChip(selected = !addMode, onClick = { addMode = false }, label = { Text("Usuń") })
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newCollectionName,
                        onValueChange = { newCollectionName = it },
                        singleLine = true,
                        label = { Text("Nowa kolekcja") },
                        trailingIcon = {
                            TextButton(onClick = {
                                val name = newCollectionName.trim()
                                if (name.isNotBlank()) {
                                    selectedCollectionId = onCreateCollection(name) ?: selectedCollectionId
                                    newCollectionName = ""
                                }
                            }) { Text("Dodaj") }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = selectedCollectionId != null && selectedItems.isNotEmpty(),
                    onClick = { selectedCollectionId?.let { onApply(it, addMode) } }
                ) { Text("Zastosuj") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } }
        )
    }
    @Composable
    fun CollectionManagerDialog(
        collections: List<VideaCollection>,
        onDismiss: () -> Unit,
        onCreate: (String) -> Unit,
        onRename: (String, String) -> Unit,
        onDelete: (String) -> Unit
    ) {
        var newCollectionName by remember { mutableStateOf("") }
        var editingId by remember { mutableStateOf<String?>(null) }
        var editingName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Zarządzaj kolekcjami") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newCollectionName,
                        onValueChange = { newCollectionName = it },
                        singleLine = true,
                        label = { Text("Nowa kolekcja") },
                        trailingIcon = {
                            TextButton(onClick = {
                                onCreate(newCollectionName)
                                newCollectionName = ""
                            }) { Text("Dodaj") }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (collections.isEmpty()) {
                        Text("Brak kolekcji. Utwórz pierwszą powyżej.")
                    } else {
                        LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                            items(collections, key = { it.id }) { collection ->
                                if (editingId == collection.id) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = editingName,
                                            onValueChange = { editingName = it },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(onClick = {
                                            onRename(collection.id, editingName)
                                            editingId = null
                                        }) { Text("OK") }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(collection.name, modifier = Modifier.weight(1f))
                                        TextButton(onClick = {
                                            editingId = collection.id
                                            editingName = collection.name
                                        }) { Text("Zmień") }
                                        TextButton(onClick = { onDelete(collection.id) }) { Text("Usuń") }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = onDismiss) { Text("Zamknij") }
            }
        )
    }
    @Composable
    fun MoveFileDialog(
        folders: List<LibraryFolder>,
        currentFolderId: String?,
        onDismiss: () -> Unit,
        onMove: (String?) -> Unit
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text("Przenieś plik")
            },
            text = {
                LazyColumn {
                    item {
                        TextButton(
                            onClick = {
                                onMove(null)
                            },
                            modifier =
                                Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Biblioteka główna",
                                modifier =
                                    Modifier.fillMaxWidth()
                            )
                        }
                    }
                    items(
                        items = folders,
                        key = {
                            it.id
                        }
                    ) { folder ->
                        TextButton(
                            onClick = {
                                if (
                                    folder.id !=
                                    currentFolderId
                                ) {
                                    onMove(folder.id)
                                }
                            },
                            modifier =
                                Modifier.fillMaxWidth()
                        ) {
                            Text(
                                folder.name,
                                modifier =
                                    Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = onDismiss
                ) {
                    Text("ANULUJ")
                }
            }
        )
    }
    @Composable
    fun OpenFileDialog(
        onDismiss: () -> Unit,
        onPlay: (localSubtitlePath: String?) -> Unit,
        onAdd: (localSubtitlePath: String?) -> Unit
    ) {
        val context = LocalContext.current
        var selectedSubtitlePath by remember { mutableStateOf<String?>(null) }
        var selectedSubtitleName by remember { mutableStateOf<String?>(null) }
        val subtitleLauncher =
            rememberLauncherForActivityResult(
                ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    val tempId = UUID.randomUUID().toString()
                    val savedPath = zapiszNapisyZUri(context, tempId, uri)
                    if (savedPath != null) {
                        selectedSubtitlePath = savedPath
                        selectedSubtitleName =
                            uri.lastPathSegment?.substringAfterLast("/") ?: "Napisy"
                        Toast.makeText(
                            context,
                            "Wybrano napisy: $selectedSubtitleName",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            context,
                            "Błąd podczas odczytu napisów",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text("Otwórz plik")
            },
            text = {
                Column {
                    Text(
                        "Co chcesz zrobić z wybranym plikiem?"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    if (selectedSubtitleName != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Napisy: $selectedSubtitleName",
                                style = MaterialTheme.typography.bodySmall
                            )
                            TextButton(
                                onClick = {
                                    selectedSubtitlePath = null
                                    selectedSubtitleName = null
                                }
                            ) {
                                Text("Usuń")
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                subtitleLauncher.launch(
                                    arrayOf(
                                        "*/*",
                                        "text/*",
                                        "application/x-subrip",
                                        "application/vtt"
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Wybierz plik napisów (.srt, .vtt)")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { onPlay(selectedSubtitlePath) }
                ) {
                    Text("ODTWÓRZ")
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = { onAdd(selectedSubtitlePath) }
                    ) {
                        Text("DODAJ")
                    }
                    TextButton(
                        onClick = onDismiss
                    ) {
                        Text("ANULUJ")
                    }
                }
            }
        )
    }
    @Composable
    fun NewFolderDialog(
        onDismiss: () -> Unit,
        onCreate: (String) -> Unit
    ) {
        var name by remember {
            mutableStateOf("")
        }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text("Nowy folder")
            },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                    },
                    label = {
                        Text("Nazwa folderu")
                    },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCreate(name)
                    }
                ) {
                    Text("UTWÓRZ")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss
                ) {
                    Text("ANULUJ")
                }
            }
        )
    }
    /* ========================================================= */
    /*                  STREAMING – DODAWANIE                   */
    /* ========================================================= */
    @Composable
    fun DodajStreamingDialog(
        selectedOtherApp: InstalledApp?,
        onChooseOtherApp: () -> Unit,
        onDismiss: () -> Unit,
        onAdd: (LibraryItem) -> Unit
    ) {
        val context = LocalContext.current
        var source by remember {
            mutableStateOf(SOURCE_NETFLIX)
        }
        var contentType by remember {
            mutableStateOf("Film")
        }
        var title by remember {
            mutableStateOf("")
        }
        var url by remember {
            mutableStateOf("")
        }
        var subtitleUrl by remember {
            mutableStateOf("")
        }
        var seasonCountText by remember {
            mutableStateOf("1")
        }
        var episodesText by remember {
            mutableStateOf("1")
        }
        var episodeTitlesText by remember {
            mutableStateOf("")
        }
        var episodeUrlsText by remember {
            mutableStateOf("")
        }
        var sourceMenu by remember {
            mutableStateOf(false)
        }
        val sources =
            listOf(
                SOURCE_NETFLIX,
                SOURCE_WP_PILOT,
                SOURCE_PRIME,
                SOURCE_DISNEY,
                SOURCE_MAX,
                SOURCE_YOUTUBE,
                SOURCE_POLSAT_BOX_GO,
                SOURCE_OTHER
            )
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text("Dodaj z serwisu")
            },
            text = {
                LazyColumn {
                    item {
                        Text("Serwis")
                        Spacer(
                            modifier =
                                Modifier.height(4.dp)
                        )
                        BoxLikeDropdown(
                            text =
                                if (
                                    source ==
                                    SOURCE_OTHER &&
                                    selectedOtherApp != null
                                ) {
                                    selectedOtherApp.label
                                } else {
                                    source
                                },
                            expanded = sourceMenu,
                            onExpandedChange = {
                                sourceMenu = it
                            },
                            options = sources,
                            onSelect = {
                                source = it
                                sourceMenu = false
                            }
                        )
                        if (
                            source ==
                            SOURCE_OTHER
                        ) {
                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )
                            OutlinedButton(
                                onClick =
                                    onChooseOtherApp,
                                modifier =
                                    Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (
                                        selectedOtherApp ==
                                        null
                                    ) {
                                        "Wybierz aplikację"
                                    } else {
                                        "Wybrana: ${selectedOtherApp.label}"
                                    }
                                )
                            }
                        }
                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )
                        Text("Typ")
                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected =
                                    contentType ==
                                            "Film",
                                onClick = {
                                    contentType =
                                        "Film"
                                }
                            )
                            Text("Film")
                            RadioButton(
                                selected =
                                    contentType ==
                                            "Serial",
                                onClick = {
                                    contentType =
                                        "Serial"
                                }
                            )
                            Text("Serial")
                        }
                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                title = it
                            },
                            label = {
                                Text(
                                    if (
                                        contentType ==
                                        "Film"
                                    ) {
                                        "Tytuł filmu"
                                    } else {
                                        "Nazwa serialu"
                                    }
                                )
                            },
                            singleLine = true,
                            modifier =
                                Modifier.fillMaxWidth()
                        )
                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )
                        OutlinedTextField(
                            value = url,
                            onValueChange = {
                                url = it
                            },
                            label = {
                                Text("Adres URL")
                            },
                            singleLine = true,
                            modifier =
                                Modifier.fillMaxWidth()
                        )
                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )
                        OutlinedTextField(
                            value = subtitleUrl,
                            onValueChange = {
                                subtitleUrl = it
                            },
                            label = {
                                Text(
                                    "Bezpośredni URL napisów (.srt/.vtt)"
                                )
                            },
                            singleLine = true,
                            modifier =
                                Modifier.fillMaxWidth()
                        )
                        if (
                            contentType ==
                            "Serial"
                        ) {
                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )
                            OutlinedTextField(
                                value =
                                    seasonCountText,
                                onValueChange = {
                                    seasonCountText = it
                                },
                                label = {
                                    Text(
                                        "Liczba sezonów"
                                    )
                                },
                                singleLine = true,
                                modifier =
                                    Modifier.fillMaxWidth()
                            )
                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )
                            OutlinedTextField(
                                value =
                                    episodesText,
                                onValueChange = {
                                    episodesText = it
                                },
                                label = {
                                    Text(
                                        "Odcinki na sezony, np. 8, 10, 3"
                                    )
                                },
                                singleLine = true,
                                modifier =
                                    Modifier.fillMaxWidth()
                            )
                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )
                            OutlinedTextField(
                                value =
                                    episodeTitlesText,
                                onValueChange = {
                                    episodeTitlesText = it
                                },
                                label = {
                                    Text(
                                        "Tytuły odcinków, po jednym w linii"
                                    )
                                },
                                modifier =
                                    Modifier.fillMaxWidth()
                            )
                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )
                            OutlinedTextField(
                                value =
                                    episodeUrlsText,
                                onValueChange = {
                                    episodeUrlsText = it
                                },
                                label = {
                                    Text(
                                        "URL odcinków, po jednym w linii"
                                    )
                                },
                                modifier =
                                    Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (
                            source ==
                            SOURCE_OTHER &&
                            selectedOtherApp ==
                            null
                        ) {
                            return@TextButton
                        }
                        val packageName =
                            if (
                                source ==
                                SOURCE_OTHER
                            ) {
                                selectedOtherApp
                                    ?.packageName
                            } else {
                                domyslnyPakiet(
                                    source
                                )
                            }
                        if (
                            contentType ==
                            "Film"
                        ) {
                            onAdd(
                                LibraryItem(
                                    id =
                                        UUID.randomUUID()
                                            .toString(),
                                    name =
                                        title.ifBlank {
                                            "Nowy film"
                                        },
                                    uri = "",
                                    folderId = null,
                                    source = source,
                                    streamUrl =
                                        url.ifBlank {
                                            null
                                        },
                                    appPackage =
                                        packageName,
                                    subtitleUrl =
                                        subtitleUrl.ifBlank {
                                            null
                                        }
                                )
                            )
                        } else {
                            val seasons =
                                seasonCountText
                                    .toIntOrNull()
                                    ?.coerceAtLeast(1)
                            if (seasons == null) {
                                return@TextButton
                            }
                            val episodes =
                                episodesText
                                    .split(",")
                                    .mapNotNull {
                                        it.trim()
                                            .toIntOrNull()
                                    }
                            if (
                                episodes.size !=
                                seasons
                            ) {
                                Toast
                                    .makeText(
                                        context,
                                        "Dla $seasons sezonów podaj dokładnie $seasons liczb — po jednej liczbie odcinków na każdy sezon, np. 8, 10, 3.",
                                        Toast.LENGTH_LONG
                                    )
                                    .show()
                                return@TextButton
                            }
                            val normalizedEpisodes =
                                episodes.map {
                                    it.coerceAtLeast(1)
                                }
                            val titles =
                                episodeTitlesText
                                    .lines()
                                    .map {
                                        it.trim()
                                    }
                                    .filter {
                                        it.isNotBlank()
                                    }
                            val episodeUrls =
                                episodeUrlsText
                                    .lines()
                                    .map {
                                        it.trim()
                                    }
                                    .map {
                                        it.ifBlank { "" }
                                    }
                            onAdd(
                                LibraryItem(
                                    id =
                                        UUID.randomUUID()
                                            .toString(),
                                    name =
                                        title.ifBlank {
                                            "Nowy serial"
                                        },
                                    uri = "",
                                    folderId = null,
                                    source = source,
                                    streamUrl =
                                        url.ifBlank {
                                            null
                                        },
                                    appPackage =
                                        packageName,
                                    isSeries = true,
                                    seasonCount =
                                        seasons,
                                    episodesPerSeason =
                                        normalizedEpisodes,
                                    episodeTitles =
                                        titles,
                                    episodeUrls =
                                        episodeUrls,
                                    subtitleUrl =
                                        subtitleUrl.ifBlank {
                                            null
                                        }
                                )
                            )
                        }
                    }
                ) {
                    Text("DODAJ")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss
                ) {
                    Text("ANULUJ")
                }
            }
        )
    }
    /* ========================================================= */
    /*                    WYBÓR ONLINE/APLIKACJA                */
    /* ========================================================= */
    @Composable
    fun ParentalControlsDialog(
        items: List<LibraryItem>,
        lockedIds: Set<String>,
        existingPinHash: String,
        onSavePin: (String) -> Unit,
        onToggleLock: (String, Boolean) -> Unit,
        blockServiceShortcuts: Boolean,
        onBlockServiceShortcutsChange: (Boolean) -> Unit,
        onDismiss: () -> Unit
    ) {
        var oldPin by remember { mutableStateOf("") }
        var newPin by remember { mutableStateOf("") }
        var confirmNewPin by remember { mutableStateOf("") }
        var error by remember { mutableStateOf("") }
        val canLock = existingPinHash.isNotBlank()
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Kontrola rodzicielska") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Ustaw PIN od 4 do 8 cyfr. Wpisywany PIN będzie ukryty, a nowy PIN trzeba potwierdzić. Zablokowane pozycje będą wymagały PIN-u przed odtworzeniem.")
                    if (existingPinHash.isNotBlank()) {
                        OutlinedTextField(
                            value = oldPin,
                            onValueChange = { oldPin = it.filter { ch -> ch.isDigit() }.take(8) },
                            label = { Text("Obecny PIN") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                        )
                    }
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { newPin = it.filter { ch -> ch.isDigit() }.take(8); confirmNewPin = ""; error = "" },
                        label = { Text(if (existingPinHash.isBlank()) "Nowy PIN" else "Nowy PIN (pozostaw puste, aby nie zmieniać)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                    )
                    if (newPin.isNotBlank()) {
                        OutlinedTextField(
                            value = confirmNewPin,
                            onValueChange = { confirmNewPin = it.filter { ch -> ch.isDigit() }.take(8); error = "" },
                            label = { Text("Powtórz nowy PIN") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                        )
                    }
                    if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
                    FilterChip(
                        selected = blockServiceShortcuts,
                        enabled = existingPinHash.isNotBlank(),
                        onClick = { onBlockServiceShortcutsChange(!blockServiceShortcuts) },
                        label = { Text(if (blockServiceShortcuts) "Skróty serwisów zablokowane" else "Blokuj skróty do serwisów") }
                    )
                    Text("Zablokowane pozycje", style = MaterialTheme.typography.titleSmall)
                    if (!canLock) Text("Najpierw ustaw PIN, aby móc blokować pozycje.", style = MaterialTheme.typography.bodySmall)
                    LazyColumn(modifier = Modifier.heightIn(max = 270.dp)) {
                        items(items.filterNot { it.isHidden }, key = { it.id }) { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, maxLines = 2)
                                    if (item.isSeries) Text("Serial", style = MaterialTheme.typography.bodySmall)
                                }
                                FilterChip(
                                    selected = lockedIds.contains(item.id),
                                    enabled = canLock,
                                    onClick = { onToggleLock(item.id, !lockedIds.contains(item.id)) },
                                    label = { Text(if (lockedIds.contains(item.id)) "Zablokowany" else "Zablokuj") }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (existingPinHash.isNotBlank() && hashParentalPin(oldPin) != existingPinHash) {
                        error = "Nieprawidłowy obecny PIN."
                    } else if (newPin.isNotBlank() && (newPin.length !in 4..8 || !newPin.all { it.isDigit() })) {
                        error = "PIN musi mieć od 4 do 8 cyfr."
                    } else if (newPin.isNotBlank() && newPin != confirmNewPin) {
                        error = "Nowy PIN i jego potwierdzenie nie są identyczne."
                    } else {
                        if (newPin.isNotBlank()) onSavePin(hashParentalPin(newPin))
                        onDismiss()
                    }
                }) { Text("ZAPISZ") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("ZAMKNIJ") } }
        )
    }

    @Composable
    fun ParentalUnlockDialog(
        itemName: String,
        expectedPinHash: String,
        onSubmit: (String) -> Boolean,
        onDismiss: () -> Unit
    ) {
        var pin by remember { mutableStateOf("") }
        var error by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Wymagany PIN") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ta pozycja jest zablokowana: $itemName")
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it.filter { ch -> ch.isDigit() }.take(8); error = "" },
                        label = { Text("PIN rodzicielski") },
                        singleLine = true
                    )
                    if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (expectedPinHash.isBlank()) error = "Najpierw skonfiguruj PIN w kontroli rodzicielskiej."
                    else if (!onSubmit(pin)) error = "Nieprawidłowy PIN."
                }) { Text("ODBLOKUJ") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("ANULUJ") } }
        )
    }

    @Composable
    fun DiagnosticsDialog(items: List<LibraryItem>, onDismiss: () -> Unit) {
        val context = LocalContext.current
        val localItems = items.filter { !it.isSeries && it.source == SOURCE_LOCAL }
        val remoteItems = items.filter { !it.isSeries && it.source != SOURCE_LOCAL }
        val brokenLocal = localItems.filter { item ->
            val uri = runCatching { item.uri.toUri() }.getOrNull()
            when (uri?.scheme) {
                "content" -> runCatching { context.contentResolver.openFileDescriptor(uri, "r")?.use { true } ?: false }.getOrDefault(false).not()
                "file" -> !File(uri.path.orEmpty()).exists()
                else -> true
            }
        }
        val remoteWithoutUrl = remoteItems.filter { item ->
            val directUrl = item.streamUrl?.takeIf { it.isNotBlank() }
                ?: item.uri.takeIf { value -> runCatching { value.toUri().scheme in listOf("http", "https") }.getOrDefault(false) }
            directUrl.isNullOrBlank() && item.appPackage.isNullOrBlank()
        }
        val emptySeries = items.filter { it.isSeries && it.episodesData.isEmpty() && it.episodeUrls.isEmpty() }
        val missingMetadata = items.filter { !it.isSeries && (it.fileSizeFormatted.isNullOrBlank() || it.durationFormatted.isNullOrBlank()) }
        val blankTitles = items.filter { it.name.isBlank() }
        val duplicateIds = items.groupingBy { it.id }.eachCount().filterValues { it > 1 }.keys
        val malformedRemoteUrls = remoteItems.filter { item ->
            val raw = item.streamUrl?.takeIf { it.isNotBlank() }
                ?: item.uri.takeIf { value ->
                    runCatching { value.toUri().scheme in listOf("http", "https") }.getOrDefault(false)
                }
            if (raw.isNullOrBlank()) false
            else {
                val parsed = runCatching { raw.toUri() }.getOrNull()
                parsed == null || parsed.scheme !in listOf("http", "https") || parsed.host.isNullOrBlank()
            }
        }
        // Jawne Pair i dostęp przez first/second zapobiegają niejednoznacznemu
        // wnioskowaniu typów oraz błędom operatorów component1/component2.
        val allSeriesEpisodes: List<Pair<LibraryItem, Episode>> =
            items.filter { it.isSeries }.flatMap { series ->
                seriesEpisodes(series).map { episode -> Pair(series, episode) }
            }
        val episodesWithoutUrl = allSeriesEpisodes.filter { pair ->
            pair.second.url.isNullOrBlank()
        }
        val brokenLocalEpisodes = allSeriesEpisodes.filter { pair ->
            val series = pair.first
            val episode = pair.second
            series.source == SOURCE_LOCAL && !episode.url.isNullOrBlank() &&
                    !canReadLocalUri(context, episode.url.orEmpty())
        }
        val malformedEpisodeUrls = allSeriesEpisodes.filter { pair ->
            val series = pair.first
            val episode = pair.second
            series.source != SOURCE_LOCAL && !episode.url.isNullOrBlank() && run {
                val parsed = runCatching { episode.url.orEmpty().toUri() }.getOrNull()
                parsed == null || parsed.scheme !in listOf("http", "https") || parsed.host.isNullOrBlank()
            }
        }
        val episodesWithIssues = items.filter { series ->
            series.isSeries && series.episodesData.any { episode ->
                episode.title.isBlank() ||
                        ((episode.introStartMs != null || episode.introEndMs != null) &&
                                (episode.introStartMs == null || episode.introEndMs == null || episode.introStartMs < 0L || episode.introEndMs <= episode.introStartMs)) ||
                        ((episode.outroStartMs != null || episode.outroEndMs != null) &&
                                (episode.outroStartMs == null || episode.outroEndMs == null || episode.outroStartMs < 0L || episode.outroEndMs <= episode.outroStartMs))
            }
        }
        val missingSubtitleFiles = items.flatMap { item ->
            item.subtitleTracks.map { track -> item.name to track.filePath } +
                    item.episodesData.flatMap { episode -> episode.subtitleTracks.map { track -> "${item.name} — ${episode.title}" to track.filePath } }
        }.filter { (_, path) -> path.isBlank() || !File(path).exists() }
        val sourceCounts = remoteItems.groupingBy { it.source.ifBlank { "Źródło bez nazwy" } }.eachCount().toList().sortedByDescending { it.second }
        val issues = (brokenLocal.map { "Brak dostępu do pliku: ${it.name}" } +
                remoteWithoutUrl.map { "Brak adresu źródła lub aplikacji: ${it.name}" } +
                malformedRemoteUrls.map { "Nieprawidłowy adres HTTP/HTTPS: ${it.name}" } +
                episodesWithoutUrl.map { (series, episode) -> "Brak źródła odcinka: ${series.name} — S${episode.season}E${episode.episode}" } +
                brokenLocalEpisodes.map { (series, episode) -> "Niedostępny plik odcinka: ${series.name} — S${episode.season}E${episode.episode}" } +
                malformedEpisodeUrls.map { (series, episode) -> "Nieprawidłowy adres odcinka: ${series.name} — S${episode.season}E${episode.episode}" } +
                emptySeries.map { "Brak odcinków: ${it.name}" } +
                episodesWithIssues.map { "Sprawdź tytuły lub czasy intro/outro: ${it.name}" } +
                missingSubtitleFiles.map { "Brak lokalnego pliku napisów: ${it.first} (${it.second})" } +
                missingMetadata.map { "Niepełne metadane: ${it.name}" } +
                blankTitles.map { "Pusty tytuł elementu (ID: ${it.id})" } +
                duplicateIds.map { "Powielone ID biblioteki: $it" }).take(100)
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Diagnostyka biblioteki") },
            text = {
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 460.dp)) {
                    item { Text("Elementy biblioteki: ${items.size}") }
                    item { Text("Pliki lokalne: ${localItems.size}") }
                    item { Text("Źródła zdalne: ${remoteItems.size}") }
                    item { Text("Pliki lokalne niedostępne: ${brokenLocal.size}") }
                    item { Text("Źródła bez adresu odtwarzania: ${remoteWithoutUrl.size}") }
                    item { Text("Nieprawidłowe adresy źródeł: ${malformedRemoteUrls.size}") }
                    item { Text("Odcinki bez źródła: ${episodesWithoutUrl.size}") }
                    item { Text("Niedostępne lokalne pliki odcinków: ${brokenLocalEpisodes.size}") }
                    item { Text("Nieprawidłowe adresy odcinków: ${malformedEpisodeUrls.size}") }
                    item { Text("Seriale bez danych odcinków: ${emptySeries.size}") }
                    item { Text("Seriale z błędnymi danymi odcinków: ${episodesWithIssues.size}") }
                    item { Text("Brakujące pliki napisów: ${missingSubtitleFiles.size}") }
                    item { Text("Pozycje bez pełnych metadanych: ${missingMetadata.size}") }
                    item { Text("Puste tytuły: ${blankTitles.size}") }
                    item { Text("Powielone identyfikatory: ${duplicateIds.size}") }
                    item { Spacer(Modifier.height(8.dp)); Text("Źródła i kanały", style = MaterialTheme.typography.titleSmall) }
                    items(sourceCounts) { entry -> Text("${entry.first}: ${entry.second}") }
                    item { Spacer(Modifier.height(8.dp)); Text("Wymagające uwagi", style = MaterialTheme.typography.titleSmall) }
                    items(issues) { issue -> Text("• $issue", style = MaterialTheme.typography.bodySmall) }
                    if (issues.isEmpty()) {
                        item { Text("Nie wykryto oczywistych problemów z dostępnością plików, adresami ani strukturą seriali.") }
                    }
                    item { Text("Diagnostyka sprawdza dostęp do lokalnych URI filmów i odcinków, adresy HTTP/HTTPS źródeł oraz odcinków, spójność czasów intro/outro i lokalne pliki napisów. Nie potwierdza, że zdalny serwer działa, wymaga autoryzacji ani zezwala na odtwarzanie.", style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = { TextButton(onClick = onDismiss) { Text("GOTOWE") } }
        )
    }

    @Composable
    fun DownloadsDialog(onDismiss: () -> Unit) {
        val context = LocalContext.current
        val manager = remember { context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager }
        val records = remember { mutableStateListOf<DownloadRecord>() }
        fun refresh() {
            records.clear()
            val trackedIds = runCatching {
                val arr = JSONArray(context.getSharedPreferences("videa_preferences", Context.MODE_PRIVATE)
                    .getString("videa_download_ids", "[]") ?: "[]")
                (0 until arr.length()).map { arr.optLong(it) }.filter { it > 0L }.toSet()
            }.getOrDefault(emptySet())
            runCatching {
                manager.query(DownloadManager.Query()).use { cursor ->
                    while (cursor.moveToNext()) {
                        val downloadId = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_ID))
                        if (downloadId in trackedIds) {
                            records.add(
                                DownloadRecord(
                                    id = downloadId,
                                    title = cursor.getString(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TITLE)) ?: "Pobieranie",
                                    status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)),
                                    downloaded = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),
                                    total = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)),
                                    reason = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))
                                )
                            )
                        }
                    }
                }
            }
        }
        LaunchedEffect(Unit) {
            while (true) {
                refresh()
                delay(1000.milliseconds)
            }
        }
        fun statusLabel(record: DownloadRecord): String = when (record.status) {
            DownloadManager.STATUS_PENDING -> "Oczekuje"
            DownloadManager.STATUS_RUNNING -> "Pobieranie"
            DownloadManager.STATUS_PAUSED -> "Wstrzymane"
            DownloadManager.STATUS_SUCCESSFUL -> "Zakończone"
            DownloadManager.STATUS_FAILED -> "Błąd (kod ${record.reason})"
            else -> "Nieznany stan"
        }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Pobrane pliki") },
            text = {
                Column(modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pliki pobierane przez Videa są zapisywane w katalogu aplikacji. Strumienie HLS/DASH nie są obsługiwane jako pojedyncze pobranie.")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = ::refresh) { Text("Odśwież") }
                        Text("Zadań: ${records.size}", modifier = Modifier.align(Alignment.CenterVertically))
                    }
                    if (records.isEmpty()) Text("Brak zadań pobierania.")
                    LazyColumn(modifier = Modifier.heightIn(max = 340.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(records.toList(), key = { it.id }) { record ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(record.title, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                                    Text(statusLabel(record), style = MaterialTheme.typography.bodySmall)
                                    if (record.total > 0L) {
                                        val progress = (record.downloaded.toFloat() / record.total.toFloat()).coerceIn(0f, 1f)
                                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                                        Text("${(progress * 100).toInt()}% · ${record.downloaded / 1024} / ${record.total / 1024} KB", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (record.status == DownloadManager.STATUS_SUCCESSFUL) {
                                            TextButton(onClick = {
                                                val uri = manager.getUriForDownloadedFile(record.id)
                                                if (uri != null) {
                                                    runCatching {
                                                        context.startActivity(Intent.createChooser(
                                                            Intent(Intent.ACTION_VIEW).setDataAndType(uri, "video/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
                                                            "Otwórz pobrany plik"
                                                        ))
                                                    }.onFailure { Toast.makeText(context, "Nie znaleziono aplikacji do odtwarzania tego pliku", Toast.LENGTH_SHORT).show() }
                                                } else Toast.makeText(context, "Nie znaleziono pobranego pliku", Toast.LENGTH_SHORT).show()
                                            }) { Text("Otwórz") }
                                        }
                                        TextButton(onClick = {
                                            manager.remove(record.id)
                                            val prefs = context.getSharedPreferences("videa_preferences", Context.MODE_PRIVATE)
                                            val remainingIds = runCatching {
                                                val arr = JSONArray(prefs.getString("videa_download_ids", "[]") ?: "[]")
                                                (0 until arr.length()).map { arr.optLong(it) }.filter { it > 0L && it != record.id }
                                            }.getOrDefault(emptyList())
                                            prefs.edit { putString("videa_download_ids", JSONArray(remainingIds).toString()) }
                                            refresh()
                                        }) { Text("Usuń zadanie") }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = onDismiss) { Text("ZAMKNIJ") } }
        )
    }

    @Composable
    fun StreamingChoiceDialog(
        item: LibraryItem,
        onDismiss: () -> Unit,
        onUrl: () -> Unit,
        onApp: () -> Unit,
        onDownload: () -> Unit
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(item.name)
            },
            text = {
                Text(
                    "Wybierz sposób otwarcia materiału."
                )
            },
            confirmButton = {
                Row(
                    modifier =
                        Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.End
                ) {
                    TextButton(
                        onClick = onUrl
                    ) {
                        Text("URL")
                    }
                    TextButton(
                        onClick = onApp
                    ) {
                        Text("APLIKACJA")
                    }
                    TextButton(onClick = onDownload) { Text("POBIERZ") }
                    TextButton(
                        onClick = onDismiss
                    ) {
                        Text("ANULUJ")
                    }
                }
            }
        )
    }
    /* ========================================================= */
    /*                     INNE APLIKACJE                       */
    /* ========================================================= */
    @Composable
    fun OtherAppPickerDialog(
        preferences: SharedPreferences,
        onDismiss: () -> Unit,
        onAppSelected: (InstalledApp) -> Unit
    ) {
        val context = LocalContext.current
        val apps = remember {
            pobierzZainstalowaneAplikacje(context)
        }
        val recentPackages = remember {
            try {
                val stored = preferences.getString("recent_external_apps", null)
                if (stored.isNullOrBlank()) emptyList()
                else {
                    val array = JSONArray(stored)
                    (0 until array.length()).map { array.optString(it) }.filter { it.isNotBlank() }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
        val recentApps = recentPackages.mapNotNull { packageName ->
            apps.firstOrNull { it.packageName == packageName }
        }
        val remainingApps = apps.filterNot { app ->
            recentPackages.contains(app.packageName)
        }
        fun rememberApp(app: InstalledApp) {
            val updated = (listOf(app.packageName) + recentPackages.filterNot { it == app.packageName })
                .take(12)
            preferences.edit {
                putString("recent_external_apps", JSONArray(updated).toString())
            }
        }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Wybierz aplikację") },
            text = {
                if (apps.isEmpty()) {
                    Text("Nie znaleziono aplikacji dostępnych w launcherze.")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(400.dp)
                    ) {
                        if (recentApps.isNotEmpty()) {
                            item {
                                Text(
                                    "Ostatnio używane",
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }
                            items(items = recentApps, key = { "recent:" + it.packageName }) { app ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                        .videaDpadFocusable().clickable {
                                            rememberApp(app)
                                            onAppSelected(app)
                                        }
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                        Text(app.label, style = MaterialTheme.typography.titleMedium)
                                        Text(app.packageName, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            item {
                                Text(
                                    "Wszystkie aplikacje",
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
                                )
                            }
                        }
                        items(items = remainingApps, key = { it.packageName }) { app ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                    .videaDpadFocusable().clickable {
                                        rememberApp(app)
                                        onAppSelected(app)
                                    }
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                    Text(app.label, style = MaterialTheme.typography.titleMedium)
                                    Text(app.packageName, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text("ANULUJ")
                }
            }
        )
    }
    @Composable
    fun BoxLikeDropdown(
        text: String,
        expanded: Boolean,
        onExpandedChange: (Boolean) -> Unit,
        options: List<String  >,
        onSelect: (String) -> Unit,
        modifier: Modifier = Modifier
    ) {
        Column(modifier = modifier) {
            OutlinedButton(
                onClick = {
                    onExpandedChange(
                        !expanded
                    )
                },
                modifier =
                    Modifier.fillMaxWidth()
            ) {
                Text(text)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    onExpandedChange(false)
                }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(option)
                        },
                        onClick = {
                            onSelect(option)
                            onExpandedChange(false)
                        }
                    )
                }
            }
        }
    }
    /* ========================================================= */
    /*                         SERIAL                           */
    /* ========================================================= */
    @Composable
    fun SeriesPage(
        series: LibraryItem,
        onBack: () -> Unit,
        onEditEpisodes: () -> Unit,
        onEpisodeClick: (Episode) -> Unit
    ) {
        BackHandler { onBack() }
        val episodes = seriesEpisodes(series)
        val seasons = episodes.map { it.season }.distinct().sorted()
        val lastWatchedEpisode = episodes.firstOrNull { it.id == series.lastWatchedEpisodeId }
        var selectedSeason by remember(series.id, series.lastWatchedEpisodeId) {
            mutableIntStateOf(lastWatchedEpisode?.season ?: seasons.firstOrNull() ?: 1)
        }
        val visibleEpisodes = episodes.filter { it.season == selectedSeason }
        Scaffold(
            topBar = { TopAppBar(title = { Text(series.name) }) }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = onBack) { Text("← Wróć") }
                    TextButton(onClick = onEditEpisodes) { Text("Edytuj odcinki") }
                }
                lastWatchedEpisode?.let { episode ->
                    Button(
                        onClick = { onEpisodeClick(episode) },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                    ) {
                        Text("▶ Kontynuuj: S${episode.season}E${episode.episode} • ${episode.title}")
                    }
                }
                if (seasons.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Ten serial nie ma jeszcze odcinków.")
                    }
                } else {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(seasons) { season ->
                            FilterChip(
                                selected = season == selectedSeason,
                                onClick = { selectedSeason = season },
                                label = { Text("Sezon $season") }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(visibleEpisodes, key = { it.id }) { episode ->
                            Card(
                                modifier = Modifier.fillMaxWidth()
                                    .videaDpadFocusable()
                                    .clickable { onEpisodeClick(episode) }
                            ) {
                                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                                    Text(
                                        "Odcinek ${episode.episode}: ${episode.title}",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    episode.description?.takeIf { it.isNotBlank() }?.let {
                                        Text(it, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (episode.url != null) {
                                        Text("Osobne źródło odcinka", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    @Composable
    fun EditEpisodesDialog(
        series: LibraryItem,
        onDismiss: () -> Unit,
        onSave: (LibraryItem) -> Unit
    ) {
        val context = LocalContext.current
        val episodes = remember(series.id) {
            mutableStateListOf<Episode>().apply { addAll(seriesEpisodes(series)) }
        }
        var subtitleEpisodeIndex by remember(series.id) { mutableIntStateOf(-1) }
        val episodeSubtitleLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            val index = subtitleEpisodeIndex
            if (uri != null && index in episodes.indices) {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {
                }
                val episode = episodes[index]
                val savedPath = zapiszNapisyZUri(context, episode.id, uri)
                if (savedPath != null) {
                    val updatedTracks = (episode.subtitleTracks.filterNot { it.filePath == savedPath } +
                            SubtitleTrack(filePath = savedPath, language = "Polski"))
                    episodes[index] = episode.copy(subtitleTracks = updatedTracks)
                    Toast.makeText(context, "Dodano napisy do odcinka", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Nie udało się skopiować pliku napisów", Toast.LENGTH_SHORT).show()
                }
            }
            subtitleEpisodeIndex = -1
        }
        fun secondsOrNull(value: String): Long? = value.trim().takeIf { it.isNotEmpty() }?.toLongOrNull()?.takeIf { it <= Long.MAX_VALUE / 1000L }?.coerceAtLeast(0L)?.times(1000L)
        var invalidTimes by remember(series.id) { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Edytuj odcinki — ${series.name}") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Zmiany zapisują się w danych serialu. Czasy intro i outro podawaj w sekundach.", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(
                        onClick = {
                            val season = episodes.maxOfOrNull { it.season } ?: 1
                            val number = (episodes.filter { it.season == season }.maxOfOrNull { it.episode } ?: 0) + 1
                            episodes.add(Episode(id = "${series.id}_s${season}e${number}", season = season, episode = number, title = "Odcinek $number"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("＋ Dodaj odcinek do ostatniego sezonu") }
                    episodes.forEachIndexed { index, episode ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Sezon ${episode.season}, odcinek ${episode.episode}", style = MaterialTheme.typography.titleSmall)
                                    TextButton(onClick = { episodes.removeAt(index) }) { Text("Usuń") }
                                }
                                OutlinedTextField(
                                    value = episode.title,
                                    onValueChange = { episodes[index] = episodes[index].copy(title = it) },
                                    label = { Text("Tytuł odcinka") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = episode.description.orEmpty(),
                                    onValueChange = { episodes[index] = episodes[index].copy(description = it.takeIf(String::isNotBlank)) },
                                    label = { Text("Opis odcinka") }, modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = episode.url.orEmpty(),
                                    onValueChange = { episodes[index] = episodes[index].copy(url = it.takeIf(String::isNotBlank)) },
                                    label = { Text("Adres źródła (opcjonalnie)") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = episode.thumbnailUri.orEmpty(),
                                    onValueChange = { episodes[index] = episodes[index].copy(thumbnailUri = it.takeIf(String::isNotBlank)) },
                                    label = { Text("URI miniatury (opcjonalnie)") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    "Napisy odcinka: ${episode.subtitleTracks.size}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            subtitleEpisodeIndex = index
                                            episodeSubtitleLauncher.launch(arrayOf("text/*", "application/x-subrip", "application/octet-stream"))
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("＋ Dodaj napisy")
                                    }
                                    if (episode.subtitleTracks.isNotEmpty()) {
                                        OutlinedButton(
                                            onClick = {
                                                episodes[index] = episode.copy(subtitleTracks = emptyList())
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Usuń napisy")
                                        }
                                    }
                                }
                                episode.subtitleTracks.forEach { track ->
                                    Text(
                                        "${track.language}: ${File(track.filePath).name}",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2
                                    )
                                }
                                val introStart = episode.introStartMs?.div(1000L)?.toString().orEmpty()
                                val introEnd = episode.introEndMs?.div(1000L)?.toString().orEmpty()
                                val outroStart = episode.outroStartMs?.div(1000L)?.toString().orEmpty()
                                val outroEnd = episode.outroEndMs?.div(1000L)?.toString().orEmpty()
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(value = introStart, onValueChange = { v -> episodes[index] = episodes[index].copy(introStartMs = secondsOrNull(v)) }, label = { Text("Intro od (s)") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = introEnd, onValueChange = { v -> episodes[index] = episodes[index].copy(introEndMs = secondsOrNull(v)) }, label = { Text("Intro do (s)") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(value = outroStart, onValueChange = { v -> episodes[index] = episodes[index].copy(outroStartMs = secondsOrNull(v)) }, label = { Text("Outro od (s)") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = outroEnd, onValueChange = { v -> episodes[index] = episodes[index].copy(outroEndMs = secondsOrNull(v)) }, label = { Text("Outro do (s)") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                            }
                        }
                    }
                    if (invalidTimes) Text("Sprawdź czasy: wpisz nieujemne sekundy, a koniec zakresu musi być późniejszy od początku.", color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val valid = episodes.all { e ->
                        listOf(e.introStartMs, e.introEndMs, e.outroStartMs, e.outroEndMs).all { it == null || it >= 0L } &&
                                ((e.introStartMs == null && e.introEndMs == null) || (e.introStartMs != null && e.introEndMs != null && e.introEndMs > e.introStartMs)) &&
                                ((e.outroStartMs == null && e.outroEndMs == null) || (e.outroStartMs != null && e.outroEndMs != null && e.outroEndMs > e.outroStartMs))
                    }
                    if (valid) {
                        val editedEpisodes = episodes.toList().sortedWith(compareBy<Episode> { it.season }.thenBy { it.episode })
                        val maxSeason = editedEpisodes.maxOfOrNull { it.season } ?: 0
                        onSave(series.copy(
                            episodesData = editedEpisodes,
                            seasonCount = maxSeason,
                            episodesPerSeason = if (maxSeason == 0) emptyList() else (1..maxSeason).map { season -> editedEpisodes.count { it.season == season } },
                            episodeTitles = editedEpisodes.map { it.title },
                            episodeUrls = editedEpisodes.map { it.url.orEmpty() }
                        ))
                    } else invalidTimes = true
                }) { Text("Zapisz") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } }
        )
    }

    // createEpisodeItem is defined at file scope.
    // seriesEpisodes is defined at file scope.
    fun queryDisplayName(context: Context, uri: Uri): String? {
        return context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            val columnIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (columnIndex >= 0 && cursor.moveToFirst()) cursor.getString(columnIndex) else null
        }
    }

    fun detectSeasonEpisode(name: String): Pair<Int, Int>? {
        val patterns = listOf(
            Regex("""(?i)(?:^|\b)s(\d{1,2})[ ._-]*e(\d{1,3})(?:\b|$)"""),
            Regex("""(?i)(?:^|\b)(\d{1,2})x(\d{1,3})(?:\b|$)"""),
            Regex("""(?i)sezon[ ._-]*(\d{1,2}).{0,20}?(?:odcinek|episode|ep)[ ._-]*(\d{1,3})""")
        )

        for (pattern in patterns) {
            val match = pattern.find(name) ?: continue
            val season = match.groupValues[1].toIntOrNull() ?: continue
            val episode = match.groupValues[2].toIntOrNull() ?: continue
            if (season > 0 && episode > 0) return season to episode
        }
        return null
    }
    // normalizeSeriesItem is defined at file scope.
    // calculateEpisodeTitleIndex is defined at file scope.
    @Composable
    fun OptionSelectionDialog(
        title: String,
        options: List<String>,
        selectedOption: String,
        onOptionSelected: (String) -> Unit,
        onDismiss: () -> Unit
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(title) },
            text = {
                LazyColumn {
                    items(options) { option ->
                        val isSelected = option == selectedOption
                        TextButton(
                            onClick = {
                                onOptionSelected(option)
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    option,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                if (isSelected) {
                                    Text("●", color = MaterialTheme.colorScheme.primary)
                                } else {
                                    Text("○", color = MaterialTheme.colorScheme.outline)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("ANULUJ")
                }
            }
        )
    }
    /* ========================================================= */
    /*                         TRYB TV                           */
    /* ========================================================= */
    @Composable
    fun TvModeScreen(
        preferences: SharedPreferences,
        files: List<LibraryItem>,
        folders: List<LibraryFolder>,
        onBack: () -> Unit,
        onPlayChannel: (TvChannel) -> Unit
    ) {
        val channels = remember { mutableStateListOf<TvChannel>().apply { addAll(wczytajTvChannels(preferences)) } }
        var channelName by rememberSaveable { mutableStateOf("") }
        var selectedFolderId by rememberSaveable { mutableStateOf<String?>(folders.firstOrNull()?.id) }
        var sourceMode by rememberSaveable { mutableStateOf("folder") }
        val selectedIds = remember { mutableStateListOf<String>() }
        var randomStart by remember { mutableStateOf(preferences.getBoolean("videa_tv_random_start", false)) }
        val localFiles = files.filter { it.source == SOURCE_LOCAL && !it.isSeries }
        BackHandler { onBack() }
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Tryb TV") },
                    navigationIcon = {
                        TextButton(onClick = onBack) { Text("← Wróć") }
                    }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text("Odtwarzanie kanału", style = MaterialTheme.typography.titleLarge)
                    SwitchRow(
                        title = "Zaczynaj materiał od losowego momentu",
                        checked = randomStart,
                        onCheckedChange = {
                            randomStart = it
                            preferences.edit { putBoolean("videa_tv_random_start", it) }
                        }
                    )
                    Text(
                        if (randomStart) "Każdy film w kanale rozpocznie się w losowym miejscu." else "Każdy film w kanale rozpocznie się od początku.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                item {
                    Text("Utwórz kanał", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = channelName,
                        onValueChange = { channelName = it },
                        label = { Text("Nazwa kanału") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = sourceMode == "folder", onClick = { sourceMode = "folder" })
                        Text("Folder")
                        Spacer(Modifier.width(12.dp))
                        RadioButton(selected = sourceMode == "files", onClick = { sourceMode = "files" })
                        Text("Wybrane pliki")
                    }
                    if (sourceMode == "folder") {
                        if (folders.isEmpty()) {
                            Text("Najpierw dodaj folder do biblioteki.")
                        } else {
                            folders.forEach { folder ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable { selectedFolderId = folder.id }.padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedFolderId == folder.id,
                                        onClick = { selectedFolderId = folder.id }
                                    )
                                    Column {
                                        Text(folder.name)
                                        Text(
                                            "Materiały bezpośrednio w tym folderze",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        if (localFiles.isEmpty()) {
                            Text("Brak lokalnych plików w bibliotece.")
                        } else {
                            localFiles.forEach { item ->
                                SwitchRow(
                                    title = item.name,
                                    checked = selectedIds.contains(item.id),
                                    onCheckedChange = { checked ->
                                        if (checked && !selectedIds.contains(item.id)) selectedIds.add(item.id)
                                        if (!checked) selectedIds.remove(item.id)
                                    }
                                )
                            }
                        }
                    }
                    Button(
                        onClick = {
                            val name = channelName.trim()
                            val validSource = if (sourceMode == "folder") {
                                selectedFolderId != null
                            } else {
                                selectedIds.isNotEmpty()
                            }
                            if (name.isNotBlank() && validSource) {
                                val channel = TvChannel(
                                    name = name,
                                    folderId = if (sourceMode == "folder") selectedFolderId else null,
                                    itemIds = if (sourceMode == "files") selectedIds.toList() else emptyList()
                                )
                                channels.add(channel)
                                zapiszTvChannels(preferences, channels)
                                channelName = ""
                                selectedIds.clear()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = channelName.isNotBlank() &&
                                (if (sourceMode == "folder") selectedFolderId != null else selectedIds.isNotEmpty())
                    ) { Text("Dodaj kanał") }
                }
                item { Text("Twoje kanały", style = MaterialTheme.typography.titleLarge) }
                if (channels.isEmpty()) {
                    item { Text("Nie ma jeszcze kanałów. Utwórz kanał z folderu lub wybranych plików.") }
                } else {
                    items(channels, key = { it.id }) { channel ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(channel.name, style = MaterialTheme.typography.titleMedium)
                                Text("${tvItemsForChannel(channel, files).size} dostępnych materiałów")
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onPlayChannel(channel) },
                                        enabled = tvItemsForChannel(channel, files).isNotEmpty()
                                    ) { Text("Oglądaj") }
                                    OutlinedButton(onClick = {
                                        channels.remove(channel)
                                        zapiszTvChannels(preferences, channels)
                                    }) { Text("Usuń") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    /* ========================================================= */
    /*                       USTAWIENIA                          */
    /* ========================================================= */
    @Composable
    fun SettingsScreen(
        settings: VideaSettings,
        preferences: SharedPreferences,
        libraryItems: List<LibraryItem> = emptyList(),
        onSettingsChange: (VideaSettings) -> Unit,
        onCleanFileIdentifiers: (List<LibraryItem>) -> Unit = {},
        onOpenTvMode: () -> Unit = {},
        onBack: () -> Unit
    ) {
        val context = LocalContext.current
        val styleImportScope = rememberCoroutineScope()
        var notificationPermissionGranted by remember {
            mutableStateOf(
                android.os.Build.VERSION.SDK_INT < 33 ||
                        ContextCompat.checkSelfPermission(
                            context,
                            android.Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED
            )
        }
        val notificationPermissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            notificationPermissionGranted = granted
            Toast.makeText(
                context,
                if (granted) "Powiadomienia Videa są dozwolone." else "Powiadomienia pozostają wyłączone.",
                Toast.LENGTH_LONG
            ).show()
        }
        var approvedStyleUrl by rememberSaveable { mutableStateOf("") }

        var activePopupTitle by remember { mutableStateOf<String?>(null) }
        var showStylesDialog by remember { mutableStateOf(false) }
        var editingStyle by remember { mutableStateOf<VideaStylePreset?>(null) }
        var editStyleName by remember { mutableStateOf("") }
        var editStyleTheme by remember { mutableStateOf("Systemowy") }
        var editStyleAccent by remember { mutableStateOf("Morski") }
        var editStyleView by remember { mutableStateOf("Siatka") }
        var editStyleNavigation by remember { mutableStateOf("Góra") }
        var editStyleNavigationLayout by remember { mutableStateOf("Klasyczna") }
        var editStyleCard by remember { mutableStateOf("Zaokrąglone") }
        var editStylePlayer by remember { mutableStateOf("Standardowy") }
        var editStyleBackground by remember { mutableStateOf("Jednolite tło") }
        var editStyleRemoteFocus by remember { mutableStateOf("Wyraźne obramowanie") }
        var editStylePosters by remember { mutableStateOf(true) }
        var editStyleRadius by remember { mutableFloatStateOf(16f) }
        var editStyleCardSize by remember { mutableIntStateOf(160) }
        var editStyleFontScale by remember { mutableFloatStateOf(1f) }
        var editStyleHero by remember { mutableStateOf(false) }
        var detectedInputMode by remember { mutableStateOf(wykryjTrybWejsciaVidea()) }
        var interfaceModeSelection by remember {
            mutableStateOf(preferences.getString("videa_interface_mode", "Automatyczny") ?: "Automatyczny")
        }
        val effectiveInputMode = when (interfaceModeSelection) {
            "Pilot (TV)" -> "pilot"
            "Dotyk" -> "dotyk"
            else -> detectedInputMode
        }
        var autoStyleByDevice by remember { mutableStateOf(preferences.getBoolean("videa_auto_style_by_device", true)) }
        var showCleanIdentifiersDialog by remember { mutableStateOf(false) }
        var stylePresets by remember { mutableStateOf(wczytajStyleVidea(preferences)) }

        val styleExportLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/json")
        ) { uri ->
            if (uri != null) {
                val exportText = buildVideaStylePresetsExport(stylePresets)
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use {
                        it.write(exportText)
                    } ?: error("Nie udało się otworzyć pliku do zapisu.")
                }.onSuccess {
                    Toast.makeText(context, "Wyeksportowano style Videa.", Toast.LENGTH_LONG).show()
                }.onFailure { error ->
                    Toast.makeText(context, error.message ?: "Nie udało się wyeksportować stylów.", Toast.LENGTH_LONG).show()
                }
            }
        }
        val styleImportLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    } ?: error("Nie udało się odczytać pliku.")
                }.onSuccess { importText ->
                    runCatching {
                        val fileName = queryDisplayName(context, uri)
                            ?.substringBeforeLast('.')
                            ?.takeIf { it.isNotBlank() } ?: "Styl importowany"
                        val imported = parseVideaStylePresetsImport(importText, fileName)
                        val merged = (
                                stylePresets.filterNot { existing ->
                                    imported.any { it.name.equals(existing.name, ignoreCase = true) }
                                } + imported
                                ).distinctBy { it.name.lowercase() }.take(200)
                        stylePresets = merged
                        zapiszStyleVidea(preferences, merged)
                        imported.firstOrNull()?.let { zapiszAktywnyStylVidea(preferences, it, detectedInputMode) }
                        imported.firstOrNull()?.let {
                            onSettingsChange(settings.copy(
                                themeMode = it.themeMode,
                                accentColor = it.accentColor,
                                viewMode = it.viewMode,
                                showPosters = it.showPosters
                            ))
                        }
                        Toast.makeText(context, "Zaimportowano ${imported.size} stylów.", Toast.LENGTH_LONG).show()
                    }.onFailure { error ->
                        Toast.makeText(context, error.message ?: "Nieprawidłowy plik stylu.", Toast.LENGTH_LONG).show()
                    }
                }.onFailure { error ->
                    Toast.makeText(context, error.message ?: "Nie udało się odczytać pliku.", Toast.LENGTH_LONG).show()
                }
            }
        }

        DisposableEffect(context) {
            val inputManager = context.getSystemService(Context.INPUT_SERVICE) as? android.hardware.input.InputManager
            val listener = object : android.hardware.input.InputManager.InputDeviceListener {
                override fun onInputDeviceAdded(deviceId: Int) {
                    detectedInputMode = wykryjTrybWejsciaVidea()
                }
                override fun onInputDeviceRemoved(deviceId: Int) {
                    detectedInputMode = wykryjTrybWejsciaVidea()
                }
                override fun onInputDeviceChanged(deviceId: Int) {
                    detectedInputMode = wykryjTrybWejsciaVidea()
                }
            }
            inputManager?.registerInputDeviceListener(listener, android.os.Handler(android.os.Looper.getMainLooper()))
            onDispose {
                inputManager?.unregisterInputDeviceListener(listener)
            }
        }
        LaunchedEffect(effectiveInputMode, autoStyleByDevice) {
            if (autoStyleByDevice) {
                val key = if (effectiveInputMode == "pilot") "videa_style_active_pilot" else "videa_style_active_dotyk"
                val rememberedName = preferences.getString(key, null)
                val chosen = rememberedName?.let { name -> stylePresets.firstOrNull { it.name == name } }
                    ?: domyslnyStylDlaTrybu(effectiveInputMode)
                if (rememberedName == null) {
                    zapiszAktywnyStylVidea(preferences, chosen, effectiveInputMode)
                } else {
                    preferences.edit { putString("videa_style_active_name", chosen.name) }
                }
                onSettingsChange(settings.copy(
                    themeMode = chosen.themeMode,
                    accentColor = chosen.accentColor,
                    viewMode = chosen.viewMode,
                    showPosters = chosen.showPosters
                ))
            }
        }

        var newStyleName by remember { mutableStateOf("") }

        var activePopupOptions by remember { mutableStateOf<List<String>>(emptyList()) }
        var activePopupSelected by remember { mutableStateOf("") }
        var activePopupOnSelect by remember { mutableStateOf<((String) -> Unit)?>(null) }
        var showResetConfirmation by remember { mutableStateOf(false) }
        fun openPopup(
            title: String,
            options: List<String>,
            selected: String,
            onSelect: (String) -> Unit
        ) {
            activePopupTitle = title
            activePopupOptions = options
            activePopupSelected = selected
            activePopupOnSelect = onSelect
        }
        BackHandler {
            onBack()
        }
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Ustawienia") }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(12.dp)
            ) {
                item {
                    Text(
                        "Wygląd i Motyw",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingRow(
                        title = "Motyw",
                        value = settings.themeMode,
                        onClick = {
                            openPopup(
                                title = "Wybierz motyw",
                                options = listOf("Systemowy", "Jasny", "Ciemny"),
                                selected = settings.themeMode,
                                onSelect = { onSettingsChange(settings.copy(themeMode = it)) }
                            )
                        }
                    )
                    SettingRow(
                        title = "Kolor główny",
                        value = settings.accentColor,
                        onClick = {
                            openPopup(
                                title = "Wybierz kolor główny",
                                options = listOf(
                                    "Niebieski",
                                    "Fioletowy",
                                    "Zielony",
                                    "Pomarańczowy",
                                    "Różowy",
                                    "Czerwony",
                                    "Morski"
                                ),
                                selected = settings.accentColor,
                                onSelect = { onSettingsChange(settings.copy(accentColor = it)) }
                            )
                        }
                    )
                    ColorPickerRow(
                        selectedColor = settings.accentColor,
                        onColorSelected = { colorName ->
                            onSettingsChange(settings.copy(accentColor = colorName))
                        }
                    )
                    SettingRow(
                        title = "Własne style",
                        value = "${stylePresets.size} zapisanych",
                        onClick = { showStylesDialog = true }
                    )
                    SettingRow(
                        title = "Animacje i przejścia",
                        value = preferences.getString("videa_motion_mode", "Pełne") ?: "Pełne",
                        onClick = {
                            openPopup(
                                title = "Animacje i przejścia",
                                options = listOf("Pełne", "Szybkie", "Wyłączone"),
                                selected = preferences.getString("videa_motion_mode", "Pełne") ?: "Pełne",
                                onSelect = { mode -> preferences.edit { putString("videa_motion_mode", mode) } }
                            )
                        }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { styleImportLauncher.launch(arrayOf("application/json", "text/css", "text/plain", "*/*")) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Importuj") }
                        OutlinedButton(
                            onClick = { styleExportLauncher.launch("videa-style-presets.json") },
                            modifier = Modifier.weight(1f),
                            enabled = stylePresets.isNotEmpty()
                        ) { Text("Eksportuj") }
                    }
                    OutlinedTextField(
                        value = approvedStyleUrl,
                        onValueChange = { approvedStyleUrl = it.take(2048) },
                        label = { Text("Adres HTTPS do zatwierdzonego CSS / JSON") },
                        placeholder = { Text("https://example.com/theme.css") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            val requestedUrl = approvedStyleUrl.trim()
                            if (requestedUrl.isBlank()) {
                                Toast.makeText(context, "Wpisz adres HTTPS.", Toast.LENGTH_SHORT).show()
                            } else {
                                styleImportScope.launch {
                                    val downloaded = runCatching {
                                        withContext(Dispatchers.IO) { downloadApprovedStyleSource(requestedUrl) }
                                    }
                                    downloaded.onSuccess { sourceText ->
                                        runCatching {
                                            val imported = parseVideaStylePresetsImport(sourceText, "Styl z zatwierdzonej strony")
                                            val merged = (
                                                    stylePresets.filterNot { existing ->
                                                        imported.any { it.name.equals(existing.name, ignoreCase = true) }
                                                    } + imported
                                                    ).distinctBy { it.name.lowercase() }.take(200)
                                            stylePresets = merged
                                            zapiszStyleVidea(preferences, merged)
                                            imported.firstOrNull()?.let { zapiszAktywnyStylVidea(preferences, it, detectedInputMode) }
                                            imported.firstOrNull()?.let {
                                                onSettingsChange(settings.copy(
                                                    themeMode = it.themeMode,
                                                    accentColor = it.accentColor,
                                                    viewMode = it.viewMode,
                                                    showPosters = it.showPosters
                                                ))
                                            }
                                            Toast.makeText(context, "Zaimportowano styl ze wskazanego źródła.", Toast.LENGTH_LONG).show()
                                        }.onFailure { error ->
                                            Toast.makeText(context, error.message ?: "Nie udało się rozpoznać stylu.", Toast.LENGTH_LONG).show()
                                        }
                                    }.onFailure { error ->
                                        Toast.makeText(context, error.message ?: "Nie udało się pobrać zatwierdzonego źródła.", Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Pobierz zatwierdzony styl") }
                    Text(
                        "Import obsługuje eksport Videa, tokeny Figma w JSON oraz zmienne CSS. Adres strony musi być HTTPS; pobierany jest wyłącznie tekst CSS / JSON albo style inline HTML. Skrypty nie są uruchamiane.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    SwitchRow(
                        title = "Automatyczny styl dla urządzenia wejściowego",
                        checked = autoStyleByDevice,
                        onCheckedChange = { enabled ->
                            autoStyleByDevice = enabled
                            preferences.edit { putBoolean("videa_auto_style_by_device", enabled) }
                            if (enabled) detectedInputMode = wykryjTrybWejsciaVidea()
                        }
                    )
                    SettingRow(
                        title = "Interfejs Videa",
                        value = interfaceModeSelection,
                        onClick = {
                            openPopup(
                                title = "Wybierz interfejs",
                                options = listOf("Automatyczny", "Dotyk", "Pilot (TV)"),
                                selected = interfaceModeSelection,
                                onSelect = { selected ->
                                    interfaceModeSelection = selected
                                    preferences.edit { putString("videa_interface_mode", selected) }
                                    autoStyleByDevice = true
                                    preferences.edit { putBoolean("videa_auto_style_by_device", true) }
                                    if (selected == "Automatyczny") detectedInputMode = wykryjTrybWejsciaVidea()
                                }
                            )
                        }
                    )
                    Text(
                        "Aktywny sposób obsługi: ${if (effectiveInputMode == "pilot") "pilot / D-pad" else "dotyk"}. W trybie TV Videa stosuje osobny układ nawigacji i większe elementy.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    SettingRow(
                        title = "Oczyść identyfikatory z nazw",
                        value = "${libraryItems.count { cleanTrailingFileIdentifier(it.name) != it.name }} do poprawy",
                        onClick = { showCleanIdentifiersDialog = true }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Uprawnienia i prywatność",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    SettingRow(
                        title = "Powiadomienia Videa",
                        value = if (notificationPermissionGranted) "Dozwolone" else "Wyłączone",
                        onClick = {
                            if (android.os.Build.VERSION.SDK_INT < 33) {
                                Toast.makeText(context, "Ta wersja Androida nie wymaga osobnej zgody na powiadomienia.", Toast.LENGTH_LONG).show()
                            } else if (!notificationPermissionGranted) {
                                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                runCatching {
                                    context.startActivity(
                                        Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                            .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                                    )
                                }.onFailure {
                                    Toast.makeText(context, "Nie udało się otworzyć ustawień powiadomień.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                    Text(
                        "Do dodawania i odczytu filmów Videa korzysta z selektora plików Androida. Aplikacja nie żąda dostępu do całej pamięci urządzenia; zgoda na powiadomienia jest osobna i można ją zmienić w ustawieniach systemowych.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        "Odtwarzanie",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingRow(
                        title = "Rozdzielczość / Jakość",
                        value = settings.quality,
                        onClick = {
                            openPopup(
                                title = "Wybierz rozdzielczość / jakość",
                                options = QUALITY_OPTIONS,
                                selected = settings.quality,
                                onSelect = { onSettingsChange(settings.copy(quality = it)) }
                            )
                        }
                    )
                    SettingRow(
                        title = "Prędkość odtwarzania",
                        value = "${settings.playbackSpeed}×",
                        onClick = {
                            openPopup(
                                title = "Prędkość odtwarzania",
                                options = listOf("0.5×", "0.75×", "1.0×", "1.25×", "1.5×", "1.75×", "2.0×"),
                                selected = "${settings.playbackSpeed}×",
                                onSelect = { selectedStr ->
                                    val speed = selectedStr.replace("×", "").toFloatOrNull() ?: 1f
                                    onSettingsChange(settings.copy(playbackSpeed = speed))
                                }
                            )
                        }
                    )
                    SwitchRow(
                        title = "Automatyczne przechodzenie do następnego odcinka",
                        checked = settings.autoNextEpisode,
                        onCheckedChange = { onSettingsChange(settings.copy(autoNextEpisode = it)) }
                    )
                    SwitchRow(
                        title = "Automatyczne pomijanie czołówki i outro",
                        checked = settings.autoSkipIntroOutro,
                        onCheckedChange = { onSettingsChange(settings.copy(autoSkipIntroOutro = it)) }
                    )
                    SwitchRow(
                        title = "Zapamiętywanie pozycji",
                        checked = settings.rememberPosition,
                        onCheckedChange = { onSettingsChange(settings.copy(rememberPosition = it)) }
                    )
                    Text(
                        "Odtwarzacz",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SwitchRow(
                        title = "Dwuklik przewija",
                        checked = settings.doubleTapSeek,
                        onCheckedChange = { onSettingsChange(settings.copy(doubleTapSeek = it)) }
                    )
                    Text("Czas przewijania: ±${settings.seekIntervalSeconds} s", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = settings.seekIntervalSeconds.toFloat(),
                        onValueChange = { onSettingsChange(settings.copy(seekIntervalSeconds = it.toInt().coerceIn(5, 60))) },
                        valueRange = 5f..60f,
                        steps = 10
                    )
                    SwitchRow(
                        title = "Automatyczne ukrywanie sterowania",
                        checked = settings.autoHidePlayerControls,
                        onCheckedChange = { onSettingsChange(settings.copy(autoHidePlayerControls = it)) }
                    )
                    Text("Czas ukrycia sterowania: ${settings.playerControlsHideSeconds}s")
                    Slider(
                        value = settings.playerControlsHideSeconds.toFloat(),
                        onValueChange = { onSettingsChange(settings.copy(playerControlsHideSeconds = it.toInt().coerceIn(5, 60))) },
                        valueRange = 5f..60f,
                        steps = 10
                    )
                    SwitchRow(
                        title = "Nie wygaszaj ekranu podczas oglądania",
                        checked = settings.keepScreenOn,
                        onCheckedChange = { onSettingsChange(settings.copy(keepScreenOn = it)) }
                    )
                    SwitchRow(
                        title = "Obraz w obrazie (PiP)",
                        checked = settings.pictureInPicture,
                        onCheckedChange = { onSettingsChange(settings.copy(pictureInPicture = it)) }
                    )
                    SwitchRow(
                        title = "Klatka po klatce",
                        checked = settings.frameByFrame,
                        onCheckedChange = { onSettingsChange(settings.copy(frameByFrame = it)) }
                    )
                    SwitchRow(
                        title = "Gest powiększania obrazu",
                        checked = settings.pinchToZoom,
                        onCheckedChange = { onSettingsChange(settings.copy(pinchToZoom = it)) }
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        "Streaming",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SwitchRow(
                        title = "Tylko Wi-Fi dla strumieni odtwarzanych w Videa",
                        checked = settings.wifiOnlyStreaming,
                        onCheckedChange = { onSettingsChange(settings.copy(wifiOnlyStreaming = it)) }
                    )
                    Text(
                        "To ograniczenie dotyczy odtwarzania adresów internetowych bezpośrednio w Videa, nie transmisji wewnątrz innych aplikacji.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    SettingRow(
                        title = "Sposób otwierania",
                        value = when (settings.streamingMode) {
                            PREF_ONLINE -> "Otwórz URL"
                            PREF_OFFLINE -> "Otwórz w aplikacji"
                            else -> "Pytaj"
                        },
                        onClick = {
                            openPopup(
                                title = "Sposób otwierania materiału",
                                options = listOf("Pytaj za każdym razem", "Otwórz URL", "Otwórz w aplikacji"),
                                selected = when (settings.streamingMode) {
                                    PREF_ONLINE -> "Otwórz URL"
                                    PREF_OFFLINE -> "Otwórz w aplikacji"
                                    else -> "Pytaj za każdym razem"
                                },
                                onSelect = { sel ->
                                    val mode = when (sel) {
                                        "Otwórz URL" -> PREF_ONLINE
                                        "Otwórz w aplikacji" -> PREF_OFFLINE
                                        else -> PREF_ASK
                                    }
                                    onSettingsChange(settings.copy(streamingMode = mode))
                                }
                            )
                        }
                    )
                    SwitchRow(
                        title = "Pytaj przed otwarciem: URL czy aplikacja",
                        checked = settings.openServiceAppAutomatically,
                        onCheckedChange = { onSettingsChange(settings.copy(openServiceAppAutomatically = it)) }
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        "Napisy",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingRow(
                        title = "Domyślny język napisów",
                        value = settings.subtitleLanguage,
                        onClick = {
                            openPopup(
                                title = "Domyślny język napisów",
                                options = listOf("Auto", "Polski", "English", "Deutsch", "Francais", "Español"),
                                selected = settings.subtitleLanguage,
                                onSelect = { onSettingsChange(settings.copy(subtitleLanguage = it)) }
                            )
                        }
                    )
                    SettingRow(
                        title = "Rozmiar napisów",
                        value = settings.subtitleSize,
                        onClick = {
                            openPopup(
                                title = "Rozmiar napisów",
                                options = listOf("Mały", "Normalny", "Duży", "Bardzo duży"),
                                selected = settings.subtitleSize,
                                onSelect = { onSettingsChange(settings.copy(subtitleSize = it)) }
                            )
                        }
                    )
                    SettingRow(
                        title = "Kolor tekstu napisów",
                        value = settings.subtitleTextColor,
                        onClick = {
                            openPopup(
                                title = "Kolor tekstu napisów",
                                options = listOf("Biały", "Żółty", "Cyjan", "Zielony"),
                                selected = settings.subtitleTextColor,
                                onSelect = { onSettingsChange(settings.copy(subtitleTextColor = it)) }
                            )
                        }
                    )
                    SettingRow(
                        title = "Obrys napisów",
                        value = settings.subtitleOutline,
                        onClick = {
                            openPopup(
                                title = "Obrys napisów",
                                options = listOf("Czarny kontur", "Cień", "Brak"),
                                selected = settings.subtitleOutline,
                                onSelect = { onSettingsChange(settings.copy(subtitleOutline = it)) }
                            )
                        }
                    )
                    SwitchRow(
                        title = "Automatycznie pobieraj podane napisy",
                        checked = settings.downloadSubtitles,
                        onCheckedChange = { onSettingsChange(settings.copy(downloadSubtitles = it)) }
                    )
                    SwitchRow(
                        title = "Napisy dla osób niesłyszących",
                        checked = settings.hearingImpaired,
                        onCheckedChange = { onSettingsChange(settings.copy(hearingImpaired = it)) }
                    )
                    SwitchRow(
                        title = "Tło napisów",
                        checked = settings.subtitleBackground,
                        onCheckedChange = { onSettingsChange(settings.copy(subtitleBackground = it)) }
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        "Biblioteka",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingRow(
                        title = "Widok",
                        value = settings.viewMode,
                        onClick = {
                            openPopup(
                                title = "Widok biblioteki",
                                options = listOf("Lista", "Siatka"),
                                selected = settings.viewMode,
                                onSelect = { onSettingsChange(settings.copy(viewMode = it)) }
                            )
                        }
                    )
                    SettingRow(
                        title = "Sortowanie",
                        value = settings.sorting,
                        onClick = {
                            openPopup(
                                title = "Kryterium sortowania",
                                options = listOf("Nazwa", "Data dodania", "Ostatnio oglądane", "Rozmiar", "Długość", "Rozdzielczość", "Typ"),
                                selected = settings.sorting,
                                onSelect = { onSettingsChange(settings.copy(sorting = it)) }
                            )
                        }
                    )
                    SwitchRow(
                        title = "Sortowanie malejące",
                        checked = settings.descending,
                        onCheckedChange = { onSettingsChange(settings.copy(descending = it)) }
                    )
                    SwitchRow(
                        title = "Foldery na początku",
                        checked = settings.foldersFirst,
                        onCheckedChange = { onSettingsChange(settings.copy(foldersFirst = it)) }
                    )
                    SwitchRow(
                        title = "Pokazuj opisy",
                        checked = settings.showDescriptions,
                        onCheckedChange = { onSettingsChange(settings.copy(showDescriptions = it)) }
                    )
                    SwitchRow(
                        title = "Pokazuj plakaty",
                        checked = settings.showPosters,
                        onCheckedChange = { onSettingsChange(settings.copy(showPosters = it)) }
                    )
                    SwitchRow(
                        title = "Potwierdzaj usuwanie",
                        checked = settings.confirmDelete,
                        onCheckedChange = { onSettingsChange(settings.copy(confirmDelete = it)) }
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        "Polecenia i statystyki",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SwitchRow(
                        title = "Pokazuj lokalne polecenia",
                        checked = settings.recommendationsEnabled,
                        onCheckedChange = { onSettingsChange(settings.copy(recommendationsEnabled = it)) }
                    )
                    SwitchRow(
                        title = "Włącz statystyki oglądania",
                        checked = settings.statisticsEnabled,
                        onCheckedChange = { onSettingsChange(settings.copy(statisticsEnabled = it)) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingRow(
                        title = "Przywróć ustawienia domyślne",
                        value = "Resetuj preferencje Videa",
                        onClick = { showResetConfirmation = true }
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        "Informacja",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Jakość ogranicza maksymalną rozdzielczość wybieranego strumienia. " +
                                "Jeżeli źródło ma tylko jedną ścieżkę wideo, nie zostanie ono " +
                                "sztucznie przeskalowane do niższej jakości."
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Napisy można pobierać z bezpośrednich adresów plików .srt lub .vtt. " +
                                "Serwisy z DRM nie udostępniają swoich wewnętrznych napisów aplikacji Videa."
                    )
                }
            }
        }

        if (showCleanIdentifiersDialog) {
            val cleanedItems = libraryItems.map { item ->
                item.copy(name = cleanTrailingFileIdentifier(item.name))
            }
            val changedCount = cleanedItems.count { cleaned ->
                libraryItems.any { it.id == cleaned.id && it.name != cleaned.name }
            }
            AlertDialog(
                onDismissRequest = { showCleanIdentifiersDialog = false },
                title = { Text("Oczyścić nazwy?") },
                text = { Text("Liczba nazw do poprawy: $changedCount. Zmiana dotyczy nazw widocznych w bibliotece Videa, a nie nazw plików w pamięci urządzenia.") },
                confirmButton = {
                    TextButton(onClick = {
                        if (changedCount > 0) onCleanFileIdentifiers(cleanedItems)
                        showCleanIdentifiersDialog = false
                    }, enabled = changedCount > 0) { Text("Oczyść") }
                },
                dismissButton = {
                    TextButton(onClick = { showCleanIdentifiersDialog = false }) { Text("Anuluj") }
                }
            )
        }


        if (showStylesDialog) {
            AlertDialog(
                onDismissRequest = { showStylesDialog = false },
                title = { Text("Własne style aplikacji") },
                text = {
                    Column {
                        Text("Style możesz tworzyć, edytować, stosować i usuwać ręcznie. Możesz też dodać gotowy układ dla obsługi dotykowej lub pilota.")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val preset = domyslnyStylDlaTrybu("dotyk")
                                    if (stylePresets.none { it.name == preset.name }) {
                                        stylePresets = stylePresets + preset
                                        zapiszStyleVidea(preferences, stylePresets)
                                    }
                                },
                                enabled = stylePresets.none { it.name == "Videa Dotyk — domyślny" }
                            ) { Text("Dodaj styl dotykowy") }
                            OutlinedButton(
                                onClick = {
                                    val preset = domyslnyStylDlaTrybu("pilot")
                                    if (stylePresets.none { it.name == preset.name }) {
                                        stylePresets = stylePresets + preset
                                        zapiszStyleVidea(preferences, stylePresets)
                                    }
                                },
                                enabled = stylePresets.none { it.name == "Videa Pilot — domyślny" }
                            ) { Text("Dodaj styl pilota") }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Zapisz też ręcznie bieżący motyw i kolor:", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newStyleName,
                            onValueChange = { newStyleName = it.take(40) },
                            label = { Text("Nazwa stylu") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val name = newStyleName.trim()
                                if (name.isNotBlank() && stylePresets.none { it.name.equals(name, ignoreCase = true) }) {
                                    val savedCurrentStyle = VideaStylePreset(
                                        name = name,
                                        themeMode = settings.themeMode,
                                        accentColor = settings.accentColor,
                                        viewMode = settings.viewMode,
                                        showPosters = settings.showPosters,
                                        navigationPosition = preferences.getString("videa_navigation_position", "Góra") ?: "Góra",
                                        navigationStyle = preferences.getString("videa_style_navigation_style", "Klasyczna") ?: "Klasyczna",
                                        playerLayout = preferences.getString("videa_style_player_layout", "Standardowy") ?: "Standardowy",
                                        remoteFocus = preferences.getString("videa_style_remote_focus", "Wyraźne obramowanie") ?: "Wyraźne obramowanie",
                                        cardStyle = preferences.getString("videa_style_card_style", "Zaokrąglone") ?: "Zaokrąglone",
                                        backgroundStyle = preferences.getString("videa_style_background_style", "Jednolite tło") ?: "Jednolite tło",
                                        cardRadiusDp = preferences.getInt("videa_style_card_radius", 16),
                                        cardMinSizeDp = preferences.getInt("videa_style_card_min_size", 160),
                                        typographyScale = preferences.getFloat("videa_style_typography_scale", 1f),
                                        showHero = preferences.getBoolean("videa_style_show_hero", false)
                                    )
                                    stylePresets = stylePresets + savedCurrentStyle
                                    zapiszStyleVidea(preferences, stylePresets)
                                    zapiszAktywnyStylVidea(preferences, savedCurrentStyle, detectedInputMode)
                                    newStyleName = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Zapisz bieżący wygląd") }
                        Spacer(modifier = Modifier.height(8.dp))
                        if (stylePresets.isEmpty()) {
                            Text("Nie zapisano jeszcze żadnych stylów.")
                        } else {
                            LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                                items(stylePresets, key = { it.name }) { style ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(style.name, style = MaterialTheme.typography.titleSmall)
                                            Text("${style.themeMode} • ${style.accentColor}", style = MaterialTheme.typography.bodySmall)
                                        }
                                        TextButton(onClick = {
                                            zapiszAktywnyStylVidea(preferences, style, detectedInputMode)
                                            onSettingsChange(settings.copy(themeMode = style.themeMode, accentColor = style.accentColor, viewMode = style.viewMode, showPosters = style.showPosters))
                                        }) { Text("Zastosuj") }
                                        TextButton(onClick = {
                                            editingStyle = style
                                            editStyleName = style.name
                                            editStyleTheme = style.themeMode
                                            editStyleAccent = style.accentColor
                                            editStyleView = style.viewMode
                                            editStyleNavigation = style.navigationPosition
                                            editStyleNavigationLayout = style.navigationStyle
                                            editStyleCard = style.cardStyle
                                            editStylePlayer = style.playerLayout
                                            editStyleBackground = style.backgroundStyle
                                            editStyleRemoteFocus = style.remoteFocus
                                            editStylePosters = style.showPosters
                                            editStyleRadius = style.cardRadiusDp.toFloat()
                                            editStyleCardSize = style.cardMinSizeDp
                                            editStyleFontScale = style.typographyScale
                                            editStyleHero = style.showHero
                                        }) { Text("Edytuj") }
                                        TextButton(onClick = {
                                            stylePresets = stylePresets.filterNot { it.name == style.name }
                                            zapiszStyleVidea(preferences, stylePresets)
                                        }) { Text("Usuń") }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showStylesDialog = false }) { Text("Gotowe") }
                }
            )
        }
        if (editingStyle != null) {
            AlertDialog(
                onDismissRequest = { editingStyle = null },
                title = { Text("Edytuj styl") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val editorBackground = if (editStyleTheme == "Jasny") Color(0xFFF5F6FA) else Color(0xFF111318)
                        val editorText = if (editStyleTheme == "Jasny") Color(0xFF171923) else Color(0xFFF5F6FA)
                        val editorAccent = when (editStyleAccent) {
                            "Fioletowy" -> Color(0xFF7C4DFF)
                            "Zielony" -> Color(0xFF34C759)
                            "Pomarańczowy" -> Color(0xFFFF9500)
                            "Różowy" -> Color(0xFFFF2D55)
                            "Czerwony" -> Color(0xFFE50914)
                            "Morski" -> Color(0xFF00A7A0)
                            else -> Color(0xFF00A8E1)
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = editorBackground,
                            shape = RoundedCornerShape(editStyleRadius.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Podgląd na żywo", color = editorText, style = MaterialTheme.typography.titleMedium)
                                Surface(color = editorAccent, shape = RoundedCornerShape((editStyleRadius / 2).dp)) {
                                    Text("Biblioteka Videa  •  Filmy  •  Seriale", color = Color.White, modifier = Modifier.fillMaxWidth().padding(10.dp))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    repeat(3) { index ->
                                        Surface(
                                            modifier = Modifier.weight(1f).height(46.dp),
                                            color = if (editStyleCard == "Płaskie") editorBackground else editorAccent.copy(alpha = 0.22f),
                                            shape = RoundedCornerShape(if (editStyleCard == "Kompaktowe") 4.dp else editStyleRadius.dp),
                                            border = if (editStyleCard == "Obramowane") BorderStroke(1.dp, editorAccent) else null
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(if (index == 0) "▶" else if (index == 1) "TV" else "⋯", color = editorText)
                                            }
                                        }
                                    }
                                }
                                Text("Nawigacja: ${editStyleNavigation} • skala tekstu: ${"%.2f".format(editStyleFontScale)}", color = editorText, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        OutlinedTextField(
                            value = editStyleName,
                            onValueChange = { editStyleName = it.take(40) },
                            label = { Text("Nazwa stylu") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        SettingRow(
                            title = "Motyw",
                            value = editStyleTheme,
                            onClick = { openPopup("Motyw stylu", listOf("Systemowy", "Jasny", "Ciemny"), editStyleTheme) { editStyleTheme = it } }
                        )
                        SettingRow(
                            title = "Kolor akcentu",
                            value = editStyleAccent,
                            onClick = { openPopup("Kolor akcentu", listOf("Niebieski", "Fioletowy", "Zielony", "Pomarańczowy", "Różowy", "Czerwony", "Morski"), editStyleAccent) { editStyleAccent = it } }
                        )
                        SettingRow(
                            title = "Widok biblioteki",
                            value = editStyleView,
                            onClick = { openPopup("Widok biblioteki", listOf("Lista", "Siatka"), editStyleView) { editStyleView = it } }
                        )
                        SettingRow(
                            title = "Pozycja nawigacji",
                            value = editStyleNavigation,
                            onClick = { openPopup("Pozycja nawigacji", listOf("Góra", "Lewa strona"), editStyleNavigation) { editStyleNavigation = it } }
                        )
                        SettingRow(
                            title = "Układ nawigacji",
                            value = editStyleNavigationLayout,
                            onClick = { openPopup("Układ nawigacji", listOf("Klasyczna", "Streamingowa", "Dwie belki nawigacji", "Boczna biblioteka", "Prime Video", "Paramount+"), editStyleNavigationLayout) { editStyleNavigationLayout = it } }
                        )
                        SettingRow(
                            title = "Styl kart",
                            value = editStyleCard,
                            onClick = { openPopup("Styl kart", listOf("Zaokrąglone", "Kompaktowe", "Płaskie", "Obramowane"), editStyleCard) { editStyleCard = it } }
                        )
                        SettingRow(
                            title = "Rozmiar kafelków",
                            value = when {
                                editStyleCardSize <= 140 -> "Kompaktowe"
                                editStyleCardSize >= 180 -> "Duże"
                                else -> "Standardowe"
                            },
                            onClick = {
                                val selectedSize = when {
                                    editStyleCardSize <= 140 -> "Kompaktowe"
                                    editStyleCardSize >= 180 -> "Duże"
                                    else -> "Standardowe"
                                }
                                openPopup("Rozmiar kafelków", listOf("Kompaktowe", "Standardowe", "Duże"), selectedSize) { size ->
                                    editStyleCardSize = when (size) {
                                        "Kompaktowe" -> 128
                                        "Duże" -> 200
                                        else -> 160
                                    }
                                }
                            }
                        )
                        SettingRow(
                            title = "Układ odtwarzacza",
                            value = editStylePlayer,
                            onClick = { openPopup("Układ odtwarzacza", listOf("Standardowy", "Duże przyciski", "Minimalistyczny", "Zawsze widoczne"), editStylePlayer) { editStylePlayer = it } }
                        )
                        SettingRow(
                            title = "Tło interfejsu",
                            value = editStyleBackground,
                            onClick = { openPopup("Tło interfejsu", listOf("Jednolite tło", "Gradient", "Rozmyte"), editStyleBackground) { editStyleBackground = it } }
                        )
                        SettingRow(
                            title = "Fokus pilota",
                            value = editStyleRemoteFocus,
                            onClick = { openPopup("Fokus pilota", listOf("Wyraźne obramowanie", "Poświata", "Powiększenie", "Subtelny"), editStyleRemoteFocus) { editStyleRemoteFocus = it } }
                        )
                        SwitchRow(
                            title = "Pokazuj plakaty",
                            checked = editStylePosters,
                            onCheckedChange = { editStylePosters = it }
                        )
                        Text("Zaokrąglenie kart: ${editStyleRadius.toInt()} dp")
                        Slider(value = editStyleRadius, onValueChange = { editStyleRadius = it }, valueRange = 0f..32f, steps = 31)
                        Text("Skala tekstu: ${"%.2f".format(editStyleFontScale)}")
                        Slider(value = editStyleFontScale, onValueChange = { editStyleFontScale = it }, valueRange = 0.8f..1.3f, steps = 9)
                        SwitchRow(
                            title = "Pokazuj duży baner główny",
                            checked = editStyleHero,
                            onCheckedChange = { editStyleHero = it }
                        )
                        Text("Zmiany są zapisywane jako konfiguracja stylu; układ zależy również od obsługiwanych elementów interfejsu Videa.", style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val old = editingStyle
                        val name = editStyleName.trim()
                        if (old != null && name.isNotBlank()) {
                            val updated = old.copy(
                                name = name,
                                themeMode = editStyleTheme,
                                accentColor = editStyleAccent,
                                viewMode = editStyleView,
                                navigationPosition = editStyleNavigation,
                                navigationStyle = editStyleNavigationLayout,
                                cardStyle = editStyleCard,
                                playerLayout = editStylePlayer,
                                backgroundStyle = editStyleBackground,
                                remoteFocus = editStyleRemoteFocus,
                                showPosters = editStylePosters,
                                cardRadiusDp = editStyleRadius.toInt().coerceIn(0, 32),
                                cardMinSizeDp = editStyleCardSize.coerceIn(120, 240),
                                typographyScale = editStyleFontScale.coerceIn(0.8f, 1.3f),
                                showHero = editStyleHero
                            )
                            val renamed = stylePresets.filterNot { it.name == old.name || it.name.equals(name, ignoreCase = true) } + updated
                            stylePresets = renamed
                            zapiszStyleVidea(preferences, stylePresets)
                            zapiszAktywnyStylVidea(preferences, updated, detectedInputMode)
                            onSettingsChange(settings.copy(themeMode = updated.themeMode, accentColor = updated.accentColor, viewMode = updated.viewMode, showPosters = updated.showPosters))
                        }
                        editingStyle = null
                    }) { Text("Zapisz zmiany") }
                },
                dismissButton = {
                    TextButton(onClick = { editingStyle = null }) { Text("Anuluj") }
                }
            )
        }
        if (showResetConfirmation) {
            AlertDialog(
                onDismissRequest = { showResetConfirmation = false },
                title = { Text("Przywrócić ustawienia domyślne?") },
                text = {
                    Text("Wszystkie preferencje wyglądu, biblioteki, napisów i odtwarzania zostaną przywrócone do wartości domyślnych. Twoje pliki, foldery, historia i profile nie zostaną usunięte.")
                },
                confirmButton = {
                    TextButton(onClick = {
                        onSettingsChange(VideaSettings())
                        showResetConfirmation = false
                        activePopupTitle = null
                        activePopupOnSelect = null
                    }) { Text("PRZYWRÓĆ") }
                },
                dismissButton = {
                    TextButton(onClick = { showResetConfirmation = false }) { Text("ANULUJ") }
                }
            )
        }
        if (activePopupTitle != null && activePopupOnSelect != null) {
            OptionSelectionDialog(
                title = activePopupTitle!!,
                options = activePopupOptions,
                selectedOption = activePopupSelected,
                onOptionSelected = { activePopupOnSelect?.invoke(it) },
                onDismiss = {
                    activePopupTitle = null
                    activePopupOnSelect = null
                }
            )
        }
    }
    @Composable
    fun ColorPickerRow(
        selectedColor: String,
        onColorSelected: (String) -> Unit
    ) {
        val colors = listOf(
            "Niebieski" to Color(0xFF3478F6),
            "Fioletowy" to Color(0xFF7C4DFF),
            "Zielony" to Color(0xFF34C759),
            "Pomarańczowy" to Color(0xFFFF9500),
            "Różowy" to Color(0xFFFF2D55),
            "Czerwony" to Color(0xFFFF3B30),
            "Morski" to Color(0xFF00A7A0)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
        ) {
            Text(
                "Szybki wybór akcentu",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                colors.forEach { (name, color) ->
                    val isSelected = name == selectedColor
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(color)
                            .then(
                                if (isSelected) {
                                    Modifier.border(
                                        3.dp,
                                        MaterialTheme.colorScheme.onSurface,
                                        CircleShape
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .videaDpadFocusable().clickable {
                                onColorSelected(name)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Text(
                                "✓",
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun SettingRow(
        title: String,
        value: String,
        onClick: () -> Unit
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .videaDpadFocusable().clickable {
                    onClick()
                }
                .padding(
                    vertical = 4.dp
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {
                Text(title)
                Text(value)
            }
        }
    }
    @Composable
    fun SwitchRow(
        title: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 8.dp
                ),
            verticalAlignment =
                Alignment.CenterVertically
        ) {
            Text(
                title,
                modifier =
                    Modifier.weight(1f)
            )
            VideaSwitch(
                checked = checked,
                onCheckedChange =
                    onCheckedChange
            )
        }
    }
    /* ========================================================= */
    /*                   STREAMING                               */
    /* ========================================================= */
    fun uruchomStreaming(
        context: Context,
        item: LibraryItem,
        settings: VideaSettings
    ): LibraryItem? {
        if (settings.wifiOnlyStreaming) {
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager
            val activeNetwork = connectivityManager?.activeNetwork
            val capabilities = activeNetwork?.let { connectivityManager.getNetworkCapabilities(it) }
            val onWifi = capabilities?.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) == true
            if (!onWifi) {
                Toast.makeText(context, "Włącz Wi-Fi, aby odtworzyć ten strumień. Możesz wyłączyć ograniczenie w ustawieniach Videa.", Toast.LENGTH_LONG).show()
                return null
            }
        }
        if (item.source != SOURCE_LOCAL) {
            val clickPrefs = context.getSharedPreferences("videa_preferences", MODE_PRIVATE)
            clickPrefs.edit {
                putInt("stream_clicks_${item.source}", clickPrefs.getInt("stream_clicks_${item.source}", 0) + 1)
            }
        }
        val url =
            item.streamUrl
        when (
            settings.streamingMode
        ) {
            PREF_ONLINE -> {
                if (
                    !url.isNullOrBlank()
                ) {
                    return item.copy(
                        uri = url
                    )
                }
            }
            PREF_OFFLINE -> {
                if (
                    otworzAplikacjeStreamingowa(
                        context,
                        item.appPackage
                    )
                ) {
                    return null
                }
                if (
                    !url.isNullOrBlank()
                ) {
                    return item.copy(
                        uri = url
                    )
                }
            }
            else -> {
                if (
                    !url.isNullOrBlank()
                ) {
                    return item.copy(
                        uri = url
                    )
                }
            }
        }
        Toast.makeText(
            context,
            "Brak prawidłowego URL dla ${item.source}",
            Toast.LENGTH_LONG
        ).show()
        return null
    }
    fun otworzAplikacjeStreamingowa(
        context: Context,
        packageName: String?
    ): Boolean {
        if (
            packageName.isNullOrBlank()
        ) {
            return false
        }
        return try {
            val launchIntent =
                context.packageManager
                    .getLaunchIntentForPackage(
                        packageName
                    )
            if (
                launchIntent != null
            ) {
                launchIntent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                )
                context.startActivity(
                    launchIntent
                )
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }
    @Composable
    fun ProfileManagerDialog(
        profiles: List<VideaProfile>,
        activeProfileId: String,
        onSelect: (String) -> Unit,
        onCreate: (String, String) -> Unit,
        onRename: (String, String) -> Unit,
        onDelete: (String) -> Unit,
        onPinChanged: (String, String, String, Int, Long) -> Unit,
        onDismiss: () -> Unit
    ) {
        var newName by remember { mutableStateOf("") }
        var editingId by remember { mutableStateOf<String?>(null) }
        var editingName by remember { mutableStateOf("") }
        var pinEditorId by remember { mutableStateOf<String?>(null) }
        var pinValue by remember { mutableStateOf("") }
        var pinConfirmation by remember { mutableStateOf("") }
        var pinError by remember { mutableStateOf("") }
        var unlockProfileId by remember { mutableStateOf<String?>(null) }
        var unlockPin by remember { mutableStateOf("") }
        var unlockError by remember { mutableStateOf("") }
        var unlockClock by remember { mutableLongStateOf(System.currentTimeMillis()) }

        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Kto ogląda?", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                "Wybierz profil lub zarządzaj lokalnymi profilami Videa.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = onDismiss) { Text("✕") }
                    }

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Nowy profil", style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(
                                value = newName,
                                onValueChange = { newName = it.take(40) },
                                label = { Text("Nazwa profilu") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    val name = newName.trim()
                                    if (name.isNotBlank() && profiles.none { it.name.equals(name, ignoreCase = true) }) {
                                        onCreate(name, "👤")
                                        newName = ""
                                    }
                                },
                                enabled = newName.isNotBlank() && profiles.none {
                                    it.name.equals(newName.trim(), ignoreCase = true)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Utwórz profil")
                            }
                        }
                    }

                    Text("Dostępne profile", style = MaterialTheme.typography.titleMedium)
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(profiles, key = { it.id }) { profile ->
                            val isActive = profile.id == activeProfileId
                            Card(
                                modifier = Modifier.fillMaxWidth().videaDpadFocusable(),
                                colors = androidx.compose.material3.CardDefaults.cardColors(
                                    containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(profile.avatar, style = MaterialTheme.typography.headlineMedium)
                                        Spacer(Modifier.width(12.dp))
                                        if (editingId == profile.id) {
                                            OutlinedTextField(
                                                value = editingName,
                                                onValueChange = { editingName = it.take(40) },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f),
                                                label = { Text("Nazwa profilu") }
                                            )
                                        } else {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(profile.name, style = MaterialTheme.typography.titleMedium)
                                                Text(
                                                    if (isActive) "Aktywny profil" else "Profil lokalny",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        if (isActive && editingId != profile.id) {
                                            Text("✓", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (editingId == profile.id) {
                                            Button(
                                                onClick = {
                                                    val candidate = editingName.trim()
                                                    if (candidate.isNotBlank() && profiles.none {
                                                            it.id != profile.id && it.name.equals(candidate, ignoreCase = true)
                                                        }) {
                                                        onRename(profile.id, candidate)
                                                        editingId = null
                                                    }
                                                },
                                                enabled = editingName.isNotBlank() && profiles.none {
                                                    it.id != profile.id && it.name.equals(editingName.trim(), ignoreCase = true)
                                                }
                                            ) { Text("Zapisz nazwę") }
                                            TextButton(onClick = { editingId = null }) { Text("Anuluj") }
                                        } else {
                                            Button(
                                                onClick = {
                                                    if (profile.pinHash.isBlank()) onSelect(profile.id)
                                                    else { unlockProfileId = profile.id; unlockPin = ""; unlockError = ""; unlockClock = System.currentTimeMillis() }
                                                },
                                                enabled = !isActive,
                                                modifier = Modifier.weight(1f)
                                            ) { Text(if (isActive) "Wybrany" else "Wybierz") }
                                            TextButton(onClick = {
                                                pinEditorId = profile.id
                                                pinValue = ""
                                                pinConfirmation = ""
                                                pinError = ""
                                            }) { Text(if (profile.pinHash.isBlank()) "Ustaw PIN" else "Zmień PIN") }
                                            TextButton(onClick = {
                                                editingId = profile.id
                                                editingName = profile.name
                                            }) { Text("Zmień nazwę") }
                                            if (profiles.size > 1) {
                                                TextButton(onClick = { onDelete(profile.id) }) { Text("Usuń") }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val pinEditingProfile = profiles.firstOrNull { it.id == pinEditorId }
        if (pinEditorId != null) {
            AlertDialog(
                onDismissRequest = { pinEditorId = null },
                title = { Text(if (pinEditingProfile?.pinHash.isNullOrBlank()) "Ustaw PIN profilu" else "Zmień PIN profilu") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("PIN profilu musi zawierać od 4 do 16 cyfr. Po pięciu błędnych próbach profil zostanie czasowo zablokowany.")
                        OutlinedTextField(
                            value = pinValue,
                            onValueChange = { pinValue = it.filter(Char::isDigit).take(16); pinError = "" },
                            label = { Text("Nowy PIN") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                        )
                        OutlinedTextField(
                            value = pinConfirmation,
                            onValueChange = { pinConfirmation = it.filter(Char::isDigit).take(16); pinError = "" },
                            label = { Text("Powtórz PIN") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                        )
                        if (pinError.isNotBlank()) Text(pinError, color = MaterialTheme.colorScheme.error)
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = pinValue.length in 4..16 && pinValue == pinConfirmation && pinEditingProfile != null,
                        onClick = {
                            val salt = UUID.randomUUID().toString()
                            pinEditingProfile?.let { onPinChanged(it.id, hashProfilePin(pinValue, salt), salt, 0, 0L) }
                            pinEditorId = null
                        }
                    ) { Text("Zapisz PIN") }
                },
                dismissButton = {
                    Row {
                        if (pinEditingProfile?.pinHash?.isNotBlank() == true) {
                            TextButton(onClick = {
                                onPinChanged(pinEditingProfile.id, "", "", 0, 0L)
                                pinEditorId = null
                            }) { Text("Usuń PIN") }
                        }
                        TextButton(onClick = { pinEditorId = null }) { Text("Anuluj") }
                    }
                }
            )
        }

        val unlockingProfile = profiles.firstOrNull { it.id == unlockProfileId }
        LaunchedEffect(unlockProfileId) {
            while (unlockProfileId != null) {
                delay(1000)
                unlockClock = System.currentTimeMillis()
            }
        }
        if (unlockProfileId != null && unlockingProfile != null) {
            val remainingMs = (unlockingProfile.lockedUntil - unlockClock).coerceAtLeast(0L)
            AlertDialog(
                onDismissRequest = { unlockProfileId = null },
                title = { Text("Odblokuj profil") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Wpisz PIN profilu „${unlockingProfile.name}”.")
                        OutlinedTextField(
                            value = unlockPin,
                            onValueChange = { unlockPin = it.filter(Char::isDigit).take(16); unlockError = "" },
                            label = { Text("PIN") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            enabled = remainingMs == 0L
                        )
                        if (remainingMs > 0L) {
                            Text("Profil zablokowany. Spróbuj ponownie za ${(remainingMs + 999L) / 1000L} s.")
                        }
                        if (unlockError.isNotBlank()) Text(unlockError, color = MaterialTheme.colorScheme.error)
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = unlockPin.isNotBlank() && remainingMs == 0L,
                        onClick = {
                            if (hashProfilePin(unlockPin, unlockingProfile.pinSalt) == unlockingProfile.pinHash) {
                                onPinChanged(unlockingProfile.id, unlockingProfile.pinHash, unlockingProfile.pinSalt, 0, 0L)
                                unlockProfileId = null
                                onSelect(unlockingProfile.id)
                            } else {
                                val attempts = (unlockingProfile.failedPinAttempts + 1).coerceAtMost(5)
                                val lockUntil = if (attempts >= 5) System.currentTimeMillis() + 30_000L else 0L
                                onPinChanged(unlockingProfile.id, unlockingProfile.pinHash, unlockingProfile.pinSalt, attempts, lockUntil)
                                unlockPin = ""
                                unlockError = if (attempts >= 5) "Za dużo błędnych prób. Profil zablokowano na 30 sekund." else "Nieprawidłowy PIN. Pozostało prób: ${5 - attempts}."
                            }
                        }
                    ) { Text("Odblokuj") }
                },
                dismissButton = { TextButton(onClick = { unlockProfileId = null }) { Text("Anuluj") } }
            )
        }
    }
    // withAutomaticTags is defined at file scope.
    fun parseEpisodesData(jsonArray: JSONArray?): List<Episode> {
        if (jsonArray == null) return emptyList()
        val list = mutableListOf<Episode>()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.optJSONObject(i) ?: continue
            list.add(
                Episode(
                    id = obj.optString("id"),
                    season = obj.optInt("season", 1),
                    episode = obj.optInt("episode", 1),
                    title = obj.optString("title", "Odcinek"),
                    url = obj.optString("url").ifBlank { null },
                    description = obj.optString("description").ifBlank { null },
                    thumbnailUri = obj.optString("thumbnailUri").ifBlank { null },
                    subtitleTracks = parseSubtitleTracks(obj.optJSONArray("subtitleTracks")),
                    introStartMs = if (obj.has("introStartMs")) obj.optLong("introStartMs") else null,
                    introEndMs = if (obj.has("introEndMs")) obj.optLong("introEndMs") else null,
                    outroStartMs = if (obj.has("outroStartMs")) obj.optLong("outroStartMs") else null,
                    outroEndMs = if (obj.has("outroEndMs")) obj.optLong("outroEndMs") else null
                )
            )
        }
        return list
    }
    fun serializeEpisodesData(episodes: List<Episode>): JSONArray {
        val array = JSONArray()
        episodes.forEach { ep ->
            val obj = JSONObject()
            obj.put("id", ep.id)
            obj.put("season", ep.season)
            obj.put("episode", ep.episode)
            obj.put("title", ep.title)
            obj.put("url", ep.url ?: "")
            obj.put("description", ep.description ?: "")
            obj.put("thumbnailUri", ep.thumbnailUri ?: "")
            obj.put("subtitleTracks", serializeSubtitleTracks(ep.subtitleTracks))
            if (ep.introStartMs != null) obj.put("introStartMs", ep.introStartMs)
            if (ep.introEndMs != null) obj.put("introEndMs", ep.introEndMs)
            if (ep.outroStartMs != null) obj.put("outroStartMs", ep.outroStartMs)
            if (ep.outroEndMs != null) obj.put("outroEndMs", ep.outroEndMs)
            array.put(obj)
        }
        return array
    }
    fun wczytajWszystkieHistorie(preferences: SharedPreferences): MutableList<HistoryEntry> {
        return try {
            val stored = preferences.getString("historie_odtwarzania", null) ?: return mutableListOf()
            val array = JSONArray(stored)
            val list = mutableListOf<HistoryEntry>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list += HistoryEntry(
                    itemId = obj.optString("itemId"),
                    title = obj.optString("title"),
                    profileId = obj.optString("profileId", "default"),
                    timestamp = obj.optLong("timestamp"),
                    positionMs = obj.optLong("positionMs"),
                    durationMs = obj.optLong("durationMs"),
                    episodeInfo = obj.optString("episodeInfo").ifBlank { null }
                )
            }
            list
        } catch (_: Exception) {
            mutableListOf()
        }
    }
    fun wczytajHistorie(preferences: SharedPreferences, profileId: String): List<HistoryEntry> =
        wczytajWszystkieHistorie(preferences).filter { it.profileId == profileId }
    fun zapiszHistorie(preferences: SharedPreferences, history: List<HistoryEntry>, profileId: String) {
        val all = wczytajWszystkieHistorie(preferences)
        all.removeAll { it.profileId == profileId }
        all.addAll(history.map { if (it.profileId == profileId) it else it.copy(profileId = profileId) })
        val array = JSONArray()
        all.sortedByDescending { it.timestamp }.forEach { h ->
            array.put(JSONObject().apply {
                put("itemId", h.itemId); put("title", h.title); put("profileId", h.profileId)
                put("timestamp", h.timestamp); put("positionMs", h.positionMs); put("durationMs", h.durationMs)
                put("episodeInfo", h.episodeInfo ?: "")
            })
        }
        preferences.edit { putString("historie_odtwarzania", array.toString()) }
    }
    fun upsertHistorie(history: MutableList<HistoryEntry>, entry: HistoryEntry) {
        val index = history.indexOfFirst { it.itemId == entry.itemId && it.profileId == entry.profileId }
        if (index >= 0) history[index] = entry else history.add(0, entry)
        history.sortByDescending { it.timestamp }
    }
    fun wczytajPliki(
        preferences: SharedPreferences
    ): List<LibraryItem> {
        return try {
            val storedValue =
                preferences.all["pliki"]
            if (
                storedValue !is String
            ) {
                return emptyList()
            }
            val array =
                JSONArray(storedValue)
            val result =
                mutableListOf<LibraryItem>()
            for (
            i in 0 until array.length()
            ) {
                val obj =
                    array.getJSONObject(i)
                val episodes =
                    mutableListOf<Int>()
                val episodeArray =
                    obj.optJSONArray(
                        "episodesPerSeason"
                    )
                if (
                    episodeArray != null
                ) {
                    for (
                    j in 0 until
                            episodeArray.length()
                    ) {
                        episodes.add(
                            episodeArray.optInt(j)
                        )
                    }
                }
                val titles =
                    mutableListOf<String>()
                val titlesArray =
                    obj.optJSONArray(
                        "episodeTitles"
                    )
                if (
                    titlesArray != null
                ) {
                    for (
                    j in 0 until
                            titlesArray.length()
                    ) {
                        titles.add(
                            titlesArray.optString(j)
                        )
                    }
                }
                val urls =
                    mutableListOf<String>()
                val urlsArray =
                    obj.optJSONArray(
                        "episodeUrls"
                    )
                if (
                    urlsArray != null
                ) {
                    for (
                    j in 0 until
                            urlsArray.length()
                    ) {
                        urls.add(
                            urlsArray.optString(j)
                        )
                    }
                }
                result.add(
                    LibraryItem(
                        id =
                            obj.optString(
                                "id"
                            ),
                        name =
                            obj.optString(
                                "name"
                            ),
                        uri =
                            obj.optString(
                                "uri"
                            ),
                        folderId =
                            obj.optString(
                                "folderId"
                            ).ifBlank {
                                null
                            },
                        source =
                            obj.optString(
                                "source",
                                SOURCE_LOCAL
                            ),
                        streamUrl =
                            obj.optString(
                                "streamUrl"
                            ).ifBlank {
                                null
                            },
                        appPackage =
                            obj.optString(
                                "appPackage"
                            ).ifBlank {
                                null
                            },
                        isSeries =
                            obj.optBoolean(
                                "isSeries",
                                false
                            ),
                        season =
                            if (
                                obj.has("season")
                            ) {
                                obj.optInt(
                                    "season"
                                )
                            } else {
                                null
                            },
                        episode =
                            if (
                                obj.has("episode")
                            ) {
                                obj.optInt(
                                    "episode"
                                )
                            } else {
                                null
                            },
                        seasonCount =
                            obj.optInt(
                                "seasonCount",
                                0
                            ),
                        episodesPerSeason =
                            episodes,
                        episodeTitles =
                            titles,
                        episodeUrls =
                            urls,
                        subtitleUrl =
                            obj.optString(
                                "subtitleUrl"
                            ).ifBlank {
                                null
                            },
                        localSubtitlePath =
                            obj.optString(
                                "localSubtitlePath"
                            ).ifBlank {
                                null
                            },
                        isFavorite =
                            obj.optBoolean(
                                "isFavorite",
                                false
                            ),
                        isHidden =
                            obj.optBoolean(
                                "isHidden",
                                false
                            ),
                        addedTimestamp =
                            if (obj.has("addedTimestamp")) {
                                obj.optLong("addedTimestamp")
                            } else {
                                System.currentTimeMillis()
                            },
                        lastWatchedTimestamp =
                            obj.optLong(
                                "lastWatchedTimestamp",
                                0L
                            ),
                        lastWatchedEpisodeId =
                            obj.optString(
                                "lastWatchedEpisodeId"
                            ).ifBlank {
                                null
                            },
                        description =
                            obj.optString("description").ifBlank { null },
                        posterUri =
                            obj.optString("posterUri").ifBlank { null },
                        subtitleTracks =
                            parseSubtitleTracks(obj.optJSONArray("subtitleTracks")),
                        tagIds =
                            parseStringList(obj.optJSONArray("tagIds")),
                        collectionIds =
                            parseStringList(obj.optJSONArray("collectionIds")),
                        introStartMs =
                            if (obj.has("introStartMs")) obj.optLong("introStartMs") else null,
                        introEndMs =
                            if (obj.has("introEndMs")) obj.optLong("introEndMs") else null,
                        outroStartMs =
                            if (obj.has("outroStartMs")) obj.optLong("outroStartMs") else null,
                        outroEndMs =
                            if (obj.has("outroEndMs")) obj.optLong("outroEndMs") else null,
                        fileSizeFormatted =
                            obj.optString("fileSizeFormatted").ifBlank { null },
                        resolutionFormatted =
                            obj.optString("resolutionFormatted").ifBlank { null },
                        durationFormatted =
                            obj.optString("durationFormatted").ifBlank { null },
                        formatName =
                            obj.optString("formatName").ifBlank { null },
                        episodesData =
                            parseEpisodesData(obj.optJSONArray("episodesData"))
                    )
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }
    fun zapiszPliki(
        preferences: SharedPreferences,
        files: List<LibraryItem>
    ) {
        val array =
            JSONArray()
        files.forEach { item ->
            val obj =
                JSONObject()
            obj.put(
                "id",
                item.id
            )
            obj.put(
                "name",
                item.name
            )
            obj.put(
                "uri",
                item.uri
            )
            obj.put(
                "folderId",
                item.folderId ?: ""
            )
            obj.put(
                "source",
                item.source
            )
            obj.put(
                "streamUrl",
                item.streamUrl ?: ""
            )
            obj.put(
                "appPackage",
                item.appPackage ?: ""
            )
            obj.put(
                "isSeries",
                item.isSeries
            )
            if (
                item.season != null
            ) {
                obj.put(
                    "season",
                    item.season
                )
            }
            if (
                item.episode != null
            ) {
                obj.put(
                    "episode",
                    item.episode
                )
            }
            obj.put(
                "seasonCount",
                item.seasonCount
            )
            val episodes =
                JSONArray()
            item.episodesPerSeason
                .forEach {
                    episodes.put(it)
                }
            obj.put(
                "episodesPerSeason",
                episodes
            )
            val titles =
                JSONArray()
            item.episodeTitles
                .forEach {
                    titles.put(it)
                }
            obj.put(
                "episodeTitles",
                titles
            )
            val urls =
                JSONArray()
            item.episodeUrls
                .forEach {
                    urls.put(it)
                }
            obj.put(
                "episodeUrls",
                urls
            )
            obj.put(
                "subtitleUrl",
                item.subtitleUrl ?: ""
            )
            obj.put(
                "localSubtitlePath",
                item.localSubtitlePath ?: ""
            )
            obj.put("isFavorite", item.isFavorite)
            obj.put("isHidden", item.isHidden)
            obj.put("addedTimestamp", item.addedTimestamp)
            obj.put("lastWatchedTimestamp", item.lastWatchedTimestamp)
            obj.put("lastWatchedEpisodeId", item.lastWatchedEpisodeId ?: "")
            obj.put("description", item.description ?: "")
            obj.put("posterUri", item.posterUri ?: "")
            obj.put("subtitleTracks", serializeSubtitleTracks(item.subtitleTracks))
            obj.put("tagIds", serializeStringList(item.tagIds))
            obj.put("collectionIds", serializeStringList(item.collectionIds))
            if (item.introStartMs != null) obj.put("introStartMs", item.introStartMs)
            if (item.introEndMs != null) obj.put("introEndMs", item.introEndMs)
            if (item.outroStartMs != null) obj.put("outroStartMs", item.outroStartMs)
            if (item.outroEndMs != null) obj.put("outroEndMs", item.outroEndMs)
            obj.put("fileSizeFormatted", item.fileSizeFormatted ?: "")
            obj.put("resolutionFormatted", item.resolutionFormatted ?: "")
            obj.put("durationFormatted", item.durationFormatted ?: "")
            obj.put("formatName", item.formatName ?: "")
            obj.put("episodesData", serializeEpisodesData(item.episodesData))
            array.put(obj)
        }
        preferences.edit {
            putString(
                "pliki",
                array.toString()
            )
        }
    }
    fun wczytajFoldery(
        preferences: SharedPreferences
    ): List<LibraryFolder> {
        return try {
            val storedValue =
                preferences.all["foldery"]
            if (
                storedValue !is String
            ) {
                return emptyList()
            }
            val array =
                JSONArray(storedValue)
            val result =
                mutableListOf<LibraryFolder>()
            for (
            i in 0 until array.length()
            ) {
                val obj =
                    array.getJSONObject(i)
                result.add(
                    LibraryFolder(
                        id =
                            obj.optString(
                                "id"
                            ),
                        name =
                            obj.optString(
                                "name"
                            ),
                        parentId =
                            obj.optString(
                                "parentId"
                            ).ifBlank {
                                null
                            },
                        source =
                            obj.optString(
                                "source",
                                SOURCE_LOCAL
                            )
                    )
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }
    fun zapiszFoldery(
        preferences: SharedPreferences,
        folders: List<LibraryFolder>
    ) {
        val array =
            JSONArray()
        folders.forEach { folder ->
            val obj =
                JSONObject()
            obj.put(
                "id",
                folder.id
            )
            obj.put(
                "name",
                folder.name
            )
            obj.put(
                "parentId",
                folder.parentId ?: ""
            )
            obj.put(
                "source",
                folder.source
            )
            array.put(obj)
        }
        preferences.edit {
            putString(
                "foldery",
                array.toString()
            )
        }
    }
    /* ========================================================= */
    /*                     USTAWIENIA JSON                       */
    /* ========================================================= */
    fun wczytajUstawienia(
        preferences: SharedPreferences
    ): VideaSettings {
        return try {
            VideaSettings(
                quality = runCatching {
                    preferences.getString("quality", "Auto")
                }.getOrDefault("Auto") ?: "Auto",
                playbackSpeed = runCatching {
                    preferences.getFloat("playbackSpeed", 1f)
                }.getOrDefault(1f).coerceIn(0.25f, 3f),
                autoNextEpisode = runCatching {
                    preferences.getBoolean("autoNextEpisode", true)
                }.getOrDefault(true),
                autoSkipIntroOutro = runCatching {
                    preferences.getBoolean("autoSkipIntroOutro", false)
                }.getOrDefault(false),
                rememberPosition = runCatching {
                    preferences.getBoolean("rememberPosition", true)
                }.getOrDefault(true),
                doubleTapSeek = runCatching {
                    preferences.getBoolean("doubleTapSeek", true)
                }.getOrDefault(true),
                seekIntervalSeconds = runCatching {
                    preferences.getInt("seekIntervalSeconds", 10)
                }.getOrDefault(10).coerceIn(5, 60),
                autoHidePlayerControls = runCatching {
                    preferences.getBoolean("autoHidePlayerControls", true)
                }.getOrDefault(true),
                playerControlsHideSeconds = runCatching {
                    preferences.getInt("playerControlsHideSeconds", 15)
                }.getOrDefault(15).coerceIn(5, 60),
                keepScreenOn = runCatching {
                    preferences.getBoolean("keepScreenOn", true)
                }.getOrDefault(true),
                pictureInPicture = runCatching {
                    preferences.getBoolean("pictureInPicture", true)
                }.getOrDefault(true),
                frameByFrame = runCatching {
                    preferences.getBoolean("frameByFrame", false)
                }.getOrDefault(false),
                pinchToZoom = runCatching {
                    preferences.getBoolean("pinchToZoom", false)
                }.getOrDefault(false),
                subtitleLanguage = runCatching {
                    preferences.getString("subtitleLanguage", "Auto")
                }.getOrDefault("Auto") ?: "Auto",
                hearingImpaired = runCatching {
                    preferences.getBoolean("hearingImpaired", false)
                }.getOrDefault(false),
                subtitleSize = runCatching {
                    preferences.getString("subtitleSize", "Normalny")
                }.getOrDefault("Normalny")?.let { if (it == "Normal") "Normalny" else it } ?: "Normalny",
                subtitleTextColor = runCatching {
                    preferences.getString("subtitleTextColor", "Biały")
                }.getOrDefault("Biały") ?: "Biały",
                subtitleOutline = runCatching {
                    preferences.getString("subtitleOutline", "Czarny kontur")
                }.getOrDefault("Czarny kontur") ?: "Czarny kontur",
                subtitleBackground = runCatching {
                    preferences.getBoolean("subtitleBackground", true)
                }.getOrDefault(true),
                downloadSubtitles = runCatching {
                    preferences.getBoolean("downloadSubtitles", true)
                }.getOrDefault(true),
                streamingMode = runCatching {
                    preferences.getString("streamingMode", PREF_ASK)
                }.getOrDefault(PREF_ASK) ?: PREF_ASK,
                wifiOnlyStreaming = runCatching { preferences.getBoolean("wifiOnlyStreaming", false) }.getOrDefault(false),
                openServiceAppAutomatically = runCatching {
                    preferences.getBoolean("openServiceAppAutomatically", true)
                }.getOrDefault(true),
                viewMode = runCatching {
                    preferences.getString("viewMode", "Lista")
                }.getOrDefault("Lista") ?: "Lista",
                showPosters = runCatching {
                    preferences.getBoolean("showPosters", true)
                }.getOrDefault(true),
                showDescriptions = runCatching {
                    preferences.getBoolean("showDescriptions", true)
                }.getOrDefault(true),
                sorting = runCatching {
                    preferences.getString("sorting", "Nazwa")
                }.getOrDefault("Nazwa") ?: "Nazwa",
                descending = runCatching {
                    preferences.getBoolean("descending", false)
                }.getOrDefault(false),
                foldersFirst = runCatching {
                    preferences.getBoolean("foldersFirst", true)
                }.getOrDefault(true),
                confirmDelete = runCatching {
                    preferences.getBoolean("confirmDelete", true)
                }.getOrDefault(true),
                themeMode = runCatching {
                    preferences.getString("themeMode", "Systemowy")
                }.getOrDefault("Systemowy") ?: "Systemowy",
                accentColor = runCatching {
                    preferences.getString("accentColor", "Morski")
                }.getOrDefault("Morski") ?: "Morski",
                recommendationsEnabled = runCatching {
                    preferences.getBoolean("recommendationsEnabled", true)
                }.getOrDefault(true),
                statisticsEnabled = runCatching {
                    preferences.getBoolean("statisticsEnabled", true)
                }.getOrDefault(true)
            )
        } catch (_: Exception) {
            VideaSettings()
        }
    }
    fun zapiszUstawienia(
        preferences: SharedPreferences,
        settings: VideaSettings
    ) {
        preferences.edit {
            putString(
                "quality",
                settings.quality
            )
            putFloat(
                "playbackSpeed",
                settings.playbackSpeed
            )
            putBoolean(
                "autoNextEpisode",
                settings.autoNextEpisode
            )
            putBoolean(
                "autoSkipIntroOutro",
                settings.autoSkipIntroOutro
            )
            putBoolean(
                "rememberPosition",
                settings.rememberPosition
            )
            putBoolean("doubleTapSeek", settings.doubleTapSeek)
            putInt("seekIntervalSeconds", settings.seekIntervalSeconds.coerceIn(5, 60))
            putBoolean("autoHidePlayerControls", settings.autoHidePlayerControls)
            putInt("playerControlsHideSeconds", settings.playerControlsHideSeconds.coerceIn(5, 60))
            putBoolean("keepScreenOn", settings.keepScreenOn)
            putBoolean("pictureInPicture", settings.pictureInPicture)
            putBoolean("frameByFrame", settings.frameByFrame)
            putBoolean("pinchToZoom", settings.pinchToZoom)
            putString(
                "subtitleLanguage",
                settings.subtitleLanguage
            )
            putBoolean(
                "hearingImpaired",
                settings.hearingImpaired
            )
            putString(
                "subtitleSize",
                settings.subtitleSize
            )
            putString("subtitleTextColor", settings.subtitleTextColor)
            putString("subtitleOutline", settings.subtitleOutline)
            putBoolean(
                "subtitleBackground",
                settings.subtitleBackground
            )
            putBoolean(
                "downloadSubtitles",
                settings.downloadSubtitles
            )
            putString(
                "streamingMode",
                settings.streamingMode
            )
            putBoolean(
                "wifiOnlyStreaming",
                settings.wifiOnlyStreaming
            )
            putBoolean(
                "openServiceAppAutomatically",
                settings.openServiceAppAutomatically
            )
            putString(
                "viewMode",
                settings.viewMode
            )
            putBoolean(
                "showPosters",
                settings.showPosters
            )
            putBoolean(
                "showDescriptions",
                settings.showDescriptions
            )
            putString(
                "sorting",
                settings.sorting
            )
            putBoolean(
                "descending",
                settings.descending
            )
            putBoolean(
                "foldersFirst",
                settings.foldersFirst
            )
            putBoolean(
                "confirmDelete",
                settings.confirmDelete
            )
            putString(
                "themeMode",
                settings.themeMode
            )
            putString(
                "accentColor",
                settings.accentColor
            )
            putBoolean("recommendationsEnabled", settings.recommendationsEnabled)
            putBoolean("statisticsEnabled", settings.statisticsEnabled)
        }
    }
    /* ========================================================= */
    /*                     SORTOWANIE                            */
    /* ========================================================= */
    // sortFolders is defined at file scope.
    // sortFiles is defined at file scope.
    /* ========================================================= */
    /*                     FOLDERY – USUWANIE                    */
    /* ========================================================= */
    fun usunFolderRekurencyjnie(
        folderId: String,
        folders: MutableList<LibraryFolder>,
        files: MutableList<LibraryItem>
    ) {
        val childIds =
            folders
                .filter {
                    it.parentId == folderId
                }
                .map {
                    it.id
                }
        childIds.forEach { childId ->
            usunFolderRekurencyjnie(
                childId,
                folders,
                files
            )
        }
        files.removeAll {
            it.folderId == folderId
        }
        folders.removeAll {
            it.id == folderId
        }
    }
    fun przeniesZawartoscFolderuDoRodzica(
        folderId: String,
        parentId: String?,
        folders: MutableList<LibraryFolder>,
        files: MutableList<LibraryItem>
    ) {
        files.forEachIndexed { index, item ->
            if (
                item.folderId == folderId
            ) {
                files[index] =
                    item.copy(
                        folderId = parentId
                    )
            }
        }
        folders.forEachIndexed { index, folder ->
            if (
                folder.parentId == folderId
            ) {
                folders[index] =
                    folder.copy(
                        parentId = parentId
                    )
            }
        }
    }
    /* ========================================================= */
    /*                      POMOCNICZE                           */
    /* ========================================================= */
    fun MutableList<LibraryItem>.replaceItem(
        id: String,
        transform: (LibraryItem) -> LibraryItem
    ) {
        val index =
            indexOfFirst {
                it.id == id
            }
        if (
            index >= 0
        ) {
            this[index] =
                transform(
                    this[index]
                )
        }
    }
    // formatPosition is defined at file scope.
    // detectFileMetadata is defined at file scope.
    // formatBytes is defined at file scope.
    @Composable
    fun OpenFileWorkflowDialog(
        onDismiss: () -> Unit,
        onPlayOnly: () -> Unit,
        onAddFilm: () -> Unit,
        onAddSeries: () -> Unit
    ) {
        var step by remember { mutableIntStateOf(1) }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(if (step == 1) "Co chcesz zrobić?" else "Co chcesz dodać?") },
            text = {
                if (step == 1) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                onDismiss()
                                onPlayOnly()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("▶ ODTWÓRZ PLIK")
                        }
                        OutlinedButton(
                            onClick = { step = 2 },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("DODAJ DO BIBLIOTEKI")
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                onDismiss()
                                onAddFilm()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("DODAJ FILM")
                        }
                        Button(
                            onClick = {
                                onDismiss()
                                onAddSeries()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("DODAJ SERIAL")
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("ANULUJ")
                }
            }
        )
    }
    @Composable
    fun AddFilmWizardDialog(
        initialUri: String,
        metadata: DetectedMetadata,
        onDismiss: () -> Unit,
        onSave: (LibraryItem) -> Unit
    ) {
        val context = LocalContext.current
        var name by remember(initialUri) {
            mutableStateOf(
                metadata.title?.takeIf { it.isNotBlank() }
                    ?: initialUri.toUri().lastPathSegment?.substringAfterLast("/")?.ifBlank { null }
                    ?: "Nowy film"
            )
        }
        var description by remember(initialUri) { mutableStateOf(metadata.description.orEmpty()) }
        var posterUri by remember(initialUri) { mutableStateOf(metadata.posterUri.orEmpty()) }
        val subtitleTracks = remember { mutableStateListOf<SubtitleTrack>() }
        var expandedSubtitleLanguageIndex by remember { mutableIntStateOf(-1) }
        var introStartText by remember { mutableStateOf("") }
        var introEndText by remember { mutableStateOf("") }
        var outroStartText by remember { mutableStateOf("") }
        var outroEndText by remember { mutableStateOf("") }
        val subtitlePickerLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                val savedPath = zapiszNapisyZUri(context, UUID.randomUUID().toString(), uri)
                if (savedPath != null) {
                    subtitleTracks.add(SubtitleTrack(filePath = savedPath, language = "Polski"))
                }
            }
        }
        val posterPickerLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                try {
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) {}
                posterUri = uri.toString()
            }
        }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Dodaj Film") },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(450.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Tytuł filmu") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Opis (opcjonalnie)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedButton(
                            onClick = { posterPickerLauncher.launch(arrayOf("image/*")) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (posterUri.isBlank()) "Wybierz plakat / miniaturkę" else "Plakat wybrany")
                        }
                    }
                    item {
                        Text("Napisy", style = MaterialTheme.typography.titleSmall)
                        subtitleTracks.forEachIndexed { index, track ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(track.filePath.substringAfterLast("/"), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                BoxLikeDropdown(
                                    text = track.language,
                                    expanded = expandedSubtitleLanguageIndex == index,
                                    onExpandedChange = { expanded ->
                                        expandedSubtitleLanguageIndex = if (expanded) index else -1
                                    },
                                    options = listOf("Polski", "English", "Deutsch", "Francais", "Español"),
                                    onSelect = { lang ->
                                        subtitleTracks[index] = track.copy(language = lang)
                                    }
                                )
                                TextButton(onClick = { subtitleTracks.removeAt(index) }) {
                                    Text("✕")
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                subtitlePickerLauncher.launch(
                                    arrayOf("*/*", "text/*", "application/x-subrip", "application/vtt")
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Dodaj plik napisów")
                        }
                    }
                    item {
                        Text("Czas Intro / Outro (sekundy)", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = introStartText,
                                onValueChange = { introStartText = it },
                                label = { Text("Intro Od (s)") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = introEndText,
                                onValueChange = { introEndText = it },
                                label = { Text("Intro Do (s)") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = outroStartText,
                                onValueChange = { outroStartText = it },
                                label = { Text("Outro Od (s)") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = outroEndText,
                                onValueChange = { outroEndText = it },
                                label = { Text("Outro Do (s)") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (metadata.fileSizeFormatted != null || metadata.resolutionFormatted != null) {
                        item {
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Informacje techniczne", style = MaterialTheme.typography.titleSmall)
                                    metadata.fileSizeFormatted?.let { Text("Rozmiar: $it", style = MaterialTheme.typography.bodySmall) }
                                    metadata.resolutionFormatted?.let { Text("Rozdzielczość: $it", style = MaterialTheme.typography.bodySmall) }
                                    metadata.durationFormatted?.let { Text("Czas trwania: $it", style = MaterialTheme.typography.bodySmall) }
                                    metadata.formatName?.let { Text("Format: $it", style = MaterialTheme.typography.bodySmall) }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            val introStart = introStartText.toLongOrNull()?.let { it * 1000L }
                            val introEnd = introEndText.toLongOrNull()?.let { it * 1000L }
                            val outroStart = outroStartText.toLongOrNull()?.let { it * 1000L }
                            val outroEnd = outroEndText.toLongOrNull()?.let { it * 1000L }
                            onSave(
                                LibraryItem(
                                    id = UUID.randomUUID().toString(),
                                    name = name.trim(),
                                    uri = initialUri,
                                    folderId = null,
                                    source = SOURCE_LOCAL,
                                    isSeries = false,
                                    description = description.ifBlank { null },
                                    posterUri = posterUri.ifBlank { null },
                                    subtitleTracks = subtitleTracks.toList(),
                                    introStartMs = introStart,
                                    introEndMs = introEnd,
                                    outroStartMs = outroStart,
                                    outroEndMs = outroEnd,
                                    fileSizeFormatted = metadata.fileSizeFormatted,
                                    resolutionFormatted = metadata.resolutionFormatted,
                                    durationFormatted = metadata.durationFormatted,
                                    formatName = metadata.formatName
                                )
                            )
                        }
                    }
                ) {
                    Text("DODAJ FILM")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("ANULUJ")
                }
            }
        )
    }
    @Composable
    fun AddSeriesWizardDialog(
        folderId: String?,
        onDismiss: () -> Unit,
        onSave: (LibraryItem) -> Unit
    ) {
        val context = LocalContext.current
        var seriesTitle by remember { mutableStateOf("") }
        var seriesDescription by remember { mutableStateOf("") }
        var seriesPosterUri by remember { mutableStateOf("") }
        val episodesList = remember { mutableStateListOf<Episode  >() }
        var currentPickingEpisodeIndex by remember { mutableStateOf<Int?  >(null) }
        val episodeFilePickerLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            val idx = currentPickingEpisodeIndex
            if (uri != null && idx != null && idx in episodesList.indices) {
                try {
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) {}
                val detected = detectSeasonEpisode(queryDisplayName(context, uri).orEmpty())
                episodesList[idx] = episodesList[idx].copy(
                    url = uri.toString(),
                    season = detected?.first ?: episodesList[idx].season,
                    episode = detected?.second ?: episodesList[idx].episode
                )
            }
            currentPickingEpisodeIndex = null
        }
        val seriesPosterPickerLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                try {
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) { }
                seriesPosterUri = uri.toString()
            }
        }
        var validationMessage by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Dodaj Serial") },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(480.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = seriesTitle,
                            onValueChange = { seriesTitle = it },
                            label = { Text("Nazwa serialu") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = seriesDescription,
                            onValueChange = { seriesDescription = it },
                            label = { Text("Opis serialu (opcjonalnie)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedButton(
                            onClick = { seriesPosterPickerLauncher.launch(arrayOf("image/*")) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (seriesPosterUri.isBlank()) "Wybierz plakat serialu" else "Zmień plakat serialu")
                        }
                    }
                    validationMessage?.let { message ->
                        item { Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    }
                    item {
                        Text("Lista odcinków", style = MaterialTheme.typography.titleMedium)
                    }
                    itemsIndexed(items = episodesList, key = { _, ep -> ep.id }) { idx, ep ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("S${ep.season}E${ep.episode}: ${ep.title}", style = MaterialTheme.typography.titleSmall)
                                    TextButton(onClick = { episodesList.removeAt(idx) }) {
                                        Text("Usuń")
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    var seasonInput by remember(ep.id, ep.season) { mutableStateOf(ep.season.toString()) }
                                    OutlinedTextField(
                                        value = seasonInput,
                                        onValueChange = { value ->
                                            seasonInput = value.filter { it.isDigit() }.take(2)
                                            seasonInput.toIntOrNull()?.takeIf { it in 1..99 }?.let { season ->
                                                episodesList.getOrNull(idx)?.let { episodesList[idx] = it.copy(season = season) }
                                            }
                                        },
                                        label = { Text("Sezon") },
                                        singleLine = true,
                                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                                        modifier = Modifier.weight(1f)
                                    )
                                    var episodeInput by remember(ep.id, ep.episode) { mutableStateOf(ep.episode.toString()) }
                                    OutlinedTextField(
                                        value = episodeInput,
                                        onValueChange = { value ->
                                            episodeInput = value.filter { it.isDigit() }.take(3)
                                            episodeInput.toIntOrNull()?.takeIf { it in 1..999 }?.let { episodeNumber ->
                                                episodesList.getOrNull(idx)?.let { episodesList[idx] = it.copy(episode = episodeNumber) }
                                            }
                                        },
                                        label = { Text("Odcinek") },
                                        singleLine = true,
                                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedTextField(
                                    value = ep.title,
                                    onValueChange = { newT -> episodesList[idx] = ep.copy(title = newT) },
                                    label = { Text("Tytuł odcinka") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = {
                                        currentPickingEpisodeIndex = idx
                                        episodeFilePickerLauncher.launch(arrayOf("video/*", "audio/*"))
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (ep.url.isNullOrBlank()) " Wybierz plik wideo odcinka" else " Plik wybrany")
                                }
                            }
                        }
                    }
                    item {
                        Button(
                            onClick = {
                                val nextEpNum = episodesList.size + 1
                                episodesList.add(
                                    Episode(
                                        id = UUID.randomUUID().toString(),
                                        season = 1,
                                        episode = nextEpNum,
                                        title = "Odcinek $nextEpNum"
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(" DODAJ KOLEJNY ODCINEK")
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (seriesTitle.isBlank() || episodesList.isEmpty()) {
                            validationMessage = "Podaj nazwę serialu i dodaj przynajmniej jeden odcinek."
                        } else {
                            val duplicate = episodesList.groupBy { it.season to it.episode }.entries.firstOrNull { it.value.size > 1 }
                            if (duplicate != null) {
                                validationMessage = "Powtarza się odcinek S${duplicate.key.first}E${duplicate.key.second}. Zmień jego numer przed zapisaniem."
                            } else {
                                validationMessage = null
                                val maxSeason = episodesList.maxOfOrNull { it.season } ?: 1
                                val epPerSeason = mutableListOf<Int  >()
                                for (s in 1..maxSeason) {
                                    epPerSeason.add(episodesList.count { it.season == s })
                                }
                                onSave(
                                    LibraryItem(
                                        id = UUID.randomUUID().toString(),
                                        name = seriesTitle.trim(),
                                        uri = "",
                                        folderId = folderId,
                                        source = SOURCE_LOCAL,
                                        isSeries = true,
                                        seasonCount = maxSeason,
                                        episodesPerSeason = epPerSeason,
                                        episodeTitles = episodesList.map { it.title.trim().ifBlank { "Odcinek ${it.episode}" } },
                                        episodeUrls = episodesList.map { it.url ?: "" },
                                        description = seriesDescription.ifBlank { null },
                                        posterUri = seriesPosterUri.ifBlank { null },
                                        episodesData = episodesList.toList()
                                    )
                                )
                            }
                        }
                    }
                ) {
                    Text("DODAJ SERIAL")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("ANULUJ")
                }
            }
        )
    }
    @Composable
    fun HistoryScreen(
        history: List<HistoryEntry  >,
        onPlayEntry: (HistoryEntry) -> Unit,
        onDeleteEntry: (HistoryEntry) -> Unit,
        onClearAll: () -> Unit,
        onBack: () -> Unit
    ) {
        BackHandler { onBack() }
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Historia odtwarzania") },
                    actions = {
                        if (history.isNotEmpty()) {
                            TextButton(onClick = onClearAll) {
                                Text("Wyczyść całą")
                            }
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(12.dp)
            ) {
                TextButton(onClick = onBack) {
                    Text("← Wróć")
                }
                if (history.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Brak historii odtwarzania.")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(history) { entry ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .videaDpadFocusable().clickable { onPlayEntry(entry) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.title, style = MaterialTheme.typography.titleMedium)
                                        entry.episodeInfo?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                                        Text("Otwarto: ${formatPosition(entry.positionMs)} / ${formatPosition(entry.durationMs)}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    TextButton(onClick = { onDeleteEntry(entry) }) {
                                        Text("Usuń")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    @Composable
    fun StatisticsScreen(
        files: List<LibraryItem>,
        history: List<HistoryEntry>,
        onBack: () -> Unit
    ) {
        BackHandler { onBack() }
        val totalWatchTimeMs = history.sumOf { it.positionMs }
        val completedCount = history.count { it.durationMs > 0L && it.positionMs >= it.durationMs - 10_000L }
        val uniqueWatched = history.map { it.itemId }.distinct().size
        val topItems = history.sortedByDescending { it.positionMs }.take(5)
        Scaffold(topBar = { TopAppBar(title = { Text("Statystyki") }) }) { padding ->
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item { TextButton(onClick = onBack) { Text("← Wróć") } }
                item { Card(modifier = Modifier.fillMaxWidth()) { Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Podsumowanie biblioteki", style = MaterialTheme.typography.titleLarge)
                    Text("Filmy: ${files.count { !it.isSeries }}")
                    Text("Seriale: ${files.count { it.isSeries }}")
                    Text("Odcinki: ${files.sumOf { it.episodesPerSeason.sum() }}")
                    Text("Ulubione: ${files.count { it.isFavorite }}")
                    Text("Ukryte: ${files.count { it.isHidden }}")
                } } }
                item { Card(modifier = Modifier.fillMaxWidth()) { Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Oglądanie", style = MaterialTheme.typography.titleLarge)
                    Text("Czas oglądania: ${formatPosition(totalWatchTimeMs)}")
                    Text("Obejrzane pozycje: $uniqueWatched")
                    Text("Ukończone: $completedCount")
                    Text("Wpisy historii: ${history.size}")
                } } }
                if (topItems.isNotEmpty()) item { Card(modifier = Modifier.fillMaxWidth()) { Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Najwięcej czasu", style = MaterialTheme.typography.titleLarge)
                    topItems.forEachIndexed { index, entry -> Text("${index + 1}. ${entry.title} — ${formatPosition(entry.positionMs)}") }
                } } }
            }
        }
    }
    @Composable
    fun RecommendationsScreen(
        files: List<LibraryItem>,
        history: List<HistoryEntry>,
        tags: List<VideaTag>,
        collections: List<VideaCollection>,
        preferences: SharedPreferences,
        onPlay: (LibraryItem) -> Unit,
        onBack: () -> Unit
    ) {
        BackHandler { onBack() }
        var recommendationRevision by remember { mutableIntStateOf(0) }
        var itemForReview by remember { mutableStateOf<LibraryItem?>(null) }
        var reviewRating by remember { mutableIntStateOf(0) }
        var reviewText by remember { mutableStateOf("") }
        val recommendations = remember(files.toList(), history.toList(), tags.toList(), collections.toList(), recommendationRevision) {
            files.filter { !it.isHidden }.sortedWith(
                compareByDescending<LibraryItem> { item ->
                    val itemHistory = history.filter { it.itemId == item.id }
                    val watchedMs = itemHistory.sumOf { it.positionMs.coerceAtLeast(0L) }
                    val rating = preferences.getInt("rating_${item.id}", 0)
                    val review = preferences.getString("review_${item.id}", "").orEmpty()
                    val clicks = preferences.getInt("recommend_clicks_${item.id}", 0)
                    val serviceClicks = preferences.getInt("stream_clicks_${item.source}", 0)
                    (if (item.isFavorite) 8 else 0) +
                            (if (item.lastWatchedTimestamp > 0L) 3 else 0) +
                            item.tagIds.count { id -> tags.any { tag -> tag.id == id } }.coerceAtMost(5) +
                            item.collectionIds.count { id -> collections.any { col -> col.id == id } }.coerceAtMost(3) +
                            (watchedMs / 600_000L).toInt().coerceAtMost(8) +
                            rating * 2 +
                            (if (review.isNotBlank()) 2 else 0) +
                            clicks.coerceAtMost(10) +
                            (if (item.source != SOURCE_LOCAL) (serviceClicks / 3).coerceAtMost(6) else 0) -
                            itemHistory.size * 2
                }.thenByDescending { it.lastWatchedTimestamp }
            ).take(12)
        }
        Scaffold(topBar = { TopAppBar(title = { Text("Polecane dla Ciebie") }) }) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { TextButton(onClick = onBack) { Text("← Wróć") } }
                item {
                    Text(
                        "Polecenia uwzględniają historię oglądania, ulubione, tagi, kolekcje oraz zapisane oceny i recenzje.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (recommendations.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("Dodaj kilka pozycji do biblioteki, aby Videa mogła przygotować polecenia.")
                        }
                    }
                } else {
                    items(recommendations, key = { it.id }) { item ->
                        val rating = preferences.getInt("rating_${item.id}", 0)
                        val review = preferences.getString("review_${item.id}", "").orEmpty()
                        Card(modifier = Modifier.fillMaxWidth().videaDpadFocusable()) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(item.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    if (rating > 0) "Ocena: " + "★".repeat(rating) + "☆".repeat(5 - rating) else "Brak oceny",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (review.isNotBlank()) {
                                    Text(review, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Button(onClick = {
                                        preferences.edit {
                                            putInt("recommend_clicks_${item.id}", preferences.getInt("recommend_clicks_${item.id}", 0) + 1)
                                        }
                                        recommendationRevision++
                                        onPlay(item)
                                    }) { Text("▶ Odtwórz") }
                                    OutlinedButton(onClick = {
                                        itemForReview = item
                                        reviewRating = preferences.getInt("rating_${item.id}", 0)
                                        reviewText = preferences.getString("review_${item.id}", "").orEmpty()
                                    }) { Text("Ocena i recenzja") }
                                }
                            }
                        }
                    }
                }
            }
        }
        val reviewItem = itemForReview
        if (reviewItem != null) {
            AlertDialog(
                onDismissRequest = { itemForReview = null },
                title = { Text("Ocena: ${reviewItem.name}") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Twoja ocena")
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            (1..5).forEach { star ->
                                TextButton(onClick = { reviewRating = star }) {
                                    Text(if (star <= reviewRating) "★" else "☆")
                                }
                            }
                        }
                        OutlinedTextField(
                            value = reviewText,
                            onValueChange = { reviewText = it.take(1000) },
                            label = { Text("Recenzja (opcjonalnie)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        preferences.edit {
                            putInt("rating_${reviewItem.id}", reviewRating)
                            putString("review_${reviewItem.id}", reviewText.trim())
                        }
                        recommendationRevision++
                        itemForReview = null
                    }) { Text("Zapisz") }
                },
                dismissButton = {
                    TextButton(onClick = { itemForReview = null }) { Text("Anuluj") }
                }
            )
        }
    }
    // FileCenterEntry is declared at file scope for use throughout VideaApp.
    // BackupImportResult is declared at file scope for use throughout VideaApp.
    // canReadLocalUri is defined at file scope.
    @Composable
    fun BackupScreen(
        onExportBackup: () -> Unit,
        onImportBackup: () -> Unit,
        onRestoreRecovery: () -> Unit,
        onBack: () -> Unit
    ) {
        var confirmImport by remember { mutableStateOf(false) }
        var confirmRecovery by remember { mutableStateOf(false) }
        BackHandler { onBack() }
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Kopie zapasowe") },
                    navigationIcon = { TextButton(onClick = onBack) { Text("←") } }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Backup danych Videa", style = MaterialTheme.typography.titleLarge)
                        Text("Kopia obejmuje bibliotekę, seriale, foldery, tagi, kolekcje, profile, ustawienia, historię i układ aplikacji. Nie kopiuje samych filmów ani odcinków.")
                        Button(onClick = onExportBackup, modifier = Modifier.fillMaxWidth()) { Text("Eksportuj backup") }
                        OutlinedButton(onClick = { confirmImport = true }, modifier = Modifier.fillMaxWidth()) { Text("Importuj backup") }
                    }
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Lokalna kopia ratunkowa", style = MaterialTheme.typography.titleLarge)
                        Text("Videa tworzy lokalną kopię bieżących danych przed importem. Możesz też ręcznie przywrócić ostatnią kopię ratunkową.")
                        OutlinedButton(onClick = { confirmRecovery = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Przywróć kopię ratunkową")
                        }
                    }
                }
                Text(
                    "Po przeniesieniu backupu na inne urządzenie część lokalnych plików może wymagać ponownego wskazania w Centrum plików. Backup nie zawiera samych multimediów.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (confirmImport) {
            AlertDialog(
                onDismissRequest = { confirmImport = false },
                title = { Text("Zaimportować backup?") },
                text = { Text("Dane z pliku zastąpią aktualną konfigurację Videa. Przed zmianą zostanie utworzona lokalna kopia ratunkowa.") },
                confirmButton = {
                    Button(onClick = { confirmImport = false; onImportBackup() }) { Text("Importuj") }
                },
                dismissButton = { TextButton(onClick = { confirmImport = false }) { Text("Anuluj") } }
            )
        }
        if (confirmRecovery) {
            AlertDialog(
                onDismissRequest = { confirmRecovery = false },
                title = { Text("Przywrócić kopię ratunkową?") },
                text = { Text("Aktualne dane aplikacji zostaną zastąpione ostatnią lokalną kopią ratunkową.") },
                confirmButton = {
                    Button(onClick = { confirmRecovery = false; onRestoreRecovery() }) { Text("Przywróć") }
                },
                dismissButton = { TextButton(onClick = { confirmRecovery = false }) { Text("Anuluj") } }
            )
        }
    }

    @Composable
    fun FileCenterScreen(
        files: List<LibraryItem  >,
        onRelink: (FileCenterEntry) -> Unit,
        onRemoveBroken: (FileCenterEntry) -> Unit,
        onRefreshMetadata: () -> Unit,
        onOpenBackups: () -> Unit,
        onBack: () -> Unit
    ) {
        val context = LocalContext.current
        var query by rememberSaveable { mutableStateOf("") }
        var onlyMissing by rememberSaveable { mutableStateOf(false) }
        var refreshRevision by remember { mutableIntStateOf(0) }
        var confirmClearCache by remember { mutableStateOf(false) }
        var storageSummary by remember { mutableStateOf(LibraryStorageSummary()) }
        var measuringStorage by remember { mutableStateOf(true) }
        LaunchedEffect(files.toList(), refreshRevision) {
            measuringStorage = true
            storageSummary = withContext(Dispatchers.IO) {
                measureLibraryStorage(context, files.toList())
            }
            measuringStorage = false
        }
        val entries = remember(files.toList(), refreshRevision) {
            buildFileCenterEntries(context, files)
        }
        val filtered = remember(entries, query, onlyMissing) {
            entries.filter { entry ->
                (!onlyMissing || !entry.isAvailable) &&
                        (
                                query.isBlank() ||
                                        entry.title.contains(query, ignoreCase = true) ||
                                        entry.detail.contains(query, ignoreCase = true) ||
                                        entry.uri.contains(query, ignoreCase = true)
                                )
            }
        }
        val missingCount = entries.count { !it.isAvailable }
        val availableCount = entries.size - missingCount
        BackHandler { onBack() }
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Centrum plików") },
                    actions = {
                        TextButton(onClick = { refreshRevision++ }) {
                            Text("↻ Sprawdź")
                        }
                    }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    TextButton(onClick = onBack) { Text("← Wróć") }
                }
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Stan plików", style = MaterialTheme.typography.titleLarge)
                            Text(" Dostępne: $availableCount")
                            Text(" Brak dostępu / brak pliku: $missingCount")
                            Text(" Lokalne pozycje i odcinki: ${entries.size}")
                            if (missingCount > 0) {
                                Text(
                                    "Videa zachowuje wpis biblioteki nawet wtedy, gdy Android utraci dostęp do pliku. Użyj „Napraw”, aby wskazać plik ponownie.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Pamięć i zajęte miejsce", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Lokalne multimedia: ${if (measuringStorage) "pomiar…" else formatBytes(storageSummary.mediaBytes)}"
                            )
                            Text("Zmierzono plików: ${storageSummary.measuredMediaFiles}; bez dostępnego rozmiaru: ${storageSummary.unknownMediaFiles}")
                            Text("Dane aplikacji: ${formatBytes(storageSummary.appDataBytes)}")
                            Text("Pamięć podręczna: ${formatBytes(storageSummary.cacheBytes)}")
                            Text(
                                "Rozmiary plików zależą od uprawnień dostawcy pamięci Androida. Dane aplikacji obejmują m.in. lokalne kopie i pliki napisów.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { refreshRevision++ }) { Text("Przelicz") }
                                OutlinedButton(onClick = onRefreshMetadata) { Text("Skanuj metadane") }
                                OutlinedButton(onClick = { confirmClearCache = true }) { Text("Wyczyść cache") }
                            }
                        }
                    }
                }
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Kopie zapasowe", style = MaterialTheme.typography.titleLarge)
                            Text("Eksport, import i lokalna kopia ratunkowa są dostępne na osobnej stronie.", style = MaterialTheme.typography.bodySmall)
                            OutlinedButton(onClick = onOpenBackups, modifier = Modifier.fillMaxWidth()) {
                                Text("Otwórz kopie zapasowe")
                            }
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("Szukaj pliku, filmu lub odcinka") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !onlyMissing,
                            onClick = { onlyMissing = false },
                            label = { Text("Wszystkie (${entries.size})") }
                        )
                        FilterChip(
                            selected = onlyMissing,
                            onClick = { onlyMissing = true },
                            label = { Text("Problemy ($missingCount)") }
                        )
                    }
                }
                if (filtered.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (onlyMissing && missingCount == 0)
                                    "Wszystkie lokalne pliki są dostępne."
                                else
                                    "Brak pasujących plików."
                            )
                        }
                    }
                } else {
                    items(
                        items = filtered,
                        key = { it.itemId + ":" + (it.episodeId ?: "main") }
                    ) { entry ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.title, style = MaterialTheme.typography.titleMedium)
                                        Text(entry.detail, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text(if (entry.isAvailable) "✓" else "⚠")
                                }
                                Text(
                                    entry.uri.ifBlank { "Brak przypisanego pliku" },
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (!entry.isAvailable) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = { onRelink(entry) }) {
                                            Text("Napraw")
                                        }
                                        OutlinedButton(onClick = { onRemoveBroken(entry) }) {
                                            Text(if (entry.episodeId == null) "Usuń wpis" else "Usuń odcinek")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (confirmClearCache) {
            AlertDialog(
                onDismissRequest = { confirmClearCache = false },
                title = { Text("Wyczyścić pamięć podręczną?") },
                text = {
                    Text("Zostaną usunięte wyłącznie pliki tymczasowe z pamięci cache Videa. Filmy, biblioteka, ustawienia, napisy oraz kopie ratunkowe pozostaną bez zmian.")
                },
                confirmButton = {
                    Button(onClick = {
                        confirmClearCache = false
                        val cleared = runCatching {
                            context.cacheDir.deleteRecursively()
                            context.cacheDir.mkdirs()
                        }.getOrDefault(false)
                        refreshRevision++
                        Toast.makeText(
                            context,
                            if (cleared) "Pamięć podręczna została wyczyszczona." else "Nie udało się wyczyścić cache.",
                            Toast.LENGTH_LONG
                        ).show()
                    }) { Text("Wyczyść cache") }
                },
                dismissButton = {
                    TextButton(onClick = { confirmClearCache = false }) { Text("Anuluj") }
                }
            )
        }
    }
    @Composable
    fun LandscapeLibraryContent(
        currentFolders: List<LibraryFolder>,
        currentFiles: List<LibraryItem>,
        settings: VideaSettings,
        selectedItemIds: List<String>,
        updateCurrentFolder: (String?) -> Unit,
        toggleSelection: (String) -> Unit,
        onPlayItem: (LibraryItem) -> Unit,
        setFileCenterItem: (LibraryItem) -> Unit,
        setEditMetadataItem: (LibraryItem) -> Unit,
        setRenameItem: (LibraryItem) -> Unit,
        setMoveItem: (LibraryItem) -> Unit,
        setFolderToDelete: (LibraryFolder) -> Unit,
        setRenameFolder: (LibraryFolder) -> Unit,
        onDeleteItem: (LibraryItem) -> Unit,
        onDownloadSubtitle: (LibraryItem) -> Unit,
        onAddLocalSubtitle: (LibraryItem) -> Unit,
        onRemoveSubtitle: (LibraryItem) -> Unit,
        onToggleFavorite: (LibraryItem) -> Unit
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (currentFolders.isEmpty() && currentFiles.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Ten folder jest pusty.")
                    }
                }
            }
            if (settings.foldersFirst) {
                currentFolders.forEach { folder ->
                    FolderCard(
                        folder = folder,
                        onClick = { updateCurrentFolder(folder.id) },
                        onRename = { setRenameFolder(folder) },
                        onDelete = { setFolderToDelete(folder) }
                    )
                }
                currentFiles.forEach { item ->
                    LandscapeFileCard(
                        item = item,
                        settings = settings,
                        isSelected = selectedItemIds.contains(item.id),
                        onClick = {
                            if (selectedItemIds.isNotEmpty()) toggleSelection(item.id) else onPlayItem(item)
                        },
                        onDoubleClick = { setFileCenterItem(item) },
                        onEditMetadata = { setEditMetadataItem(item) },
                        onLongClick = { toggleSelection(item.id) },
                        onDelete = { onDeleteItem(item) },
                        onRename = { setRenameItem(item) },
                        onMove = { setMoveItem(item) },
                        onDownloadSubtitle = { onDownloadSubtitle(item) },
                        onAddLocalSubtitle = { onAddLocalSubtitle(item) },
                        onRemoveSubtitle = { onRemoveSubtitle(item) },
                        onToggleFavorite = { onToggleFavorite(item) }
                    )
                }
            } else {
                currentFiles.forEach { item ->
                    LandscapeFileCard(
                        item = item,
                        settings = settings,
                        isSelected = selectedItemIds.contains(item.id),
                        onClick = {
                            if (selectedItemIds.isNotEmpty()) toggleSelection(item.id) else onPlayItem(item)
                        },
                        onDoubleClick = { setFileCenterItem(item) },
                        onEditMetadata = { setEditMetadataItem(item) },
                        onLongClick = { toggleSelection(item.id) },
                        onDelete = { onDeleteItem(item) },
                        onRename = { setRenameItem(item) },
                        onMove = { setMoveItem(item) },
                        onDownloadSubtitle = { onDownloadSubtitle(item) },
                        onAddLocalSubtitle = { onAddLocalSubtitle(item) },
                        onRemoveSubtitle = { onRemoveSubtitle(item) },
                        onToggleFavorite = { onToggleFavorite(item) }
                    )
                }
                currentFolders.forEach { folder ->
                    FolderCard(
                        folder = folder,
                        onClick = { updateCurrentFolder(folder.id) },
                        onRename = { setRenameFolder(folder) },
                        onDelete = { setFolderToDelete(folder) }
                    )
                }
            }
        }
    }
    @Composable
    fun LandscapeFileCard(
        item: LibraryItem,
        settings: VideaSettings,
        isSelected: Boolean,
        onClick: () -> Unit,
        onDoubleClick: () -> Unit,
        onLongClick: () -> Unit,
        onDelete: () -> Unit,
        onRename: () -> Unit,
        onMove: () -> Unit,
        onDownloadSubtitle: () -> Unit,
        onAddLocalSubtitle: () -> Unit,
        onRemoveSubtitle: () -> Unit,
        onToggleFavorite: () -> Unit,
        onEditMetadata: (() -> Unit)? = null
    ) {
        FileCard(
            item = item,
            settings = settings,
            onClick = onClick,
            onDoubleClick = onDoubleClick,
            onLongClick = onLongClick,
            isSelected = isSelected,
            onDelete = onDelete,
            onRename = onRename,
            onMove = onMove,
            onDownloadSubtitle = onDownloadSubtitle,
            onAddLocalSubtitle = onAddLocalSubtitle,
            onRemoveSubtitle = onRemoveSubtitle,
            onToggleFavorite = onToggleFavorite,
            onEditMetadata = onEditMetadata
        )
    }
}
