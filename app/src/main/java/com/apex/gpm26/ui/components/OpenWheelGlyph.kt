package com.apex.gpm26.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import com.apex.gpm26.visual.OpenWheelCar

fun DrawScope.drawOpenWheelCar(
    center: Offset,
    scale: Float,
    yawDeg: Float,
    elevationDeg: Float,
    primary: Color,
    secondary: Color,
    accent: Color,
    tyre: Color,
) {
    val faces = OpenWheelCar.project(
        yawDeg = yawDeg,
        primary = primary.toArgb(),
        secondary = secondary.toArgb(),
        accent = accent.toArgb(),
        tyre = tyre.toArgb(),
        elevationDeg = elevationDeg,
    )
    faces.forEach { face ->
        if (face.points.size < 3) return@forEach
        val path = Path()
        face.points.forEachIndexed { i, p ->
            val x = center.x + p.first * scale
            val y = center.y - p.second * scale
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, Color(face.color))
    }
}

@Composable
fun OpenWheelCarView(
    primary: Color,
    secondary: Color,
    accent: Color,
    tyre: Color,
    yawDeg: Float,
    elevationDeg: Float,
    modifier: Modifier = Modifier,
    onDrag: ((dx: Float, dy: Float) -> Unit)? = null,
) {
    val input = if (onDrag == null) Modifier else Modifier.pointerInput(onDrag) {
        detectDragGestures { change, drag ->
            change.consume()
            onDrag(drag.x, drag.y)
        }
    }
    Canvas(modifier.fillMaxSize().then(input)) {
        val scale = size.minDimension * 0.42f
        drawOpenWheelCar(
            center = Offset(size.width / 2f, size.height / 2f),
            scale = scale,
            yawDeg = yawDeg,
            elevationDeg = elevationDeg,
            primary = primary,
            secondary = secondary,
            accent = accent,
            tyre = tyre,
        )
    }
}

private fun Color.toArgb(): Int {
    val a = (alpha * 255f).toInt().coerceIn(0, 255)
    val r = (red * 255f).toInt().coerceIn(0, 255)
    val g = (green * 255f).toInt().coerceIn(0, 255)
    val b = (blue * 255f).toInt().coerceIn(0, 255)
    return (a shl 24) or (r shl 16) or (g shl 8) or b
}
