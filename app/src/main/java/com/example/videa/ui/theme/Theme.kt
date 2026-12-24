package com.example.videa.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

enum class VideaAccent {
    Blue, Purple, Green, Orange, Pink, Red, Teal
}

val LocalVideaAccent = staticCompositionLocalOf {
    VideaAccent.Blue
}

val LocalVideaBackgroundStyle = staticCompositionLocalOf {
    "Jednolite tło"
}

val LocalVideaCornerRadiusDp = staticCompositionLocalOf {
    18
}

val LocalVideaTypographyScale = staticCompositionLocalOf {
    1f
}

val LocalVideaRemoteFocus = staticCompositionLocalOf {
    "Wyraźne obramowanie"
}

private fun accentColor(accent: VideaAccent): Color {
    return when (accent) {
        VideaAccent.Blue -> Color(0xFF3478F6)
        VideaAccent.Purple -> Color(0xFF7C4DFF)
        VideaAccent.Green -> Color(0xFF34C759)
        VideaAccent.Orange -> Color(0xFFFF9500)
        VideaAccent.Pink -> Color(0xFFFF2D55)
        VideaAccent.Red -> Color(0xFFFF3B30)
        VideaAccent.Teal -> Color(0xFF00A7A0)
    }
}

// Pełna paleta Light Scheme zgodna z M3 Expressive
private fun lightScheme(accent: Color) = lightColorScheme(
    primary = accent,
    onPrimary = Color.White,
    primaryContainer = accent.copy(alpha = 0.16f),
    onPrimaryContainer = accent,
    secondary = lerp(accent, Color.White, 0.28f),
    onSecondary = Color.White,
    secondaryContainer = lerp(accent, Color.White, 0.85f),
    onSecondaryContainer = lerp(accent, Color.Black, 0.3f),
    tertiary = lerp(accent, Color(0xFF6A6A6A), 0.35f),
    onTertiary = Color.White,
    surface = Color(0xFFF9F9FC),
    onSurface = Color(0xFF1A1A20),
    surfaceVariant = Color(0xFFE4E4EC),
    onSurfaceVariant = Color(0xFF44444E),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4F4F9),
    surfaceContainer = Color(0xFFF0F0F5),
    surfaceContainerHigh = Color(0xFFE9E9EF),
    surfaceContainerHighest = Color(0xFFE2E2E8),
    background = Color(0xFFF9F9FC),
    onBackground = Color(0xFF1A1A20),
    outline = Color(0xFF767682),
    outlineVariant = Color(0xFFC6C6D0),
)

// Pełna paleta Dark Scheme zgodna z M3 Expressive
private fun darkScheme(accent: Color) = darkColorScheme(
    primary = accent,
    onPrimary = Color.White,
    primaryContainer = accent.copy(alpha = 0.28f),
    onPrimaryContainer = Color.White,
    secondary = lerp(accent, Color.White, 0.12f),
    onSecondary = Color.White,
    secondaryContainer = lerp(accent, Color.Black, 0.6f),
    onSecondaryContainer = Color.White,
    tertiary = lerp(accent, Color.White, 0.25f),
    onTertiary = Color.White,
    surface = Color(0xFF101014),
    onSurface = Color(0xFFEEEEF3),
    surfaceVariant = Color(0xFF22222C),
    onSurfaceVariant = Color(0xFFC5C5D0),
    surfaceContainerLowest = Color(0xFF0A0A0E),
    surfaceContainerLow = Color(0xFF141419),
    surfaceContainer = Color(0xFF18181D),
    surfaceContainerHigh = Color(0xFF222228),
    surfaceContainerHighest = Color(0xFF2B2B33),
    background = Color(0xFF101014),
    onBackground = Color(0xFFEEEEF3),
    outline = Color(0xFF8E8E9A),
    outlineVariant = Color(0xFF44444E),
)

// Kształty M3 Expressive z charakterystycznymi wyrazistymi zaokrągleniami
val VideaExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

@Composable
fun VideaTheme(
    darkTheme: Boolean,
    accent: VideaAccent = VideaAccent.Blue,
    backgroundStyle: String = "Jednolite tło",
    cornerRadiusDp: Int = 18,
    typographyScale: Float = 1f,
    remoteFocus: String = "Wyraźne obramowanie",
    content: @Composable () -> Unit,
) {
    val accentColor = accentColor(accent)
    val colors = if (darkTheme) {
        darkScheme(accentColor)
    } else {
        lightScheme(accentColor)
    }

    CompositionLocalProvider(
        LocalVideaAccent provides accent,
        LocalVideaBackgroundStyle provides backgroundStyle,
        LocalVideaCornerRadiusDp provides cornerRadiusDp,
        LocalVideaTypographyScale provides typographyScale,
        LocalVideaRemoteFocus provides remoteFocus,
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = Typography,
            shapes = VideaExpressiveShapes,
            content = content,
        )
    }
}

fun Modifier.videaDpadFocusable(): Modifier = this.focusable()

fun Modifier.videaGlass(
    accent: VideaAccent = VideaAccent.Blue,
    darkTheme: Boolean = false,
    alpha: Float = 0.12f,
): Modifier {
    val color = accentColor(accent)
    val baseTint = if (darkTheme) {
        color.copy(alpha = alpha)
    } else {
        Color.White.copy(alpha = alpha)
    }

    val gradientBrush = Brush.verticalGradient(
        colors = listOf(
            baseTint,
            if (darkTheme) color.copy(alpha = alpha * 0.4f) else Color.White.copy(alpha = alpha * 0.3f),
        ),
    )

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (darkTheme) 0.22f else 0.65f),
            Color.White.copy(alpha = if (darkTheme) 0.05f else 0.20f),
        ),
    )

    return this
        .shadow(
            elevation = if (darkTheme) 4.dp else 2.dp,
            shape = RoundedCornerShape(20.dp),
            clip = false,
        )
        .clip(RoundedCornerShape(20.dp))
        .background(gradientBrush)
        .border(
            width = 1.dp,
            brush = borderBrush,
            shape = RoundedCornerShape(20.dp),
        )
}

@Composable
fun VideaSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier.size(width = 52.dp, height = 32.dp),
        thumbContent = {
            Box(
                modifier = Modifier
                    .size(if (checked) 26.dp else 24.dp)
                    .shadow(
                        elevation = if (checked) 3.dp else 1.dp,
                        shape = CircleShape,
                    )
                    .background(Color.White, CircleShape),
            )
        },
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            uncheckedThumbColor = Color.White,
            checkedTrackColor = MaterialTheme.colorScheme.primary,
            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            checkedBorderColor = Color.Transparent,
            uncheckedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        ),
    )
}

@Preview
@Composable
fun VideaThemePreviewContent(
    checked: Boolean = true,
    onCheckedChange: (Boolean) -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .videaGlass(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.width(16.dp))
        VideaSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
        Spacer(Modifier.width(12.dp))
    }
}
