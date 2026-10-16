package com.apex.gpm26

import com.apex.gpm26.model.TyreCompound
import com.apex.gpm26.seed.SeedData
import com.apex.gpm26.visual.OpenWheelCar
import com.apex.gpm26.visual.TyreLivery
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.awt.Color
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.abs

class OpenWheelCarTest {

    @Test
    fun everyConstructorPaintsItsOwnColours() {
        SeedData.teams.forEach { team ->
            val primary = hex(team.primary)
            val secondary = hex(team.secondary)
            val accent = hex(team.accent)
            assertEquals(primary, OpenWheelCar.colorFor(OpenWheelCar.Slot.BODY, primary, secondary, accent, 0))
            assertEquals(secondary, OpenWheelCar.colorFor(OpenWheelCar.Slot.NOSE, primary, secondary, accent, 0))
            assertEquals(secondary, OpenWheelCar.colorFor(OpenWheelCar.Slot.WING, primary, secondary, accent, 0))
            assertEquals(accent, OpenWheelCar.colorFor(OpenWheelCar.Slot.ACCENT, primary, secondary, accent, 0))
            val faces = OpenWheelCar.project(32f, primary, secondary, accent, TyreLivery.argb(TyreCompound.C3), 28f)
            assertTrue(faces.any { it.slot == OpenWheelCar.Slot.BODY }, team.id)
            assertTrue(faces.any { it.slot == OpenWheelCar.Slot.NOSE || it.slot == OpenWheelCar.Slot.WING }, team.id)
        }
    }

    @Test
    fun everyCompoundStaysItsOwnColourOnTheSidewall() {
        val primary = 0xFF222222.toInt()
        TyreCompound.entries.forEach { compound ->
            val tyre = TyreLivery.argb(compound)
            val faces = OpenWheelCar.project(20f, primary, 0xFF888888.toInt(), 0xFFFFFFFF.toInt(), tyre, 28f)
            val sidewall = faces.first { it.slot == OpenWheelCar.Slot.TYRE }
            assertCloserToOwnColour(sidewall.color, compound)
        }
        assertEquals(0xFFF5F5F5.toInt(), TyreLivery.argb(TyreCompound.C3))
        assertEquals(0xFFE10600.toInt(), TyreLivery.argb(TyreCompound.C6))
        assertEquals(0xFF30D158.toInt(), TyreLivery.argb(TyreCompound.INTERMEDIATE))
        assertEquals(0xFF1A73E8.toInt(), TyreLivery.argb(TyreCompound.WET))
    }

    @Test
    fun carIsVisibleThroughAFullTurn() {
        val tyre = TyreLivery.argb(TyreCompound.WET)
        val yawZero = noseX(0f)
        val yawHalf = noseX(180f)
        val yawQuarter = noseX(90f)
        assertTrue(yawZero > yawHalf, "nose should swap sides from 0° to 180°, got $yawZero vs $yawHalf")
        assertTrue(abs(yawQuarter) < abs(yawZero), "front view should centre the nose")
        listOf(28f, 74f).forEach { elevation ->
            for (step in 0 until 8) {
                val yaw = step * 45f
                val faces = OpenWheelCar.project(yaw, 0xFFFF8000.toInt(), 0xFF000000.toInt(), 0xFF47C7FC.toInt(), tyre, elevation)
                val tyres = faces.filter { it.slot == OpenWheelCar.Slot.TYRE || it.slot == OpenWheelCar.Slot.TREAD }
                assertTrue(tyres.any { area(it.points) > 0.0008f }, "no tyre at yaw $yaw elev $elevation")
                assertTrue(faces.any { it.slot == OpenWheelCar.Slot.BODY && area(it.points) > 0.001f }, "no body at yaw $yaw")
                faces.forEach { face ->
                    face.points.forEach { (x, y) ->
                        assertTrue(x.isFinite() && y.isFinite())
                        assertTrue(abs(x) < 1.6f && abs(y) < 1.6f, "clipped at yaw $yaw ($x,$y)")
                    }
                }
            }
        }
        writeSheet()
    }

