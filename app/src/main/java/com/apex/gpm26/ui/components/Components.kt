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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.apex.gpm26.model.TyreCompound
import com.apex.gpm26.ui.cars.F1Car2026Renderer.drawTopDown
import com.apex.gpm26.ui.state.PitWallTelemetryMapper
import com.apex.gpm26.ui.theme.BroadcastWhite
import com.apex.gpm26.ui.theme.CarbonGradient
import com.apex.gpm26.ui.theme.CarbonObsidian
import com.apex.gpm26.ui.theme.CardShape
import com.apex.gpm26.ui.theme.ErsElectricLime
import com.apex.gpm26.ui.theme.F1Crimson
import com.apex.gpm26.ui.theme.GraphiteElevated
import com.apex.gpm26.ui.theme.GraphiteSurface
import com.apex.gpm26.ui.theme.HairlineBorder
import com.apex.gpm26.ui.theme.HairlineSubtle
import com.apex.gpm26.ui.theme.MutedSlate
import com.apex.gpm26.ui.theme.OverrideAmber
import com.apex.gpm26.ui.theme.PillShape
import com.apex.gpm26.ui.theme.SectorPurple
import com.apex.gpm26.ui.theme.TelemetryCyan
import com.apex.gpm26.ui.theme.TimingDense
import com.apex.gpm26.ui.theme.TimingStyle
import com.apex.gpm26.util.Format
import com.apex.gpm26.visual.F1Car2026Spec
import com.apex.gpm26.visual.F1Car2026VisualState
import com.apex.gpm26.visual.TyreLivery
import kotlin.math.atan2
import kotlin.math.pow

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
        containerColor = CarbonObsidian,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            Modifier
                                .size(width = 4.dp, height = 16.dp)
                                .clip(CircleShape)
                                .background(F1Crimson),
                        )
                        Text(
                            title.uppercase(),
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.6.sp,
                            fontSize = 15.sp,
                        )
                    }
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
                    containerColor = CarbonObsidian,
                    titleContentColor = BroadcastWhite,
                    navigationIconContentColor = TelemetryCyan,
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
            .background(GraphiteSurface)
            .border(
                width = 1.dp,
                color = accent?.copy(alpha = 0.42f) ?: HairlineBorder,
                shape = CardShape,
            )
            .padding(16.dp),
        content = content,
    )
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(width = 10.dp, height = 2.dp).background(F1Crimson, CircleShape))
        Text(
            text.uppercase(),
            color = TelemetryCyan,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 1.5.sp,
        )
    }
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .semantics { contentDescription = text },
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(containerColor = F1Crimson, contentColor = BroadcastWhite),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 4.dp),
    ) { Text(text.uppercase(), fontWeight = FontWeight.ExtraBold, letterSpacing = 0.9.sp, fontSize = 13.sp) }
}

@Composable
fun GhostButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(48.dp),
        shape = PillShape,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = TelemetryCyan),
        border = androidx.compose.foundation.BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.45f)),
    ) { Text(text.uppercase(), fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, fontSize = 12.sp) }
}

@Composable
fun TonalButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(44.dp),
        shape = PillShape,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = GraphiteElevated,
            contentColor = BroadcastWhite,
        ),
    ) { Text(text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp) }
}

@Composable
fun TeamSwatch(team: TeamState, size: Int = 18) {
    Box(
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Color.parse(team.primary), Color.parse(team.secondary))))
            .border(1.5.dp, Color.parse(team.accent), CircleShape)
            .semantics { contentDescription = team.name },
    )
}

@Composable
fun LiveryBar(team: TeamState, modifier: Modifier = Modifier) {
    Row(modifier.clip(RoundedCornerShape(4.dp)).height(5.dp).fillMaxWidth()) {
        Box(Modifier.weight(3.2f).fillMaxSize().background(Color.parse(team.primary)))
        Box(Modifier.weight(1.0f).fillMaxSize().background(Color.parse(team.secondary)))
        Box(Modifier.weight(0.8f).fillMaxSize().background(Color.parse(team.accent)))
    }
}

@Composable
fun MoneyText(value: Long) {
    Text(
        Format.money(value),
        color = TelemetryCyan,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        style = TimingStyle,
    )
}

@Composable
fun PirelliBadge(compound: TyreCompound, sizeDp: Int = 24) {
    val ring = Color(TyreLivery.argb(compound))
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Color(0xFF0B0E14))
            .border(2.2.dp, ring, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = F1Car2026Spec.pirelliLetter(compound),
            color = ring,
            fontSize = (sizeDp * 0.44f).sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
        )
    }
}

