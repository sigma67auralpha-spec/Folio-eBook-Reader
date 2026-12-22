package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.model.AppAccent
import com.example.data.model.AppCornerStyle
import com.example.data.model.AppCoverStyle
import com.example.data.model.AppFontStyle
import com.example.data.model.AppPalette

val LocalAppCoverStyle = staticCompositionLocalOf { AppCoverStyle.CLASSIC }
val LocalAppCornerStyle = staticCompositionLocalOf { AppCornerStyle.SOFT }

fun contrastingOnColor(bg: Color): Color =
    if (bg.luminance() > 0.45f) Color(0xFF141312) else Color(0xFFFAF7F2)

fun resolveEffectiveAccentColor(
    accent: AppAccent,
    customAccentHex: Long?,
    darkTheme: Boolean
): Color {
    val raw = customAccentHex?.let { Color(it) } ?: Color(if (darkTheme) accent.darkHex else accent.lightHex)
    return if (darkTheme && customAccentHex != null && raw.luminance() < 0.25f) {
        lerp(raw, Color.White, 0.35f)
    } else if (!darkTheme && customAccentHex != null && raw.luminance() > 0.72f) {
        lerp(raw, Color.Black, 0.30f)
    } else {
        raw
    }
}

private fun buildLightColors(
    palette: AppPalette,
    accent: AppAccent,
    customAccentHex: Long?,
    accentAsPrimary: Boolean
): ColorScheme {
    val bg = Color(palette.lightBg)
    val surface = Color(palette.lightSurface)
    val surfaceVar = Color(palette.lightSurfaceVariant)
    val outline = Color(palette.lightOutline)
    val accentColor = resolveEffectiveAccentColor(accent, customAccentHex, darkTheme = false)
    val primaryColor = if (accentAsPrimary) accentColor else Color(palette.lightPrimary)
    val primaryContainer = if (accentAsPrimary) {
        lerp(bg, accentColor, 0.16f)
    } else {
        Color(palette.lightPrimaryContainer)
    }
    val onBg = EspressoOnSurface

    return lightColorScheme(
        primary = primaryColor,
        onPrimary = contrastingOnColor(primaryColor),
        primaryContainer = primaryContainer,
        onPrimaryContainer = onBg,
        secondary = accentColor,
        onSecondary = contrastingOnColor(accentColor),
        secondaryContainer = lerp(bg, accentColor, 0.16f),
        onSecondaryContainer = onBg,
        tertiary = Color(palette.lightPrimary),
        onTertiary = contrastingOnColor(Color(palette.lightPrimary)),
        tertiaryContainer = Color(palette.lightPrimaryContainer),
        onTertiaryContainer = onBg,
        background = bg,
        onBackground = onBg,
        surface = surface,
        onSurface = onBg,
        surfaceVariant = surfaceVar,
        onSurfaceVariant = EspressoMuted,
        surfaceContainerLowest = bg,
        surfaceContainerLow = lerp(bg, surfaceVar, 0.28f),
        surfaceContainer = lerp(bg, surfaceVar, 0.48f),
        surfaceContainerHigh = lerp(bg, surfaceVar, 0.70f),
        surfaceContainerHighest = surfaceVar,
        outline = outline,
        outlineVariant = outline.copy(alpha = 0.65f)
    )
}

