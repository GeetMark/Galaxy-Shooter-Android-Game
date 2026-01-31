package com.galaxyshooter.entities

import android.graphics.*
import kotlin.random.Random

enum class EnemyType {
    BASIC, FAST, TANK, SHOOTER, ELITE, BOSS
}

enum class AttackPattern {
    NONE, STRAIGHT, SPREAD, CIRCLE
}

class Enemy(var x: Float, var y: Float, val type: EnemyType) {
    
    var width = 80f
    var height = 80f
    var health = 30
    var maxHealth = 30
    var speed = 3f
    var scoreValue = 100
    var canShoot = false
    var attackPattern = AttackPattern.NONE
    var shootInterval = 2000L
    var lastShotTime = 0L
    var active = true
    
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val random = Random.Default
    
    init {
        when (type) {
            EnemyType.BASIC -> {
                width = 80f
                height = 80f
                health = 30
                maxHealth = 30
                speed = 3f
                scoreValue = 100
                canShoot = false
                attackPattern = AttackPattern.NONE
            }
            EnemyType.FAST -> {
                width = 70f
                height = 70f
                health = 20
                maxHealth = 20
                speed = 7f
                scoreValue = 150
                canShoot = false
                attackPattern = AttackPattern.NONE
            }
            EnemyType.TANK -> {
                width = 100f
                height = 100f
                health = 80
                maxHealth = 80
                speed = 1.5f
                scoreValue = 250
                canShoot = false
                attackPattern = AttackPattern.NONE
            }
            EnemyType.SHOOTER -> {
                width = 85f
                height = 85f
                health = 40
                maxHealth = 40
                speed = 2f
                scoreValue = 300
                canShoot = true
                attackPattern = AttackPattern.STRAIGHT
                shootInterval = 2000
            }
            EnemyType.ELITE -> {
                width = 90f
                height = 90f
                health = 60
                maxHealth = 60
                speed = 4f
                scoreValue = 500
                canShoot = true
                attackPattern = AttackPattern.SPREAD
                shootInterval = 1500
            }
            EnemyType.BOSS -> {
                width = 180f
                height = 160f
                health = 500
                maxHealth = 500
                speed = 0.8f
                scoreValue = 5000
                canShoot = true
                attackPattern = AttackPattern.CIRCLE
                shootInterval = 1000
            }
        }
    }
    
    fun getBounds(): RectF {
        return RectF(x, y, x + width, y + height)
    }
    
    fun draw(canvas: Canvas, paint: Paint) {
        val color = when (type) {
            EnemyType.BASIC -> Color.rgb(255, 68, 68)
            EnemyType.FAST -> Color.rgb(255, 136, 0)
            EnemyType.TANK -> Color.rgb(136, 68, 255)
            EnemyType.SHOOTER -> Color.rgb(255, 68, 255)
            EnemyType.ELITE -> Color.rgb(68, 255, 68)
            EnemyType.BOSS -> Color.rgb(255, 0, 0)
        }
        
        paint.color = color
        
        when (type) {
            EnemyType.BASIC -> drawBasic(canvas, paint)
            EnemyType.FAST -> drawFast(canvas, paint)
            EnemyType.TANK -> drawTank(canvas, paint)
            EnemyType.SHOOTER -> drawShooter(canvas, paint)
            EnemyType.ELITE -> drawElite(canvas, paint)
            EnemyType.BOSS -> drawBoss(canvas, paint)
        }
        
        // Draw health bar for tank and boss
        if (type == EnemyType.TANK || type == EnemyType.BOSS) {
            val healthPercent = health / maxHealth.toFloat()
            paint.color = Color.DKGRAY
            canvas.drawRect(x, y - 15, x + width, y - 5, paint)
            paint.color = when {
                healthPercent > 0.5f -> Color.GREEN
                healthPercent > 0.25f -> Color.YELLOW
                else -> Color.RED
            }
            canvas.drawRect(x, y - 15, x + width * healthPercent, y - 5, paint)
        }
    }
    