@Composable
fun NavTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accent: Color = TelemetryCyan,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(CardShape)
            .background(GraphiteSurface)
            .border(1.dp, HairlineBorder, CardShape)
            .clickable(onClick = onClick)
            .padding(14.dp)
            .semantics { contentDescription = title },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.14f))
                .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Text(title, color = BroadcastWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(subtitle, color = MutedSlate, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}


@Composable
fun NavTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(GraphiteSurface)
            .border(1.dp, HairlineBorder, CardShape)
            .clickable(onClick = onClick)
            .padding(14.dp)
            .semantics { contentDescription = title },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(TelemetryCyan.copy(alpha = 0.12f))
                .border(1.dp, TelemetryCyan.copy(alpha = 0.30f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = BroadcastWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = MutedSlate, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun ScrollColumn(padding: PaddingValues, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(CarbonGradient)
            .verticalScroll(rememberScrollState())
            .padding(padding)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content,
    )
}

@Composable
fun TimingTower(
    cars: List<LiveCarSnapshot>,
    modifier: Modifier = Modifier,
    playerTeamId: String? = null,
    fastestLapDriverId: String? = null,
) {
    val rows = cars.sortedBy { it.position }.map { PitWallTelemetryMapper.mapRow(it, playerTeamId, fastestLapDriverId) }
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFF0D1119))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("POS", Modifier.width(30.dp), style = TimingDense)
            Text("DRIVER", Modifier.weight(1f), style = TimingDense)
            Text("AERO", Modifier.width(42.dp), style = TimingDense)
            Text("INT", Modifier.width(64.dp), style = TimingDense)
            Text("TYRE", Modifier.width(56.dp), style = TimingDense)
        }
        rows.forEach { row ->
            val bg = when {
                row.isPlayerTeam -> Color(0xFF10222E)
                row.position == 1 -> Color(0xFF1A1412)
                else -> GraphiteSurface
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
                    .border(1.dp, if (row.isPlayerTeam) TelemetryCyan.copy(alpha = 0.35f) else HairlineSubtle, RoundedCornerShape(10.dp))
                    .drawBehind {
                        drawRect(
                            Color.parse(row.primaryHex),
                            topLeft = Offset(0f, 0f),
                            size = androidx.compose.ui.geometry.Size(5.dp.toPx(), size.height),
                        )
                    }
                    .padding(start = 12.dp, end = 10.dp)
                    .semantics { contentDescription = "P${row.position} ${row.shortName}" },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "%2d".format(row.position),
                    Modifier.width(26.dp),
                    style = TimingStyle,
                    color = when {
                        row.position == 1 -> OverrideAmber
                        row.isFastestLap -> SectorPurple
                        else -> BroadcastWhite
                    },
                )
                Column(Modifier.weight(1f).padding(end = 6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            row.shortName,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = BroadcastWhite,
                        )
                        Text("#${row.number}", style = TimingDense, fontSize = 10.sp)
                    }
                    Spacer(Modifier.height(3.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        LinearProgressIndicator(
                            progress = { row.tyreHealthPct },
                            modifier = Modifier.weight(1f).height(3.dp).clip(CircleShape),
                            color = tyreColor(row.tyreCode),
                            trackColor = Color.White.copy(alpha = 0.08f),
                        )
                        LinearProgressIndicator(
                            progress = { row.batteryPct },
                            modifier = Modifier.width(28.dp).height(3.dp).clip(CircleShape),
                            color = if (row.overrideActive) OverrideAmber else ErsElectricLime,
                            trackColor = Color.White.copy(alpha = 0.08f),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            when {
                                row.overrideActive -> OverrideAmber.copy(alpha = 0.2f)
                                row.aeroBadge == "X" -> TelemetryCyan.copy(alpha = 0.16f)
                                else -> Color.White.copy(alpha = 0.06f)
                            },
                        )
                        .padding(vertical = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (row.overrideActive) "MOM" else row.aeroBadge,
                        style = TimingDense,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            row.overrideActive -> OverrideAmber
                            row.aeroBadge == "X" -> TelemetryCyan
                            else -> MutedSlate
                        },
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    row.intervalLabel,
                    Modifier.width(62.dp),
                    style = TimingDense,
                    color = if (row.position == 1) TelemetryCyan else BroadcastWhite.copy(alpha = 0.85f),
                )
                Row(
                    Modifier.width(56.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    PirelliBadge(row.compound, sizeDp = 22)
                    Text("${row.tyreAgeLaps}L", style = TimingDense, fontSize = 10.sp)
                }
            }
        }
    }
}

