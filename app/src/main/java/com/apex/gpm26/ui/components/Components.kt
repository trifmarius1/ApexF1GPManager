package com.apex.gpm26.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.pow
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apex.gpm26.model.Circuit
import com.apex.gpm26.model.FlagState
import com.apex.gpm26.model.LiveCarSnapshot
import com.apex.gpm26.model.TeamState
import com.apex.gpm26.ui.theme.ApexOrange
import com.apex.gpm26.ui.theme.CarbonBlack
import com.apex.gpm26.ui.theme.CarbonGradient
import com.apex.gpm26.ui.theme.CardShape
import com.apex.gpm26.ui.theme.CyanAccent
import com.apex.gpm26.ui.theme.GreenFlag
import com.apex.gpm26.ui.theme.MetallicSilver
import com.apex.gpm26.ui.theme.Panel
import com.apex.gpm26.ui.theme.PanelElevated
import com.apex.gpm26.ui.theme.PillShape
import com.apex.gpm26.ui.theme.TimingDense
import com.apex.gpm26.ui.theme.TimingStyle
import com.apex.gpm26.ui.theme.YellowFlag
import com.apex.gpm26.util.Format

fun Color.Companion.parse(hex: String): Color {
    val h = hex.removePrefix("#")
    val v = h.toLongOrNull(16) ?: return Color.White
    return Color(0xFF000000 or v)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApexScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        containerColor = CarbonBlack,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        title.uppercase(),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        fontSize = 16.sp,
                    )
                },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack, modifier = Modifier.semantics { contentDescription = "Back" }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = actions,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CarbonBlack,
                    titleContentColor = Color.White,
                    navigationIconContentColor = CyanAccent,
                ),
            )
        },
        content = content,
    )
}

@Composable
fun ApexCard(
    modifier: Modifier = Modifier,
    accent: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .clip(CardShape)
            .background(Panel)
            .then(
                if (accent != null) Modifier.border(1.dp, accent.copy(alpha = 0.35f), CardShape)
                else Modifier.border(1.dp, Color.White.copy(alpha = 0.04f), CardShape),
            )
            .padding(18.dp),
        content = content,
    )
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        modifier = modifier,
        color = ApexOrange,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 1.6.sp,
    )
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .semantics { contentDescription = text },
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(containerColor = ApexOrange, contentColor = CarbonBlack),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 6.dp),
    ) { Text(text, fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp) }
}

@Composable
fun GhostButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(50.dp),
        shape = PillShape,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanAccent),
        border = androidx.compose.foundation.BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
    ) { Text(text, fontWeight = FontWeight.SemiBold) }
}

@Composable
fun TonalButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        shape = PillShape,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = PanelElevated,
            contentColor = Color.White,
        ),
    ) { Text(text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
}

@Composable
fun TeamSwatch(team: TeamState, size: Int = 18) {
    Box(
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(listOf(Color.parse(team.primary), Color.parse(team.secondary))),
            )
            .border(1.5.dp, Color.parse(team.accent), CircleShape)
            .semantics { contentDescription = team.name },
    )
}

@Composable
fun LiveryBar(team: TeamState, modifier: Modifier = Modifier) {
    Row(modifier.clip(RoundedCornerShape(6.dp)).height(8.dp).fillMaxWidth()) {
        Box(Modifier.weight(3f).fillMaxSize().background(Color.parse(team.primary)))
        Box(Modifier.weight(1f).fillMaxSize().background(Color.parse(team.secondary)))
        Box(Modifier.weight(1f).fillMaxSize().background(Color.parse(team.accent)))
    }
}

@Composable
fun MoneyText(value: Long) {
    Text(Format.money(value), color = CyanAccent, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
}

@Composable
fun ScrollColumn(padding: PaddingValues, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(CarbonGradient)
            .verticalScroll(rememberScrollState())
            .padding(padding)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content,
    )
}

@Composable
fun TimingTower(cars: List<LiveCarSnapshot>, modifier: Modifier = Modifier, playerTeamId: String? = null) {
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
            Text("P", Modifier.width(28.dp), style = TimingDense)
            Text("", Modifier.width(10.dp))
            Text("NO", Modifier.width(32.dp), style = TimingDense)
            Text("DRIVER", Modifier.weight(1f), style = TimingDense)
            Text("INT", Modifier.width(68.dp), style = TimingDense)
            Text("TYRE", Modifier.width(58.dp), style = TimingDense)
        }
        cars.forEach { car ->
            val highlight = car.teamId == playerTeamId
            val bg = when {
                car.position == 1 -> Color(0xFF1A1408)
                highlight -> Color(0xFF102028)
                else -> Panel
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg)
                    .drawBehind {
                        drawRect(
                            Color.parse(car.primary),
                            topLeft = Offset(0f, 0f),
                            size = androidx.compose.ui.geometry.Size(8.dp.toPx(), size.height),
                        )
                    }
                    .padding(start = 14.dp, end = 10.dp)
                    .semantics { contentDescription = "P${car.position} ${car.name}" },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("%2d".format(car.position), Modifier.width(28.dp), style = TimingStyle, color = if (car.position == 1) ApexOrange else Color.White)
                Text("%02d".format(car.number), Modifier.width(32.dp), style = TimingStyle, color = MetallicSilver)
                Column(Modifier.weight(1f)) {
                    Text(car.name.substringAfterLast(' '), maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    LinearProgressIndicator(
                        progress = { (car.tyreHealth / 100.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(3.dp).clip(CircleShape),
                        color = tyreColor(car.tyre.code),
                        trackColor = Color.White.copy(alpha = 0.08f),
                    )
                }
                Text(
                    if (car.position == 1) "LEADER" else Format.gap(car.interval),
                    Modifier.width(68.dp),
                    style = TimingDense,
                    color = if (car.position == 1) CyanAccent else MetallicSilver,
                )
                Text(
                    "${car.tyre.code}·${car.lapsOnTyre}",
                    Modifier.width(58.dp),
                    style = TimingStyle,
                    color = tyreColor(car.tyre.code),
                )
            }
        }
    }
}

