package com.galaxyshooter.entities

import android.graphics.*

class Bullet(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val isPlayerBullet: Boolean,
    val damage: Int
) {
    val width = 10f
    val height = 25f
    var active = true
    
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    
    fun getBounds(): RectF {
        return RectF(x, y, x + width, y + height)
    }
    
    fun draw(canvas: Canvas, paint: Paint) {
        // Glow effect
        paint.maskFilter = BlurMaskFilter(10f, BlurMaskFilter.Blur.NORMAL)
        
        if (isPlayerBullet) {
            paint.color = Color.CYAN
            canvas.drawRect(x, y, x + width, y + height, paint)
            
            // Inner bright part
            paint.color = Color.WHITE
            paint.maskFilter = null
            canvas.drawRect(x + 2, y + 2, x + width - 2, y + height - 2, paint)
        } else {
            paint.color = Color.RED
            canvas.drawRect(x, y, x + width, y + height, paint)
            
            // Inner bright part
            paint.color = Color.rgb(255, 100, 100)
            paint.maskFilter = null
            canvas.drawRect(x + 2, y + 2, x + width - 2, y + height - 2, paint)
        }
        
        paint.maskFilter = null
    }
}