fun tyreColor(code: String): Color {
    val compound = TyreCompound.fromCode(code) ?: return MutedSlate
    return Color(TyreLivery.argb(compound))
}

fun onTyreColor(fill: Color): Color {
    fun channel(c: Float): Float =
        if (c <= 0.04045f) c / 12.92f else ((c + 0.055f) / 1.055f).pow(2.4f)
    val light = 0.2126f * channel(fill.red) + 0.7152f * channel(fill.green) + 0.0722f * channel(fill.blue)
    return if (light > 0.179f) Color.Black else Color.White
}

fun flagColor(flag: FlagState): Color = when (flag) {
    FlagState.GREEN -> ErsElectricLime
    FlagState.VSC -> OverrideAmber
    FlagState.SAFETY_CAR -> OverrideAmber
    FlagState.RED -> F1Crimson
}

/**
 * 2026 Carbon-Obsidian Telemetry Track Map rendering all 20 cars as procedural
 * top-down 2026 FIA F1 cars rotated along the circuit racing line.
 */
@Composable
fun TrackCanvas(circuit: Circuit, cars: List<LiveCarSnapshot>, modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .clip(CardShape)
            .background(Color(0xFF0A0E16))
            .border(1.dp, HairlineBorder, CardShape)
            .semantics { contentDescription = "Track map ${circuit.name}" },
    ) {
        val outline = circuit.outline
        if (outline.size < 3) return@Canvas

        // Subtle telemetry radar grid
        val gridStep = 26.dp.toPx()
        var gx = gridStep
        while (gx < size.width) {
            drawLine(Color.White.copy(alpha = 0.025f), Offset(gx, 0f), Offset(gx, size.height), 1f)
            gx += gridStep
        }
        var gy = gridStep
        while (gy < size.height) {
            drawLine(Color.White.copy(alpha = 0.025f), Offset(0f, gy), Offset(size.width, gy), 1f)
            gy += gridStep
        }

        val minX = outline.minOf { it.x }
        val maxX = outline.maxOf { it.x }
        val minY = outline.minOf { it.y }
        val maxY = outline.maxOf { it.y }
        val pad = 26.dp.toPx()
        val spanX = (maxX - minX).coerceAtLeast(0.01f)
        val spanY = (maxY - minY).coerceAtLeast(0.01f)
        val scale = minOf((size.width - pad * 2) / spanX, (size.height - pad * 2) / spanY)
        val offX = (size.width - spanX * scale) / 2f - minX * scale
        val offY = (size.height - spanY * scale) / 2f - minY * scale

        fun mapPt(pt: com.apex.gpm26.model.TrackPoint) = Offset(pt.x * scale + offX, pt.y * scale + offY)
        val pts = outline.map { mapPt(it) }

        val trackPath = Path().apply {
            moveTo(pts.first().x, pts.first().y)
            pts.drop(1).forEach { lineTo(it.x, it.y) }
            close()
        }

        // Track outer kerb glow & dark asphalt surface
        drawPath(trackPath, color = TelemetryCyan.copy(alpha = 0.08f), style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(trackPath, color = Color(0xFF1F2736), style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(trackPath, color = Color(0xFF334155), style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Start / Finish line gantry marker
        val sf = pts.first()
        drawCircle(color = F1Crimson, radius = 5.dp.toPx(), center = sf)
        drawCircle(color = BroadcastWhite, radius = 2.5.dp.toPx(), center = sf)

        // Render all 20 cars as crisp 2026 top-down F1 cars rotated along the racing line
        val segs = pts.size
        val seenTeams = HashSet<String>()
        cars.forEach { car ->
            val isSecond = !seenTeams.add(car.teamId)
            val frac = ((car.lapDistance % 1.0) + 1.0) % 1.0
            val fIdx = frac * segs
            val i0 = fIdx.toInt() % segs
            val i1 = (i0 + 1) % segs
            val t = (fIdx - i0).toFloat()
            val p0 = pts[i0]
            val p1 = pts[i1]
            val pos = Offset(p0.x + (p1.x - p0.x) * t, p0.y + (p1.y - p0.y) * t)
            // Heading in degrees where 0 = UP (-Y)
            val dx = p1.x - p0.x
            val dy = p1.y - p0.y
            val headingDeg = (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / Math.PI + 90.0).toFloat()

            val carState = F1Car2026VisualState.fromLiveCar(car, isSecondDriver = isSecond)
            drawTopDown(
                state = carState,
                center = pos,
                lengthPx = 22.dp.toPx(),
                headingDeg = headingDeg,
                highDetail = false,
            )
        }
    }
}
