package com.apex.gpm26.ui.cars

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.apex.gpm26.model.TyreCompound
import com.apex.gpm26.visual.TyreLivery
import kotlin.math.min

/**
 * Photoreal constructor cars. Four views per team, cut from one sheet.
 * The compound colour is a thin line on the tyre rubber, not a disc over the wheel.
 */
object CarSprites {
    /** Wheel areas as fractions of the picture: x0, x1, y0, y1. Clear of the wings. */
    private val zones = mapOf(
        "side" to listOf(floatArrayOf(0.10f, 0.40f, 0.42f, 0.98f), floatArrayOf(0.72f, 1f, 0.42f, 0.98f)),
        "front" to listOf(floatArrayOf(0f, 0.38f, 0.30f, 0.72f), floatArrayOf(0.62f, 1f, 0.30f, 0.72f)),
        "rear" to listOf(floatArrayOf(0f, 0.42f, 0.32f, 0.92f), floatArrayOf(0.58f, 1f, 0.32f, 0.92f)),
        "top" to listOf(
            floatArrayOf(0f, 0.26f, 0.14f, 0.36f),
            floatArrayOf(0.74f, 1f, 0.14f, 0.36f),
            floatArrayOf(0f, 0.24f, 0.74f, 0.96f),
            floatArrayOf(0.76f, 1f, 0.74f, 0.96f),
        ),
    )

    private val cache = HashMap<String, ImageBitmap>()

    fun bitmap(context: Context, teamId: String, view: String, tyre: TyreCompound): ImageBitmap? {
        val key = "$teamId|$view|${tyre.code}"
        cache[key]?.let { return it }
        val raw = context.assets.open("cars/$teamId/$view.png").use { BitmapFactory.decodeStream(it) }
            ?: return null
        val painted = paintTyreLine(raw, view, TyreLivery.argb(tyre))
        if (painted !== raw) raw.recycle()
        return painted.asImageBitmap().also { cache[key] = it }
    }

    fun frame(yawDeg: Float, elevationDeg: Float): Pair<String, Boolean> {
        if (elevationDeg >= 58f) return "top" to false
        val yaw = ((yawDeg % 360f) + 360f) % 360f
        return when {
            yaw < 50f || yaw >= 310f -> "side" to false
            yaw < 140f -> "front" to false
            yaw < 230f -> "side" to true
            else -> "rear" to false
        }
    }

    private fun paintTyreLine(src: Bitmap, view: String, tyre: Int): Bitmap {
        val areas = zones[view] ?: return src
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        val mark = BooleanArray(w * h)
        when (view) {
            "side" -> areas.forEach { paintSide(pixels, w, h, it, mark) }
            "top" -> areas.forEach { paintTop(pixels, w, h, it, mark) }
            else -> {
                paintFace(pixels, w, h, areas[0], mark, towardCenter = 1)
                paintFace(pixels, w, h, areas[1], mark, towardCenter = -1)
            }
        }
        val colour = (0xFF shl 24) or (tyre and 0x00FFFFFF)
        var any = false
        for (i in pixels.indices) {
            if (mark[i]) {
                pixels[i] = colour
                any = true
            }
        }
        if (!any) return src
        val painted = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        painted.setPixels(pixels, 0, w, 0, 0, w, h)
        return painted
    }

