package com.spinelauncher.ui.theme

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.spinelauncher.data.StudioWallpaper

/**
 * Flagship GPU-accelerated animated Studio Wallpapers powered by Android 13+ AGSL RuntimeShader.
 * - Pure periodic 12-second seamless loops (zero jump/cut seam, zero video decoding overhead).
 * - Lifecycle-aware: pauses frame ticking immediately when an app opens or the screen locks.
 * - Graceful gradient fallback on Android 12 (API 31–32).
 */
@Composable
fun LiveShaderWallpaperBackdrop(
    wallpaper: StudioWallpaper,
    isLight: Boolean,
    modifier: Modifier = Modifier
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        AgslLiveWallpaper(wallpaper = wallpaper, isLight = isLight, modifier = modifier)
    } else {
        FallbackStaticLiveBackdrop(wallpaper = wallpaper, isLight = isLight, modifier = modifier)
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun AgslLiveWallpaper(
    wallpaper: StudioWallpaper,
    isLight: Boolean,
    modifier: Modifier
) {
    val shaderSrc = remember(wallpaper) {
        when (wallpaper) {
            StudioWallpaper.LIVE_LIQUID_SILK -> AGSL_LIQUID_SILK
            StudioWallpaper.LIVE_VOLUMETRIC_AURORA -> AGSL_VOLUMETRIC_AURORA
            StudioWallpaper.LIVE_LIQUID_GLASS -> AGSL_LIQUID_GLASS
            StudioWallpaper.LIVE_SOLAR_ECLIPSE -> AGSL_SOLAR_ECLIPSE
            else -> AGSL_LIQUID_SILK
        }
    }
    val shader = remember(shaderSrc) {
        runCatching { RuntimeShader(shaderSrc) }.getOrNull()
    }
    if (shader == null) {
        FallbackStaticLiveBackdrop(wallpaper = wallpaper, isLight = isLight, modifier = modifier)
        return
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    var elapsedSec by remember(wallpaper) { mutableFloatStateOf(0f) }

    LaunchedEffect(lifecycleOwner, wallpaper) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var lastNanos = 0L
            while (true) {
                withFrameNanos { frameNanos ->
                    if (lastNanos != 0L) {
                        val dt = ((frameNanos - lastNanos) / 1_000_000_000.0).toFloat().coerceIn(0f, 0.1f)
                        elapsedSec = (elapsedSec + dt) % 12f
                    }
                    lastNanos = frameNanos
                }
            }
        }
    }

    val dayFloat = if (isLight) 1f else 0f
    Canvas(modifier = modifier.fillMaxSize()) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        shader.setFloatUniform("uRes", size.width, size.height)
        shader.setFloatUniform("uTime", elapsedSec)
        shader.setFloatUniform("uDay", dayFloat)
        drawRect(brush = ShaderBrush(shader))
    }
}

@Composable
private fun FallbackStaticLiveBackdrop(
    wallpaper: StudioWallpaper,
    isLight: Boolean,
    modifier: Modifier
) {
    val colors = when (wallpaper) {
        StudioWallpaper.LIVE_LIQUID_SILK -> if (isLight) {
            listOf(Color(0xFFEEF3FA), Color(0xFFC2E0F7), Color(0xFFF6D9BC))
        } else {
            listOf(Color(0xFF070A16), Color(0xFF0F3659), Color(0xFF1A4D4B), Color(0xFF0A0D18))
        }
        StudioWallpaper.LIVE_VOLUMETRIC_AURORA -> if (isLight) {
            listOf(Color(0xFFAEDBF8), Color(0xFFEBDFF2), Color(0xFF56749E))
        } else {
            listOf(Color(0xFF030816), Color(0xFF0A2A3F), Color(0xFF14524E), Color(0xFF040710))
        }
        StudioWallpaper.LIVE_LIQUID_GLASS -> if (isLight) {
            listOf(Color(0xFFEDF3FA), Color(0xFFD6E6FA), Color(0xFFF3DCF8))
        } else {
            listOf(Color(0xFF080D1C), Color(0xFF1A2952), Color(0xFF2B1C4E), Color(0xFF070B18))
        }
        else -> if (isLight) {
            listOf(Color(0xFFDCE7F8), Color(0xFFFADBB8), Color(0xFFCBD8EF))
        } else {
            listOf(Color(0xFF04050C), Color(0xFF29140E), Color(0xFF0A1024), Color(0xFF03040A))
        }
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.linearGradient(colors = colors, start = Offset.Zero, end = Offset(1000f, 2200f)))
    )
}

