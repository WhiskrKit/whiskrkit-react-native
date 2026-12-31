package com.whiskrkit

import android.content.Context
import android.content.res.AssetManager
import android.graphics.Typeface
import android.os.Build
import android.util.Log
import androidx.compose.ui.text.font.AndroidFont
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.facebook.react.common.assets.ReactFontManager

/** Finds the survey font the way React Native's `<Text>` does. */
internal object SurveyFont {
  /**
   * [name] is a file in `assets/fonts` without its extension, or a font the app
   * registered with [ReactFontManager]. `null` when the app has neither; surveys
   * then keep the system font.
   */
  fun load(name: String, assets: AssetManager): FontFamily? {
    val fonts = ReactFontManager.getInstance()
    // React Native falls back to the default font for a name it doesn't know.
    if (fonts.getTypeface(name, 400, false, assets) == Typeface.DEFAULT) {
      Log.w("WhiskrKit", "Font \"$name\" is not in the app. Surveys use the system font.")
      return null
    }
    val hasOwnBold = name in fonts.customFontFamilies ||
      assets.list("fonts").orEmpty().any { it.substringBeforeLast('.') == "${name}_bold" }
    // The weights surveys use.
    val weights = listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)
    return FontFamily(weights.map { SurveyTypeface(name, it, hasOwnBold) })
  }
}

/** One weight of a React Native font, for Compose. */
private data class SurveyTypeface(
  val name: String,
  override val weight: FontWeight,
  val hasOwnBold: Boolean,
) : AndroidFont(FontLoadingStrategy.Blocking, Loader, FontVariation.Settings()) {
  override val style = FontStyle.Normal

  private object Loader : TypefaceLoader {
    override fun loadBlocking(context: Context, font: AndroidFont): Typeface {
      font as SurveyTypeface
      val fonts = ReactFontManager.getInstance()
      val weight = font.weight.weight
      if (weight < 700 || font.hasOwnBold) {
        return fonts.getTypeface(font.name, weight, false, context.assets)
      }
      // Without a "_bold" file React Native falls back to the system font, so
      // thicken the regular one instead.
      val regular = fonts.getTypeface(font.name, 400, false, context.assets)
      return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        Typeface.create(regular, weight, false)
      } else {
        Typeface.create(regular, Typeface.BOLD)
      }
    }

    override suspend fun awaitLoad(context: Context, font: AndroidFont): Typeface =
      loadBlocking(context, font)
  }
}
