// Tilerise — © 2026 AAJLI Abdallah <ingenieur.aajli@gmail.com> · github.com/aajli-Abdallah · aajli.com · All rights reserved.
package com.aajli.tilerise.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import com.aajli.tilerise.game.GameEngine

private val LightColors = lightColorScheme(
    primary = Color(0xFF3F51B5), onPrimary = Color.White,
    secondary = Color(0xFFB26A00), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE9A8), onSecondaryContainer = Color(0xFF3B2F00),
    tertiary = Color(0xFFE65100), onTertiary = Color.White,
    background = Color(0xFFFAF8FF), surface = Color(0xFFFAF8FF),
    surfaceVariant = Color(0xFFE3E1EC), onSurface = Color(0xFF1B1B21), onSurfaceVariant = Color(0xFF46464F)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB8C3FF), onPrimary = Color(0xFF1A2A80),
    secondary = Color(0xFFFFC857), onSecondary = Color(0xFF3B2F00),
    secondaryContainer = Color(0xFF5B4700), onSecondaryContainer = Color(0xFFFFE08A),
    tertiary = Color(0xFFFFB68A), onTertiary = Color(0xFF4A2000),
    background = Color(0xFF12131A), surface = Color(0xFF12131A),
    surfaceVariant = Color(0xFF2A2B36), onSurface = Color(0xFFE4E1E9), onSurfaceVariant = Color(0xFFC7C5D0)
)

/** themeMode: 0 system, 1 light, 2 dark. Dynamic color (Material You) needs Android 12+. */
@Composable
fun TileriseTheme(themeMode: Int, dynamic: Boolean, content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        1 -> false
        2 -> true
        3 -> true
        else -> isSystemInDarkTheme()
    }
    val ctx = LocalContext.current
    val scheme = when {
        dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        dark -> DarkColors
        else -> LightColors
    }
    val finalScheme = if (themeMode == 3) {
        scheme.copy(background = Color.Black, surface = Color.Black, surfaceVariant = Color(0xFF1C1C1C))
    } else scheme
    MaterialTheme(colorScheme = finalScheme, content = content)
}

private val SKINS: List<Pair<Color, Color>?> = listOf(
    null, // 0 = follow the phone colours
    Color(0xFFFFE9B0) to Color(0xFFB71C1C), // Ember
    Color(0xFFD6F1FF) to Color(0xFF0D47A1), // Ocean
    Color(0xFFE3F5D1) to Color(0xFF1B5E20), // Forest
    Color(0xFFFFF7BC) to Color(0xFF662506)  // Color-blind safe: yellow -> brown, strictly darker per level
)

/** Tile colours: from the active scheme (skin 0) or a fixed light-to-dark ramp. Returns (background, text). */
fun tileColors(value: Int, s: ColorScheme, rule: Int = 0, skin: Int = 0): Pair<Color, Color> {
    if (value <= 0) return s.surface.copy(alpha = 0.5f) to s.onSurface
    val level = GameEngine.level(value, rule).coerceAtLeast(1)
    val maxL = GameEngine.maxLevel(rule)
    val t = ((level - 1) / (maxL - 1).toFloat()).coerceIn(0f, 1f)
    val pal = SKINS.getOrNull(skin)
    if (pal != null) {
        val bg = if (level > maxL) Color(0xFF212121) else lerp(pal.first, pal.second, t)
        return bg to (if (bg.luminance() > 0.5f) Color(0xFF1B1B1B) else Color.White)
    }
    return if (level > maxL) {
        s.tertiary to s.onTertiary
    } else {
        lerp(s.secondaryContainer, s.primary, t) to (if (t < 0.5f) s.onSecondaryContainer else s.onPrimary)
    }
}

/** Shared screen backdrop: a soft vertical gradient with two faint colour blooms in opposite corners. */
@Composable
fun Modifier.artBackground(): Modifier {
    val c = MaterialTheme.colorScheme
    val bottom = lerp(c.background, c.primary, 0.10f)
    return this.drawBehind {
        drawRect(Brush.verticalGradient(listOf(c.background, bottom)))
        drawCircle(c.primary.copy(alpha = 0.08f), radius = size.minDimension * 0.7f, center = Offset(size.width, 0f))
        drawCircle(c.tertiary.copy(alpha = 0.07f), radius = size.minDimension * 0.55f, center = Offset(0f, size.height))
    }
}
