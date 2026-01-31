package com.galaxyshooter.game

import android.content.Context
import android.graphics.*
import com.galaxyshooter.entities.*
import kotlin.random.Random

class GameEngine(private val context: Context, var screenWidth: Int, var screenHeight: Int) {
    
    private val paint = Paint()
    private val random = Random.Default
    
    // Game state
    var gameState = GameState.START
    var score = 0
    var level = 1
    var lives = 3
    
    // Game entities
    lateinit var player: Player
    val enemies = mutableListOf<Enemy>()
    val bullets = mutableListOf<Bullet>()
    val powerUps = mutableListOf<PowerUp>()
    val particles = mutableListOf<Particle>()
    val explosions = mutableListOf<Explosion>()
    val stars = mutableListOf<Star>()
    
    // Timers
    private var lastShotTime = 0L
    private var lastEnemySpawnTime = 0L
    private var gameTime = 0L
    
    // Touch position
    private var touchX = 0f
    private var touchY = 0f
    private var isTouching = false
    
    // Assets
    private lateinit var assetManager: AssetManager
    
    init {
        initGame()
    }
    
    fun setScreenSize(width: Int, height: Int) {
        screenWidth = width
        screenHeight = height
        if (::player.isInitialized) {
            player.x = width / 2f - player.width / 2
            player.y = height - 200f
        }
    }
    
    private fun initGame() {
        assetManager = AssetManager(context)
        player = Player(screenWidth / 2f - 60f, screenHeight - 200f)
        
        // Initialize stars
        for (i in 0 until 100) {
            stars.add(Star(
                random.nextFloat() * screenWidth,
                random.nextFloat() * screenHeight,
                random.nextFloat() * 2 + 0.5f,
                random.nextFloat() * 2 + 0.5f
            ))
        }
    }
    
    fun startGame() {
        gameState = GameState.PLAYING
        score = 0
        level = 1
        lives = 3
        enemies.clear()
        bullets.clear()
        powerUps.clear()
        particles.clear()
        explosions.clear()
        player.reset(screenWidth / 2f - 60f, screenHeight - 200f)
    }
    
    fun update(deltaTime: Float) {
        if (gameState != GameState.PLAYING) return
        
        gameTime += deltaTime.toLong()
        
        // Update stars
        stars.forEach { star ->
            star.y += star.speed
            if (star.y > screenHeight) {
                star.y = 0f
                star.x = random.nextFloat() * screenWidth
            }
        }
        
        // Update player
        updatePlayer(deltaTime)
        
        // Spawn enemies
        spawnEnemies(deltaTime)
        
        // Update enemies
        updateEnemies(deltaTime)
        
        // Update bullets
        updateBullets()
        
        // Update power-ups
        updatePowerUps()
        
        // Update particles
        updateParticles()
        
        // Update explosions
        updateExplosions()
        
        // Check collisions
        checkCollisions()
        
        // Level progression
        val newLevel = score / 5000 + 1
        if (newLevel > level) {
            level = newLevel
        }
        
        // Check game over
        if (lives <= 0) {
            gameState = GameState.GAME_OVER
        }
    }
    
    private fun updatePlayer(deltaTime: Float) {
        // Move player towards touch position
        if (isTouching) {
            val targetX = touchX - player.width / 2
            val targetY = touchY - player.height / 2
            val dx = targetX - player.x
            val dy = targetY - player.y
            val distance = kotlin.math.sqrt(dx * dx + dy * dy)
            
            if (distance > 5) {
                val moveX = (dx / distance) * player.speed * (deltaTime / 16f)
                val moveY = (dy / distance) * player.speed * (deltaTime / 16f)
                player.x += moveX
                player.y += moveY
            }
        }
        
        // Clamp player position
        player.x = player.x.coerceIn(0f, screenWidth - player.width)
        player.y = player.y.coerceIn(0f, screenHeight - player.height)
        
        // Auto shoot
        val currentTime = System.currentTimeMillis()
        val shootInterval = (300 - player.weaponLevel * 30).coerceAtLeast(100)
        if (currentTime - lastShotTime > shootInterval) {
            lastShotTime = currentTime
            shootPlayerBullets()
        }
        
        // Update shield
        if (player.hasShield && player.shieldTime > 0) {
            player.shieldTime -= deltaTime.toLong()
            if (player.shieldTime <= 0) {
                player.hasShield = false
            }
        }
    }
    
