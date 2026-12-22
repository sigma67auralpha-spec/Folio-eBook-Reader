package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.os.Build
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.FontDownload
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.model.OrientationLock
import com.example.data.model.PageAnimation
import com.example.data.model.ReaderPreferences
import com.example.data.model.TapZonePreset
import com.example.data.model.WatchedFolderEntity
import com.example.ui.components.AppearanceColorAndThemeCard
import com.example.ui.components.AppearancePresetsRow
import com.example.ui.components.AppearancePreviewCard
import com.example.ui.components.AppearanceTypographyAndStyleCard
import com.example.ui.viewmodel.LibraryUiState

private enum class SettingsSection(val title: String) {
    APPEARANCE("Appearance & Library"),
    READER("Reader Display & Tools"),
    CONTROLS("Controls & Gestures"),
    FOLDERS("Folders & Sync"),
    DATA("Backup & Data")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: LibraryUiState,
    onUpdatePrefs: ((ReaderPreferences) -> ReaderPreferences) -> Unit,
    onImportCustomFont: () -> Unit,
    onLinkFolder: () -> Unit,
    onRescanFolder: (WatchedFolderEntity) -> Unit,
    onRemoveFolder: (WatchedFolderEntity) -> Unit,
    onExportBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onResetStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = state.preferences
    val isDark = prefs.resolvedIsDark(isSystemInDarkTheme())
    var activeSectionName by rememberSaveable { mutableStateOf<String?>(null) }
    val activeSection = activeSectionName?.let { name ->
        SettingsSection.entries.firstOrNull { it.name == name }
    }
    var showResetStatsConfirm by remember { mutableStateOf(false) }
    var showResetPrefsConfirm by remember { mutableStateOf(false) }

