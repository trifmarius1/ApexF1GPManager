package com.apex.gpm26

import com.apex.gpm26.model.TrackPoint
import com.apex.gpm26.seed.SeedData
import com.apex.gpm26.seed.TrackLayouts
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Font
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.min
import kotlin.math.sqrt

class TrackLayoutTest {
    @Test
    fun everyRoundHasItsOwnSketch() {
        val circuits = SeedData.circuits
        assertEquals(24, circuits.size)
        writeContactSheet(circuits)

        val aspects = circuits.map { aspect(it.outline) }
        circuits.forEach { circuit ->
            assertTrue(circuit.outline.size >= 80, "${circuit.id} too few points ${circuit.outline.size}")
            assertTrue(circuit.outline.all { it.x.isFinite() && it.y.isFinite() }, circuit.id)
            assertTrue(circuit.outline.all { it.x in 0.02f..0.98f && it.y in 0.02f..0.98f }, circuit.id)
            val (p0, _) = TrackLayouts.positionOn(circuit.outline, 0.0)
            val (p1, heading) = TrackLayouts.positionOn(circuit.outline, 0.25)
            assertTrue(abs(p0.x - p1.x) + abs(p0.y - p1.y) > 0.05f, circuit.id)
            assertTrue(heading.isFinite(), circuit.id)
            val crossing = firstCrossing(circuit.outline)
            assertTrue(crossing == null, "${circuit.id} crosses itself at $crossing")
        }

        assertTrue(aspects.max() / aspects.min() > 2.4f, "aspects collapsed: $aspects")
        assertTrue(aspects.count { it > 1.8f } >= 3, "need several long tracks: $aspects")
        assertTrue(aspects.any { it < 0.85f }, "mountain round should stay tall: $aspects")
        assertTrue(aspect(SeedData.circuit(22).outline) > 3.2f, "Nevada strip was stretched square")
        assertTrue(aspect(SeedData.circuit(10).outline) < 0.9f, "Styria was stretched square")
        assertTrue(aspect(SeedData.circuit(18).outline) in 0.85f..1.18f, "Lion City cross should stay square")

        val signatures = circuits.map { it.id to signature(it.outline) }
        var closest = Float.MAX_VALUE
        var closestPair = ""
        for (i in signatures.indices) {
            for (j in i + 1 until signatures.size) {
                val d = signatureDistance(signatures[i].second, signatures[j].second)
                if (d < closest) {
                    closest = d
                    closestPair = "${signatures[i].first} vs ${signatures[j].first}"
                }
            }
        }
        println("closest sketches $closestPair rms=$closest")
        println("aspects=" + circuits.mapIndexed { i, c -> "${c.shortName}:${"%.2f".format(aspects[i])}" })
        // Identical smoothed ovals landed near 0.05. The closest intentional pair
        // (flat-backed D vs pointed teardrop) sits just under 0.10.
        assertTrue(closest > 0.08f, "sketches too alike: $closestPair rms=$closest")
    }

    private fun aspect(outline: List<TrackPoint>): Float {
        val w = outline.maxOf { it.x } - outline.minOf { it.x }
        val h = outline.maxOf { it.y } - outline.minOf { it.y }
        return w / h.coerceAtLeast(1e-3f)
    }

    private fun signature(outline: List<TrackPoint>): FloatArray {
        val n = 48
        return FloatArray(n) { k ->
            val i = k * outline.size / n
            val a = outline[(i - 1 + outline.size) % outline.size]
            val b = outline[i]
            val c = outline[(i + 1) % outline.size]
            val inx = b.x - a.x
            val iny = b.y - a.y
            val outx = c.x - b.x
            val outy = c.y - b.y
            atan2(inx * outy - iny * outx, inx * outx + iny * outy)
        }
    }

