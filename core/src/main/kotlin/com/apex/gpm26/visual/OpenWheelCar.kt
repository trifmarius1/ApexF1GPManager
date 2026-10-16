package com.apex.gpm26.visual

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 2026-proportion open-wheel car.
 *
 * Public regulation shape used as the silhouette, not a real team's bodywork:
 * wheelbase at most 3.4 m, width about 1.9 m, front wing wider than the rear
 * wing, 18-inch wheels with the rear tyre wider than the front, two active
 * wing elements. Original liveries only — team colours are painted on, and
 * the four sidewalls take the compound colour.
 *
 * [project] orbits the car. Yaw 0 is a pure side view with the nose to the
 * right. A full turn is continuous, so every corner of the car can be faced
 * to the camera. Elevation 90 looks straight down, which is what the track map uses.
 */
object OpenWheelCar {

    enum class Slot { BODY, NOSE, WING, ACCENT, COCKPIT, TYRE, TREAD }

    data class DrawFace(
        val slot: Slot,
        val color: Int,
        val points: List<Pair<Float, Float>>,
        val depth: Float,
    )

    fun project(
        yawDeg: Float,
        primary: Int,
        secondary: Int,
        accent: Int,
        tyre: Int,
        elevationDeg: Float = 32f,
    ): List<DrawFace> {
        val yaw = Math.toRadians(yawDeg.toDouble())
        val elev = Math.toRadians(elevationDeg.toDouble().coerceIn(8.0, 89.0))
        val ce = cos(elev).toFloat()
        val se = sin(elev).toFloat()
        val cam = V3(0.35f * ce, -7.6f * ce, 1.1f + 7.4f * se)
        val target = V3(0f, 0f, 0.42f)
        val forward = (target - cam).norm()
        var right = forward.cross(V3(0f, 0f, 1f))
        if (right.len() < 1e-3f) right = forward.cross(V3(1f, 0f, 0f))
        right = right.norm()
        val up = right.cross(forward).norm()
        val cy = cos(yaw).toFloat()
        val sy = sin(yaw).toFloat()
        fun spin(p: V3) = V3(p.x * cy - p.y * sy, p.x * sy + p.y * cy, p.z)

        val out = ArrayList<DrawFace>(mesh.size)
        for (face in mesh) {
            val world = face.points.map { spin(it) }
            val a = world[0]
            val b = world[1]
            val c = world[2]
            val normal = (b - a).cross(c - a).norm()
            val mid = world.fold(V3(0f, 0f, 0f)) { acc, p -> acc + p } * (1f / world.size)
            val toCam = (cam - mid).norm()
            if (normal.dot(toCam) <= 0.04f) continue
            val projected = ArrayList<Pair<Float, Float>>(world.size)
            var depth = 0f
            for (p in world) {
                val rel = p - cam
                val z = rel.dot(forward).coerceAtLeast(0.25f)
                projected += (rel.dot(right) / z * 2.85f) to (rel.dot(up) / z * 2.85f)
                depth += z
            }
            val light = (normal.dot(V3(0.25f, -0.35f, 0.90f).norm())).coerceIn(0f, 1f)
            val base = colorFor(face.slot, primary, secondary, accent, tyre)
            val shade = if (face.slot == Slot.TYRE) 1f else 0.58f + 0.42f * light
            out += DrawFace(face.slot, TyreLivery.scale(base, shade), projected, depth / world.size)
        }
        out.sortByDescending { it.depth }
        return out
    }

    fun colorFor(slot: Slot, primary: Int, secondary: Int, accent: Int, tyre: Int): Int = when (slot) {
        Slot.BODY -> primary
        Slot.NOSE, Slot.WING -> secondary
        Slot.ACCENT -> accent
        Slot.COCKPIT -> 0xFF14141A.toInt()
        Slot.TYRE -> tyre
        Slot.TREAD -> TyreLivery.tread(tyre)
    }

    private data class V3(val x: Float, val y: Float, val z: Float) {
        operator fun plus(o: V3) = V3(x + o.x, y + o.y, z + o.z)
        operator fun minus(o: V3) = V3(x - o.x, y - o.y, z - o.z)
        operator fun times(s: Float) = V3(x * s, y * s, z * s)
        fun dot(o: V3) = x * o.x + y * o.y + z * o.z
        fun cross(o: V3) = V3(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x)
        fun len() = sqrt(dot(this))
        fun norm(): V3 {
            val l = len()
            return if (l < 1e-5f) this else this * (1f / l)
        }
    }

    private data class LocalFace(val slot: Slot, val points: List<V3>)

    private val mesh: List<LocalFace> = build()

