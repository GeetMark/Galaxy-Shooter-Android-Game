package com.galaxyshooter.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory

class AssetManager(private val context: Context) {
    
    private val bitmaps = mutableMapOf<String, Bitmap>()
    
    fun loadBitmap(name: String, resId: Int) {
        val bitmap = BitmapFactory.decodeResource(context.resources, resId)
        bitmaps[name] = bitmap
    }
    
    fun getBitmap(name: String): Bitmap? {
        return bitmaps[name]
    }
    
    fun release() {
        bitmaps.values.forEach { it.recycle() }
        bitmaps.clear()
    }
}
