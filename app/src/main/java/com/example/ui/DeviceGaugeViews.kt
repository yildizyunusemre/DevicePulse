package com.example.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View

class ArcGaugeView @JvmOverloads constructor(
  context: Context,
  attrs: AttributeSet? = null,
) : View(context, attrs) {

  private var progressFraction: Float = 0f
  private var centerText: String = "0%"
  private var captionText: String = ""
  private var trackColor: Int = LunaPalettes.Night.surfaceHigh
  private var arcColor: Int = LunaPalettes.Night.primary
  private var textColor: Int = LunaPalettes.Night.textPrimary
  private var secondaryColor: Int = LunaPalettes.Night.textSecondary

  private val arcBounds = RectF()

  private val trackPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
    }

  private val progressPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
    }

  private val valuePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      textAlign = Paint.Align.CENTER
      typeface = Typeface.DEFAULT_BOLD
    }

  private val labelPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      textAlign = Paint.Align.CENTER
    }

  fun setGaugeData(
    fraction: Float,
    centerLabel: String,
    caption: String,
    palette: LunaPalette,
    accentColor: Int,
    typefaces: LunaTypefaces,
  ) {
    progressFraction = fraction.coerceIn(0f, 1f)
    centerText = centerLabel
    captionText = caption
    trackColor = palette.surfaceHigh
    arcColor = accentColor
    textColor = palette.textPrimary
    secondaryColor = palette.textSecondary
    valuePaint.typeface = typefaces.mono
    labelPaint.typeface = typefaces.body
    contentDescription = "$caption: $centerLabel"
    invalidate()
  }

  override fun onDraw(canvas: Canvas) {
    super.onDraw(canvas)
    val w = width.toFloat()
    val h = height.toFloat()
    if (w <= 0f || h <= 0f) return

    val stroke = dp(7f)
    val diameter = (minOf(w, h * 0.78f) - stroke * 2f).coerceAtLeast(dp(36f))
    val left = (w - diameter) / 2f
    val top = dp(6f)
    arcBounds.set(left, top, left + diameter, top + diameter)

    trackPaint.color = trackColor
    trackPaint.strokeWidth = stroke
    canvas.drawArc(arcBounds, 135f, 270f, false, trackPaint)

    progressPaint.color = arcColor
    progressPaint.strokeWidth = stroke
    val sweep = 270f * progressFraction
    if (sweep > 0.5f) {
      canvas.drawArc(arcBounds, 135f, sweep, false, progressPaint)
    }

    val cx = w / 2f
    val cy = top + diameter / 2f
    valuePaint.color = textColor
    valuePaint.textSize = dp(13f)
    val vOffset = (valuePaint.descent() + valuePaint.ascent()) / 2f
    canvas.drawText(centerText, cx, cy - vOffset, valuePaint)

    labelPaint.color = secondaryColor
    labelPaint.textSize = dp(11f)
    canvas.drawText(captionText, cx, top + diameter + dp(14f), labelPaint)
  }
}
