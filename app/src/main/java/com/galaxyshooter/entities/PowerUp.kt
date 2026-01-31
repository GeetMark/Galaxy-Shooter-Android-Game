package com.galaxyshooter.entities

import android.graphics.*
import kotlin.random.Random

enum class PowerUpType {
    HEALTH, WEAPON, SHIELD, SPEED, BOMB
}

class PowerUp(x: Float, y: Float) {
    
    var x = x - 30f
    var y = y - 30f
    val width = 60f
    val height = 60f
    val speed = 4f
    var active = true
    
    val type: PowerUpType = PowerUpType.values().random()
    
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    
    init {
        glowPaint.maskFilter = BlurMaskFilter(15f, BlurMaskFilter.Blur.NORMAL)
    }
    
    fun getBounds(): RectF {
        return RectF(x, y, x + width, y + height)
    }
    
    fun draw(canvas: Canvas, paint: Paint) {
        val (mainColor, glowColor) = when (type) {
            PowerUpType.HEALTH -> Pair(Color.RED, Color.rgb(255, 100, 100))
            PowerUpType.WEAPON -> Pair(Color.YELLOW, Color.rgb(255, 255, 100))
            PowerUpType.SHIELD -> Pair(Color.CYAN, Color.rgb(100, 255, 255))
            PowerUpType.SPEED -> Pair(Color.GREEN, Color.rgb(100, 255, 100))
            PowerUpType.BOMB -> Pair(Color.MAGENTA, Color.rgb(255, 100, 255))
        }
        
        // Glow
        glowPaint.color = glowColor
        canvas.drawCircle(x + width / 2, y + height / 2, width / 2 + 5, glowPaint)
        
        // Main body
        paint.color = mainColor
        canvas.drawCircle(x + width / 2, y + height / 2, width / 2, paint)
        
        // Icon
        paint.color = Color.WHITE
        paint.textSize = 30f
        paint.textAlign = Paint.Align.CENTER
        val icon = when (type) {
            PowerUpType.HEALTH -> "+"
            PowerUpType.WEAPON -> "W"
            PowerUpType.SHIELD -> "S"
            PowerUpType.SPEED -> "⚡"
            PowerUpType.BOMB -> "💥"
        }
        canvas.drawText(icon, x + width / 2, y + height / 2 + 10, paint)
        paint.textAlign = Paint.Align.LEFT
    }
}
