package com.example.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.Drawable

enum class LunaIconKind {
  MOON,
  SUN,
  CHIP,
  GAUGE,
  STORE,
  CHECK,
  CLOSE,
  BATTERY,
  SENSOR,
  WAVE,
  COMPARE,
  BOLT,
  SEARCH,
  GLOBE,
  PHONE,
}

class LunaIconDrawable(
  context: Context,
  private val kind: LunaIconKind,
  private val color: Int,
  sizeDp: Float = 22f,
) : Drawable() {

  private val sizePx: Int = context.dpPx(sizeDp).toInt().coerceAtLeast(16)

  private val fillPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      this.color = this@LunaIconDrawable.color
    }

  private val strokePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
      this.color = this@LunaIconDrawable.color
    }

  override fun getIntrinsicWidth(): Int = sizePx

  override fun getIntrinsicHeight(): Int = sizePx

  override fun draw(canvas: Canvas) {
    val b = bounds
    val w = b.width().toFloat().coerceAtLeast(1f)
    val h = b.height().toFloat().coerceAtLeast(1f)
    val cx = b.left + w / 2f
    val cy = b.top + h / 2f
    val r = minOf(w, h) * 0.38f
    strokePaint.strokeWidth = (minOf(w, h) * 0.09f).coerceAtLeast(2f)

    when (kind) {
      LunaIconKind.MOON -> {
        val path = Path()
        val rectOuter = RectF(cx - r, cy - r, cx + r, cy + r)
        path.addArc(rectOuter, 45f, 250f)
        val innerCx = cx + r * 0.38f
        val innerCy = cy - r * 0.28f
        val innerR = r * 0.78f
        val rectInner = RectF(innerCx - innerR, innerCy - innerR, innerCx + innerR, innerCy + innerR)
        path.arcTo(rectInner, 275f, -195f, false)
        path.close()
        canvas.drawPath(path, fillPaint)
      }

      LunaIconKind.SUN -> {
        canvas.drawCircle(cx, cy, r * 0.48f, strokePaint)
        for (i in 0 until 8) {
          val ang = Math.toRadians(i * 45.0)
          val x1 = (cx + Math.cos(ang) * r * 0.72).toFloat()
          val y1 = (cy + Math.sin(ang) * r * 0.72).toFloat()
          val x2 = (cx + Math.cos(ang) * r * 0.98).toFloat()
          val y2 = (cy + Math.sin(ang) * r * 0.98).toFloat()
          canvas.drawLine(x1, y1, x2, y2, strokePaint)
        }
      }

      LunaIconKind.CHIP -> {
        val body = RectF(cx - r * 0.62f, cy - r * 0.62f, cx + r * 0.62f, cy + r * 0.62f)
        canvas.drawRoundRect(body, r * 0.16f, r * 0.16f, strokePaint)
        val core = RectF(cx - r * 0.25f, cy - r * 0.25f, cx + r * 0.25f, cy + r * 0.25f)
        canvas.drawRect(core, fillPaint)
        val offsets = listOf(-0.32f, 0.32f)
        offsets.forEach { off ->
          canvas.drawLine(cx + r * off, cy - r * 0.92f, cx + r * off, cy - r * 0.64f, strokePaint)
          canvas.drawLine(cx + r * off, cy + r * 0.64f, cx + r * off, cy + r * 0.92f, strokePaint)
          canvas.drawLine(cx - r * 0.92f, cy + r * off, cx - r * 0.64f, cy + r * off, strokePaint)
          canvas.drawLine(cx + r * 0.64f, cy + r * off, cx + r * 0.92f, cy + r * off, strokePaint)
        }
      }

      LunaIconKind.GAUGE -> {
        val arc = RectF(cx - r * 0.9f, cy - r * 0.7f, cx + r * 0.9f, cy + r * 1.1f)
        canvas.drawArc(arc, 180f, 180f, false, strokePaint)
        canvas.drawLine(cx, cy + r * 0.2f, cx + r * 0.45f, cy - r * 0.35f, strokePaint)
        canvas.drawCircle(cx, cy + r * 0.2f, r * 0.16f, fillPaint)
      }

      LunaIconKind.STORE -> {
        val tag = Path().apply {
          moveTo(cx - r * 0.78f, cy - r * 0.12f)
          lineTo(cx - r * 0.12f, cy - r * 0.78f)
          lineTo(cx + r * 0.76f, cy - r * 0.78f)
          lineTo(cx + r * 0.76f, cy + r * 0.12f)
          lineTo(cx + r * 0.12f, cy + r * 0.78f)
          close()
        }
        canvas.drawPath(tag, strokePaint)
        canvas.drawCircle(cx + r * 0.34f, cy - r * 0.34f, r * 0.13f, fillPaint)
      }

      LunaIconKind.CHECK -> {
        val path = Path().apply {
          moveTo(cx - r * 0.65f, cy + r * 0.05f)
          lineTo(cx - r * 0.15f, cy + r * 0.55f)
          lineTo(cx + r * 0.7f, cy - r * 0.45f)
        }
        canvas.drawPath(path, strokePaint)
      }

      LunaIconKind.CLOSE -> {
        canvas.drawLine(cx - r * 0.55f, cy - r * 0.55f, cx + r * 0.55f, cy + r * 0.55f, strokePaint)
        canvas.drawLine(cx + r * 0.55f, cy - r * 0.55f, cx - r * 0.55f, cy + r * 0.55f, strokePaint)
      }

      LunaIconKind.BATTERY -> {
        val body = RectF(cx - r * 0.8f, cy - r * 0.45f, cx + r * 0.65f, cy + r * 0.45f)
        canvas.drawRoundRect(body, r * 0.14f, r * 0.14f, strokePaint)
        canvas.drawRect(cx + r * 0.68f, cy - r * 0.2f, cx + r * 0.88f, cy + r * 0.2f, fillPaint)
        canvas.drawRect(cx - r * 0.6f, cy - r * 0.25f, cx + r * 0.15f, cy + r * 0.25f, fillPaint)
      }

      LunaIconKind.SENSOR -> {
        canvas.drawCircle(cx, cy, r * 0.2f, fillPaint)
        val inner = RectF(cx - r * 0.52f, cy - r * 0.52f, cx + r * 0.52f, cy + r * 0.52f)
        val outer = RectF(cx - r * 0.88f, cy - r * 0.88f, cx + r * 0.88f, cy + r * 0.88f)
        canvas.drawArc(inner, -45f, 90f, false, strokePaint)
        canvas.drawArc(inner, 135f, 90f, false, strokePaint)
        canvas.drawArc(outer, -45f, 90f, false, strokePaint)
        canvas.drawArc(outer, 135f, 90f, false, strokePaint)
      }

      LunaIconKind.WAVE -> {
        val bars = listOf(-0.66f to 0.45f, -0.22f to 0.9f, 0.22f to 0.65f, 0.66f to 0.4f)
        bars.forEach { (dx, heightFrac) ->
          val x = cx + r * dx
          val half = r * heightFrac
          canvas.drawLine(x, cy - half, x, cy + half, strokePaint)
        }
      }

      LunaIconKind.COMPARE -> {
        val left = RectF(cx - r * 0.85f, cy - r * 0.62f, cx - r * 0.12f, cy + r * 0.62f)
        val right = RectF(cx + r * 0.12f, cy - r * 0.62f, cx + r * 0.85f, cy + r * 0.62f)
        canvas.drawRoundRect(left, r * 0.12f, r * 0.12f, strokePaint)
        canvas.drawRoundRect(right, r * 0.12f, r * 0.12f, strokePaint)
      }

      LunaIconKind.BOLT -> {
        val path = Path().apply {
          moveTo(cx + r * 0.15f, cy - r * 0.88f)
          lineTo(cx - r * 0.55f, cy + r * 0.08f)
          lineTo(cx + r * 0.05f, cy + r * 0.08f)
          lineTo(cx - r * 0.15f, cy + r * 0.88f)
          lineTo(cx + r * 0.55f, cy - r * 0.08f)
          lineTo(cx - r * 0.05f, cy - r * 0.08f)
          close()
        }
        canvas.drawPath(path, fillPaint)
      }

      LunaIconKind.SEARCH -> {
        canvas.drawCircle(cx - r * 0.15f, cy - r * 0.15f, r * 0.55f, strokePaint)
        canvas.drawLine(cx + r * 0.25f, cy + r * 0.25f, cx + r * 0.78f, cy + r * 0.78f, strokePaint)
      }

      LunaIconKind.GLOBE -> {
        canvas.drawCircle(cx, cy, r * 0.88f, strokePaint)
        val meridian = RectF(cx - r * 0.42f, cy - r * 0.88f, cx + r * 0.42f, cy + r * 0.88f)
        canvas.drawOval(meridian, strokePaint)
        canvas.drawLine(cx - r * 0.86f, cy, cx + r * 0.86f, cy, strokePaint)
      }

      LunaIconKind.PHONE -> {
        val phone = RectF(cx - r * 0.54f, cy - r * 0.88f, cx + r * 0.54f, cy + r * 0.88f)
        canvas.drawRoundRect(phone, r * 0.18f, r * 0.18f, strokePaint)
        canvas.drawLine(cx - r * 0.22f, cy - r * 0.56f, cx + r * 0.22f, cy - r * 0.56f, strokePaint)
        canvas.drawCircle(cx, cy + r * 0.56f, r * 0.11f, fillPaint)
      }
    }
  }

  override fun setAlpha(alpha: Int) {
    fillPaint.alpha = alpha
    strokePaint.alpha = alpha
  }

  override fun setColorFilter(colorFilter: ColorFilter?) {
    fillPaint.colorFilter = colorFilter
    strokePaint.colorFilter = colorFilter
  }

  @Deprecated("Deprecated in Java")
  override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
