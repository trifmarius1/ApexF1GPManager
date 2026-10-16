package com.apex.gpm26.ui.screens.splash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import com.apex.gpm26.model.TeamState
import com.apex.gpm26.seed.SeedData
import com.apex.gpm26.ui.components.ApexCard
import com.apex.gpm26.ui.components.GhostButton
import com.apex.gpm26.ui.components.LiveryBar
import com.apex.gpm26.ui.components.PrimaryButton
import com.apex.gpm26.ui.components.SectionLabel
import com.apex.gpm26.ui.components.parse
import com.apex.gpm26.ui.theme.ApexOrange
import com.apex.gpm26.ui.theme.CarbonGradient
import com.apex.gpm26.ui.theme.CardShape
import com.apex.gpm26.ui.theme.CyanAccent
import com.apex.gpm26.ui.theme.LocalMotion
import com.apex.gpm26.ui.theme.MetallicSilver
import com.apex.gpm26.ui.theme.Panel
import com.apex.gpm26.util.Format

@Composable
fun SplashLegalScreen(career: CareerState?, onAccept: () -> Unit, onContinueCareer: () -> Unit) {
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { ready = true }
    val motion = LocalMotion.current
    val scale by animateFloatAsState(if (ready) 1f else 0.86f, motion.springy(), label = "mark")
    Column(
        Modifier
            .fillMaxSize()
            .background(CarbonGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(28.dp))
        ApexMark(Modifier.size(128.dp).scale(scale))
        Spacer(Modifier.height(18.dp))
        Text("APEX", color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.Bold, letterSpacing = 8.sp)
        Text("GRAND PRIX MANAGER 2026", color = MetallicSilver, fontSize = 12.sp, letterSpacing = 3.sp)
        Spacer(Modifier.height(28.dp))
        ApexCard(Modifier.fillMaxWidth(), accent = ApexOrange) {
            SectionLabel("Legal notice")
            Spacer(Modifier.height(10.dp))
            Text(Legal.DISCLAIMER, color = Color.White, fontSize = 14.sp, lineHeight = 21.sp)
        }
        Spacer(Modifier.height(20.dp))
        PrimaryButton("I understand — continue", onClick = onAccept)
        if (career != null && career.disclaimerAccepted) {
            Spacer(Modifier.height(10.dp))
            GhostButton("Resume career", onClick = onContinueCareer)
        }
        Spacer(Modifier.height(18.dp))
        Text(Legal.PRIVACY, color = MetallicSilver, fontSize = 11.sp, textAlign = TextAlign.Center, lineHeight = 16.sp)
    }
}

@Composable
fun OnboardingScreen(onSkip: () -> Unit, onNext: () -> Unit) {
    val pages = listOf(
        Triple("01", "Build the car", "Fund aero, chassis, powertrain and durability between races. Effects feed straight into lap time."),
        Triple("02", "Learn the weekend", "Three practice sessions reveal setup. Then attack Q1, Q2 and Q3."),
        Triple("03", "Call the race", "Engine mode, tyres and Manual Override live in the strategy sheet. MOM needs battery over 20% and a gap of 1.0s or less."),
        Triple("04", "Two compounds", "A dry race needs two different dry tyres. Miss it and the finish takes a 30 second penalty, not a disqualification."),
        Triple("05", "Read the weather", "Slicks below 0.8 mm, intermediates to 2.4 mm, full wets above that."),
    )
    val pager = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    Column(
        Modifier
            .fillMaxSize()
            .background(CarbonGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            SectionLabel("How to run the team")
            TextButton(onClick = onSkip) { Text("Skip", color = CyanAccent) }
        }
        HorizontalPager(pager, Modifier.weight(1f).fillMaxWidth()) { page ->
            val (n, title, body) = pages[page]
            Column(Modifier.fillMaxSize().padding(top = 48.dp), verticalArrangement = Arrangement.Top) {
                Text(n, color = ApexOrange, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                Text(title, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text(body, color = MetallicSilver, fontSize = 16.sp, lineHeight = 24.sp)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(pages.size) { i ->
                Box(
                    Modifier
                        .height(6.dp)
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (i == pager.currentPage) ApexOrange else Color.White.copy(alpha = 0.12f)),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(if (pager.currentPage == pages.lastIndex) "Choose a team" else "Next") {
            if (pager.currentPage == pages.lastIndex) onNext()
            else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
        }
        Spacer(Modifier.height(8.dp))
        GhostButton("Skip tutorial", onClick = onSkip)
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
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        SectionLabel("Constructor")
        Text("Select your team", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Eleven original constructors. Stats from the 2026 spec.", color = MetallicSilver, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))
        SeedData.teams.forEach { t ->
            val team = TeamState(
                t.id, t.name, t.country, t.primary, t.secondary, t.accent, t.budget, t.hq, t.aero, t.chassis, t.powerUnit, t.pit, t.personality, t.goal,
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(CardShape)
                    .background(Panel)
                    .clickable { onPick(t.id) }
                    .semantics { contentDescription = "Select ${t.name}" }
                    .padding(16.dp),
            ) {
                LiveryBar(team)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(t.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("${t.country}  ·  HQ ${t.hq}  ·  ${Format.money(t.budget)}", color = MetallicSilver, fontSize = 12.sp)
                    }
                    Text("MANAGE", color = Color.parse(t.primary), fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, fontSize = 12.sp)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiniStat("Aero", t.aero, Modifier.weight(1f))
                    MiniStat("Chassis", t.chassis, Modifier.weight(1f))
                    MiniStat("PU", t.powerUnit, Modifier.weight(1f))
                    MiniStat("Pit", t.pit, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label.uppercase(), color = MetallicSilver, fontSize = 9.sp, letterSpacing = 0.8.sp)
        Text("$value", color = Color.White, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(
            progress = { ((value - 70) / 30f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
            color = ApexOrange,
            trackColor = Color.White.copy(alpha = 0.08f),
        )
    }
}

@Composable
fun ApexMark(modifier: Modifier = Modifier) {
    Canvas(modifier.semantics { contentDescription = "Apex chevron logo" }) {
        val w = size.width
        val h = size.height
        val left = Path().apply {
            moveTo(w * 0.12f, h * 0.78f)
            lineTo(w * 0.42f, h * 0.22f)
            lineTo(w * 0.52f, h * 0.22f)
            lineTo(w * 0.30f, h * 0.78f)
            close()
        }
        val right = Path().apply {
            moveTo(w * 0.46f, h * 0.78f)
            lineTo(w * 0.66f, h * 0.22f)
            lineTo(w * 0.88f, h * 0.22f)
            lineTo(w * 0.58f, h * 0.78f)
            close()
        }
        drawPath(left, ApexOrange)
        drawPath(right, CyanAccent)
        drawLine(Color(0xFFC0C0C0), Offset(w * 0.42f, h * 0.22f), Offset(w * 0.30f, h * 0.78f), strokeWidth = 3f)
    }
}
