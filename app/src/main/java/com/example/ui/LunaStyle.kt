package com.example.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.View

data class LunaPalette(
  val background: Int,
  val surface: Int,
  val surfaceLow: Int,
  val surfaceContainer: Int,
  val surfaceHigh: Int,
  val outline: Int,
  val primary: Int,
  val onPrimary: Int,
  val primaryContainer: Int,
  val onPrimaryContainer: Int,
  val starlight: Int,
  val restMint: Int,
  val onMint: Int,
  val rose: Int,
  val textPrimary: Int,
  val textSecondary: Int,
  val gridLine: Int,
)

object LunaPalettes {
  val Night =
    LunaPalette(
      background = Color.parseColor("#070B16"),
      surface = Color.parseColor("#0D1426"),
      surfaceLow = Color.parseColor("#121B32"),
      surfaceContainer = Color.parseColor("#192440"),
      surfaceHigh = Color.parseColor("#223052"),
      outline = Color.parseColor("#33446E"),
      primary = Color.parseColor("#93A8FF"),
      onPrimary = Color.parseColor("#0B153D"),
      primaryContainer = Color.parseColor("#1E2D63"),
      onPrimaryContainer = Color.parseColor("#DCE3FF"),
      starlight = Color.parseColor("#F6C56B"),
      restMint = Color.parseColor("#6EE7B7"),
      onMint = Color.parseColor("#022C22"),
      rose = Color.parseColor("#FB7185"),
      textPrimary = Color.parseColor("#EEF2FF"),
      textSecondary = Color.parseColor("#9CA8C9"),
      gridLine = Color.parseColor("#233052"),
    )

  val Dawn =
    LunaPalette(
      background = Color.parseColor("#F5F7FC"),
      surface = Color.parseColor("#FFFFFF"),
      surfaceLow = Color.parseColor("#EDF1FA"),
      surfaceContainer = Color.parseColor("#E3E9F6"),
      surfaceHigh = Color.parseColor("#D7E0F2"),
      outline = Color.parseColor("#94A3B8"),
      primary = Color.parseColor("#4338CA"),
      onPrimary = Color.parseColor("#FFFFFF"),
      primaryContainer = Color.parseColor("#E0E7FF"),
      onPrimaryContainer = Color.parseColor("#1E1B4B"),
      starlight = Color.parseColor("#B45309"),
      restMint = Color.parseColor("#0F766E"),
      onMint = Color.parseColor("#FFFFFF"),
      rose = Color.parseColor("#BE123C"),
      textPrimary = Color.parseColor("#0F172A"),
      textSecondary = Color.parseColor("#475569"),
      gridLine = Color.parseColor("#D5DDF0"),
    )
}

class LunaTypefaces(context: Context) {
  val display: Typeface = loadAssetFont(context, "fonts/space_grotesk.ttf", Typeface.SANS_SERIF)
  val body: Typeface = loadAssetFont(context, "fonts/inter.ttf", Typeface.SANS_SERIF)
  val mono: Typeface = loadAssetFont(context, "fonts/jetbrains_mono.ttf", Typeface.MONOSPACE)

  private fun loadAssetFont(context: Context, path: String, fallback: Typeface): Typeface {
    return try {
      Typeface.createFromAsset(context.assets, path)
    } catch (_: Exception) {
      fallback
    }
  }
}

fun View.dp(value: Float): Float = value * resources.displayMetrics.density

fun View.dpInt(value: Float): Int = (value * resources.displayMetrics.density).toInt()

fun Context.dpPx(value: Float): Float = value * resources.displayMetrics.density

fun roundedDrawable(
  context: Context,
  fillColor: Int,
  cornerDp: Float,
  strokeColor: Int? = null,
  strokeDp: Float = 1f,
): GradientDrawable {
  return GradientDrawable().apply {
    shape = GradientDrawable.RECTANGLE
    cornerRadius = context.dpPx(cornerDp)
    setColor(fillColor)
    if (strokeColor != null) {
      setStroke(context.dpPx(strokeDp).toInt().coerceAtLeast(1), strokeColor)
    }
  }
}

fun circleDrawable(fillColor: Int): GradientDrawable {
  return GradientDrawable().apply {
    shape = GradientDrawable.OVAL
    setColor(fillColor)
  }
}
