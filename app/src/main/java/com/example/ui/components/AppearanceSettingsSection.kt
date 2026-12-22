package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppAccent
import com.example.data.model.AppCornerStyle
import com.example.data.model.AppCoverStyle
import com.example.data.model.AppFontStyle
import com.example.data.model.AppPalette
import com.example.data.model.AppThemeMode
import com.example.data.model.LibraryDensity
import com.example.data.model.ReaderPreferences
import com.example.ui.theme.appFontPairing
import com.example.ui.theme.contrastingOnColor
import com.example.ui.theme.resolveEffectiveAccentColor

private data class LookPreset(
    val id: String,
    val label: String,
    val swatchBg: Long,
    val swatchAccent: Long,
    val apply: (ReaderPreferences) -> ReaderPreferences
)

private val curatedLookPresets = listOf(
    LookPreset("cozy", "Cozy Paper", 0xFFF5ECE0, 0xFFC86D3B) {
        it.copy(
            appThemeMode = AppThemeMode.LIGHT,
            appPalette = AppPalette.SEPIA,
            appAccent = AppAccent.TERRACOTTA,
            customAccentHex = null,
            accentAsPrimary = false,
            useDynamicColor = false,
            appFontStyle = AppFontStyle.CLASSIC_SERIF,
            appCornerStyle = AppCornerStyle.SOFT,
            appCoverStyle = AppCoverStyle.SPINE
        )
    },
    LookPreset("midnight", "Midnight Ink", 0xFF000000, 0xFF82AAFF) {
        it.copy(
            appThemeMode = AppThemeMode.AMOLED,
            appPalette = AppPalette.SLATE,
            appAccent = AppAccent.COBALT,
            customAccentHex = null,
            accentAsPrimary = true,
            useDynamicColor = false,
            appFontStyle = AppFontStyle.EDITORIAL,
            appCornerStyle = AppCornerStyle.SOFT,
            appCoverStyle = AppCoverStyle.ELEVATED
        )
    },
    LookPreset("botanical", "Botanical", 0xFFF2F6F3, 0xFF2D6A4F) {
        it.copy(
            appThemeMode = AppThemeMode.LIGHT,
            appPalette = AppPalette.SAGE,
            appAccent = AppAccent.FOREST,
            customAccentHex = null,
            accentAsPrimary = true,
            useDynamicColor = false,
            appFontStyle = AppFontStyle.EDITORIAL,
            appCornerStyle = AppCornerStyle.ROUNDED,
            appCoverStyle = AppCoverStyle.FRAMED
        )
    },
    LookPreset("gallery", "Gallery", 0xFFFFFFFF, 0xFF18181B) {
        it.copy(
            appThemeMode = AppThemeMode.LIGHT,
            appPalette = AppPalette.PURE,
            appAccent = AppAccent.CRIMSON,
            customAccentHex = null,
            accentAsPrimary = false,
            useDynamicColor = false,
            appFontStyle = AppFontStyle.CLEAN_SANS,
            appCornerStyle = AppCornerStyle.SHARP,
            appCoverStyle = AppCoverStyle.ELEVATED
        )
    },
    LookPreset("dusk", "Plum Dusk", 0xFF1E171D, 0xFFD99AC5) {
        it.copy(
            appThemeMode = AppThemeMode.DARK,
            appPalette = AppPalette.DUSK,
            appAccent = AppAccent.PLUM,
            customAccentHex = null,
            accentAsPrimary = true,
            useDynamicColor = false,
            appFontStyle = AppFontStyle.ROUNDED,
            appCornerStyle = AppCornerStyle.ROUNDED,
            appCoverStyle = AppCoverStyle.SPINE
        )
    }
)

private fun hueToColorLong(hue: Float, dark: Boolean): Long {
    val sat = if (dark) 0.52f else 0.68f
    val valBright = if (dark) 0.90f else 0.68f
    val argb = android.graphics.Color.HSVToColor(floatArrayOf(hue.coerceIn(0f, 360f), sat, valBright))
    return (argb.toLong() and 0xFFFFFFFFL)
}

