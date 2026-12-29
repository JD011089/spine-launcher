package com.spinelauncher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import com.spinelauncher.ui.theme.SpineText as Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spinelauncher.LauncherUiState
import com.spinelauncher.data.WeatherStatus
import com.spinelauncher.data.skyFor
import com.spinelauncher.ui.theme.LocalSpinePalette

@Composable
internal fun WeatherDomeFace(state: LauncherUiState, compact: Boolean = false) {
    val w = state.weather
    val palette = LocalSpinePalette.current
    val status = state.weatherStatus
    val hint = when (status) {
        WeatherStatus.LOADING -> "Loading…"
        WeatherStatus.CITY_NOT_FOUND -> "Check city"
        WeatherStatus.UNAVAILABLE -> "Tap to retry"
        else -> "Set location"
    }
    val summary = if (w == null) "Weather. $hint" else
        "${w.locationName}, ${w.tempDisplay}${w.unitSymbol}, ${w.condition}, high ${w.highDisplay}, low ${w.lowDisplay}"
    BoxWithConstraints(Modifier.fillMaxSize().semantics { contentDescription = summary },
        contentAlignment = Alignment.Center) {
        val scale = (maxHeight.value / 100f).coerceIn(0.7f, 1.15f)
        val textScale = if (compact) 1f else scale / LocalDensity.current.fontScale.coerceAtLeast(1f)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (w == null) {
                Text(if (compact) (if (status == WeatherStatus.LOADING) "…" else "Set up") else "Weather",
                    color = palette.ink, fontSize = if (compact) 10.sp else (16*textScale).sp,
                    fontWeight = FontWeight.SemiBold, maxLines = 1)
                if (!compact) Text(hint, color = palette.accent, fontSize = (12*textScale).sp, maxLines = 1)
            } else {
                val phase = if (state.prefs.animateWeather) rememberInfiniteTransition(label = "weather").animateFloat(
                    0f, 1f, infiniteRepeatable(tween(6000, easing = LinearEasing)), label = "sky") else null
                Canvas(Modifier.height(if (compact) 17.dp else (29*scale).dp).aspectRatio(100f / 64)) {
                    val unit = size.height / 64f
                    val canvas = this
                    val ink = object : WeatherInk {
                        override fun dot(x: Float, y: Float, radius: Float, argb: Long) {
                            canvas.drawCircle(Color(argb), radius*unit, Offset(x*unit, y*unit))
                        }
                        override fun line(x: Float, y: Float, endX: Float, endY: Float, width: Float, argb: Long) {
                            canvas.drawLine(Color(argb), Offset(x*unit, y*unit), Offset(endX*unit, endY*unit),
                                width*unit, StrokeCap.Round)
                        }
                    }
                    ink.drawSky(skyFor(w.wmoCode), w.isDay, phase?.value ?: 0.25f, state.isLightMode)
                }
                Text(if (compact) "${w.tempDisplay}°" else "${w.tempDisplay}${w.unitSymbol}",
                    color = palette.ink, fontWeight = FontWeight.Medium, maxLines = 1,
                    fontSize = if (compact) 13.sp else (26*textScale).sp,
                    lineHeight = if (compact) 15.sp else (30*textScale).sp)
                if (!compact) {
                    Text(w.condition, color = palette.ink, fontSize = (11*textScale).sp,
                        lineHeight = (14*textScale).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(if (status == WeatherStatus.CACHED) "Saved · Retry" else "H ${w.highDisplay}°   L ${w.lowDisplay}°",
                        color = palette.inkMuted, fontSize = (10*textScale).sp,
                        lineHeight = (13*textScale).sp, maxLines = 1)
                }
            }
        }
    }
}