private const val AGSL_COMMON = """
uniform float2 uRes;
uniform float uTime;
uniform float uDay;

const float PI = 3.14159265;
const float TAU = 6.28318530;

float hash21(float2 p) {
    p = fract(p * float2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float vnoise(float2 p) {
    float2 i = floor(p);
    float2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = hash21(i);
    float b = hash21(i + float2(1.0, 0.0));
    float c = hash21(i + float2(0.0, 1.0));
    float d = hash21(i + float2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

float fbm(float2 p) {
    float v = 0.0;
    float a = 0.52;
    float2x2 rot = float2x2(0.80, 0.60, -0.60, 0.80);
    for (int i = 0; i < 5; i++) {
        v += a * vnoise(p);
        p = rot * p * 2.02 + float2(1.7, 9.2);
        a *= 0.5;
    }
    return v;
}
"""

private const val AGSL_LIQUID_SILK = AGSL_COMMON + """
half4 main(float2 fragCoord) {
    float2 uv = float2(fragCoord.x / uRes.x, 1.0 - fragCoord.y / uRes.y);
    float ph = (mod(uTime, 12.0) / 12.0) * TAU;
    float2 p = (uv - 0.5) * float2(uRes.x / uRes.y, 1.0) * 2.4;
    float2 lp = float2(cos(ph), sin(ph)) * 0.65;

    float2 q = float2(fbm(p + lp * 0.7), fbm(p + float2(5.2, 1.3) - lp * 0.6));
    float2 r = float2(
        fbm(p + 3.2 * q + float2(1.7, 9.2) + lp * 0.5),
        fbm(p + 3.2 * q + float2(8.3, 2.8) - lp * 0.5)
    );
    float f = fbm(p + 2.8 * r);

    float eps = 0.025;
    float fx = fbm(p + float2(eps, 0.0) + 2.8 * r) - f;
    float fy = fbm(p + float2(0.0, eps) + 2.8 * r) - f;
    float3 n = normalize(float3(-fx * 14.0, -fy * 14.0, 1.0));
    float3 lightDir = normalize(float3(0.45 * cos(ph), 0.65, 0.8));
    float spec = pow(max(dot(n, lightDir), 0.0), 18.0);
    float rim = pow(1.0 - max(n.z, 0.0), 2.2);

    float3 colNight = mix(float3(0.03, 0.04, 0.09), float3(0.08, 0.22, 0.38), clamp(f * 1.4, 0.0, 1.0));
    colNight = mix(colNight, float3(0.06, 0.58, 0.56), smoothstep(0.35, 0.78, length(q)));
    colNight = mix(colNight, float3(0.88, 0.68, 0.34), smoothstep(0.58, 0.92, r.x) * 0.78);
    colNight += float3(0.55, 0.88, 1.0) * spec * 0.65 + float3(0.95, 0.78, 0.45) * rim * 0.35;

    float3 colDay = mix(float3(0.93, 0.95, 0.99), float3(0.70, 0.85, 0.98), clamp(f * 1.3, 0.0, 1.0));
    colDay = mix(colDay, float3(0.76, 0.93, 0.88), smoothstep(0.35, 0.80, length(q)));
    colDay = mix(colDay, float3(0.98, 0.82, 0.66), smoothstep(0.55, 0.92, r.x) * 0.75);
    colDay += float3(1.0) * spec * 0.55;

    float3 col = mix(colNight, colDay, uDay);
    float vig = smoothstep(1.25, 0.28, length((uv - 0.5) * float2(1.0, 1.35)));
    col *= mix(0.84, 1.0, vig);
    return half4(clamp(col, 0.0, 1.0), 1.0);
}
"""

