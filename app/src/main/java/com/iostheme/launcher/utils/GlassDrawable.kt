package com.iostheme.launcher.utils

import android.content.Context
import android.graphics.*
import android.graphics.drawable.*

object GlassDrawable {

    fun createDot(context: Context, selected: Boolean): Drawable {
        val size = (if (selected) 8 else 6) * context.resources.displayMetrics.density
        return object : Drawable() {
            override fun draw(canvas: Canvas) {
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (selected) Color.WHITE else 0x80FFFFFF.toInt()
                }
                val r = bounds.width() / 2f
                canvas.drawCircle(r, r, r, paint)
            }
            override fun setAlpha(alpha: Int) {}
            override fun setColorFilter(cf: ColorFilter?) {}
            @Deprecated("Deprecated in Java")
            override fun getOpacity() = PixelFormat.TRANSLUCENT
        }
    }

    fun createGlassCard(cornerRadius: Float): Drawable {
        return object : Drawable() {
            override fun draw(canvas: Canvas) {
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0x40FFFFFF.toInt()
                }
                val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0x30FFFFFF.toInt()
                    style = Paint.Style.STROKE
                    strokeWidth = 1f
                }
                val rect = RectF(bounds)
                canvas.drawRoundRect(rect, cornerRadius, cornerRadius, paint)
                canvas.drawRoundRect(rect, cornerRadius, cornerRadius, borderPaint)
            }
            override fun setAlpha(alpha: Int) {}
            override fun setColorFilter(cf: ColorFilter?) {}
            @Deprecated("Deprecated in Java")
            override fun getOpacity() = PixelFormat.TRANSLUCENT
        }
    }
}
