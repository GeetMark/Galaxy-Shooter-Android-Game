package com.galaxyshooter.entities

import android.graphics.*
import java.util.Random

class Player(var x: Float, var y: Float) {

    val width = 120f
    val height = 120f

    var health = 100
    val maxHealth = 100
    var speed = 12f
    var weaponLevel = 1
    var hasShield = false
    var shieldTime = 0L

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val random = Random()  // أضف هذا السطر

    fun reset(startX: Float, startY: Float) {
        x = startX
        y = startY
        health = maxHealth
        weaponLevel = 1
        speed = 12f
        hasShield = false
        shieldTime = 0
    }

    fun getBounds(): RectF {
        return RectF(x, y, x + width, y + height)
    }

    fun draw(canvas: Canvas, paint: Paint) {
        // Draw shield if active
        if (hasShield) {
            paint.color = Color.CYAN
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 4f
            paint.alpha = (128 + kotlin.math.sin(System.currentTimeMillis() * 0.01) * 64).toInt()
            canvas.drawCircle(
                x + width / 2,
                y + height / 2,
                width * 0.8f,
                paint
            )
            paint.alpha = 255
            paint.style = Paint.Style.FILL
        }

        // Draw ship body
        paint.color = Color.rgb(0, 204, 255)

        path.reset()
        path.moveTo(x + width / 2, y)
        path.lineTo(x, y + height)
        path.lineTo(x + width / 2, y + height * 0.7f)
        path.lineTo(x + width, y + height)
        path.close()
        canvas.drawPath(path, paint)

        // Draw engine glow
        paint.color = Color.rgb(255, 102, 0)
        val engineY = y + height * 0.7f + (random.nextFloat() * 10)  // التصحيح هنا
        path.reset()
        path.moveTo(x + width * 0.3f, y + height * 0.7f)
        path.lineTo(x + width / 2, engineY)
        path.lineTo(x + width * 0.7f, y + height * 0.7f)
        path.close()
        canvas.drawPath(path, paint)

        // Draw cockpit
        paint.color = Color.WHITE
        canvas.drawOval(
            x + width * 0.35f,
            y + height * 0.2f,
            x + width * 0.65f,
            y + height * 0.5f,
            paint
        )
    }
}