    private fun shootPlayerBullets() {
        val bulletX = player.x + player.width / 2 - 5
        val bulletY = player.y
        
        when (player.weaponLevel) {
            1 -> bullets.add(Bullet(bulletX, bulletY, 0f, -15f, true, 10))
            2 -> {
                bullets.add(Bullet(bulletX - 15, bulletY, 0f, -15f, true, 10))
                bullets.add(Bullet(bulletX + 15, bulletY, 0f, -15f, true, 10))
            }
            else -> {
                bullets.add(Bullet(bulletX, bulletY - 10, 0f, -15f, true, 15))
                bullets.add(Bullet(bulletX - 20, bulletY, 0f, -15f, true, 10))
                bullets.add(Bullet(bulletX + 20, bulletY, 0f, -15f, true, 10))
            }
        }
    }
    
    private fun spawnEnemies(deltaTime: Float) {
        val currentTime = System.currentTimeMillis()
        val spawnInterval = (2000 - level * 100).coerceAtLeast(500)
        
        if (currentTime - lastEnemySpawnTime > spawnInterval) {
            lastEnemySpawnTime = currentTime
            
            val enemyTypes = mutableListOf(EnemyType.BASIC, EnemyType.FAST, EnemyType.TANK)
            if (level >= 2) enemyTypes.add(EnemyType.SHOOTER)
            if (level >= 3) enemyTypes.add(EnemyType.ELITE)
            
            val type = enemyTypes.random()
            val x = random.nextFloat() * (screenWidth - 80)
            enemies.add(Enemy(x, -80f, type))
        }
    }
    
    private fun updateEnemies(deltaTime: Float) {
        val currentTime = System.currentTimeMillis()
        
        enemies.removeAll { enemy ->
            // Move enemy
            enemy.y += enemy.speed * (deltaTime / 16f)
            
            // Sine wave movement for fast and elite
            if (enemy.type == EnemyType.FAST || enemy.type == EnemyType.ELITE) {
                enemy.x += kotlin.math.sin(enemy.y * 0.02f) * 2
            }
            
            // Enemy shooting
            if (enemy.canShoot && currentTime - enemy.lastShotTime > enemy.shootInterval) {
                enemy.lastShotTime = currentTime
                shootEnemyBullets(enemy)
            }
            
            // Remove off-screen enemies
            enemy.y > screenHeight + 100
        }
    }
    
    private fun shootEnemyBullets(enemy: Enemy) {
        val bulletX = enemy.x + enemy.width / 2 - 3
        val bulletY = enemy.y + enemy.height
        
        when (enemy.attackPattern) {
            AttackPattern.STRAIGHT -> {
                bullets.add(Bullet(bulletX, bulletY, 0f, 6f, false, 10))
            }
            AttackPattern.SPREAD -> {
                bullets.add(Bullet(bulletX, bulletY, 0f, 6f, false, 10))
                bullets.add(Bullet(bulletX - 8, bulletY, -1f, 5f, false, 8))
                bullets.add(Bullet(bulletX + 8, bulletY, 1f, 5f, false, 8))
            }
            AttackPattern.CIRCLE -> {
                for (i in 0 until 8) {
                    val angle = (i / 8f) * Math.PI * 2
                    val vx = kotlin.math.cos(angle).toFloat() * 4
                    val vy = kotlin.math.sin(angle).toFloat() * 4
                    bullets.add(Bullet(bulletX, bulletY, vx, vy, false, 15))
                }
            }
            else -> {}
        }
    }
    
    private fun updateBullets() {
        bullets.removeAll { bullet ->
            bullet.x += bullet.vx
            bullet.y += bullet.vy
            bullet.y < -50 || bullet.y > screenHeight + 50
        }
    }
    
    private fun updatePowerUps() {
        powerUps.removeAll { powerUp ->
            powerUp.y += powerUp.speed
            powerUp.y > screenHeight + 50
        }
    }
    
    private fun updateParticles() {
        particles.removeAll { particle ->
            particle.x += particle.vx
            particle.y += particle.vy
            particle.life--
            particle.alpha = particle.life / particle.maxLife.toFloat()
            particle.life <= 0
        }
    }
    
    private fun updateExplosions() {
        explosions.removeAll { explosion ->
            explosion.life--
            explosion.life <= 0
        }
    }
    
