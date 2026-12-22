package com.example.data.model

enum class ReaderThemeMode(val label: String) {
    PAPER("Paper"),
    SEPIA("Sepia"),
    SLATE("Slate"),
    AMOLED("OLED"),
    CUSTOM("Custom")
}

enum class ReaderFont(val label: String) {
    LITERATA("Literata"),
    MERRIWEATHER("Merriweather"),
    LORA("Lora"),
    EB_GARAMOND("Garamond"),
    ROBOTO_SERIF("Roboto Serif"),
    ROBOTO_SLAB("Roboto Slab"),
    OPEN_SANS("Open Sans"),
    NUNITO("Nunito"),
    LEXEND("Lexend"),
    PLUS_JAKARTA_SANS("Sans"),
    JETBRAINS_MONO("Mono"),
    SYSTEM_SERIF("System Serif"),
    CUSTOM_FILE("Custom Font")
}

enum class ReaderFontWeight(val label: String, val weightValue: Int) {
    THIN("Thin", 200),
    LIGHT("Light", 300),
    REGULAR("Regular", 400),
    MEDIUM("Medium", 500),
    SEMIBOLD("SemiBold", 600)
}

enum class ReaderTextAlignment(val label: String) {
    START("Start"),
    JUSTIFY("Justify"),
    CENTER("Center"),
    END("End")
}

enum class HorizontalGestureMode(val label: String) {
    OFF("Off"),
    NORMAL("On"),
    INVERTED("On (Inverted)")
}

enum class ImageColorEffect(val label: String) {
    OFF("Off"),
    GRAYSCALE("Grayscale"),
    TEXT_COLOR("Text Color"),
    BG_COLOR("Bg Blend")
}

enum class ProgressDisplayMode(val label: String) {
    PERCENT("Percentage"),
    POSITION_COUNT("Position")
}

enum class DoubleTapAction(val label: String) {
    OFF("Off"),
    SPEAK_PARAGRAPH("Read Aloud"),
    QUICK_HIGHLIGHT("Highlight"),
    EXTERNAL_TRANSLATE("Translator")
}

enum class TapZonePreset(val label: String, val description: String) {
    CLASSIC_LR("Classic Left / Right", "Left 30% back, right 30% forward, center menu"),
    ONE_HAND_RIGHT("One-Handed Right", "Top 35% back, bottom/right 40% forward, center menu"),
    SCROLL_ONLY("Scroll Only", "Disable page-jump taps; center tap toggles menu")
}

enum class ReaderReadingMode(val label: String) {
    SCROLL("Vertical Scroll"),
    PAGED("Page-by-Page")
}

enum class PageAnimation(val label: String) {
    NONE("Instant"),
    SLIDE("Slide"),
    FADE("Fade")
}

enum class OrientationLock(val label: String) {
    SYSTEM("System"),
    FREE("Free"),
    PORTRAIT("Portrait"),
    LANDSCAPE("Landscape"),
    LOCKED_PORTRAIT("Locked Portrait"),
    LOCKED_LANDSCAPE("Locked Landscape")
}

enum class LibraryViewMode {
    GRID,
    LIST
}

enum class LibraryDensity(val label: String, val minCellDp: Int) {
    COMPACT("Compact", 116),
    COMFORTABLE("Balanced", 148),
    LARGE("Large", 184)
}

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
    AMOLED("AMOLED")
}