    private fun build(): List<LocalFace> {
        val faces = ArrayList<LocalFace>(180)
        fun add(slot: Slot, pts: List<V3>) { faces += LocalFace(slot, pts) }
        fun box(slot: Slot, x0: Float, x1: Float, y0: Float, y1: Float, z0: Float, z1: Float) {
            add(slot, listOf(V3(x0, y0, z1), V3(x1, y0, z1), V3(x1, y1, z1), V3(x0, y1, z1)))
            add(slot, listOf(V3(x0, y1, z0), V3(x1, y1, z0), V3(x1, y0, z0), V3(x0, y0, z0)))
            add(slot, listOf(V3(x1, y0, z0), V3(x1, y1, z0), V3(x1, y1, z1), V3(x1, y0, z1)))
            add(slot, listOf(V3(x0, y1, z0), V3(x0, y1, z1), V3(x0, y0, z1), V3(x0, y0, z0)))
            add(slot, listOf(V3(x0, y1, z0), V3(x1, y1, z0), V3(x1, y1, z1), V3(x0, y1, z1)))
            add(slot, listOf(V3(x1, y0, z0), V3(x0, y0, z0), V3(x0, y0, z1), V3(x1, y0, z1)))
        }
        // Floor and chassis. Wheelbase is 3.30 m inside the 3.40 m limit.
        box(Slot.BODY, -1.55f, 1.15f, -0.62f, 0.62f, 0.10f, 0.22f)
        box(Slot.BODY, -0.85f, 0.95f, -0.58f, -0.16f, 0.22f, 0.48f)
        box(Slot.BODY, -0.85f, 0.95f, 0.16f, 0.58f, 0.22f, 0.48f)
        box(Slot.BODY, -1.35f, -0.15f, -0.28f, 0.28f, 0.28f, 0.62f)
        box(Slot.BODY, -0.15f, 0.72f, -0.22f, 0.22f, 0.30f, 0.58f)
        box(Slot.NOSE, 0.70f, 1.85f, -0.13f, 0.13f, 0.16f, 0.34f)
        box(Slot.NOSE, 1.55f, 2.05f, -0.08f, 0.08f, 0.14f, 0.26f)
        // Front wing, wider, three stacked elements. Rear wing is narrower and taller.
        box(Slot.WING, 1.95f, 2.28f, -0.80f, 0.80f, 0.12f, 0.18f)
        box(Slot.WING, 2.02f, 2.30f, -0.76f, 0.76f, 0.18f, 0.24f)
        box(Slot.WING, 2.08f, 2.32f, -0.70f, 0.70f, 0.24f, 0.30f)
        box(Slot.ACCENT, 1.98f, 2.30f, -0.86f, -0.78f, 0.10f, 0.36f)
        box(Slot.ACCENT, 1.98f, 2.30f, 0.78f, 0.86f, 0.10f, 0.36f)
        box(Slot.WING, -2.22f, -1.92f, -0.48f, 0.48f, 0.58f, 0.66f)
        box(Slot.WING, -2.18f, -1.90f, -0.46f, 0.46f, 0.72f, 0.82f)
        box(Slot.ACCENT, -2.24f, -1.88f, -0.52f, -0.46f, 0.40f, 0.88f)
        box(Slot.ACCENT, -2.24f, -1.88f, 0.46f, 0.52f, 0.40f, 0.88f)
        box(Slot.COCKPIT, 0.05f, 0.62f, -0.16f, 0.16f, 0.50f, 0.62f)
        box(Slot.ACCENT, 0.02f, 0.66f, -0.20f, 0.20f, 0.64f, 0.70f)
        box(Slot.ACCENT, 0.55f, 0.66f, -0.18f, 0.18f, 0.48f, 0.70f)
        wheel(faces, 1.45f, 0.78f, 0.33f, 0.33f, 0.15f)
        wheel(faces, 1.45f, -0.78f, 0.33f, 0.33f, 0.15f)
        wheel(faces, -1.85f, 0.74f, 0.36f, 0.36f, 0.19f)
        wheel(faces, -1.85f, -0.74f, 0.36f, 0.36f, 0.19f)
        return faces
    }

    private fun wheel(into: MutableList<LocalFace>, cx: Float, cy: Float, cz: Float, radius: Float, halfWidth: Float) {
        val n = 12
        for (i in 0 until n) {
            val a0 = (Math.PI * 2.0 * i / n).toFloat()
            val a1 = (Math.PI * 2.0 * (i + 1) / n).toFloat()
            val c0 = cos(a0) * radius
            val s0 = sin(a0) * radius
            val c1 = cos(a1) * radius
            val s1 = sin(a1) * radius
            into += LocalFace(
                Slot.TREAD,
                listOf(
                    V3(cx + c0, cy - halfWidth, cz + s0),
                    V3(cx + c1, cy - halfWidth, cz + s1),
                    V3(cx + c1, cy + halfWidth, cz + s1),
                    V3(cx + c0, cy + halfWidth, cz + s0),
                ),
            )
            into += LocalFace(
                Slot.TYRE,
                listOf(
                    V3(cx, cy - halfWidth, cz),
                    V3(cx + c0, cy - halfWidth, cz + s0),
                    V3(cx + c1, cy - halfWidth, cz + s1),
                ),
            )
            into += LocalFace(
                Slot.TYRE,
                listOf(
                    V3(cx, cy + halfWidth, cz),
                    V3(cx + c1, cy + halfWidth, cz + s1),
                    V3(cx + c0, cy + halfWidth, cz + s0),
                ),
            )
        }
    }
}