    private fun checkCollisions() {
        // Player bullets hitting enemies
        bullets.filter { it.isPlayerBullet }.forEach { bullet ->
            enemies.forEach { enemy ->
                if (enemy.active && RectF.intersects(bullet.getBounds(), enemy.getBounds())) {
                    bullet.active = false
                    enemy.health -= bullet.damage
                    
                    // Create hit particles
                    for (i in 0 until 5) {
                        particles.add(Particle(bullet.x, bullet.y, 0xFFFFAA00.toInt()))
                    }
                    
                    if (enemy.health <= 0) {
                        enemy.active = false
                        score += enemy.scoreValue
                        
                        // Create explosion
                        explosions.add(Explosion(
                            enemy.x + enemy.width / 2,
                            enemy.y + enemy.height / 2,
                            enemy.width
                        ))
                        
                        // Create explosion particles
                        for (i in 0 until 15) {
                            particles.add(Particle(
                                enemy.x + enemy.width / 2,
                                enemy.y + enemy.height / 2,
                                0xFFFF6600.toInt()
                            ))
                        }
                        
                        // Chance to spawn power-up
                        if (random.nextFloat() < 0.15f) {
                            powerUps.add(PowerUp(
                                enemy.x + enemy.width / 2,
                                enemy.y + enemy.height / 2
                            ))
                        }
                    }
                }
            }
        }
        
        // Enemy bullets hitting player
        bullets.filter { !it.isPlayerBullet }.forEach { bullet ->
            if (RectF.intersects(bullet.getBounds(), player.getBounds())) {
                bullet.active = false
                
                if (player.hasShield) {
                    player.hasShield = false
                } else {
                    player.health -= bullet.damage
                    
                    for (i in 0 until 8) {
                        particles.add(Particle(bullet.x, bullet.y, 0xFFFF0000.toInt()))
                    }
                    
                    if (player.health <= 0) {
                        lives--
                        explosions.add(Explosion(
                            player.x + player.width / 2,
                            player.y + player.height / 2,
                            player.width * 1.5f
                        ))
                        
                        if (lives > 0) {
                            player.reset(screenWidth / 2f - 60f, screenHeight - 200f)
                        }
                    }
                }
            }
        }
        
        // Enemies colliding with player
        enemies.forEach { enemy ->
            if (enemy.active && RectF.intersects(enemy.getBounds(), player.getBounds())) {
                enemy.active = false
                
                if (player.hasShield) {
                    player.hasShield = false
                } else {
                    player.health -= 30
                    
                    explosions.add(Explosion(
                        (enemy.x + player.x) / 2,
                        (enemy.y + player.y) / 2,
                        100f
                    ))
                    
                    if (player.health <= 0) {
                        lives--
                        if (lives > 0) {
                            player.reset(screenWidth / 2f - 60f, screenHeight - 200f)
                        }
                    }
                }
            }
        }
        
        // Player collecting power-ups
        powerUps.forEach { powerUp ->
            if (RectF.intersects(powerUp.getBounds(), player.getBounds())) {
                powerUp.active = false
                
                when (powerUp.type) {
                    PowerUpType.HEALTH -> {
                        player.health = (player.health + 30).coerceAtMost(player.maxHealth)
                    }
                    PowerUpType.WEAPON -> {
                        player.weaponLevel = (player.weaponLevel + 1).coerceAtMost(5)
                    }
                    PowerUpType.SHIELD -> {
                        player.hasShield = true
                        player.shieldTime = 10000
                    }
                    PowerUpType.SPEED -> {
                        player.speed = (player.speed + 2).coerceAtMost(20f)
                    }
                    PowerUpType.BOMB -> {
                        enemies.forEach { enemy ->
                            if (enemy.active) {
                                enemy.active = false
                                score += enemy.scoreValue
                                explosions.add(Explosion(
                                    enemy.x + enemy.width / 2,
                                    enemy.y + enemy.height / 2,
                                    enemy.width
                                ))
                            }
                        }
                    }
                }
            }
        }
        
        // Clean up inactive entities
        bullets.removeAll { !it.active }
        enemies.removeAll { !it.active }
        powerUps.removeAll { !it.active }
    }
    
    fun onTouch(x: Float, y: Float) {
        touchX = x
        touchY = y
        isTouching = true
        
        if (gameState == GameState.START || gameState == GameState.GAME_OVER) {
            if (y > screenHeight / 2) {
                startGame()
            }
        } else if (gameState == GameState.PAUSED) {
            gameState = GameState.PLAYING
        }
    }
    
    fun onTouchRelease() {
        isTouching = false
    }
    
    fun pauseGame() {
        if (gameState == GameState.PLAYING) {
            gameState = GameState.PAUSED
        }
    }
    
    fun draw(canvas: Canvas, paint: Paint) {
        // Draw stars
        paint.color = Color.WHITE
        stars.forEach { star ->
            paint.alpha = (star.brightness * 255).toInt()
            canvas.drawCircle(star.x, star.y, star.size, paint)
        }
        paint.alpha = 255
        
        when (gameState) {
            GameState.START -> drawStartScreen(canvas, paint)
            GameState.PLAYING -> drawGame(canvas, paint)
            GameState.PAUSED -> {
                drawGame(canvas, paint)
                drawPauseScreen(canvas, paint)
            }
            GameState.GAME_OVER -> drawGameOverScreen(canvas, paint)
        }
    }
    
