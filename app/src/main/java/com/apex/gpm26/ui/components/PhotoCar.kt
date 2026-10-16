package com.apex.gpm26.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.apex.gpm26.model.TyreCompound
import com.apex.gpm26.ui.cars.CarSprites

@Composable
fun PhotoCarView(
    teamId: String,
    tyre: TyreCompound,
    yawDeg: Float,
    elevationDeg: Float,
    modifier: Modifier = Modifier,
    onDrag: ((dx: Float, dy: Float) -> Unit)? = null,
) {
    val context = LocalContext.current
    val (view, mirror) = CarSprites.frame(yawDeg, elevationDeg)
    val image = remember(teamId, view, tyre) { CarSprites.bitmap(context, teamId, view, tyre) }
    val input = if (onDrag == null) Modifier else Modifier.pointerInput(onDrag) {
        detectDragGestures { change, drag ->
            change.consume()
            onDrag(drag.x, drag.y)
        }
    }
    Canvas(modifier.fillMaxSize().then(input)) {
        val bitmap = image ?: return@Canvas
        drawCarPhoto(
            image = bitmap,
            center = Offset(size.width / 2f, size.height / 2f),
            maxWidth = size.width * 0.92f,
            maxHeight = size.height * 0.92f,
            mirror = mirror,
            spinDeg = if (view == "top") yawDeg else 0f,
        )
    }
}

fun DrawScope.drawCarPhoto(
    image: ImageBitmap,
    center: Offset,
    maxWidth: Float,
    maxHeight: Float,
    mirror: Boolean,
    spinDeg: Float,
) {
    val aspect = image.width / image.height.toFloat()
    var destW = maxWidth
    var destH = destW / aspect
    if (destH > maxHeight) {
        destH = maxHeight
        destW = destH * aspect
    }
    val w = destW.toInt().coerceAtLeast(1)
    val h = destH.toInt().coerceAtLeast(1)
    withTransform({
        translate(center.x, center.y)
        rotate(degrees = spinDeg, pivot = Offset.Zero)
        if (mirror) scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
    }) {
        drawImage(
            image,
            dstOffset = IntOffset(-w / 2, -h / 2),
            dstSize = IntSize(w, h),
        )
    }
}
