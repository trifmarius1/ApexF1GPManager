package com.apex.gpm26.util

object Format {
    fun money(value: Long): String {
        val abs = kotlin.math.abs(value)
        val sign = if (value < 0) "-" else ""
        return when {
            abs >= 1_000_000_000 -> "%s€%.1fB".format(sign, abs / 1_000_000_000.0)
            abs >= 1_000_000 -> "%s€%.1fM".format(sign, abs / 1_000_000.0)
            abs >= 1_000 -> "%s€%.0fK".format(sign, abs / 1_000.0)
            else -> "%s€%d".format(sign, abs)
        }
    }

    fun lap(seconds: Double): String {
        if (seconds <= 0.0 || seconds.isNaN() || seconds.isInfinite()) return "—"
        val min = (seconds / 60).toInt()
        val sec = seconds - min * 60
        return "%d:%06.3f".format(min, sec)
    }

    fun gap(seconds: Double): String {
        if (seconds <= 0.0) return ""
        return if (seconds >= 60) "+${lap(seconds)}" else "+%.3f".format(seconds)
    }

    fun interval(seconds: Double): String {
        if (seconds <= 0.0) return "LEADER"
        return "+%.3f".format(seconds)
    }
}
