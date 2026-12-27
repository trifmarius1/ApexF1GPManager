package com.apex.gpm26.ui.screens.splash

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apex.gpm26.legal.Legal
import com.apex.gpm26.model.CareerState
import com.apex.gpm26.seed.SeedData
import com.apex.gpm26.ui.cars.F1Car2026MiniSide
import com.apex.gpm26.ui.components.ApexCard
import com.apex.gpm26.ui.components.GhostButton
import com.apex.gpm26.ui.components.LiveryBar
import com.apex.gpm26.ui.components.PrimaryButton
import com.apex.gpm26.ui.components.SectionLabel
import com.apex.gpm26.ui.components.parse
import com.apex.gpm26.ui.theme.BroadcastWhite
import com.apex.gpm26.ui.theme.CarbonGradient
import com.apex.gpm26.ui.theme.CardShape
import com.apex.gpm26.ui.theme.F1Crimson
import com.apex.gpm26.ui.theme.GraphiteSurface
import com.apex.gpm26.ui.theme.HairlineBorder
import com.apex.gpm26.ui.theme.MutedSlate
import com.apex.gpm26.ui.theme.TelemetryCyan
import com.apex.gpm26.ui.theme.TimingDense
import com.apex.gpm26.util.Format
import kotlinx.coroutines.launch

@Composable
fun SplashLegalScreen(
    career: CareerState?,
    onAccept: () -> Unit,
    onContinueCareer: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(CarbonGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Spacer(Modifier.height(12.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ApexMark(Modifier.size(76.dp))
            Spacer(Modifier.height(18.dp))
            Text(
                "APEX GP MANAGER",
                color = BroadcastWhite,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
            )
            Text(
                "2026 TECHNICAL REGULATIONS EDITION",
                color = TelemetryCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
            )
            Spacer(Modifier.height(18.dp))
            F1Car2026MiniSide(
                primaryHex = "#E10600",
                secondaryHex = "#141821",
                accentHex = "#00D2FF",
                modifier = Modifier.fillMaxWidth().height(110.dp),
            )
        }
        ApexCard(Modifier.fillMaxWidth()) {
            SectionLabel("Motorsport Disclaimer")
            Spacer(Modifier.height(6.dp))
            Text(Legal.DISCLAIMER, color = MutedSlate, fontSize = 12.sp, lineHeight = 18.sp)
        }
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (career != null) {
                PrimaryButton("Continue Career", onClick = onContinueCareer)
                GhostButton("New 2026 Career", onClick = onAccept)
            } else {
                PrimaryButton("Enter 2026 Paddock", onClick = onAccept)
            }
        }
    }
}

@Composable
fun OnboardingScreen(onSkip: () -> Unit, onNext: () -> Unit) {
    val pages = listOf(
        Triple("2026 ACTIVE AERO", "Z-Mode cornering downforce & X-Mode straight-line speed", "Master the movable front and rear wing flaps across every sector while balancing 350 kW MGU-K battery harvest."),
        Triple("MANUAL OVERRIDE MODE", "350 kW electric surge when within 1 second", "Deploy MOM on main straights to overtake rivals cleanly without burning through your thermal tyre window."),
        Triple("PIT WALL STRATEGY", "Real-time tyres, weather & undercuts", "Call the undercut, react to dynamic rain cells, and guide both constructors' cars to the 2026 World Championship."),
    )
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()

    Column(
        Modifier
            .fillMaxSize()
            .background(CarbonGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onSkip) { Text("SKIP", color = MutedSlate, fontWeight = FontWeight.Bold) }
        }
        HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { idx ->
            val (tag, title, body) = pages[idx]
            Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SectionLabel(tag)
                Spacer(Modifier.height(12.dp))
                Text(title, color = BroadcastWhite, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Text(body, color = MutedSlate, fontSize = 14.sp, textAlign = TextAlign.Center, lineHeight = 21.sp)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            repeat(pages.size) { i ->
                Box(
                    Modifier
                        .padding(4.dp)
                        .size(if (pager.currentPage == i) 10.dp else 7.dp)
                        .clip(CircleShape)
                        .background(if (pager.currentPage == i) F1Crimson else HairlineBorder),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = if (pager.currentPage == pages.lastIndex) "Choose Constructor" else "Next",
            onClick = {
                if (pager.currentPage == pages.lastIndex) onNext()
                else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
            },
        )
    }
}

@Composable
fun TeamSelectScreen(onPick: (String) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(CarbonGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        SectionLabel("2026 Constructor Grid")
        Text("Select Your Team", color = BroadcastWhite, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text("Every team starts with a bespoke 2026 FIA spec chassis.", color = MutedSlate, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SeedData.teams.forEach { t ->
                val primary = Color.parse(t.primary)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(CardShape)
                        .background(GraphiteSurface)
                        .border(1.dp, primary.copy(alpha = 0.45f), CardShape)
                        .clickable { onPick(t.id) }
                        .padding(14.dp)
                        .semantics { contentDescription = "Select ${t.name}" },
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(t.name, color = BroadcastWhite, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            Text("${t.country} · ${t.goal.name.replace('_', ' ')}", style = TimingDense)
                        }
                        Text(Format.money(t.budget), style = TimingDense, color = TelemetryCyan)
                    }
                    Spacer(Modifier.height(6.dp))
                    F1Car2026MiniSide(
                        primaryHex = t.primary,
                        secondaryHex = t.secondary,
                        accentHex = t.accent,
                        modifier = Modifier.fillMaxWidth().height(84.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatMini("AERO", t.aero, primary, Modifier.weight(1f))
                        StatMini("CHASSIS", t.chassis, TelemetryCyan, Modifier.weight(1f))
                        StatMini("PU 350kW", t.powerUnit, Color(0xFF22C55E), Modifier.weight(1f))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatMini(label: String, value: Int, color: Color, modifier: Modifier) {
    Column(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = TimingDense, fontSize = 9.sp)
            Text("$value", style = TimingDense, fontSize = 9.sp, color = BroadcastWhite)
        }
        Spacer(Modifier.height(2.dp))
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
            color = color,
            trackColor = Color.White.copy(alpha = 0.08f),
        )
    }
}

@Composable
fun ApexMark(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val chevron = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            lineTo(w * 0.92f, h * 0.86f)
            lineTo(w * 0.72f, h * 0.86f)
            lineTo(w * 0.50f, h * 0.44f)
            lineTo(w * 0.28f, h * 0.86f)
            lineTo(w * 0.08f, h * 0.86f)
            close()
        }
        drawPath(chevron, F1Crimson)
        drawLine(TelemetryCyan, Offset(w * 0.26f, h * 0.92f), Offset(w * 0.74f, h * 0.92f), strokeWidth = h * 0.06f)
    }
}
