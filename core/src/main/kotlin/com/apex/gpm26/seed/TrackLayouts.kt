package com.apex.gpm26.seed

import com.apex.gpm26.model.TrackPoint
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/**
 * Original circuit silhouettes, one per round. These are not licensed track
 * maps. Straights stay straight, corners are filleted, and the sketch keeps
 * its own aspect ratio instead of being stretched into one shared box.
 */
object TrackLayouts {

    fun outline(round: Int, street: Boolean): List<TrackPoint> {
        val index = (round - 1).mod(sketches.size)
        return sketches[index](street)
    }

    fun positionOn(outline: List<TrackPoint>, lapFraction: Double): Pair<TrackPoint, Float> {
        if (outline.size < 2) return TrackPoint(0.5f, 0.5f) to 0f
        val t = lapFraction.coerceIn(0.0, 0.999999)
        val scaled = t * outline.size
        val i = scaled.toInt().coerceIn(0, outline.size - 1)
        val j = (i + 1) % outline.size
        val local = (scaled - i).toFloat()
        val a = outline[i]
        val b = outline[j]
        val x = a.x + (b.x - a.x) * local
        val y = a.y + (b.y - a.y) * local
        val heading = atan2((b.y - a.y).toDouble(), (b.x - a.x).toDouble()).toFloat()
        return TrackPoint(x, y) to heading
    }

    private val sketches: List<(Boolean) -> List<TrackPoint>> = listOf(
        // 1 Port Phillip — long waterfront, squared harbour end
        { street -> corners(4f, street, 6, 34, 72, 28, 98, 34, 98, 58, 70, 66, 34, 80, 10, 68, 6, 50) },
        // 2 Yangtze — horizontal peanut, narrow waist
        { street -> corners(8f, street, 40, 36, 22, 24, 6, 42, 8, 62, 26, 76, 44, 58, 60, 58, 78, 76, 96, 60, 94, 38, 76, 22, 56, 34) },
        // 3 Ise — three long sweepers
        { street -> corners(18f, street, 16, 26, 88, 20, 72, 84, 14, 76) },
        // 4 Sakhir — outer rectangle with a square nose on the right
        { street -> corners(5f, street, 12, 22, 72, 22, 72, 38, 98, 38, 98, 64, 72, 64, 72, 82, 12, 82) },
        // 5 Red Sea — long S with a wide infield, not a pinched bowtie
        { street -> corners(8f, street, 6, 36, 32, 22, 58, 40, 84, 20, 114, 36, 122, 58, 114, 64, 84, 48, 58, 68, 32, 50, 6, 64) },
        // 6 Biscayne — stadium horseshoe, slot opening at the bottom
        { street -> corners(6f, street, 14, 16, 86, 16, 86, 84, 62, 84, 62, 38, 34, 38, 34, 84, 14, 84) },
        // 7 Saint Lawrence — island loop with one sharp chicane
        { street -> corners(7f, street, 10, 46, 34, 28, 72, 26, 96, 44, 92, 66, 70, 72, 58, 92, 44, 70, 12, 64) },
        // 8 Riviera — tight harbour stairs, almost all right angles
        { street -> corners(3.2f, street, 8, 8, 34, 8, 34, 26, 64, 26, 64, 8, 96, 8, 96, 44, 66, 44, 66, 76, 32, 76, 32, 52, 8, 52) },
        // 9 Catalunya — long stick and a separate loop at the far end
        { street -> corners(5f, street, 6, 34, 56, 34, 76, 16, 100, 34, 98, 58, 74, 74, 52, 58, 52, 50, 6, 50) },
        // 10 Styria — tall serpentine, spine kept clear of the U-turns
        { street -> corners(3.5f, street, 8, 2, 56, 2, 56, 24, 26, 24, 26, 46, 56, 46, 56, 68, 26, 68, 26, 90, 56, 90, 56, 112, 8, 112) },
        // 11 Northampton — five fast sides, flats left visible
        { street -> corners(7f, street, 50, 6, 94, 34, 80, 86, 20, 86, 6, 34) },
        // 12 Ardennes — long straight, one open dogleg, infield stays wide
        { street -> corners(8f, street, 4, 28, 46, 24, 64, 46, 124, 36, 132, 62, 124, 70, 64, 78, 46, 56, 4, 60) },
        // 13 Budapest — scalloped bowl, five lobes
        { street -> polar(street, lobes = 5, amp = 11f, base = 38f) },
        // 14 North Sea — D: dead straight on the left, one bulging bank
        { street -> corners(3.2f, street, 22, 14, 22, 86, 50, 94, 82, 74, 94, 46, 70, 16) },
        // 15 Lombardy — triangle with a spike on every side
        { street -> corners(3.5f, street, 50, 12, 74, 38, 100, 28, 82, 56, 94, 82, 50, 102, 8, 82, 2, 44, 26, 36) },
        // 16 Madrid — city square with a slot cut into one side
        { street -> corners(3.5f, street, 12, 12, 88, 12, 88, 88, 12, 88, 12, 58, 50, 58, 50, 38, 12, 38) },
        // 17 Caspian — two long parallels and a small stepped castle
        { street -> corners(3.5f, street, 4, 40, 102, 40, 102, 48, 122, 48, 122, 68, 102, 68, 102, 80, 86, 80, 86, 58, 4, 58) },
        // 18 Lion City — street cross
        { street -> corners(3.5f, street, 36, 4, 64, 4, 64, 36, 96, 36, 96, 64, 64, 64, 64, 96, 36, 96, 36, 64, 4, 64, 4, 36, 36, 36) },
        // 19 Texas — one straight, then three esses coming back
        { street -> corners(5f, street, 6, 28, 116, 24, 118, 42, 92, 82, 70, 40, 48, 82, 26, 40, 8, 74) },
        // 20 Mexico — plain plateau with a single hairpin thumb
        { street -> corners(4.5f, street, 14, 30, 34, 30, 40, 6, 64, 6, 70, 30, 92, 30, 92, 82, 14, 82) },
        // 21 Sao Paulo — two stacked lobes on one spine
        { street -> corners(4f, street, 14, 8, 52, 8, 76, 24, 52, 40, 24, 40, 24, 58, 54, 58, 80, 74, 52, 96, 14, 96) },
        // 22 Nevada — thin strip, barely any corner at all
        { street -> corners(5f, street, 2, 40, 74, 36, 148, 44, 148, 66, 74, 70, 2, 56) },
        // 23 Qatar — round body, one sharp nose
        { street -> varied(street, 108f, 50f, 1.5f, 86f, 74f, 14f, 58f, 88f, 16f, 28f, 76f, 16f, 14f, 50f, 16f, 28f, 24f, 16f, 58f, 12f, 16f, 86f, 26f, 14f) },
        // 24 Marina — fish-hook J
        { street -> corners(5f, street, 58, 8, 90, 8, 92, 44, 78, 68, 50, 84, 26, 78, 12, 60, 24, 46, 46, 54, 52, 34, 38, 12) },
    )

