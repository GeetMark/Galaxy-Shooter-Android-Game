package com.galaxyshooter.entities

import android.graphics.*

class Explosion(x: Float, y: Float, val maxSize: Float) {
    
    var x = x
    var y = y
    var life = 20
    val maxLife = 20
    
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    
    fun draw(canvas: Canvas, paint: Paint) {
        val progress = 1f - life / maxLife.toFloat()
        val radius = maxSize * (0.5f + progress * 1.5f)
        val alpha = (1f - progress)
        
        // Outer ring
        paint.color = Color.rgb(255, 200, 50)
        paint.alpha = (alpha * 128).toInt()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        canvas.drawCircle(x, y, radius * 1.5f, paint)
        
        // Inner explosion
        paint.color = Color.rgb(255, 100, 0)
        paint.alpha = (alpha * 200).toInt()
        paint.style = Paint.Style.FILL
        canvas.drawCircle(x, y, radius, paint)
        
        // Core
        paint.color = Color.YELLOW
        paint.alpha = (alpha * 255).toInt()
        canvas.drawCircle(x, y, radius * 0.5f, paint)
        
        paint.alpha = 255
    }
}