private const val AGSL_VOLUMETRIC_AURORA = AGSL_COMMON + """
half4 main(float2 fragCoord) {
    float2 uv = float2(fragCoord.x / uRes.x, 1.0 - fragCoord.y / uRes.y);
    float ph = (mod(uTime, 12.0) / 12.0) * TAU;
    float2 p = uv;

    float3 sky = mix(
        mix(float3(0.01, 0.03, 0.09), float3(0.04, 0.09, 0.19), pow(1.0 - p.y, 1.8)),
        mix(float3(0.68, 0.86, 0.98), float3(0.95, 0.90, 0.96), pow(1.0 - p.y, 1.3)),
        uDay
    );

    float2 st = floor(p * float2(110.0, 200.0));
    float star = step(0.994, hash21(st)) * (0.5 + 0.5 * sin(ph * 2.0 + hash21(st + 9.0) * TAU));
    sky += float3(0.85, 0.93, 1.0) * star * smoothstep(0.28, 0.75, p.y) * (1.0 - uDay);

    float3 aur = float3(0.0);
    for (int i = 0; i < 14; i++) {
        float fi = float(i) / 14.0;
        float z = 0.65 + fi * 1.9;
        float x = (p.x - 0.5) * z * 2.4;
        float wave = sin(x * 1.6 + ph + fi * 2.4) * 0.28 + cos(x * 2.7 - ph + fi * 1.7) * 0.14;
        float ribbon = exp(-abs((p.y - 0.54) - wave * 0.45) * (9.0 + fi * 7.0));
        float rays = 0.55 + 0.45 * sin(x * 14.0 + ph * 2.0 + fbm(float2(x * 3.0, fi * 4.0)) * 6.0);
        float vertFade = smoothstep(0.22, 0.56, p.y) * smoothstep(0.96, 0.52, p.y);
        float3 c = mix(float3(0.08, 0.95, 0.68), float3(0.45, 0.32, 0.98), fi);
        c = mix(c, float3(0.20, 0.78, 1.0), 0.35 * sin(fi * PI));
        aur += c * ribbon * rays * vertFade * 0.16;
    }
    sky += aur * mix(1.15, 0.55, uDay);

    float m1 = 0.24 + 0.08 * sin(p.x * 5.2 + 0.6) + 0.035 * fbm(float2(p.x * 7.0, 1.0));
    float m2 = 0.17 + 0.06 * cos(p.x * 6.8 - 1.2) + 0.025 * fbm(float2(p.x * 10.0, 3.0));
    float3 mCol1 = mix(float3(0.03, 0.06, 0.12), float3(0.34, 0.46, 0.62), uDay);
    float3 mCol2 = mix(float3(0.015, 0.025, 0.06), float3(0.22, 0.32, 0.48), uDay);
    sky = mix(sky, mCol1 + aur * 0.22, smoothstep(m1 + 0.008, m1 - 0.004, p.y));
    sky = mix(sky, mCol2 + aur * 0.12, smoothstep(m2 + 0.006, m2 - 0.003, p.y));

    float vig = smoothstep(1.25, 0.28, length((uv - 0.5) * float2(1.0, 1.35)));
    sky *= mix(0.86, 1.0, vig);
    return half4(clamp(sky, 0.0, 1.0), 1.0);
}
"""

