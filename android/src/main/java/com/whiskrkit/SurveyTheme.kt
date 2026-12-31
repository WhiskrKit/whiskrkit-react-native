package com.whiskrkit

import android.content.res.Configuration
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import eu.whiskrkit.theme.WhiskrKitTheme
import eu.whiskrkit.ui.WhiskrKitHost

/** The survey colors for one mode. */
internal data class SurveyColors(
  val accent: Color,
  val onAccent: Color,
  val sheetBackground: Color,
  val toastBackground: Color,
  val text: Color,
  val secondaryText: Color,
  val selection: Color,
  val selectionBackground: Color,
) {
  /** These colors, with the custom ones in [map] (0xAARRGGBB numbers) on top. */
  fun with(map: Map<*, *>?): SurveyColors {
    fun custom(role: String): Color? = (map?.get(role) as? Number)?.let { Color(it.toLong().toInt()) }
    val background = custom("background")
    return SurveyColors(
      accent = custom("accent") ?: accent,
      onAccent = custom("onAccent") ?: onAccent,
      sheetBackground = background ?: sheetBackground,
      toastBackground = background ?: toastBackground,
      text = custom("text") ?: text,
      secondaryText = custom("secondaryText") ?: secondaryText,
      selection = custom("selection") ?: selection,
      selectionBackground = custom("selectionBackground") ?: selectionBackground,
    )
  }

  companion object {
    // Neutral defaults that look like the iOS SDK's `systemStyle`. The option
    // background is a step darker than on iOS: score buttons have no border here.
    val LightDefaults = SurveyColors(
      accent = Color.Black,
      onAccent = Color.White,
      sheetBackground = Color.White,
      toastBackground = Color(0xFFF2F2F7),
      text = Color.Black,
      secondaryText = Color(0xFF636366),
      selection = Color.Black,
      selectionBackground = Color(0xFFE5E5EA),
    )
    val DarkDefaults = SurveyColors(
      accent = Color.White,
      onAccent = Color.Black,
      sheetBackground = Color(0xFF1C1C1E),
      toastBackground = Color(0xFF1C1C1E),
      text = Color.White,
      secondaryText = Color(0xFFAEAEB2),
      selection = Color.White,
      selectionBackground = Color(0xFF3A3A3C),
    )
  }
}

/** The look of surveys. A `null` radius is the SDK's default. */
internal data class SurveyTheme(
  val light: SurveyColors = SurveyColors.LightDefaults,
  val dark: SurveyColors = SurveyColors.DarkDefaults,
  val buttonCornerRadius: Float? = null,
  val toastCornerRadius: Float? = null,
  /** The font of all survey text; `null` is the system font. */
  val fontFamily: FontFamily? = null,
) {
  companion object {
    /**
     * Shared by every host, like the native SDK itself, so it survives activity
     * recreation. Hosts recompose when it changes. Set it on the main thread.
     */
    var current by mutableStateOf(SurveyTheme())

    /** Reads the map sent by `setTheme`; what it leaves out keeps its default. */
    fun fromMap(map: Map<*, *>, fontFamily: FontFamily? = null): SurveyTheme = SurveyTheme(
      light = SurveyColors.LightDefaults.with(map["light"] as? Map<*, *>),
      dark = SurveyColors.DarkDefaults.with(map["dark"] as? Map<*, *>),
      buttonCornerRadius = (map["buttonCornerRadius"] as? Number)?.toFloat(),
      toastCornerRadius = (map["toastCornerRadius"] as? Number)?.toFloat(),
      fontFamily = fontFamily,
    )
  }
}

/**
 * `WhiskrKitHost` with the current [SurveyTheme], in the system's light or dark
 * mode. The [MaterialTheme] around it sets the font, and colors the parts that
 * `WhiskrKitTheme` does not cover, such as text fields, borders and errors.
 */
@Composable
internal fun ThemedWhiskrKitHost() {
  val theme = SurveyTheme.current
  val nightMode = LocalConfiguration.current.uiMode and Configuration.UI_MODE_NIGHT_MASK
  val isDark = nightMode == Configuration.UI_MODE_NIGHT_YES
  val colors = if (isDark) theme.dark else theme.light

  MaterialTheme(
    colorScheme = colors.toColorScheme(),
    typography = MaterialTheme.typography.withFontFamily(theme.fontFamily),
  ) {
    WhiskrKitHost(theme = theme.toWhiskrKitTheme(colors)) { }
  }
}

private fun Typography.withFontFamily(family: FontFamily?): Typography = if (family == null) {
  this
} else {
  copy(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family),
  )
}

private fun SurveyColors.toColorScheme(): ColorScheme {
  // Follow the background rather than the mode, so errors and borders stay
  // visible on a custom background that is dark in light mode, or the reverse.
  val isDark = sheetBackground.luminance() < 0.179f
  val base = if (isDark) darkColorScheme() else lightColorScheme()
  return base.copy(
    primary = accent,
    // Buttons get onAccent from WhiskrKitTheme; this is the check mark on a selected option.
    onPrimary = if (selection.luminance() > 0.179f) Color.Black else Color.White,
    background = sheetBackground,
    onBackground = text,
    surface = sheetBackground,
    onSurface = text,
    onSurfaceVariant = secondaryText,
    surfaceTint = sheetBackground,
    surfaceContainerLow = sheetBackground,
    surfaceContainer = sheetBackground,
    surfaceContainerHigh = toastBackground,
    surfaceContainerHighest = toastBackground,
    outline = Color(0xFF8E8E93),
    outlineVariant = if (isDark) Color(0xFF545458) else Color(0xFFC6C6C8),
  )
}

private fun SurveyTheme.toWhiskrKitTheme(colors: SurveyColors): WhiskrKitTheme {
  val text = WhiskrKitTheme.TextTheme(color = colors.text)
  val secondaryText = WhiskrKitTheme.TextTheme(color = colors.secondaryText)
  val overlay = WhiskrKitTheme.OverlayTheme(backgroundColor = colors.sheetBackground)
  val buttonRadius = (buttonCornerRadius ?: 12f).dp

  return WhiskrKitTheme(
    container = WhiskrKitTheme.ContainerTheme(
      sheet = overlay,
      fullScreen = overlay,
      banner = WhiskrKitTheme.BannerTheme(
        cornerRadius = (toastCornerRadius ?: 12f).dp,
        backgroundColor = colors.toastBackground,
      ),
    ),
    selection = WhiskrKitTheme.SelectionTheme(
      tintColor = colors.selection,
      backgroundColor = colors.selectionBackground,
    ),
    button = WhiskrKitTheme.ButtonTheme(
      primary = WhiskrKitTheme.ButtonAppearance.Variant(
        WhiskrKitTheme.ButtonVariant(
          backgroundColor = colors.accent,
          textColor = colors.onAccent,
          cornerRadius = buttonRadius,
        ),
      ),
      secondary = WhiskrKitTheme.ButtonAppearance.Variant(
        WhiskrKitTheme.ButtonVariant(
          backgroundColor = Color.Transparent,
          textColor = colors.text,
          cornerRadius = buttonRadius,
        ),
      ),
    ),
    title = text,
    subtitle = secondaryText,
    headline = text,
    subheadline = secondaryText,
    body = text,
  )
}