    private fun drawBasic(canvas: Canvas, paint: Paint) {
        val path = Path()
        path.moveTo(x + width / 2, y + height)
        path.lineTo(x, y)
        path.lineTo(x + width, y)
        path.close()
        canvas.drawPath(path, paint)
        
        // Eyes
        paint.color = Color.YELLOW
        canvas.drawCircle(x + width * 0.3f, y + height * 0.3f, 8f, paint)
        canvas.drawCircle(x + width * 0.7f, y + height * 0.3f, 8f, paint)
    }
    
    private fun drawFast(canvas: Canvas, paint: Paint) {
        val path = Path()
        path.moveTo(x + width / 2, y + height)
        path.lineTo(x + width * 0.2f, y)
        path.lineTo(x + width * 0.8f, y)
        path.close()
        canvas.drawPath(path, paint)
    }
    
    private fun drawTank(canvas: Canvas, paint: Paint) {
        canvas.drawRect(x, y, x + width, y + height, paint)
        
        // Armor details
        paint.color = Color.rgb(100, 50, 200)
        canvas.drawRect(x + 10, y + 10, x + width - 10, y + height - 10, paint)
        
        // Core
        paint.color = Color.rgb(180, 100, 255)
        canvas.drawCircle(x + width / 2, y + height / 2, 20f, paint)
    }
    
    private fun drawShooter(canvas: Canvas, paint: Paint) {
        canvas.drawCircle(x + width / 2, y + height / 2, width / 2, paint)
        
        // Cannons
        paint.color = Color.rgb(200, 50, 200)
        for (i in 0 until 4) {
            val angle = (i * 90f) * Math.PI / 180
            val cannonX = x + width / 2 + kotlin.math.cos(angle).toFloat() * width * 0.4f
            val cannonY = y + height / 2 + kotlin.math.sin(angle).toFloat() * height * 0.4f
            canvas.drawCircle(cannonX, cannonY, 12f, paint)
        }
        
        // Center orb
        paint.color = Color.rgb(255, 100, 255)
        canvas.drawCircle(x + width / 2, y + height / 2, 18f, paint)
    }
    
    private fun drawElite(canvas: Canvas, paint: Paint) {
        val path = Path()
        path.moveTo(x + width / 2, y)
        path.lineTo(x + width, y + height / 2)
        path.lineTo(x + width / 2, y + height)
        path.lineTo(x, y + height / 2)
        path.close()
        canvas.drawPath(path, paint)
        
        // Crystal center
        paint.color = Color.rgb(150, 255, 150)
        val innerPath = Path()
        innerPath.moveTo(x + width / 2, y + 15)
        innerPath.lineTo(x + width - 15, y + height / 2)
        innerPath.lineTo(x + width / 2, y + height - 15)
        innerPath.lineTo(x + 15, y + height / 2)
        innerPath.close()
        canvas.drawPath(innerPath, paint)
    }
    
    private fun drawBoss(canvas: Canvas, paint: Paint) {
        // Main body
        val path = Path()
        path.moveTo(x + width / 2, y)
        path.lineTo(x + width * 0.8f, y + height * 0.3f)
        path.lineTo(x + width, y + height * 0.5f)
        path.lineTo(x + width * 0.8f, y + height)
        path.lineTo(x + width * 0.2f, y + height)
        path.lineTo(x, y + height * 0.5f)
        path.lineTo(x + width * 0.2f, y + height * 0.3f)
        path.close()
        canvas.drawPath(path, paint)
        
        // Eyes
        paint.color = Color.YELLOW
        canvas.drawCircle(x + width * 0.35f, y + height * 0.4f, 15f, paint)
        canvas.drawCircle(x + width * 0.65f, y + height * 0.4f, 15f, paint)
        
        // Mouth
        paint.color = Color.rgb(150, 0, 0)
        canvas.drawRect(x + width * 0.3f, y + height * 0.6f, x + width * 0.7f, y + height * 0.8f, paint)
    }
}
