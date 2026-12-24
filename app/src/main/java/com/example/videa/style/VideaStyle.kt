package com.example.videa.style

import org.json.JSONObject
import java.util.UUID

/** Complete visual tokens for a Videa theme. Colors are unsigned ARGB Long values. */
data class VideaStyle(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Własny styl",
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val background: Long = 0xFF101114,
    val surface: Long = 0xFF1B1D22,
    val surfaceVariant: Long = 0xFF292C33,
    val text: Long = 0xFFF4F4F5,
    val secondaryText: Long = 0xFFB8BBC4,
    val accent: Long = 0xFF7C9CFF,
    val onAccent: Long = 0xFF101114,
    val error: Long = 0xFFFF6B6B,
    val divider: Long = 0xFF383B43,
    val overlay: Long = 0xCC08090D,
    val cornerRadiusDp: Int = 16,
    val spacingDp: Int = 12,
    val cardStyle: CardStyle = CardStyle.FILLED,
    val posterShape: PosterShape = PosterShape.ROUNDED,
    val fontScale: Float = 1f,
    val preset: StylePreset = StylePreset.CUSTOM,
    val navigationStyle: NavigationStyle = NavigationStyle.BOTTOM_BAR,
    val libraryLayout: LibraryLayout = LibraryLayout.MIXED_SECTIONS,
    val posterAspectRatio: Float = 0.667f,
    val metadataStyle: MetadataStyle = MetadataStyle.TITLE_AND_YEAR,
    val sectionHeaderStyle: SectionHeaderStyle = SectionHeaderStyle.TITLE_WITH_ACTION,
    val playerControlsStyle: PlayerControlsStyle = PlayerControlsStyle.OVERLAY,
    val menuStyle: MenuStyle = MenuStyle.SIDE_PANEL,
    val density: UiDensity = UiDensity.COMFORTABLE,
    val showHeroBanner: Boolean = true,
    val showContinueWatching: Boolean = true,
    val showRecentlyAdded: Boolean = true,
    val showProgressOnPosters: Boolean = true,
    val showQuickActions: Boolean = true,
    val cardElevationDp: Int = 2,
    val contentMaxWidthDp: Int = 1200,
    val animationScale: Float = 1f,
    val referenceDescription: String = "",
    val source: String = "user",
    val updatedAtEpochMillis: Long = System.currentTimeMillis(),
) {
    fun validated(): VideaStyle = copy(
        id = id.take(100).ifBlank { UUID.randomUUID().toString() },
        name = name.take(80).ifBlank { "Własny styl" },
        schemaVersion = CURRENT_SCHEMA_VERSION,
        cornerRadiusDp = cornerRadiusDp.coerceIn(0, 40),
        spacingDp = spacingDp.coerceIn(0, 48),
        fontScale = fontScale.coerceIn(0.8f, 1.4f),
        posterAspectRatio = posterAspectRatio.coerceIn(0.45f, 1.9f),
        cardElevationDp = cardElevationDp.coerceIn(0, 16),
        contentMaxWidthDp = contentMaxWidthDp.coerceIn(320, 2400),
        animationScale = animationScale.coerceIn(0f, 2f),
        referenceDescription = referenceDescription.take(1000),
        source = source.take(40),
        updatedAtEpochMillis = System.currentTimeMillis(),
    )

    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("name", name).put("schemaVersion", CURRENT_SCHEMA_VERSION)
        .put("background", java.lang.Long.toUnsignedString(background))
        .put("surface", java.lang.Long.toUnsignedString(surface))
        .put("surfaceVariant", java.lang.Long.toUnsignedString(surfaceVariant))
        .put("text", java.lang.Long.toUnsignedString(text))
        .put("secondaryText", java.lang.Long.toUnsignedString(secondaryText))
        .put("accent", java.lang.Long.toUnsignedString(accent))
        .put("onAccent", java.lang.Long.toUnsignedString(onAccent))
        .put("error", java.lang.Long.toUnsignedString(error))
        .put("divider", java.lang.Long.toUnsignedString(divider))
        .put("overlay", java.lang.Long.toUnsignedString(overlay))
        .put("cornerRadiusDp", cornerRadiusDp).put("spacingDp", spacingDp)
        .put("cardStyle", cardStyle.name).put("posterShape", posterShape.name)
        .put("fontScale", fontScale.toDouble()).put("preset", preset.name)
        .put("navigationStyle", navigationStyle.name).put("libraryLayout", libraryLayout.name)
        .put("posterAspectRatio", posterAspectRatio.toDouble()).put("metadataStyle", metadataStyle.name)
        .put("sectionHeaderStyle", sectionHeaderStyle.name).put("playerControlsStyle", playerControlsStyle.name)
        .put("menuStyle", menuStyle.name).put("density", density.name)
        .put("showHeroBanner", showHeroBanner).put("showContinueWatching", showContinueWatching)
        .put("showRecentlyAdded", showRecentlyAdded).put("showProgressOnPosters", showProgressOnPosters)
        .put("showQuickActions", showQuickActions).put("cardElevationDp", cardElevationDp)
        .put("contentMaxWidthDp", contentMaxWidthDp).put("animationScale", animationScale.toDouble())
        .put("referenceDescription", referenceDescription).put("source", source)
        .put("updatedAtEpochMillis", updatedAtEpochMillis)

    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
        val Default = VideaStyle(id = "videa-default", name = "Videa — domyślny", source = "builtin")
        val JellyfinLike = Default.copy(
            id = "videa-jellyfin", name = "Jellyfin — inspiracja",
            background = 0xFF101010, surface = 0xFF202020, surfaceVariant = 0xFF2B2B2B,
            text = 0xFFF5F5F5, secondaryText = 0xFFBDBDBD, accent = 0xFFAA5CC3,
            onAccent = 0xFFFFFFFF, divider = 0xFF383838, overlay = 0xCC000000,
            cornerRadiusDp = 8, spacingDp = 12, cardStyle = CardStyle.FILLED,
            posterShape = PosterShape.ROUNDED, preset = StylePreset.JELLYFIN_INSPIRED,
            navigationStyle = NavigationStyle.RAIL, libraryLayout = LibraryLayout.MIXED_SECTIONS,
            posterAspectRatio = 0.667f, metadataStyle = MetadataStyle.TITLE_AND_YEAR,
            sectionHeaderStyle = SectionHeaderStyle.TITLE_WITH_ACTION,
            playerControlsStyle = PlayerControlsStyle.OVERLAY, menuStyle = MenuStyle.SIDE_PANEL,
            density = UiDensity.COMPACT, showHeroBanner = true, showContinueWatching = true,
            showRecentlyAdded = true, showProgressOnPosters = true, showQuickActions = true,
            cardElevationDp = 0,
            referenceDescription = "Ciemna biblioteka multimediów, fioletowy akcent i plakaty. Inspiracja ogólnym językiem Jellyfin, bez kopiowania logo ani zasobów marki.",
            source = "builtin"
        )
        val StreamingLike = Default.copy(
            id = "videa-streaming-default", name = "Streaming — inspiracja",
            background = 0xFF111318, surface = 0xFF20242B, surfaceVariant = 0xFF2A3039,
            text = 0xFFF7F8FA, secondaryText = 0xFFB9C0CA, accent = 0xFF00A8E1,
            onAccent = 0xFF07131B, cornerRadiusDp = 12, spacingDp = 14,
            cardStyle = CardStyle.ELEVATED, posterShape = PosterShape.ROUNDED,
            preset = StylePreset.DEFAULT, navigationStyle = NavigationStyle.TOP_BAR,
            libraryLayout = LibraryLayout.MIXED_SECTIONS, posterAspectRatio = 0.667f,
            metadataStyle = MetadataStyle.TITLE_AND_BADGES,
            sectionHeaderStyle = SectionHeaderStyle.TITLE_WITH_ACTION,
            playerControlsStyle = PlayerControlsStyle.OVERLAY, menuStyle = MenuStyle.DROPDOWN,
            density = UiDensity.COMFORTABLE, showHeroBanner = true, showContinueWatching = true,
            showRecentlyAdded = true, showProgressOnPosters = true, showQuickActions = true,
            cardElevationDp = 3,
            referenceDescription = "Uniwersalny, czytelny układ katalogu streamingowego z wyrazistym akcentem i kartami.",
            source = "builtin"
        )
        val AppleTvLike = Default.copy(
            id = "videa-apple-tv-inspired", name = "Apple TV — inspiracja",
            background = 0xFF090A0D, surface = 0xFF191A1F, accent = 0xFFFFFFFF, onAccent = 0xFF111111,
            cornerRadiusDp = 18, cardStyle = CardStyle.ELEVATED, preset = StylePreset.APPLE_TV_INSPIRED,
            navigationStyle = NavigationStyle.SIDE_BAR, libraryLayout = LibraryLayout.LANDSCAPE_CAROUSELS,
            posterAspectRatio = 1.55f, metadataStyle = MetadataStyle.TITLE_AND_DESCRIPTION,
            sectionHeaderStyle = SectionHeaderStyle.LARGE, playerControlsStyle = PlayerControlsStyle.MINIMAL,
            menuStyle = MenuStyle.SIDE_PANEL, density = UiDensity.COMFORTABLE, cardElevationDp = 6,
            referenceDescription = "Przestrzenne karty i duże poziome karuzele, ogólna inspiracja Apple TV."
        )
        val NetflixLike = Default.copy(
            id = "videa-netflix-inspired", name = "Netflix — inspiracja",
            background = 0xFF141414, surface = 0xFF232323, accent = 0xFFE50914, onAccent = 0xFFFFFFFF,
            cornerRadiusDp = 4, cardStyle = CardStyle.FLAT, preset = StylePreset.NETFLIX_INSPIRED,
            navigationStyle = NavigationStyle.TOP_BAR, libraryLayout = LibraryLayout.MIXED_SECTIONS,
            posterAspectRatio = 0.667f, metadataStyle = MetadataStyle.TITLE_AND_BADGES,
            sectionHeaderStyle = SectionHeaderStyle.TITLE_ONLY, playerControlsStyle = PlayerControlsStyle.OVERLAY,
            menuStyle = MenuStyle.DROPDOWN, density = UiDensity.COMPACT, cardElevationDp = 0,
            referenceDescription = "Ciemny, gęsty katalog z czerwonym akcentem, ogólna inspiracja serwisami streamingowymi."
        )
        val PeacockLike = Default.copy(
            id = "videa-peacock-inspired", name = "Peacock — inspiracja",
            background = 0xFF101018, surface = 0xFF20202B, accent = 0xFF66D6B5, onAccent = 0xFF101018,
            cornerRadiusDp = 12, cardStyle = CardStyle.ELEVATED, preset = StylePreset.PEACOCK_INSPIRED,
            navigationStyle = NavigationStyle.TOP_BAR, libraryLayout = LibraryLayout.MIXED_SECTIONS,
            posterAspectRatio = 0.667f, metadataStyle = MetadataStyle.TITLE_AND_BADGES,
            sectionHeaderStyle = SectionHeaderStyle.TITLE_WITH_ACTION, playerControlsStyle = PlayerControlsStyle.OVERLAY,
            menuStyle = MenuStyle.DROPDOWN, density = UiDensity.COMFORTABLE, cardElevationDp = 3,
            referenceDescription = "Wielosekcyjny katalog rozrywkowy z wyrazistym akcentem; inspiracja, nie kopia marki."
        )
        val PrimeVideoLike = Default.copy(
            id = "videa-prime-video-inspired", name = "Prime Video — inspiracja",
            background = 0xFF071426, surface = 0xFF10243B, surfaceVariant = 0xFF18334F,
            text = 0xFFF5F8FC, secondaryText = 0xFFB7C7D8, accent = 0xFF00A8E1, onAccent = 0xFF00121C,
            cornerRadiusDp = 8, spacingDp = 12, cardStyle = CardStyle.ELEVATED,
            preset = StylePreset.PRIME_VIDEO_INSPIRED, navigationStyle = NavigationStyle.SIDE_BAR,
            libraryLayout = LibraryLayout.LANDSCAPE_CAROUSELS, posterAspectRatio = 1.55f,
            metadataStyle = MetadataStyle.TITLE_AND_DESCRIPTION, sectionHeaderStyle = SectionHeaderStyle.TITLE_WITH_ACTION,
            playerControlsStyle = PlayerControlsStyle.OVERLAY, menuStyle = MenuStyle.SIDE_PANEL,
            density = UiDensity.COMFORTABLE, showHeroBanner = true, cardElevationDp = 3,
            referenceDescription = "Granatowy streamingowy interfejs z nawigacją po lewej i poziomymi karuzelami; inspiracja Prime Video, bez kopiowania logo i grafik."
        )
        val ParamountPlusLike = Default.copy(
            id = "videa-paramount-plus-inspired", name = "Paramount+ — inspiracja",
            background = 0xFF06142E, surface = 0xFF0D2348, surfaceVariant = 0xFF17345E,
            text = 0xFFF5F8FF, secondaryText = 0xFFB8C8E0, accent = 0xFF4A90E2, onAccent = 0xFFFFFFFF,
            cornerRadiusDp = 12, spacingDp = 14, cardStyle = CardStyle.ELEVATED,
            preset = StylePreset.PARAMOUNT_PLUS_INSPIRED, navigationStyle = NavigationStyle.RAIL,
            libraryLayout = LibraryLayout.LANDSCAPE_CAROUSELS, posterAspectRatio = 1.45f,
            metadataStyle = MetadataStyle.TITLE_AND_BADGES, sectionHeaderStyle = SectionHeaderStyle.LARGE,
            playerControlsStyle = PlayerControlsStyle.OVERLAY, menuStyle = MenuStyle.SIDE_PANEL,
            density = UiDensity.COMFORTABLE, showHeroBanner = true, cardElevationDp = 4,
            referenceDescription = "Granatowo-niebieski katalog premium z boczną nawigacją i dużymi sekcjami; inspiracja Paramount+, bez kopiowania logo i grafik."
        )

        fun fromJson(json: JSONObject): VideaStyle {
            fun color(key: String, fallback: Long): Long = try {
                java.lang.Long.parseUnsignedLong(json.optString(key))
            } catch (_: Exception) { fallback }
            fun <T : Enum<T>> enumValue(type: Class<T>, key: String, fallback: T): T =
                runCatching { java.lang.Enum.valueOf(type, json.optString(key)) }.getOrDefault(fallback)
            return VideaStyle(
                id = json.optString("id").take(100).ifBlank { UUID.randomUUID().toString() },
                name = json.optString("name", "Własny styl").take(80),
                schemaVersion = CURRENT_SCHEMA_VERSION,
                background = color("background", Default.background), surface = color("surface", Default.surface),
                surfaceVariant = color("surfaceVariant", Default.surfaceVariant), text = color("text", Default.text),
                secondaryText = color("secondaryText", Default.secondaryText), accent = color("accent", Default.accent),
                onAccent = color("onAccent", Default.onAccent), error = color("error", Default.error),
                divider = color("divider", Default.divider), overlay = color("overlay", Default.overlay),
                cornerRadiusDp = json.optInt("cornerRadiusDp", 16), spacingDp = json.optInt("spacingDp", 12),
                cardStyle = enumValue(CardStyle::class.java, "cardStyle", CardStyle.FILLED),
                posterShape = enumValue(PosterShape::class.java, "posterShape", PosterShape.ROUNDED),
                fontScale = json.optDouble("fontScale", 1.0).toFloat(),
                preset = enumValue(StylePreset::class.java, "preset", StylePreset.CUSTOM),
                navigationStyle = enumValue(NavigationStyle::class.java, "navigationStyle", NavigationStyle.BOTTOM_BAR),
                libraryLayout = enumValue(LibraryLayout::class.java, "libraryLayout", LibraryLayout.MIXED_SECTIONS),
                posterAspectRatio = json.optDouble("posterAspectRatio", 0.667).toFloat(),
                metadataStyle = enumValue(MetadataStyle::class.java, "metadataStyle", MetadataStyle.TITLE_AND_YEAR),
                sectionHeaderStyle = enumValue(SectionHeaderStyle::class.java, "sectionHeaderStyle", SectionHeaderStyle.TITLE_WITH_ACTION),
                playerControlsStyle = enumValue(PlayerControlsStyle::class.java, "playerControlsStyle", PlayerControlsStyle.OVERLAY),
                menuStyle = enumValue(MenuStyle::class.java, "menuStyle", MenuStyle.SIDE_PANEL),
                density = enumValue(UiDensity::class.java, "density", UiDensity.COMFORTABLE),
                showHeroBanner = json.optBoolean("showHeroBanner", true),
                showContinueWatching = json.optBoolean("showContinueWatching", true),
                showRecentlyAdded = json.optBoolean("showRecentlyAdded", true),
                showProgressOnPosters = json.optBoolean("showProgressOnPosters", true),
                showQuickActions = json.optBoolean("showQuickActions", true),
                cardElevationDp = json.optInt("cardElevationDp", 2), contentMaxWidthDp = json.optInt("contentMaxWidthDp", 1200),
                animationScale = json.optDouble("animationScale", 1.0).toFloat(),
                referenceDescription = json.optString("referenceDescription").take(1000),
                source = json.optString("source", "import").take(40),
                updatedAtEpochMillis = json.optLong("updatedAtEpochMillis", System.currentTimeMillis())
            ).validated()
        }
    }
}

