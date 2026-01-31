package com.galaxyshooter.entities

import kotlin.random.Random

class Star(
    var x: Float,
    var y: Float,
    val size: Float,
    val speed: Float
) {
    val brightness = Random.nextFloat()
}
