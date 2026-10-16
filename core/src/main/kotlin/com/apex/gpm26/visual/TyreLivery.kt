package com.apex.gpm26.visual

import com.apex.gpm26.model.TyreCompound

/**
 * Sidewall colours the player can read on the car.
 * Medium is white, the softest dry tyre is red, intermediates are green,
 * wets are blue. The other dry steps stay distinct so every compound reads.
 */
object TyreLivery {
    fun argb(compound: TyreCompound): Int = when (compound) {
        TyreCompound.C1 -> 0xFFD5D8E0.toInt()
        TyreCompound.C2 -> 0xFF9AA3AD.toInt()
        TyreCompound.C3 -> 0xFFF5F5F5.toInt()
        TyreCompound.C4 -> 0xFFFFB020.toInt()
        TyreCompound.C5 -> 0xFFFF4B2E.toInt()
        TyreCompound.C6 -> 0xFFE10600.toInt()
        TyreCompound.INTERMEDIATE -> 0xFF30D158.toInt()
        TyreCompound.WET -> 0xFF1A73E8.toInt()
    }

    fun tread(sidewall: Int): Int = scale(sidewall, 0.62f)

    fun scale(argb: Int, factor: Float): Int {
        val a = argb ushr 24 and 0xFF
        val r = ((argb ushr 16 and 0xFF) * factor).toInt().coerceIn(0, 255)
        val g = ((argb ushr 8 and 0xFF) * factor).toInt().coerceIn(0, 255)
        val b = ((argb and 0xFF) * factor).toInt().coerceIn(0, 255)
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }
}