enum class AppPalette(
    val label: String,
    val lightBg: Long,
    val lightSurface: Long,
    val lightSurfaceVariant: Long,
    val lightPrimary: Long,
    val lightPrimaryContainer: Long,
    val lightOutline: Long,
    val darkBg: Long,
    val darkSurface: Long,
    val darkSurfaceVariant: Long,
    val darkPrimary: Long,
    val darkPrimaryContainer: Long,
    val darkOutline: Long
) {
    PARCHMENT(
        label = "Parchment",
        lightBg = 0xFFFAF7F2, lightSurface = 0xFFFBF9F5, lightSurfaceVariant = 0xFFEDE8DF,
        lightPrimary = 0xFF1E2923, lightPrimaryContainer = 0xFFDCE5DF, lightOutline = 0xFFD6CFC4,
        darkBg = 0xFF121413, darkSurface = 0xFF191C1A, darkSurfaceVariant = 0xFF242826,
        darkPrimary = 0xFFA8C4B4, darkPrimaryContainer = 0xFF283A30, darkOutline = 0xFF3A3F3C
    ),
    SEPIA(
        label = "Sepia",
        lightBg = 0xFFF5ECE0, lightSurface = 0xFFF8F1E7, lightSurfaceVariant = 0xFFE9DAC7,
        lightPrimary = 0xFF5C3A21, lightPrimaryContainer = 0xFFEBD7C5, lightOutline = 0xFFD2BFA7,
        darkBg = 0xFF18130F, darkSurface = 0xFF211A15, darkSurfaceVariant = 0xFF2E241C,
        darkPrimary = 0xFFE0B48C, darkPrimaryContainer = 0xFF47301E, darkOutline = 0xFF4A3A2E
    ),
    SLATE(
        label = "Slate",
        lightBg = 0xFFF2F5F8, lightSurface = 0xFFF7F9FB, lightSurfaceVariant = 0xFFE2E8F0,
        lightPrimary = 0xFF1E3A5F, lightPrimaryContainer = 0xFFD3E1F2, lightOutline = 0xFFC5CFD9,
        darkBg = 0xFF0F141A, darkSurface = 0xFF161C24, darkSurfaceVariant = 0xFF222B36,
        darkPrimary = 0xFF9AC0E8, darkPrimaryContainer = 0xFF22374E, darkOutline = 0xFF344150
    ),
    SAGE(
        label = "Sage",
        lightBg = 0xFFF2F6F3, lightSurface = 0xFFF6F9F6, lightSurfaceVariant = 0xFFDFEAE2,
        lightPrimary = 0xFF264C39, lightPrimaryContainer = 0xFFD0E5D9, lightOutline = 0xFFC0D1C6,
        darkBg = 0xFF0F1612, darkSurface = 0xFF161F1A, darkSurfaceVariant = 0xFF212E27,
        darkPrimary = 0xFF9AD0B2, darkPrimaryContainer = 0xFF213F2E, darkOutline = 0xFF33443A
    ),
    DUSK(
        label = "Dusk",
        lightBg = 0xFFF7F3F5, lightSurface = 0xFFFAF7F9, lightSurfaceVariant = 0xFFECE2E7,
        lightPrimary = 0xFF562E46, lightPrimaryContainer = 0xFFEAD4E1, lightOutline = 0xFFD5C3CE,
        darkBg = 0xFF161115, darkSurface = 0xFF1E171D, darkSurfaceVariant = 0xFF2C222B,
        darkPrimary = 0xFFDDA8C7, darkPrimaryContainer = 0xFF442638, darkOutline = 0xFF483645
    ),
    PURE(
        label = "Minimal",
        lightBg = 0xFFFFFFFF, lightSurface = 0xFFFAFAFA, lightSurfaceVariant = 0xFFEEEEEE,
        lightPrimary = 0xFF18181B, lightPrimaryContainer = 0xFFE4E4E7, lightOutline = 0xFFD4D4D8,
        darkBg = 0xFF111113, darkSurface = 0xFF18181B, darkSurfaceVariant = 0xFF27272A,
        darkPrimary = 0xFFE4E4E7, darkPrimaryContainer = 0xFF323236, darkOutline = 0xFF3F3F46
    )
}

enum class AppFontStyle(val label: String) {
    EDITORIAL("Editorial"),
    CLEAN_SANS("Clean Sans"),
    CLASSIC_SERIF("Classic Serif"),
    ROUNDED("Rounded"),
    ACCESSIBLE("Lexend"),
    MONO("Mono")
}