    /** Thin ring on the rubber just outside the white rim. The wheel face and hub stay. */
    private fun paintSide(pixels: IntArray, w: Int, h: Int, zone: FloatArray, mark: BooleanArray) {
        val xa = (zone[0] * w).toInt()
        val xb = min(w - 1, (zone[1] * w).toInt())
        val ya = (zone[2] * h).toInt()
        val yb = min(h - 1, (zone[3] * h).toInt())
        val seen = BooleanArray(w * h)
        var rim = IntArray(0)
        val queue = ArrayDeque<Int>()
        for (y in ya..yb) {
            for (x in xa..xb) {
                val start = y * w + x
                if (seen[start] || !isLight(pixels[start])) continue
                queue.clear()
                queue.add(start)
                seen[start] = true
                val cells = ArrayList<Int>()
                while (queue.isNotEmpty()) {
                    val i = queue.removeFirst()
                    cells.add(i)
                    val cx = i % w
                    val cy = i / w
                    if (cx > xa && !seen[i - 1] && isLight(pixels[i - 1])) {
                        seen[i - 1] = true
                        queue.add(i - 1)
                    }
                    if (cx < xb && !seen[i + 1] && isLight(pixels[i + 1])) {
                        seen[i + 1] = true
                        queue.add(i + 1)
                    }
                    if (cy > ya && !seen[i - w] && isLight(pixels[i - w])) {
                        seen[i - w] = true
                        queue.add(i - w)
                    }
                    if (cy < yb && !seen[i + w] && isLight(pixels[i + w])) {
                        seen[i + w] = true
                        queue.add(i + w)
                    }
                }
                if (cells.size > rim.size) rim = cells.toIntArray()
            }
        }
        if (rim.size < 80) return
        var sx = 0.0
        var sy = 0.0
        val onRim = BooleanArray(w * h)
        for (i in rim) {
            onRim[i] = true
            sx += i % w
            sy += i / w
        }
        val cx = (sx / rim.size).toFloat()
        val cy = (sy / rim.size).toFloat()
        val radii = ArrayList<Float>()
        for (i in rim) {
            val x = i % w
            val y = i / w
            if (touchesDark(pixels, w, h, x, y, onRim)) {
                val dx = x - cx
                val dy = y - cy
                radii.add(kotlin.math.sqrt(dx * dx + dy * dy))
            }
        }
        if (radii.size < 20) return
        radii.sort()
        val radius = radii[radii.size / 2]
        for (y in ya..yb) {
            for (x in xa..xb) {
                val dx = x - cx
                val dy = y - cy
                val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                if (dist >= radius && dist <= radius + 2f && isDark(pixels[y * w + x])) {
                    mark[y * w + x] = true
                }
            }
        }
    }

    /** Two-pixel stripe on the inner sidewall. Straight, and only where the rubber is. */
    private fun paintFace(
        pixels: IntArray,
        w: Int,
        h: Int,
        zone: FloatArray,
        mark: BooleanArray,
        towardCenter: Int,
    ) {
        val xa = (zone[0] * w).toInt()
        val xb = min(w - 1, (zone[1] * w).toInt())
        val ya = (zone[2] * h).toInt()
        val yb = min(h - 1, (zone[3] * h).toInt())
        val ys = ArrayList<Int>()
        val edges = ArrayList<Int>()
        for (y in ya..yb) {
            val run = outerRun(pixels, w, y, xa, xb, towardCenter > 0) ?: continue
            val edge = if (towardCenter > 0) run[1] else run[0]
            if (edge <= xa + 4 || edge >= xb - 4) continue
            ys.add(y)
            edges.add(edge)
        }
        if (edges.size < 8) return
        val bins = HashMap<Int, Int>()
        for (edge in edges) bins[edge / 2] = (bins[edge / 2] ?: 0) + 1
        val mode = (bins.maxByOrNull { it.value } ?: return).key * 2
        val near = edges.filter { kotlin.math.abs(it - mode) <= 3 }.sorted()
        if (near.size < 8) return
        val med = near[near.size / 2]
        var yA = Int.MAX_VALUE
        var yB = Int.MIN_VALUE
        for (i in edges.indices) {
            if (kotlin.math.abs(edges[i] - med) > 3) continue
            yA = min(yA, ys[i])
            yB = maxOf(yB, ys[i])
        }
        while (yA > ya && rubber(pixels, w, med, yA - 1, ya, yb)) yA--
        while (yB < yb && rubber(pixels, w, med, yB + 1, ya, yb)) yB++
        for (y in yA..yB) {
            val intoRubber = med - towardCenter
            if (rubber(pixels, w, med, y, ya, yb)) mark[y * w + med] = true
            if (rubber(pixels, w, intoRubber, y, ya, yb)) mark[y * w + intoRubber] = true
        }
    }