    private fun corners(radius: Float, street: Boolean, vararg xy: Int): List<TrackPoint> {
        val tightened = if (street) radius * 0.85f else radius
        val raw = ArrayList<Corner>(xy.size / 2)
        var i = 0
        while (i < xy.size) {
            raw += Corner(xy[i].toFloat(), xy[i + 1].toFloat(), tightened)
            i += 2
        }
        return finish(fillet(raw), street)
    }

    /** x, y, corner radius, repeated. Radius is already the design value. */
    private fun varied(street: Boolean, vararg xyr: Float): List<TrackPoint> {
        val scale = if (street) 0.85f else 1f
        val raw = ArrayList<Corner>(xyr.size / 3)
        var i = 0
        while (i < xyr.size) {
            raw += Corner(xyr[i], xyr[i + 1], xyr[i + 2] * scale)
            i += 3
        }
        return finish(fillet(raw), street)
    }

    private fun polar(street: Boolean, lobes: Int, amp: Float, base: Float): List<TrackPoint> {
        val n = 180
        val raw = ArrayList<V>(n)
        for (i in 0 until n) {
            val t = (i.toFloat() / n) * (PI.toFloat() * 2f)
            val r = base + amp * sin(lobes * t)
            raw += V(cos(t) * r, sin(t) * r)
        }
        return finish(raw, street)
    }

    private fun finish(raw: List<V>, street: Boolean): List<TrackPoint> {
        val count = if (street) 160 else 140
        val spaced = resampleClosed(raw, count)
        return fit(startOnStraight(spaced))
    }

    private data class Corner(val x: Float, val y: Float, val radius: Float)

    private data class V(val x: Float, val y: Float) {
        operator fun plus(o: V) = V(x + o.x, y + o.y)
        operator fun minus(o: V) = V(x - o.x, y - o.y)
        operator fun times(s: Float) = V(x * s, y * s)
        fun len() = kotlin.math.hypot(x.toDouble(), y.toDouble()).toFloat()
        fun norm(): V {
            val l = len()
            return if (l < 1e-4f) this else V(x / l, y / l)
        }
    }