private fun buildDarkColors(
    palette: AppPalette,
    accent: AppAccent,
    customAccentHex: Long?,
    accentAsPrimary: Boolean,
    amoled: Boolean
): ColorScheme {
    val bg = if (amoled) Color(0xFF000000) else Color(palette.darkBg)
    val surface = if (amoled) Color(0xFF060606) else Color(palette.darkSurface)
    val surfaceVar = if (amoled) Color(0xFF141416) else Color(palette.darkSurfaceVariant)
    val outline = if (amoled) Color(0xFF2B2B2E) else Color(palette.darkOutline)
    val accentColor = resolveEffectiveAccentColor(accent, customAccentHex, darkTheme = true)
    val primaryColor = if (accentAsPrimary) accentColor else Color(palette.darkPrimary)
    val primaryContainer = if (accentAsPrimary) {
        lerp(bg, accentColor, 0.24f)
    } else if (amoled) {
        lerp(Color(0xFF0B0B0D), Color(palette.darkPrimary), 0.20f)
    } else {
        Color(palette.darkPrimaryContainer)
    }
    val onBg = CreamOnSurface

    return darkColorScheme(
        primary = primaryColor,
        onPrimary = contrastingOnColor(primaryColor),
        primaryContainer = primaryContainer,
        onPrimaryContainer = onBg,
        secondary = accentColor,
        onSecondary = contrastingOnColor(accentColor),
        secondaryContainer = lerp(bg, accentColor, 0.22f),
        onSecondaryContainer = onBg,
        tertiary = Color(palette.darkPrimary),
        onTertiary = contrastingOnColor(Color(palette.darkPrimary)),
        tertiaryContainer = primaryContainer,
        onTertiaryContainer = onBg,
        background = bg,
        onBackground = onBg,
        surface = surface,
        onSurface = onBg,
        surfaceVariant = surfaceVar,
        onSurfaceVariant = CreamMuted,
        surfaceContainerLowest = bg,
        surfaceContainerLow = if (amoled) Color(0xFF0A0A0C) else lerp(bg, surfaceVar, 0.35f),
        surfaceContainer = if (amoled) Color(0xFF101012) else lerp(bg, surfaceVar, 0.55f),
        surfaceContainerHigh = if (amoled) Color(0xFF161619) else lerp(bg, surfaceVar, 0.78f),
        surfaceContainerHighest = surfaceVar,
        outline = outline,
        outlineVariant = outline.copy(alpha = 0.65f)
    )
}

fun buildFolioShapes(cornerStyle: AppCornerStyle): Shapes = Shapes(
    extraSmall = RoundedCornerShape((cornerStyle.smallDp - 2).coerceAtLeast(2).dp),
    small = RoundedCornerShape(cornerStyle.smallDp.dp),
    medium = RoundedCornerShape(cornerStyle.mediumDp.dp),
    large = RoundedCornerShape(cornerStyle.largeDp.dp),
    extraLarge = RoundedCornerShape((cornerStyle.largeDp + 6).dp)
)

val FolioShapes = buildFolioShapes(AppCornerStyle.SOFT)

@Composable
fun FolioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    amoled: Boolean = false,
    palette: AppPalette = AppPalette.PARCHMENT,
    accent: AppAccent = AppAccent.TERRACOTTA,
    customAccentHex: Long? = null,
    accentAsPrimary: Boolean = false,
    useDynamicColor: Boolean = false,
    fontStyle: AppFontStyle = AppFontStyle.EDITORIAL,
    cornerStyle: AppCornerStyle = AppCornerStyle.SOFT,
    coverStyle: AppCoverStyle = AppCoverStyle.CLASSIC,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = remember(
        darkTheme, amoled, palette, accent, customAccentHex, accentAsPrimary, useDynamicColor, context
    ) {
        if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val base = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (darkTheme && amoled) {
                base.copy(
                    background = Color.Black,
                    surface = Color(0xFF060606),
                    surfaceContainerLowest = Color.Black,
                    surfaceContainerLow = Color(0xFF0A0A0C),
                    surfaceContainer = Color(0xFF101012),
                    surfaceContainerHigh = Color(0xFF161619)
                )
            } else {
                base
            }
        } else if (darkTheme) {
            buildDarkColors(palette, accent, customAccentHex, accentAsPrimary, amoled)
        } else {
            buildLightColors(palette, accent, customAccentHex, accentAsPrimary)
        }
    }
    val typography = remember(fontStyle) { buildFolioTypography(fontStyle) }
    val shapes = remember(cornerStyle) { buildFolioShapes(cornerStyle) }

    CompositionLocalProvider(
        LocalAppCoverStyle provides coverStyle,
        LocalAppCornerStyle provides cornerStyle
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
