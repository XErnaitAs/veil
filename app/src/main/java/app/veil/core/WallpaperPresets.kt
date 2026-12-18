package app.veil.core

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader

object WallpaperPresets {

    data class Preset(val id: String, val name: String, val glow1: Int?, val glow2: Int?)

    val all = listOf(
        Preset("obsidian", "Obsidienne", 0xFF3B82F6.toInt(), 0xFF8B5CF6.toInt()),
        Preset("aurora", "Aurore", 0xFF10B981.toInt(), 0xFF06B6D4.toInt()),
        Preset("ember", "Braise", 0xFFF97316.toInt(), 0xFFEF4444.toInt()),
        Preset("abyss", "Abysse", 0xFF1D4ED8.toInt(), 0xFF0EA5E9.toInt()),
        Preset("oled", "Noir OLED", null, null),
    )

    fun byId(id: String): Preset = all.firstOrNull { it.id == id } ?: all.first()

    fun render(p: Preset, w: Int, h: Int): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.BLACK)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        fun glow(color: Int?, cx: Float, cy: Float, radius: Float, alpha: Int) {
            if (color == null) return
            val r = Color.red(color)
            val g = Color.green(color)
            val b = Color.blue(color)
            paint.shader = RadialGradient(
                cx, cy, radius,
                Color.argb(alpha, r, g, b),
                Color.argb(0, r, g, b),
                Shader.TileMode.CLAMP,
            )
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        }

        glow(p.glow1, w * 0.15f, h * 0.22f, w * 1.0f, 120)
        glow(p.glow2, w * 0.90f, h * 0.78f, w * 1.1f, 100)
        return bmp
    }
}