enum class CardStyle { FLAT, FILLED, OUTLINED, ELEVATED }
enum class PosterShape { SQUARE, ROUNDED, CIRCULAR }
enum class StylePreset { DEFAULT, JELLYFIN_INSPIRED, APPLE_TV_INSPIRED, NETFLIX_INSPIRED, PEACOCK_INSPIRED, PRIME_VIDEO_INSPIRED, PARAMOUNT_PLUS_INSPIRED, CUSTOM }
enum class NavigationStyle { BOTTOM_BAR, RAIL, TOP_BAR, SIDE_BAR }
enum class LibraryLayout { POSTER_GRID, LANDSCAPE_CAROUSELS, MIXED_SECTIONS, COMPACT_LIST }
enum class MetadataStyle { NONE, TITLE_ONLY, TITLE_AND_YEAR, TITLE_AND_BADGES, TITLE_AND_DESCRIPTION }
enum class SectionHeaderStyle { TITLE_ONLY, TITLE_WITH_ACTION, LARGE }
enum class PlayerControlsStyle { OVERLAY, MINIMAL, ALWAYS_VISIBLE }
enum class MenuStyle { DROPDOWN, SIDE_PANEL, FULL_SCREEN }
enum class UiDensity { COMPACT, COMFORTABLE, SPACIOUS }