package com.example.videa.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.videa.ui.theme.ExpressiveCyanTertiary
import com.example.videa.ui.theme.OnSurfaceHighContrast
import com.example.videa.ui.theme.OnSurfaceMuted
import java.util.Locale

@Suppress("unused")
@Composable
fun M3EPlayerOverlay(
    title: String,
    subtitle: String,
    isPlaying: Boolean,
    currentPositionMs: Long,
    totalDurationMs: Long,
    onPlayPauseToggle: () -> Unit,
    onRewind: () -> Unit,
    onFastForward: () -> Unit,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpressiveGlassBox(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(32.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = OnSurfaceHighContrast,
            )
            Text(
                text = subtitle,
                fontSize = 14.sp,
                color = OnSurfaceMuted,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Slider(
                value = if (totalDurationMs > 0) currentPositionMs.toFloat() / totalDurationMs else 0f,
                onValueChange = onSeek,
                colors = SliderDefaults.colors(
                    thumbColor = ExpressiveCyanTertiary,
                    activeTrackColor = ExpressiveCyanTertiary,
                    inactiveTrackColor = Color.White.copy(alpha = 0.2f),
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = formatTime(currentPositionMs),
                    fontSize = 12.sp,
                    color = OnSurfaceMuted,
                )
                Text(
                    text = formatTime(totalDurationMs),
                    fontSize = 12.sp,
                    color = OnSurfaceMuted,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onRewind) {
                    Icon(
                        imageVector = Icons.Default.FastRewind,
                        contentDescription = "Cofnij",
                        tint = OnSurfaceHighContrast,
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                FloatingActionButton(
                    onClick = onPlayPauseToggle,
                    shape = CircleShape,
                    containerColor = ExpressiveCyanTertiary,
                    contentColor = Color.Black,
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Odtwórz/Pauza",
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                IconButton(onClick = onFastForward) {
                    Icon(
                        imageVector = Icons.Default.FastForward,
                        contentDescription = "Przewiń",
                        tint = OnSurfaceHighContrast,
                    )
                }
            }
        }
    }
}

private fun formatTime(millis: Long): String {
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}