    private fun drawGame(canvas: Canvas, paint: Paint) {
        // Draw player
        player.draw(canvas, paint)
        
        // Draw enemies
        enemies.forEach { it.draw(canvas, paint) }
        
        // Draw bullets
        bullets.forEach { it.draw(canvas, paint) }
        
        // Draw power-ups
        powerUps.forEach { it.draw(canvas, paint) }
        
        // Draw particles
        particles.forEach { it.draw(canvas, paint) }
        
        // Draw explosions
        explosions.forEach { it.draw(canvas, paint) }
        
        // Draw UI
        drawUI(canvas, paint)
    }
    
    private fun drawUI(canvas: Canvas, paint: Paint) {
        // Score
        paint.color = Color.YELLOW
        paint.textSize = 48f
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText("SCORE: $score", 30f, 60f, paint)
        
        // Level
        paint.color = Color.CYAN
        canvas.drawText("LEVEL: $level", screenWidth - 250f, 60f, paint)
        
        // Health bar
        val healthBarWidth = 200f
        val healthBarHeight = 20f
        val healthPercent = player.health / player.maxHealth.toFloat()
        
        paint.color = Color.DKGRAY
        canvas.drawRect(30f, 80f, 30f + healthBarWidth, 80f + healthBarHeight, paint)
        
        paint.color = when {
            healthPercent > 0.5f -> Color.GREEN
            healthPercent > 0.25f -> Color.YELLOW
            else -> Color.RED
        }
        canvas.drawRect(30f, 80f, 30f + healthBarWidth * healthPercent, 80f + healthBarHeight, paint)
        
        // Lives
        paint.color = Color.MAGENTA
        canvas.drawText("LIVES: $lives", 30f, 130f, paint)
        
        // Weapon level
        paint.color = Color.YELLOW
        canvas.drawText("WEAPON: ${player.weaponLevel}", 30f, 180f, paint)
        
        // Shield indicator
        if (player.hasShield) {
            paint.color = Color.CYAN
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 5f
            canvas.drawCircle(
                player.x + player.width / 2,
                player.y + player.height / 2,
                player.width * 0.8f,
                paint
            )
            paint.style = Paint.Style.FILL
        }
    }
    
    private fun drawStartScreen(canvas: Canvas, paint: Paint) {
        paint.color = Color.BLACK
        paint.alpha = 180
        canvas.drawRect(0f, 0f, screenWidth.toFloat(), screenHeight.toFloat(), paint)
        paint.alpha = 255
        
        paint.color = Color.MAGENTA
        paint.textSize = 80f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("GALAXY", screenWidth / 2f, screenHeight / 3f, paint)
        
        paint.color = Color.CYAN
        canvas.drawText("SHOOTER", screenWidth / 2f, screenHeight / 3f + 100f, paint)
        
        paint.color = Color.WHITE
        paint.textSize = 40f
        canvas.drawText("Touch to Start", screenWidth / 2f, screenHeight * 2f / 3f, paint)
        
        paint.textAlign = Paint.Align.LEFT
    }
    
    private fun drawPauseScreen(canvas: Canvas, paint: Paint) {
        paint.color = Color.BLACK
        paint.alpha = 180
        canvas.drawRect(0f, 0f, screenWidth.toFloat(), screenHeight.toFloat(), paint)
        paint.alpha = 255
        
        paint.color = Color.WHITE
        paint.textSize = 80f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("PAUSED", screenWidth / 2f, screenHeight / 2f, paint)
        
        paint.textSize = 40f
        canvas.drawText("Touch to Resume", screenWidth / 2f, screenHeight / 2f + 100f, paint)
        
        paint.textAlign = Paint.Align.LEFT
    }
    
    private fun drawGameOverScreen(canvas: Canvas, paint: Paint) {
        paint.color = Color.BLACK
        paint.alpha = 200
        canvas.drawRect(0f, 0f, screenWidth.toFloat(), screenHeight.toFloat(), paint)
        paint.alpha = 255
        
        paint.color = Color.RED
        paint.textSize = 80f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("GAME OVER", screenWidth / 2f, screenHeight / 3f, paint)
        
        paint.color = Color.YELLOW
        paint.textSize = 50f
        canvas.drawText("Final Score: $score", screenWidth / 2f, screenHeight / 2f, paint)
        
        paint.color = Color.CYAN
        canvas.drawText("Level Reached: $level", screenWidth / 2f, screenHeight / 2f + 70f, paint)
        
        paint.color = Color.WHITE
        paint.textSize = 40f
        canvas.drawText("Touch to Play Again", screenWidth / 2f, screenHeight * 2f / 3f + 50f, paint)
        
        paint.textAlign = Paint.Align.LEFT
    }
}

enum class GameState {
    START, PLAYING, PAUSED, GAME_OVER
}
