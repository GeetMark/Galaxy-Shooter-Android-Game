package com.galaxyshooter

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.galaxyshooter.game.GameEngine
import com.galaxyshooter.game.GameState

class GameView(context: Context) : SurfaceView(context), Runnable {
    
    private var thread: Thread? = null
    private var running = false
    private val surfaceHolder: SurfaceHolder = holder
    private val paint: Paint = Paint()
    private val gameEngine: GameEngine = GameEngine(context, width, height)
    
    private var screenWidth = 0
    private var screenHeight = 0
    
    init {
        paint.isAntiAlias = true
        paint.isFilterBitmap = true
        holder.addCallback(object : SurfaceHolder.Callback {
            override fun surfaceCreated(holder: SurfaceHolder) {
                // Surface created
            }
            
            override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                screenWidth = width
                screenHeight = height
                gameEngine.setScreenSize(width, height)
            }
            
            override fun surfaceDestroyed(holder: SurfaceHolder) {
                pause()
            }
        })
    }
    
    override fun run() {
        var lastTime = System.nanoTime()
        val targetFPS = 60
        val targetTime = 1000000000 / targetFPS
        
        while (running) {
            val now = System.nanoTime()
            val deltaTime = (now - lastTime) / 1000000f
            lastTime = now
            
            update(deltaTime)
            draw()
            
            val sleepTime = targetTime - (System.nanoTime() - now)
            if (sleepTime > 0) {
                try {
                    Thread.sleep(sleepTime / 1000000)
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }
            }
        }
    }
    
    private fun update(deltaTime: Float) {
        gameEngine.update(deltaTime)
    }
    
    private fun draw() {
        if (surfaceHolder.surface.isValid) {
            val canvas = surfaceHolder.lockCanvas()
            canvas.drawColor(Color.BLACK)
            
            gameEngine.draw(canvas, paint)
            
            surfaceHolder.unlockCanvasAndPost(canvas)
        }
    }
    
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                gameEngine.onTouch(event.x, event.y)
            }
            MotionEvent.ACTION_UP -> {
                gameEngine.onTouchRelease()
            }
        }
        return true
    }
    
    fun resume() {
        running = true
        thread = Thread(this)
        thread?.start()
    }
    
    fun pause() {
        running = false
        try {
            thread?.join()
        } catch (e: InterruptedException) {
            e.printStackTrace()
        }
    }
}
