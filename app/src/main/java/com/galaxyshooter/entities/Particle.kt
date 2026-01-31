package com.galaxyshooter.entities

import android.graphics.*
import kotlin.random.Random

class Particle(x: Float, y: Float, color: Int) {
    
    var x = x
    var y = y
    val size = Random.nextFloat() * 6 + 3
    var vx = (Random.nextFloat() - 0.5f) * 10
    var vy = (Random.nextFloat() - 0.5f) * 10
    val color = color
    var life = 30
    val maxLife = 30
    var alpha = 1f
    
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    
    fun draw(canvas: Canvas, paint: Paint) {
        paint.color = color
        paint.alpha = (alpha * 255).toInt()
        canvas.drawCircle(x, y, size, paint)
        paint.alpha = 255
    }
}