    private fun fillet(corners: List<Corner>): List<V> {
        val n = corners.size
        val out = ArrayList<V>(n * 8)
        for (i in 0 until n) {
            val a = V(corners[(i - 1 + n) % n].x, corners[(i - 1 + n) % n].y)
            val b = V(corners[i].x, corners[i].y)
            val c = V(corners[(i + 1) % n].x, corners[(i + 1) % n].y)
            val radius = corners[i].radius
            val inDir = (b - a).norm()
            val outDir = (c - b).norm()
            val cross = inDir.x * outDir.y - inDir.y * outDir.x
            val dot = (inDir.x * outDir.x + inDir.y * outDir.y).coerceIn(-1f, 1f)
            val delta = atan2(cross, dot)
            val absDelta = abs(delta)
            if (absDelta < 0.18f || radius < 0.4f) {
                out += b
                continue
            }
            val tanHalf = tan(absDelta / 2f)
            if (tanHalf < 1e-3f) {
                out += b
                continue
            }
            val edge = minOf((b - a).len(), (c - b).len())
            val usedT = minOf(radius * tanHalf, edge * 0.46f)
            val usedR = usedT / tanHalf
            val pIn = b - inDir * usedT
            val pOut = b + outDir * usedT
            val normal = if (cross >= 0f) V(-inDir.y, inDir.x) else V(inDir.y, -inDir.x)
            val center = pIn + normal * usedR
            val start = atan2(pIn.y - center.y, pIn.x - center.x)
            val end = atan2(pOut.y - center.y, pOut.x - center.x)
            var sweep = end - start
            if (cross >= 0f && sweep < 0f) sweep += (PI * 2).toFloat()
            if (cross < 0f && sweep > 0f) sweep -= (PI * 2).toFloat()
            val steps = kotlin.math.ceil(abs(sweep) / Math.toRadians(7.0)).toInt().coerceIn(2, 24)
            for (s in 0..steps) {
                val ang = start + sweep * (s / steps.toFloat())
                out += V(center.x + usedR * cos(ang), center.y + usedR * sin(ang))
            }
        }
        return out
    }

    private fun resampleClosed(pts: List<V>, count: Int): List<V> {
        val n = pts.size
        val cum = FloatArray(n + 1)
        for (i in 0 until n) {
            cum[i + 1] = cum[i] + (pts[(i + 1) % n] - pts[i]).len()
        }
        val total = cum[n].coerceAtLeast(1e-3f)
        val out = ArrayList<V>(count)
        var seg = 0
        for (k in 0 until count) {
            val target = total * k / count
            while (seg < n - 1 && cum[seg + 1] < target) seg++
            val length = (cum[seg + 1] - cum[seg]).coerceAtLeast(1e-4f)
            val f = ((target - cum[seg]) / length).coerceIn(0f, 1f)
            val a = pts[seg]
            val b = pts[(seg + 1) % n]
            out += a + (b - a) * f
        }
        return out
    }

    private fun startOnStraight(pts: List<V>): List<V> {
        val n = pts.size
        if (n < 8) return pts
        val straight = BooleanArray(n) { i ->
            val a = pts[(i + n - 1) % n]
            val b = pts[i]
            val c = pts[(i + 1) % n]
            val u = (b - a).norm()
            val v = (c - b).norm()
            val cross = u.x * v.y - u.y * v.x
            val dot = (u.x * v.x + u.y * v.y).coerceIn(-1f, 1f)
            abs(atan2(cross, dot)) < 0.22f
        }
        var bestStart = 0
        var bestLen = -1
        var i = 0
        while (i < n) {
            if (!straight[i]) {
                i++
                continue
            }
            var j = i
            while (j < n && straight[j]) j++
            if (j - i > bestLen) {
                bestLen = j - i
                bestStart = i
            }
            i = j
        }
        var head = 0
        while (head < n && straight[head]) head++
        var tail = 0
        while (tail < n && straight[n - 1 - tail]) tail++
        if (head > 0 && tail > 0 && head + tail < n && head + tail > bestLen) {
            bestLen = head + tail
            bestStart = n - tail
        }
        if (bestLen < 4) return pts
        val mid = (bestStart + bestLen / 2) % n
        if (mid == 0) return pts
        return pts.drop(mid) + pts.take(mid)
    }

    private fun fit(src: List<V>): List<TrackPoint> {
        val minX = src.minOf { it.x }
        val maxX = src.maxOf { it.x }
        val minY = src.minOf { it.y }
        val maxY = src.maxOf { it.y }
        val w = (maxX - minX).coerceAtLeast(0.01f)
        val h = (maxY - minY).coerceAtLeast(0.01f)
        val pad = 0.08f
        val scale = minOf((1f - 2f * pad) / w, (1f - 2f * pad) / h)
        val ox = (1f - w * scale) / 2f
        val oy = (1f - h * scale) / 2f
        return src.map { TrackPoint(ox + (it.x - minX) * scale, oy + (it.y - minY) * scale) }
    }
}