fun tyreColor(code: String): Color {
    val compound = com.apex.gpm26.model.TyreCompound.fromCode(code) ?: return MetallicSilver
    return Color(com.apex.gpm26.visual.TyreLivery.argb(compound))
}

/** Black on a light sidewall, white on a dark one, so the compound code stays readable. */
fun onTyreColor(fill: Color): Color {
    fun channel(c: Float): Float =
        if (c <= 0.04045f) c / 12.92f else ((c + 0.055f) / 1.055f).pow(2.4f)
    val light = 0.2126f * channel(fill.red) + 0.7152f * channel(fill.green) + 0.0722f * channel(fill.blue)
    return if (light > 0.179f) Color.Black else Color.White
}

fun flagColor(flag: FlagState): Color = when (flag) {
    FlagState.GREEN -> GreenFlag
    FlagState.VSC -> YellowFlag
    FlagState.SAFETY_CAR -> YellowFlag
    FlagState.RED -> Color(0xFFFF3B30)
}

@Composable
fun TrackCanvas(circuit: Circuit, cars: List<LiveCarSnapshot>, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Canvas(modifier.clip(CardShape).background(Color(0xFF102010)).semantics { contentDescription = "Track map ${circuit.name}" }) {
        val outline = circuit.outline
        if (outline.size < 3) return@Canvas
        val path = Path()
        outline.forEachIndexed { i, p ->
            val x = p.x * size.width
            val y = p.y * size.height
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        val ribbon = (size.minDimension * 0.055f).coerceIn(18f, 36f)
        drawPath(path, Color(0xFF1A3A1A), style = Stroke(width = ribbon + 18f, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        drawPath(path, Color(0xFF2C2C32), style = Stroke(width = ribbon + 8f, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        drawPath(path, Color(0xFF3A3A42), style = Stroke(width = ribbon, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        drawPath(path, Color(0xFFE8E8E8).copy(alpha = 0.55f), style = Stroke(width = 2.2f, cap = StrokeCap.Round, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 14f))))
        val s0 = outline.first()
        val s1 = outline[1.coerceAtMost(outline.lastIndex)]
        drawLine(
            Color.White,
            Offset(s0.x * size.width, s0.y * size.height),
            Offset(s1.x * size.width, s1.y * size.height),
            strokeWidth = ribbon * 0.9f,
        )
        drawCircle(ApexOrange, 5f, Offset(s0.x * size.width, s0.y * size.height))
        cars.sortedByDescending { it.position }.forEach { car ->
            val (pt, heading) = com.apex.gpm26.seed.TrackLayouts.positionOn(outline, car.lapDistance)
            val x = pt.x * size.width
            val y = pt.y * size.height
            val deg = Math.toDegrees(heading.toDouble()).toFloat()
            val span = if (car.position == 1) 54f else 42f
            val photo = com.apex.gpm26.ui.cars.CarSprites.bitmap(context, car.teamId, "top", car.tyre)
            if (car.position == 1) {
                drawCircle(Color.parse(car.primary).copy(alpha = 0.22f), span * 0.55f, Offset(x, y))
            }
            if (photo != null) {
                drawCarPhoto(
                    image = photo,
                    center = Offset(x, y),
                    maxWidth = span * 0.72f,
                    maxHeight = span,
                    mirror = false,
                    spinDeg = deg + 90f,
                )
            } else {
                rotate(degrees = deg, pivot = Offset(x, y)) {
                    drawOpenWheelCar(
                        center = Offset(x, y),
                        scale = span * 0.45f,
                        yawDeg = 0f,
                        elevationDeg = 74f,
                        primary = Color.parse(car.primary),
                        secondary = Color.parse(car.secondary),
                        accent = Color.parse(car.accent),
                        tyre = tyreColor(car.tyre.code),
                    )
                }
            }
        }
    }
}

@Composable
fun StatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(PanelElevated)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Text(label.uppercase(), color = MetallicSilver, fontSize = 10.sp, letterSpacing = 1.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}

@Composable
fun NavTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier
            .clip(CardShape)
            .background(Panel)
            .clickable(onClick = onClick)
            .padding(16.dp)
            .semantics { contentDescription = title },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (icon != null) icon()
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = MetallicSilver, fontSize = 13.sp)
        }
    }
}

@Composable
fun ScreenBackdrop(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(CarbonGradient)
            .statusBarsPadding(),
    ) { content() }
}