    private fun noseX(yaw: Float): Float {
        val faces = OpenWheelCar.project(yaw, 0xFFFF8000.toInt(), 0xFF111111.toInt(), 0xFF47C7FC.toInt(), TyreLivery.argb(TyreCompound.C3))
        val pts = faces.filter { it.slot == OpenWheelCar.Slot.NOSE }.flatMap { it.points }
        assertTrue(pts.isNotEmpty(), "nose hidden at $yaw")
        return pts.map { it.first }.average().toFloat()
    }

    private fun assertCloserToOwnColour(sample: Int, compound: TyreCompound) {
        val own = rgbDistance(sample, TyreLivery.argb(compound))
        TyreCompound.entries.filter { it != compound }.forEach { other ->
            val otherDist = rgbDistance(sample, TyreLivery.argb(other))
            assertTrue(own < otherDist, "$compound sample looked more like $other ($own vs $otherDist)")
        }
    }

    private fun rgbDistance(a: Int, b: Int): Int {
        val dr = (a shr 16 and 255) - (b shr 16 and 255)
        val dg = (a shr 8 and 255) - (b shr 8 and 255)
        val db = (a and 255) - (b and 255)
        return dr * dr + dg * dg + db * db
    }

    private fun area(points: List<Pair<Float, Float>>): Float {
        var sum = 0f
        for (i in points.indices) {
            val p = points[i]
            val q = points[(i + 1) % points.size]
            sum += p.first * q.second - q.first * p.second
        }
        return abs(sum) * 0.5f
    }

    private fun hex(raw: String): Int {
        val cleaned = raw.removePrefix("#")
        return (0xFF000000 or cleaned.toLong(16)).toInt()
    }

    private fun writeSheet() {
        val compounds = listOf(TyreCompound.C3, TyreCompound.C6, TyreCompound.INTERMEDIATE, TyreCompound.WET)
        val yaws = listOf(18f, 90f, 180f, 270f)
        val cellW = 180
        val cellH = 150
        val cols = compounds.size
        val rows = SeedData.teams.size
        val image = BufferedImage(cols * cellW, rows * cellH * 2, BufferedImage.TYPE_INT_RGB)
        val g = image.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.color = Color(0x101418)
        g.fillRect(0, 0, image.width, image.height)
        SeedData.teams.forEachIndexed { row, team ->
            compounds.forEachIndexed { col, compound ->
                drawCell(g, col * cellW, row * cellH, cellW, cellH, team.primary, team.secondary, team.accent, compound, 24f, 30f)
                g.color = Color.WHITE
                g.drawString("${team.name.substringBefore(' ')} ${compound.code}", col * cellW + 8, row * cellH + 16)
                drawCell(
                    g,
                    col * cellW,
                    (rows + row) * cellH,
                    cellW,
                    cellH,
                    team.primary,
                    team.secondary,
                    team.accent,
                    compound,
                    yaws[col],
                    36f,
                )
                g.color = Color.WHITE
                g.drawString("${yaws[col].toInt()}° ${compound.code}", col * cellW + 8, (rows + row) * cellH + 16)
            }
        }
        g.dispose()
        val out = File("build/reports/constructor-cars.png")
        out.parentFile.mkdirs()
        ImageIO.write(image, "png", out)
        println("wrote ${out.absolutePath}")
    }

    private fun drawCell(
        g: Graphics2D,
        left: Int,
        top: Int,
        w: Int,
        h: Int,
        primary: String,
        secondary: String,
        accent: String,
        compound: TyreCompound,
        yaw: Float,
        elevation: Float,
    ) {
        val faces = OpenWheelCar.project(yaw, hex(primary), hex(secondary), hex(accent), TyreLivery.argb(compound), elevation)
        val cx = left + w / 2
        val cy = top + h / 2 + 8
        val scale = 62f
        faces.forEach { face ->
            val xs = face.points.map { (cx + it.first * scale).toInt() }.toIntArray()
            val ys = face.points.map { (cy - it.second * scale).toInt() }.toIntArray()
            g.color = Color(face.color, true)
            g.fillPolygon(xs, ys, xs.size)
        }
    }
}