private fun colorLongToHue(hex: Long): Float {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(hex.toInt(), hsv)
    return hsv[0]
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearancePreviewCard(
    prefs: ReaderPreferences,
    isDark: Boolean
) {
    val corner = prefs.appCornerStyle
    val coverShape = RoundedCornerShape(
        topStart = corner.coverStartDp.dp,
        bottomStart = corner.coverStartDp.dp,
        topEnd = corner.coverEndDp.dp,
        bottomEnd = corner.coverEndDp.dp
    )
    val coverMod = Modifier
        .width(56.dp)
        .height(82.dp)
        .then(
            if (prefs.appCoverStyle == AppCoverStyle.ELEVATED) {
                Modifier.shadow(elevation = 6.dp, shape = coverShape, clip = false)
            } else Modifier
        )
        .clip(coverShape)
        .then(
            when (prefs.appCoverStyle) {
                AppCoverStyle.FRAMED -> Modifier.border(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f), coverShape)
                AppCoverStyle.CLASSIC, AppCoverStyle.SPINE -> Modifier.border(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), coverShape)
                AppCoverStyle.ELEVATED -> Modifier
            }
        )

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
            .testTag("appearance_live_preview")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LIVE PREVIEW",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "${prefs.appThemeMode.label} • ${if (prefs.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) "Dynamic" else prefs.appPalette.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = coverMod) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.35f else 0.92f),
                                        MaterialTheme.colorScheme.secondary.copy(alpha = if (isDark) 0.45f else 0.78f)
                                    )
                                )
                            )
                    ) {
                        if (prefs.appCoverStyle == AppCoverStyle.SPINE) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(9.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color.Black.copy(alpha = 0.35f),
                                                Color.White.copy(alpha = 0.14f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                        }
                        Text(
                            text = "Folio",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = if (prefs.appCoverStyle == AppCoverStyle.SPINE) 11.dp else 7.dp, bottom = 7.dp)
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "The Art of Quiet Reading",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${prefs.appFontStyle.label} • ${prefs.appCornerStyle.label} corners",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(2.dp))
                    LinearProgressIndicator(
                        progress = { 0.64f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(MaterialTheme.shapes.extraSmall)
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("64% • EPUB", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = "Resume",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearancePresetsRow(
    onApplyPreset: ((ReaderPreferences) -> ReaderPreferences) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Quick Looks", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            curatedLookPresets.forEach { preset ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                        .clickable { onApplyPreset(preset.apply) }
                        .testTag("look_preset_${preset.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(preset.swatchBg))
                                .border(3.dp, Color(preset.swatchAccent), CircleShape)
                        )
                        Text(preset.label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceColorAndThemeCard(
    prefs: ReaderPreferences,
    isDark: Boolean,
    onUpdatePrefs: ((ReaderPreferences) -> ReaderPreferences) -> Unit
) {
    val supportsDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    var showCustomHue by remember { mutableStateOf(prefs.customAccentHex != null) }
    var customHue by remember(prefs.customAccentHex) {
        mutableFloatStateOf(
            prefs.customAccentHex?.let { colorLongToHue(it) } ?: colorLongToHue(prefs.appAccent.lightHex)
        )
    }

    Surface(shape = MaterialTheme.shapes.medium, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Theme & Colors", style = MaterialTheme.typography.titleMedium)

            Text("Theme Mode", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AppThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = prefs.appThemeMode == mode,
                        onClick = {
                            onUpdatePrefs {
                                it.copy(
                                    appThemeMode = mode,
                                    appDarkTheme = when (mode) {
                                        AppThemeMode.SYSTEM -> null
                                        AppThemeMode.LIGHT -> false
                                        AppThemeMode.DARK, AppThemeMode.AMOLED -> true
                                    }
                                )
                            }
                        },
                        label = { Text(mode.label) },
                        modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}")
                    )
                }
            }

            if (supportsDynamic) {
                AppearanceToggleRow(
                    title = "Material You (Dynamic Color)",
                    subtitle = "Match app colors to your device wallpaper",
                    checked = prefs.useDynamicColor,
                    testTag = "toggle_dynamic_color_switch",
                    onCheckedChange = { v -> onUpdatePrefs { it.copy(useDynamicColor = v) } }
                )
            }

            if (!prefs.useDynamicColor || !supportsDynamic) {
                Text("Surface Palette", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppPalette.entries.forEach { palette ->
                        val selected = prefs.appPalette == palette
                        val swatchBg = Color(if (isDark) palette.darkBg else palette.lightBg)
                        val swatchPrimary = Color(if (isDark) palette.darkPrimary else palette.lightPrimary)
                        val swatchVar = Color(if (isDark) palette.darkSurfaceVariant else palette.lightSurfaceVariant)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(68.dp)
                                .clip(MaterialTheme.shapes.small)
                                .clickable { onUpdatePrefs { it.copy(appPalette = palette) } }
                                .padding(vertical = 4.dp)
                                .testTag("palette_${palette.name.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 56.dp, height = 40.dp)
                                    .clip(MaterialTheme.shapes.small)
                                    .background(swatchBg)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                                        shape = MaterialTheme.shapes.small
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .height(14.dp)
                                        .background(swatchVar)
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(swatchPrimary)
                                )
                                if (selected) {
                                    Icon(
                                        Icons.Outlined.Check,
                                        contentDescription = "${palette.label} selected",
                                        tint = contrastingOnColor(swatchBg),
                                        modifier = Modifier
                                            .align(Alignment.CenterStart)
                                            .padding(start = 6.dp)
                                            .size(16.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                palette.label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Accent Color", style = MaterialTheme.typography.labelLarge)
                    TextButton(
                        onClick = { showCustomHue = !showCustomHue },
                        modifier = Modifier.testTag("toggle_custom_accent_button")
                    ) {
                        Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (showCustomHue) "Hide Custom" else "Custom")
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppAccent.entries.forEach { accent ->
                        val selected = prefs.customAccentHex == null && prefs.appAccent == accent
                        val swatchColor = Color(if (isDark) accent.darkHex else accent.lightHex)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(64.dp)
                                .clip(MaterialTheme.shapes.small)
                                .clickable {
                                    onUpdatePrefs { it.copy(appAccent = accent, customAccentHex = null) }
                                }
                                .padding(vertical = 4.dp)
                                .testTag("accent_${accent.name.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Outlined.Check,
                                        contentDescription = "${accent.label} selected",
                                        tint = contrastingOnColor(swatchColor),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(accent.label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }

                if (showCustomHue) {
                    val previewColor = resolveEffectiveAccentColor(
                        accent = prefs.appAccent,
                        customAccentHex = hueToColorLong(customHue, isDark),
                        darkTheme = isDark
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(previewColor)
                                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                )
                                Text(
                                    text = "Custom Hue (#%06X)".format(previewColor.toArgb() and 0xFFFFFF),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (prefs.customAccentHex != null) {
                                TextButton(onClick = { onUpdatePrefs { it.copy(customAccentHex = null) } }) {
                                    Text("Reset")
                                }
                            }
                        }
                        Slider(
                            value = customHue,
                            onValueChange = { h ->
                                customHue = h
                                onUpdatePrefs { it.copy(customAccentHex = hueToColorLong(h, isDark)) }
                            },
                            valueRange = 0f..360f,
                            colors = SliderDefaults.colors(
                                thumbColor = previewColor,
                                activeTrackColor = previewColor
                            ),
                            modifier = Modifier.testTag("custom_accent_hue_slider")
                        )
                    }
                }

                AppearanceToggleRow(
                    title = "Use Accent for Buttons & Bars",
                    subtitle = "Tint primary buttons, progress bars, and highlights with your accent color",
                    checked = prefs.accentAsPrimary,
                    testTag = "toggle_accent_primary_switch",
                    onCheckedChange = { v -> onUpdatePrefs { it.copy(accentAsPrimary = v) } }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceTypographyAndStyleCard(
    prefs: ReaderPreferences,
    onUpdatePrefs: ((ReaderPreferences) -> ReaderPreferences) -> Unit
) {
    Surface(shape = MaterialTheme.shapes.medium, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Typography, Shapes & Covers", style = MaterialTheme.typography.titleMedium)

            Text("App Font Style", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppFontStyle.entries.forEach { fontStyle ->
                    val selected = prefs.appFontStyle == fontStyle
                    val (displayFamily, _) = appFontPairing(fontStyle)
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .heightIn(min = 56.dp)
                            .clip(MaterialTheme.shapes.small)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                                shape = MaterialTheme.shapes.small
                            )
                            .clickable { onUpdatePrefs { it.copy(appFontStyle = fontStyle) } }
                            .testTag("app_font_${fontStyle.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Aa",
                                fontFamily = displayFamily,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = fontStyle.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Text("Corner Style", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppCornerStyle.entries.forEach { corner ->
                    val selected = prefs.appCornerStyle == corner
                    Surface(
                        shape = RoundedCornerShape(corner.mediumDp.dp),
                        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(corner.mediumDp.dp))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(corner.mediumDp.dp)
                            )
                            .clickable { onUpdatePrefs { it.copy(appCornerStyle = corner) } }
                            .testTag("corner_style_${corner.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                            Text(corner.label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                    }
                }
            }

            Text("Book Cover Style", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppCoverStyle.entries.forEach { style ->
                    val selected = prefs.appCoverStyle == style
                    val shape = RoundedCornerShape(
                        topStart = prefs.appCornerStyle.coverStartDp.dp,
                        bottomStart = prefs.appCornerStyle.coverStartDp.dp,
                        topEnd = prefs.appCornerStyle.coverEndDp.dp,
                        bottomEnd = prefs.appCornerStyle.coverEndDp.dp
                    )
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .clip(MaterialTheme.shapes.small)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                                shape = MaterialTheme.shapes.small
                            )
                            .clickable { onUpdatePrefs { it.copy(appCoverStyle = style) } }
                            .testTag("cover_style_${style.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(28.dp)
                                    .then(
                                        if (style == AppCoverStyle.ELEVATED) Modifier.shadow(4.dp, shape) else Modifier
                                    )
                                    .clip(shape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.72f))
                                    .then(
                                        if (style == AppCoverStyle.FRAMED) Modifier.border(1.5.dp, MaterialTheme.colorScheme.secondary, shape)
                                        else Modifier
                                    )
                            ) {
                                if (style == AppCoverStyle.SPINE) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .width(4.dp)
                                            .background(Color.Black.copy(alpha = 0.35f))
                                    )
                                }
                            }
                            Text(style.label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                    }
                }
            }

            Text("Library Grid Density", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LibraryDensity.entries.forEach { density ->
                    FilterChip(
                        selected = prefs.libraryDensity == density,
                        onClick = { onUpdatePrefs { it.copy(libraryDensity = density) } },
                        label = { Text(density.label) },
                        modifier = Modifier.testTag("density_${density.name.lowercase()}")
                    )
                }
            }
        }
    }
}

@Composable
private fun AppearanceToggleRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