    /** Thin line on the left and right side of each tyre seen from above. Not a ring around it. */
    private fun paintTop(pixels: IntArray, w: Int, h: Int, zone: FloatArray, mark: BooleanArray) {
        val xa = (zone[0] * w).toInt()
        val xb = min(w - 1, (zone[1] * w).toInt())
        val ya = (zone[2] * h).toInt()
        val yb = min(h - 1, (zone[3] * h).toInt())
        val ys = ArrayList<Int>()
        val lefts = ArrayList<Int>()
        val rights = ArrayList<Int>()
        val outerLeft = zone[0] < 0.5f
        for (y in ya..yb) {
            val run = outerRun(pixels, w, y, xa, xb, outerLeft) ?: continue
            if (run[1] - run[0] > 55) continue
            ys.add(y)
            lefts.add(run[0])
            rights.add(run[1])
        }
        if (ys.size < 12) return
        val medL = lefts.sorted()[lefts.size / 2]
        val medR = rights.sorted()[rights.size / 2]
        if (medR - medL !in 14..55) return
        var yA = Int.MAX_VALUE
        var yB = Int.MIN_VALUE
        var kept = 0
        for (i in ys.indices) {
            if (kotlin.math.abs(lefts[i] - medL) > 3 || kotlin.math.abs(rights[i] - medR) > 3) continue
            kept++
            yA = min(yA, ys[i])
            yB = maxOf(yB, ys[i])
        }
        if (kept < 12) return
        for (y in yA..yB) {
            for (col in intArrayOf(medL, medL + 1, medR - 1, medR)) {
                if (col !in 0 until w) continue
                val p = pixels[y * w + col]
                if (!isChromatic(p) && isOpaque(p) && (isDark(p) || isLight(p))) mark[y * w + col] = true
            }
        }
    }

    /** Widest dark run on this row, the one nearest the outside of the car. Returns start, end. */
    private fun outerRun(pixels: IntArray, w: Int, y: Int, xa: Int, xb: Int, outerLeft: Boolean): IntArray? {
        var bestStart = -1
        var bestEnd = -1
        var x = xa
        val row = y * w
        while (x <= xb) {
            if (!isDark(pixels[row + x])) {
                x++
                continue
            }
            val start = x
            while (x <= xb && isDark(pixels[row + x])) x++
            val end = x - 1
            if (end - start + 1 < 12) continue
            val better = bestStart < 0 || if (outerLeft) start < bestStart else end > bestEnd
            if (better) {
                bestStart = start
                bestEnd = end
            }
        }
        if (bestStart < 0) return null
        return intArrayOf(bestStart, bestEnd)
    }

    private fun rubber(pixels: IntArray, w: Int, x: Int, y: Int, ya: Int, yb: Int): Boolean {
        if (x !in 0 until w || y !in ya..yb) return false
        val p = pixels[y * w + x]
        return isOpaque(p) && !isChromatic(p) && (isDark(p) || isLight(p))
    }

    private fun touchesDark(pixels: IntArray, w: Int, h: Int, x: Int, y: Int, onRim: BooleanArray): Boolean {
        for (dy in -1..1) {
            val yy = y + dy
            if (yy !in 0 until h) continue
            for (dx in -1..1) {
                if (dx == 0 && dy == 0) continue
                val xx = x + dx
                if (xx !in 0 until w) continue
                val i = yy * w + xx
                if (!onRim[i] && isDark(pixels[i])) return true
            }
        }
        return false
    }

    private fun isDark(c: Int): Boolean {
        if (c ushr 24 <= 140) return false
        return (c shr 16 and 255) < 105 && (c shr 8 and 255) < 105 && (c and 255) < 105
    }

    private fun isLight(c: Int): Boolean {
        if (c ushr 24 <= 140) return false
        val r = c shr 16 and 255
        val g = c shr 8 and 255
        val b = c and 255
        val mx = maxOf(r, g, b)
        val mn = minOf(r, g, b)
        return mn > 140 && mx - mn < 55
    }

    private fun isChromatic(c: Int): Boolean {
        if (c ushr 24 <= 80) return false
        val r = c shr 16 and 255
        val g = c shr 8 and 255
        val b = c and 255
        return maxOf(r, g, b) - minOf(r, g, b) > 42 && maxOf(r, g, b) > 60
    }

    private fun isOpaque(c: Int): Boolean = c ushr 24 > 80
}