    private fun signatureDistance(a: FloatArray, b: FloatArray): Float {
        val n = a.size
        var best = Float.MAX_VALUE
        for (shift in 0 until n) {
            var acc = 0.0
            var mirror = 0.0
            for (i in 0 until n) {
                val d = a[i] - b[(i + shift) % n]
                acc += d * d
                val m = a[i] + b[(shift - i + n) % n]
                mirror += m * m
            }
            best = min(best, sqrt(acc / n).toFloat())
            best = min(best, sqrt(mirror / n).toFloat())
        }
        return best
    }

    private fun firstCrossing(outline: List<TrackPoint>): String? {
        val n = outline.size
        for (i in 0 until n) {
            val j0 = (i + 2) % n
            val j1 = (i - 2 + n) % n
            for (j in 0 until n) {
                if (j == i || j == (i + 1) % n || j == (i + n - 1) % n) continue
                if (j == j0 || (j + 1) % n == i) continue
                if (j == j1) continue
                val a = outline[i]
                val b = outline[(i + 1) % n]
                val c = outline[j]
                val d = outline[(j + 1) % n]
                if (segmentsCross(a, b, c, d)) return "$i-$j"
            }
        }
        return null
    }

    private fun segmentsCross(a: TrackPoint, b: TrackPoint, c: TrackPoint, d: TrackPoint): Boolean {
        fun cross(px: Float, py: Float, qx: Float, qy: Float, rx: Float, ry: Float) =
            (qx - px) * (ry - py) - (qy - py) * (rx - px)
        val c1 = cross(a.x, a.y, b.x, b.y, c.x, c.y)
        val c2 = cross(a.x, a.y, b.x, b.y, d.x, d.y)
        val c3 = cross(c.x, c.y, d.x, d.y, a.x, a.y)
        val c4 = cross(c.x, c.y, d.x, d.y, b.x, b.y)
        if (abs(c1) < 1e-5f || abs(c2) < 1e-5f || abs(c3) < 1e-5f || abs(c4) < 1e-5f) return false
        return (c1 > 0f) != (c2 > 0f) && (c3 > 0f) != (c4 > 0f)
    }

    private fun writeContactSheet(circuits: List<com.apex.gpm26.model.Circuit>) {
        val cols = 6
        val rows = 4
        val cellW = 240
        val cellH = 210
        val image = BufferedImage(cols * cellW, rows * cellH, BufferedImage.TYPE_INT_RGB)
        val g = image.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.color = Color(0x101410)
        g.fillRect(0, 0, image.width, image.height)
        g.font = Font(Font.SANS_SERIF, Font.PLAIN, 14)
        circuits.forEachIndexed { index, circuit ->
            val col = index % cols
            val row = index / cols
            val left = col * cellW
            val top = row * cellH
            g.color = Color(0x102010)
            g.fillRect(left + 8, top + 8, cellW - 16, cellH - 36)
            val path = java.awt.geom.Path2D.Float()
            circuit.outline.forEachIndexed { i, p ->
                val x = left + 16 + p.x * (cellW - 32)
                val y = top + 16 + p.y * (cellH - 52)
                if (i == 0) path.moveTo(x.toDouble(), y.toDouble()) else path.lineTo(x.toDouble(), y.toDouble())
            }
            path.closePath()
            val ribbon = min(cellW, cellH) * 0.045f
            g.stroke = BasicStroke(ribbon + 10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
            g.color = Color(0x1A3A1A)
            g.draw(path)
            g.stroke = BasicStroke(ribbon, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
            g.color = Color(0x3A3A42)
            g.draw(path)
            g.color = Color(0xE8E8E8)
            val s0 = circuit.outline.first()
            g.fillOval(
                (left + 16 + s0.x * (cellW - 32) - 3).toInt(),
                (top + 16 + s0.y * (cellH - 52) - 3).toInt(),
                6,
                6,
            )
            g.color = Color(0xF2F2F2)
            g.drawString("${circuit.round} ${circuit.shortName}", left + 12, top + cellH - 12)
        }
        g.dispose()
        val out = File("build/reports/track-sketches.png")
        out.parentFile.mkdirs()
        ImageIO.write(image, "png", out)
        println("wrote ${out.absolutePath}")
    }
}
