package com.apex.gpm26.util

/**
 * Sound placeholders. Core game has no paid audio SDK; hooks exist so a later
 * asset pack can drop in engine/crowd samples without touching UI code.
 */
object SoundEngine {
    fun lightsOut() = Unit
    fun chequered() = Unit
    fun radio() = Unit
    fun pitConfirm() = Unit
    fun suspendAll() = Unit
}