enum class AppCornerStyle(
    val label: String,
    val smallDp: Int,
    val mediumDp: Int,
    val largeDp: Int,
    val coverStartDp: Int,
    val coverEndDp: Int
) {
    SHARP("Sharp", smallDp = 4, mediumDp = 6, largeDp = 10, coverStartDp = 2, coverEndDp = 3),
    SOFT("Soft", smallDp = 10, mediumDp = 14, largeDp = 20, coverStartDp = 4, coverEndDp = 10),
    ROUNDED("Rounded", smallDp = 14, mediumDp = 20, largeDp = 28, coverStartDp = 8, coverEndDp = 16)
}

enum class AppCoverStyle(val label: String) {
    CLASSIC("Classic"),
    ELEVATED("Shadow"),
    FRAMED("Framed"),
    SPINE("Book Spine")
}

enum class AppAccent(val label: String, val lightHex: Long, val darkHex: Long) {
    TERRACOTTA("Terracotta", 0xFFC86D3B, 0xFFE89B71),
    FOREST("Forest", 0xFF2D6A4F, 0xFF74C69D),
    COBALT("Cobalt", 0xFF2B59C3, 0xFF82AAFF),
    PLUM("Plum", 0xFF7B3E65, 0xFFD99AC5),
    AMBER("Amber", 0xFFB4690E, 0xFFF2B866),
    CRIMSON("Crimson", 0xFFB23A48, 0xFFF28B96),
    TEAL("Teal", 0xFF1F7A7A, 0xFF6DD3CE),
    GOLD("Olive", 0xFF6B7028, 0xFFC8CF72)
}

enum class LibrarySortOrder(val label: String) {
    LAST_OPENED("Recently Read"),
    ADDED_DESC("Recently Added"),
    TITLE_ASC("Title A–Z"),
    AUTHOR_ASC("Author A–Z"),
    PROGRESS_DESC("Progress")
}

data class ReaderColorPreset(
    val id: String,
    val name: String,
    val bgHex: Long,
    val inkHex: Long
)

fun defaultReaderColorPresets(): List<ReaderColorPreset> = listOf(
    ReaderColorPreset("paper", "Warm Paper", 0xFFF9F4E8, 0xFF231F1B),
    ReaderColorPreset("sepia", "Sepia", 0xFFF2E6D0, 0xFF423121),
    ReaderColorPreset("sage", "Sage Mist", 0xFFE6EFE8, 0xFF1A2920),
    ReaderColorPreset("slate", "Slate Dark", 0xFF1D2228, 0xFFDFE5EE),
    ReaderColorPreset("amoled", "AMOLED", 0xFF000000, 0xFFD4D0C8)
)