    if (activeSection != null) {
        BackHandler { activeSectionName = null }
        Column(modifier = modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { activeSectionName = null },
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back to Settings")
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = activeSection.title,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (activeSection) {
                    SettingsSection.APPEARANCE -> {
                        item {
                            AppearancePreviewCard(prefs = prefs, isDark = isDark)
                        }

                        item {
                            AppearancePresetsRow(onApplyPreset = onUpdatePrefs)
                        }

                        item {
                            AppearanceColorAndThemeCard(
                                prefs = prefs,
                                isDark = isDark,
                                onUpdatePrefs = onUpdatePrefs
                            )
                        }

                        item {
                            AppearanceTypographyAndStyleCard(
                                prefs = prefs,
                                onUpdatePrefs = onUpdatePrefs
                            )
                        }

                        item {
                            SettingsCard("Library Cards & Tabs") {
                                FeatureToggleRow(
                                    title = "Show Titles in Grid",
                                    subtitle = "Turn off for a minimalist cover-only bookshelf grid",
                                    checked = prefs.showGridTitles,
                                    testTag = "toggle_grid_titles_switch",
                                    onCheckedChange = { v -> onUpdatePrefs { it.copy(showGridTitles = v) } }
                                )
                                FeatureToggleRow(
                                    title = "Series Stacks in Library",
                                    subtitle = "Group multi-book series into a single stack sorted by book number",
                                    checked = prefs.groupSeriesInLibrary,
                                    testTag = "toggle_series_stacks_switch",
                                    onCheckedChange = { v -> onUpdatePrefs { it.copy(groupSeriesInLibrary = v) } }
                                )
                                FeatureToggleRow(
                                    title = "Continue Reading Card",
                                    subtitle = "Show the featured resume banner at the top of Library",
                                    checked = prefs.showContinueReading,
                                    testTag = "toggle_continue_reading_switch",
                                    onCheckedChange = { v -> onUpdatePrefs { it.copy(showContinueReading = v) } }
                                )
                                FeatureToggleRow(
                                    title = "Reading Progress Bars",
                                    subtitle = "Display progress bars on covers and the reader bottom edge",
                                    checked = prefs.showProgressBars,
                                    testTag = "toggle_progress_bars_switch",
                                    onCheckedChange = { v -> onUpdatePrefs { it.copy(showProgressBars = v) } }
                                )
                                FeatureToggleRow(
                                    title = "Format Badges on Covers",
                                    subtitle = "Show EPUB / PDF / CBZ pills on library book covers",
                                    checked = prefs.showFormatBadges,
                                    testTag = "toggle_format_badges_switch",
                                    onCheckedChange = { v -> onUpdatePrefs { it.copy(showFormatBadges = v) } }
                                )
                                FeatureToggleRow(
                                    title = "Reading Journal Tab",
                                    subtitle = "Show the Stats tab with daily streaks and time read",
                                    checked = prefs.showStats,
                                    testTag = "toggle_show_stats_switch",
                                    onCheckedChange = { v -> onUpdatePrefs { it.copy(showStats = v) } }
                                )
                            }
                        }
                    }

                    SettingsSection.READER -> {
                        item {
                            SettingsCard("Custom Font") {
                                Text(
                                    "Import your own .ttf or .otf font file to use inside any reflowable book.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = onImportCustomFont,
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("import_font_button")
                                ) {
                                    Icon(Icons.Outlined.FontDownload, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        if (prefs.customFontName != null) "Custom Font: ${prefs.customFontName} (Replace)"
                                        else "Import Custom .ttf / .otf Font"
                                    )
                                }
                            }
                        }

                        item {
                            SettingsCard("Footer Info") {
                                FeatureToggleRow(
                                    title = "Reader Chapter Footer",
                                    subtitle = "Show chapter title and page position while reading",
                                    checked = prefs.showReaderFooter,
                                    testTag = "toggle_reader_footer_switch",
                                    onCheckedChange = { v -> onUpdatePrefs { it.copy(showReaderFooter = v) } }
                                )
                                FeatureToggleRow(
                                    title = "Chapter Reading Time (ETA)",
                                    subtitle = "Estimate minutes left in the current chapter",
                                    checked = prefs.showEtaInReader,
                                    testTag = "toggle_reader_eta_switch",
                                    onCheckedChange = { v -> onUpdatePrefs { it.copy(showEtaInReader = v) } }
                                )
                                FeatureToggleRow(
                                    title = "Clock in Reader Footer",
                                    subtitle = "Display the current time while reading",
                                    checked = prefs.showClockInReader,
                                    testTag = "toggle_reader_clock_switch",
                                    onCheckedChange = { v -> onUpdatePrefs { it.copy(showClockInReader = v) } }
                                )
                            }
                        }

                        item {
                            SettingsCard("Reading Tools & Display") {
                                FeatureToggleRow(
                                    title = "Highlights & Margin Notes",
                                    subtitle = "Long-press paragraphs to select text, highlight, or add notes",
                                    checked = prefs.enableHighlights,
                                    testTag = "toggle_highlights_switch",
                                    onCheckedChange = { v -> onUpdatePrefs { it.copy(enableHighlights = v) } }
                                )
                                FeatureToggleRow(
                                    title = "Offline Text-to-Speech",
                                    subtitle = "Show Read Aloud controls in the reader toolbar",
                                    checked = prefs.enableTts,
                                    testTag = "toggle_tts_switch",
                                    onCheckedChange = { v -> onUpdatePrefs { it.copy(enableTts = v) } }
                                )
                                FeatureToggleRow(
                                    title = "Keep Screen Awake",
                                    subtitle = "Prevent screen sleep while a book is open",
                                    checked = prefs.keepScreenAwake,
                                    testTag = "toggle_keep_awake_switch",
                                    onCheckedChange = { v -> onUpdatePrefs { it.copy(keepScreenAwake = v) } }
                                )
                                FeatureToggleRow(
                                    title = "Two-Page Spread (Landscape)",
                                    subtitle = "Show two pages side-by-side on wide screens in Page-by-Page mode",
                                    checked = prefs.twoPageSpreadInLandscape,
                                    testTag = "toggle_two_page_spread_switch",
                                    onCheckedChange = { v -> onUpdatePrefs { it.copy(twoPageSpreadInLandscape = v) } }
                                )
                                FeatureToggleRow(
                                    title = "E-Ink Optimization Mode",
                                    subtitle = "Disable animations and force crisp high-contrast ink",
                                    checked = prefs.eInkMode,
                                    testTag = "toggle_eink_mode_switch",
                                    onCheckedChange = { v -> onUpdatePrefs { it.copy(eInkMode = v) } }
                                )
                            }
                        }
                    }

                    SettingsSection.CONTROLS -> {
                        item {
                            SettingsCard("Tap Zones") {
                                TapZonePreset.entries.forEach { preset ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clickable { onUpdatePrefs { it.copy(tapZonePreset = preset) } }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = prefs.tapZonePreset == preset,
                                            onClick = { onUpdatePrefs { it.copy(tapZonePreset = preset) } }
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Column {
                                            Text(preset.label, style = MaterialTheme.typography.bodyMedium)
                                            Text(
                                                preset.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            SettingsCard("Motion & Orientation") {
                                Text("Page Transition", style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PageAnimation.entries.forEach { anim ->
                                        FilterChip(
                                            selected = prefs.pageAnimation == anim,
                                            onClick = { onUpdatePrefs { it.copy(pageAnimation = anim) } },
                                            label = { Text(anim.label) }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text("Reader Orientation Lock", style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.height(6.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OrientationLock.entries.forEach { lock ->
                                        FilterChip(
                                            selected = prefs.orientationLock == lock,
                                            onClick = { onUpdatePrefs { it.copy(orientationLock = lock) } },
                                            label = { Text(lock.label) },
                                            modifier = Modifier.testTag("settings_orientation_${lock.name.lowercase()}")
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            SettingsCard("Hardware & Edge Gestures") {
                                FeatureToggleRow(
                                    title = "Volume-Key Page Turn",
                                    subtitle = "Use volume buttons to turn pages or chapters",
                                    checked = prefs.volumeKeyPaging,
                                    testTag = "toggle_volume_paging_switch",
                                    onCheckedChange = { v -> onUpdatePrefs { it.copy(volumeKeyPaging = v) } }
                                )
                                FeatureToggleRow(
                                    title = "Left-Edge Brightness Swipe",
                                    subtitle = "Slide up or down on the left edge while reading",
                                    checked = prefs.swipeBrightness,
                                    testTag = "toggle_swipe_brightness_switch",
                                    onCheckedChange = { v -> onUpdatePrefs { it.copy(swipeBrightness = v) } }
                                )
                            }
                        }
                    }

                    SettingsSection.FOLDERS -> {
                        item {
                            SettingsCard("Automatic Import") {
                                FeatureToggleRow(
                                    title = "Auto-Scan Folders on Startup",
                                    subtitle = "Check linked folders for newly added books when Folio opens",
                                    checked = prefs.autoScanWatchedFolders,
                                    testTag = "toggle_auto_scan_folders_switch",
                                    onCheckedChange = { v -> onUpdatePrefs { it.copy(autoScanWatchedFolders = v) } }
                                )
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = onLinkFolder,
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Outlined.CreateNewFolder, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Link Local Folder")
                                }
                            }
                        }

                        item {
                            SettingsCard("Linked Folders (${state.watchedFolders.size})") {
                                if (state.watchedFolders.isEmpty()) {
                                    Text(
                                        "No folders linked yet. Link a folder on your device (such as Downloads, Books, or a Syncthing folder) to keep your library in sync automatically.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    state.watchedFolders.forEachIndexed { idx, folder ->
                                        if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                folder.displayName,
                                                style = MaterialTheme.typography.bodyMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(onClick = { onRescanFolder(folder) }) {
                                                Icon(Icons.Outlined.Refresh, contentDescription = "Rescan ${folder.displayName}")
                                            }
                                            IconButton(onClick = { onRemoveFolder(folder) }) {
                                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Unlink ${folder.displayName}")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SettingsSection.DATA -> {
                        item {
                            SettingsCard("Portable Backup & Restore") {
                                Text(
                                    "Save your library index, shelves, reading progress, covers, and highlights to a single local .zip file.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = onExportBackup,
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("export_backup_button")
                                    ) {
                                        Icon(Icons.Outlined.Backup, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Export ZIP")
                                    }
                                    OutlinedButton(
                                        onClick = onRestoreBackup,
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("restore_backup_button")
                                    ) {
                                        Icon(Icons.Outlined.Restore, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Restore ZIP")
                                    }
                                }
                            }
                        }

                        item {
                            SettingsCard("Reset") {
                                OutlinedButton(
                                    onClick = { showResetStatsConfirm = true },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("reset_stats_button")
                                ) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Reset Reading Time & Streak Stats")
                                }
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { showResetPrefsConfirm = true },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("reset_preferences_button")
                                ) {
                                    Icon(Icons.Outlined.RestartAlt, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Reset Preferences to Defaults")
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Clean Settings Hub
        val paletteSummary = if (prefs.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            "Dynamic"
        } else {
            prefs.appPalette.label
        }
        val appearanceSummary = "${prefs.appThemeMode.label} • $paletteSummary • ${prefs.appFontStyle.label}"
        val readerSummary = buildList {
            if (prefs.customFontName != null) add(prefs.customFontName)
            if (prefs.eInkMode) add("E-Ink")
            if (prefs.enableTts) add("TTS")
            if (prefs.enableHighlights) add("Notes")
        }.ifEmpty { listOf("Footer, highlights, fonts & display") }.joinToString(" • ")
        val controlsSummary = "${prefs.tapZonePreset.label} • ${prefs.pageAnimation.label}"
        val foldersSummary = if (state.watchedFolders.isEmpty()) {
            "No linked folders"
        } else {
            "${state.watchedFolders.size} linked • Auto-scan ${if (prefs.autoScanWatchedFolders) "on" else "off"}"
        }

        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Settings", style = MaterialTheme.typography.headlineLarge)
            }

            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Private & Offline by Design", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Zero permissions, no accounts, all books and stats stay on this device.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                SettingsHubRow(
                    icon = Icons.Outlined.Palette,
                    title = SettingsSection.APPEARANCE.title,
                    subtitle = appearanceSummary,
                    testTag = "settings_section_appearance",
                    onClick = { activeSectionName = SettingsSection.APPEARANCE.name }
                )
            }
            item {
                SettingsHubRow(
                    icon = Icons.AutoMirrored.Outlined.MenuBook,
                    title = SettingsSection.READER.title,
                    subtitle = readerSummary,
                    testTag = "settings_section_reader",
                    onClick = { activeSectionName = SettingsSection.READER.name }
                )
            }
            item {
                SettingsHubRow(
                    icon = Icons.Outlined.TouchApp,
                    title = SettingsSection.CONTROLS.title,
                    subtitle = controlsSummary,
                    testTag = "settings_section_controls",
                    onClick = { activeSectionName = SettingsSection.CONTROLS.name }
                )
            }
            item {
                SettingsHubRow(
                    icon = Icons.Outlined.FolderCopy,
                    title = SettingsSection.FOLDERS.title,
                    subtitle = foldersSummary,
                    testTag = "settings_section_folders",
                    onClick = { activeSectionName = SettingsSection.FOLDERS.name }
                )
            }
            item {
                SettingsHubRow(
                    icon = Icons.Outlined.Backup,
                    title = SettingsSection.DATA.title,
                    subtitle = "Export/restore ZIP backup or reset stats",
                    testTag = "settings_section_data",
                    onClick = { activeSectionName = SettingsSection.DATA.name }
                )
            }

            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Folio v${BuildConfig.VERSION_NAME} • 100% Offline",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showResetStatsConfirm) {
        AlertDialog(
            onDismissRequest = { showResetStatsConfirm = false },
            title = { Text("Reset Reading Stats?") },
            text = {
                Text("This clears your reading time, daily sessions, and streak heatmap. Your books, progress, shelves, and highlights stay untouched.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetStatsConfirm = false
                        onResetStats()
                    }
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetStatsConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showResetPrefsConfirm) {
        AlertDialog(
            onDismissRequest = { showResetPrefsConfirm = false },
            title = { Text("Reset Preferences?") },
            text = {
                Text("This restores appearance, reader display, and gesture toggles back to their defaults. Your books, shelves, notes, and custom font stay untouched.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetPrefsConfirm = false
                        onUpdatePrefs { current ->
                            ReaderPreferences(
                                customFontPath = current.customFontPath,
                                customFontName = current.customFontName
                            )
                        }
                    }
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetPrefsConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsHubRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FeatureToggleRow(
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
            .padding(vertical = 4.dp),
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

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}