private const val AGSL_LIQUID_GLASS = AGSL_COMMON + """
half4 main(float2 fragCoord) {
    float2 uv = float2(fragCoord.x / uRes.x, 1.0 - fragCoord.y / uRes.y);
    float ph = (mod(uTime, 12.0) / 12.0) * TAU;
    float2 p = (uv - 0.5) * float2(uRes.x / uRes.y, 1.0) * 2.2;
    float2 lp = float2(cos(ph), sin(ph));

    float h1 = sin(p.x * 2.6 + lp.x * 1.4 + cos(p.y * 2.2 + lp.y * 1.2));
    float h2 = cos(p.y * 3.1 - lp.y * 1.5 + sin(p.x * 2.8 - lp.x * 1.3));
    float h3 = fbm(p * 1.5 + lp * 0.5) * 1.6;
    float h = h1 * 0.42 + h2 * 0.38 + h3 * 0.55;

    float e = 0.02;
    float hx = (sin((p.x + e) * 2.6 + lp.x * 1.4 + cos(p.y * 2.2 + lp.y * 1.2)) * 0.42 +
                cos(p.y * 3.1 - lp.y * 1.5 + sin((p.x + e) * 2.8 - lp.x * 1.3)) * 0.38 +
                fbm((p + float2(e, 0.0)) * 1.5 + lp * 0.5) * 0.88) - h;
    float hy = (sin(p.x * 2.6 + lp.x * 1.4 + cos((p.y + e) * 2.2 + lp.y * 1.2)) * 0.42 +
                cos((p.y + e) * 3.1 - lp.y * 1.5 + sin(p.x * 2.8 - lp.x * 1.3)) * 0.38 +
                fbm((p + float2(0.0, e)) * 1.5 + lp * 0.5) * 0.88) - h;
    float3 n = normalize(float3(-hx * 16.0, -hy * 16.0, 1.0));

    float fresnel = pow(1.0 - max(n.z, 0.0), 2.4);
    float3 irid = 0.5 + 0.5 * cos(TAU * (fresnel * 1.1 + h * 0.35 + float3(0.0, 0.33, 0.67)));
    float3 l1 = normalize(float3(0.6, 0.7, 0.75));
    float3 l2 = normalize(float3(-0.7, -0.4, 0.6));
    float sp1 = pow(max(dot(n, l1), 0.0), 28.0);
    float sp2 = pow(max(dot(n, l2), 0.0), 16.0);

    float3 nightCol = mix(float3(0.03, 0.05, 0.11), irid * 0.72, 0.45 + 0.55 * fresnel);
    nightCol += float3(0.75, 0.94, 1.0) * sp1 * 0.95 + float3(0.96, 0.55, 0.95) * sp2 * 0.45;

    float3 dayCol = mix(float3(0.92, 0.95, 0.99), mix(float3(0.85, 0.92, 0.98), irid, 0.45), 0.5 + 0.5 * fresnel);
    dayCol += float3(1.0) * sp1 * 0.85 + float3(0.65, 0.90, 1.0) * sp2 * 0.35;

    float3 col = mix(nightCol, dayCol, uDay);
    float vig = smoothstep(1.25, 0.28, length((uv - 0.5) * float2(1.0, 1.35)));
    col *= mix(0.84, 1.0, vig);
    return half4(clamp(col, 0.0, 1.0), 1.0);
}
"""

private const val AGSL_SOLAR_ECLIPSE = AGSL_COMMON + """
half4 main(float2 fragCoord) {
    float2 uv = float2(fragCoord.x / uRes.x, 1.0 - fragCoord.y / uRes.y);
    float ph = (mod(uTime, 12.0) / 12.0) * TAU;
    float2 p = (uv - float2(0.5, 0.50)) * float2(uRes.x / uRes.y, 1.0) * 2.2;
    float r = length(p);
    float ang = atan(p.y, p.x);

    float n1 = fbm(float2(cos(ang) * 2.2 + cos(ph) * 0.6, sin(ang) * 2.2 + sin(ph) * 0.6) + r * 1.4);
    float n2 = fbm(float2(cos(ang * 2.0 - ph) * 1.8, sin(ang * 2.0 - ph) * 1.8) + r * 2.4);
    float flare = exp(-abs(r - 0.42) * (6.5 - n1 * 3.0)) * (0.65 + 0.75 * n2);
    float halo = exp(-max(r - 0.38, 0.0) * 2.6) * (0.45 + 0.55 * n1);
    float ring = exp(-pow((r - 0.405) * 32.0, 2.0)) * 1.5;

    float3 bg = mix(float3(0.015, 0.018, 0.045), float3(0.86, 0.91, 0.98), uDay);
    float2 st = floor(uv * float2(95.0, 175.0));
    float star = step(0.994, hash21(st)) * (0.5 + 0.5 * sin(ph * 2.0 + hash21(st + 4.0) * TAU));
    bg += float3(0.9, 0.95, 1.0) * star * smoothstep(0.45, 0.95, r) * (1.0 - uDay);

    float3 fire = mix(float3(1.0, 0.34, 0.08), float3(1.0, 0.82, 0.36), clamp(n2 * 1.3, 0.0, 1.0));
    float3 cyanEdge = float3(0.28, 0.75, 1.0);
    float3 corona = fire * (flare * 1.15 + ring) + mix(fire, cyanEdge, 0.45) * halo * 0.72;

    float3 col = bg + corona * mix(1.0, 0.85, uDay);
    float disc = smoothstep(0.405, 0.388, r);
    float3 moonCol = mix(float3(0.015, 0.02, 0.04), float3(0.10, 0.14, 0.24), uDay);
    col = mix(col, moonCol, disc);

    float vig = smoothstep(1.25, 0.28, length((uv - 0.5) * float2(1.0, 1.35)));
    col *= mix(0.84, 1.0, vig);
    return half4(clamp(col, 0.0, 1.0), 1.0);
}
"""