data class ReaderPreferences(
    val themeMode: ReaderThemeMode = ReaderThemeMode.PAPER,
    val customBgHex: Long = 0xFFF9F4E8,
    val customInkHex: Long = 0xFF231F1B,
    val activeColorPresetId: String = "paper",
    val colorPresets: List<ReaderColorPreset> = defaultReaderColorPresets(),
    val quickColorPresetSwipe: Boolean = true,
    val readerFont: ReaderFont = ReaderFont.LITERATA,
    val readerFontWeight: ReaderFontWeight = ReaderFontWeight.REGULAR,
    val italicText: Boolean = false,
    val customFontPath: String? = null,
    val customFontName: String? = null,
    val fontSizeSp: Float = 18f,
    val lineHeightMultiplier: Float = 1.55f,
    val letterSpacingEm: Float = 0f,
    val paragraphSpacingDp: Float = 12f,
    val firstLineIndentDp: Float = 0f,
    val horizontalMarginDp: Float = 22f,
    val verticalPaddingDp: Float = 16f,
    val cutoutMargin: Boolean = true,
    val bottomBarMarginDp: Float = 0f,
    val maxColumnWidthDp: Float = 720f,
    val textAlignment: ReaderTextAlignment = ReaderTextAlignment.START,
    val chapterTitleAlignment: ReaderTextAlignment = ReaderTextAlignment.START,
    val autoHyphenation: Boolean = true,
    // Speed reading & focus helpers
    val bionicReading: Boolean = false,
    val perceptionExpander: Boolean = false,
    // Image styling
    val showImages: Boolean = true,
    val showImageCaptions: Boolean = true,
    val imageColorEffect: ImageColorEffect = ImageColorEffect.OFF,
    val imageCornerRadiusDp: Float = 8f,
    val imageAlignment: ReaderTextAlignment = ReaderTextAlignment.CENTER,
    val imageWidthPercent: Float = 1.0f,
    // Eye comfort & screen
    val warmthTint: Float = 0f,
    val tapZonePreset: TapZonePreset = TapZonePreset.CLASSIC_LR,
    val readingMode: ReaderReadingMode = ReaderReadingMode.SCROLL,
    val horizontalGestureMode: HorizontalGestureMode = HorizontalGestureMode.NORMAL,
    val volumeKeyPaging: Boolean = true,
    val swipeBrightness: Boolean = true,
    val customBrightnessEnabled: Boolean = false,
    val screenBrightness: Float = 0.5f,
    val fullscreenMode: Boolean = false,
    val hideBarsOnFastScroll: Boolean = true,
    val keepScreenAwake: Boolean = true,
    val pageAnimation: PageAnimation = PageAnimation.SLIDE,
    val orientationLock: OrientationLock = OrientationLock.SYSTEM,
    val progressDisplayMode: ProgressDisplayMode = ProgressDisplayMode.PERCENT,
    val doubleTapAction: DoubleTapAction = DoubleTapAction.OFF,
    // Toggleable modular features
    val showStats: Boolean = true,
    val showContinueReading: Boolean = true,
    val showProgressBars: Boolean = true,
    val showFormatBadges: Boolean = true,
    val showGridTitles: Boolean = true,
    val showReaderFooter: Boolean = true,
    val showClockInReader: Boolean = false,
    val showEtaInReader: Boolean = true,
    val enableHighlights: Boolean = true,
    val enableTts: Boolean = true,
    // Library & app appearance
    val appDarkTheme: Boolean? = null,
    val appThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val appPalette: AppPalette = AppPalette.PARCHMENT,
    val appAccent: AppAccent = AppAccent.TERRACOTTA,
    val customAccentHex: Long? = null,
    val accentAsPrimary: Boolean = false,
    val useDynamicColor: Boolean = false,
    val appFontStyle: AppFontStyle = AppFontStyle.EDITORIAL,
    val appCornerStyle: AppCornerStyle = AppCornerStyle.SOFT,
    val appCoverStyle: AppCoverStyle = AppCoverStyle.CLASSIC,
    val libraryDensity: LibraryDensity = LibraryDensity.COMFORTABLE,
    val groupSeriesInLibrary: Boolean = true,
    val autoScanWatchedFolders: Boolean = true,
    val twoPageSpreadInLandscape: Boolean = true,
    val eInkMode: Boolean = false,
    val comicRtl: Boolean = false,
    val comicDoubleSpread: Boolean = false,
    val pdfMarginCrop: Boolean = false,
    val pdfDarkInvert: Boolean = false,
    val ttsRate: Float = 1.0f,
    val ttsPitch: Float = 1.0f,
    val ttsLanguageTag: String = "",
    val ttsVoiceName: String = "",
    val libraryViewMode: LibraryViewMode = LibraryViewMode.GRID,
    val librarySortOrder: LibrarySortOrder = LibrarySortOrder.LAST_OPENED
) {
    val textJustified: Boolean get() = textAlignment == ReaderTextAlignment.JUSTIFY

    fun resolvedIsDark(systemDark: Boolean): Boolean = when (appThemeMode) {
        AppThemeMode.SYSTEM -> appDarkTheme ?: systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK, AppThemeMode.AMOLED -> true
    }
}
