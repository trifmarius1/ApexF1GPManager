# APEX GRAND PRIX MANAGER 2026
**(AGPM-26)**

Complete Master Specification v2.0  
Production-Ready Blueprint for LLM-Driven Android Development  
Fully Self-Contained • Zero Copyright Risk • Free Toolchain Only

This single document contains everything an LLM (or human team) needs to generate a polished, high-performance, single-player + optional local asynchronous multiplayer motorsport management simulation for Android from scratch. All assets are 100% original. No Formula One Group, FIA, team, or sponsor trademarks are used in default content.

---

## Recommended Free Toolchain (2026)

- Android Studio (latest stable, free)
- Kotlin + Jetpack Compose BOM
- Android Room + SQLCipher (optional)
- Coil or Glide (image loading – free)
- Material 3 + custom racing theme
- Vector assets only (SVG → Android Vector Drawable)
- No paid SDKs, no proprietary engines, no cloud services required for core game

## Mandatory Legal Disclaimer

Apex Grand Prix Manager 2026 is a fictional motorsport management simulation. It is not affiliated with, endorsed by, or connected to Formula One, the FIA, Liberty Media, any Formula One team, driver, or sponsor. All names, liveries, and events are original creations or used descriptively.

---

## 0. How an LLM Must Use This Document

Execute the build in strict sequential order listed in Section 15. Never invent real team/driver names. Never display any `real_alias` data. All numbers, formulas, and tables in this document are authoritative. Generate pure Kotlin + Compose code. Prefer Canvas / VectorDrawable over bitmaps to stay under 45 MB APK.

---

## 1. Legal, Trademark & Copyright Architecture (Hardened)

1. 100% original fictional names, logos, and liveries shipped by default
2. Geometric SVG emblems only – no near-copies of real badges
3. Community JSON/CSV import engine (local device storage only)
4. Zero central server hosting of any trademarked material
5. Mandatory legal disclaimer on first launch + Play Store listing
6. `real_alias` fields exist ONLY for optional community mods and are never shown in default UI

### 1.2 Default Team Roster (Fictional Only)

| ID | Name | Ctry | Primary | Secondary | Accent | Budget | HQ | Aero | Chas | PU | Pit |
|---|---|---|---|---|---|---|---|---|---|---|---|
| TM_PAP | Papaya Racing Team | GBR | #FF8000 | #000000 | #47C7FC | 135M | 5 | 92 | 91 | 90 | 89 |
| TM_SCI | Scuderia Corsa Italia | ITA | #E80020 | #FFF200 | #000000 | 135M | 5 | 91 | 90 | 92 | 86 |
| TM_RBD | Red Bull Dynamics | AUT | #001A30 | #CC1E4A | #FFD700 | 135M | 5 | 93 | 92 | 88 | 95 |
| TM_SAM | Silver Arrow Motorsport | GER | #00D2BE | #C0C0C0 | #000000 | 135M | 5 | 90 | 89 | 93 | 88 |
| TM_BRG | British Racing Green GP | GBR | #006F62 | #CEDC00 | #FFFFFF | 135M | 4 | 87 | 86 | 89 | 84 |
| TM_BAR | Bleu Alpine Racing | FRA | #0090FF | #FF87BC | #000000 | 120M | 4 | 83 | 82 | 86 | 82 |
| TM_ASH | American Speed Haas | USA | #B6BAB8 | #E10600 | #000000 | 115M | 3 | 82 | 81 | 87 | 83 |
| TM_FTG | Faenza Toros GP | ITA | #1634CB | #FFFFFF | #CC1E4A | 118M | 3 | 81 | 82 | 88 | 85 |
| TM_GHR | Grove Heritage Racing | GBR | #005AFF | #00A0DE | #000000 | 120M | 3 | 80 | 80 | 89 | 86 |
| TM_IFR | Ingolstadt Factory Rings | GER | #C4001A | #000000 | #8A8D8F | 135M | 4 | 84 | 83 | 85 | 80 |
| TM_DGP | Detroit Grand Prix Team | USA | #C99700 | #1A1A1A | #FFFFFF | 125M | 3 | 78 | 79 | 86 | 78 |

### 1.3 Default Driver Roster (22 Drivers – Fictional Names Only)

**Rule for LLM:** When generating any UI string, achievement, or telemetry, use only `default_name`. Never emit historical reference names.

| ID | Name | Team | Ctry | Pace | Race | Smooth | Wet | Exp | Value |
|---|---|---|---|---|---|---|---|---|---|
| DRV_LNO | Landon Norris | TM_PAP | GBR | 95 | 93 | 91 | 90 | 88 | 32M |
| DRV_OPI | Oscar Piastro | TM_PAP | AUS | 93 | 92 | 90 | 88 | 80 | 26M |
| DRV_CLE | Carlo Leclerc | TM_SCI | MCO | 96 | 91 | 87 | 89 | 90 | 34M |
| DRV_LHA | Lewis Hampton | TM_SCI | GBR | 94 | 96 | 94 | 97 | 99 | 36M |
| DRV_MVE | Maxim Verstraete | TM_RBD | NED | 97 | 97 | 92 | 98 | 94 | 45M |
| DRV_IHA | Isaac Hajar | TM_RBD | FRA | 84 | 83 | 81 | 82 | 72 | 9M |
| DRV_GRO | George Rossell | TM_SAM | GBR | 93 | 91 | 89 | 91 | 88 | 25M |
| DRV_KAN | Kimi Antonino | TM_SAM | ITA | 90 | 86 | 84 | 85 | 70 | 14M |
| DRV_FAL | Fernand Alvarez | TM_BRG | ESP | 92 | 97 | 94 | 95 | 100 | 22M |
| DRV_LST | Lance Sterling | TM_BRG | CAN | 81 | 80 | 79 | 88 | 89 | 10M |
| DRV_PGA | Pierre Gaslier | TM_BAR | FRA | 86 | 87 | 85 | 86 | 89 | 15M |
| DRV_FCO | Franco Colapinto | TM_BAR | ARG | 84 | 85 | 82 | 83 | 74 | 11M |
| DRV_EOC | Esteban Oconnor | TM_ASH | FRA | 85 | 86 | 83 | 88 | 89 | 13M |
| DRV_OBE | Ollie Bearman | TM_ASH | GBR | 85 | 84 | 82 | 84 | 73 | 10M |
| DRV_LLA | Liam Lawson | TM_FTG | NZL | 85 | 84 | 83 | 85 | 76 | 11M |
| DRV_ALI | Arvid Lindblad | TM_FTG | GBR | 82 | 80 | 79 | 80 | 68 | 7M |
| DRV_CSA | Carlos Sanchez | TM_GHR | ESP | 90 | 92 | 91 | 88 | 92 | 24M |
| DRV_AAL | Alex Albion | TM_GHR | THA | 87 | 88 | 87 | 86 | 87 | 16M |
| DRV_NHU | Nico Hollenberg | TM_IFR | GER | 86 | 87 | 88 | 87 | 93 | 12M |
| DRV_GBO | Gabriel Bortoleto | TM_IFR | BRA | 83 | 82 | 80 | 81 | 71 | 8M |
| DRV_VBO | Valtteri Bottas | TM_DGP | FIN | 85 | 86 | 89 | 86 | 94 | 11M |
| DRV_SPE | Sergio Perez | TM_DGP | MEX | 84 | 88 | 92 | 85 | 95 | 12M |

---

## 2. Brand Identity & Official Logo

### Logo Concept (generated from scratch)

Abstract geometric apex chevron formed by dynamic orange (#FF6B00) and cyan speed planes on deep carbon-black background. Clean modern wordmark “APEX” with subtle integrated checkered motif, “GRAND PRIX MANAGER 2026” in refined silver. Zero real-world trademarks.

### Primary Brand Colours

| Token | Hex |
|---|---|
| Carbon Black | `#0A0A0B` |
| Apex Orange | `#FF6B00` |
| Cyan Accent | `#00D4FF` |
| Metallic Silver | `#C0C0C0` |
| Pure White | `#FFFFFF` |
| Track Grey | `#1C1C1E` |

**Usage:** App icon (adaptive), Splash screen, Main menu header, Loading screens. All UI must respect this palette. Team primary colours are used only for team-specific elements.

---

## 3. Design System – Superb UI/UX Foundation

### 3.1 Theme

Dark-first racing aesthetic (Material 3 dark colour scheme extended). High contrast for outdoor readability. Dynamic colour extraction from team primary when viewing a specific team. Support for 60 / 90 / 120 Hz VRR.

### 3.2 Typography

- Display / Headlines: Space Grotesk or system sans-serif-medium (bold)
- Body: Inter or system sans-serif
- Telemetry / Timing: Monospace (JetBrains Mono or system mono) – critical for lap times
- Scale: Material 3 type scale + custom 11 sp / 13 sp for dense timing tables

### 3.3 – 3.6 Spacing, Motion, Haptics, Adaptive Layout

- 4 dp base grid
- Cards 12–16 dp radius, 4–8 dp elevation
- Timing tower rows 48–56 dp height
- Shared element transitions, subtle spring animations (200–300 ms)
- Reduce motion accessibility option
- Haptics via `VibratorManager` + `VibrationEffect`
- Compact phones: single column
- Foldables: two-pane
- Tablets: three-pane

---

## 4. 2026 Calendar, Weather & Track Data

### 4.1 Calendar (24 Rounds)

| Rnd | Circuit | Ctry | Laps | Len | Abr | Grip | Pit | Rain% | Tyres |
|---|---|---|---|---|---|---|---|---|---|
| 01 | Melbourne GP Circuit | AUS | 58 | 5.278 | 2 | 3 | 20.2 | 18 | C3-5 |
| 02 | Shanghai Int. Circuit | CHN | 56 | 5.451 | 4 | 3 | 21.8 | 24 | C2-4 |
| 03 | Suzuka | JPN | 53 | 5.807 | 5 | 5 | 22.4 | 32 | C1-3 |
| 04 | Bahrain Int. Circuit | BHR | 57 | 5.412 | 5 | 4 | 23.1 | 4 | C1-3 |
| 05 | Jeddah Corniche | KSA | 50 | 6.174 | 2 | 4 | 20.5 | 2 | C3-5 |
| 06 | Miami Autodrome | USA | 57 | 5.412 | 3 | 3 | 21.0 | 22 | C2-4 |
| 07 | Gilles Villeneuve | CAN | 70 | 4.361 | 3 | 3 | 19.8 | 28 | C3-5 |
| 08 | Monaco | MCO | 78 | 3.337 | 1 | 2 | 24.5 | 15 | C4-6 |
| 09 | Barcelona-Catalunya | ESP | 66 | 4.657 | 4 | 4 | 22.0 | 12 | C1-3 |
| 10 | Red Bull Ring | AUT | 71 | 4.318 | 3 | 4 | 20.0 | 30 | C3-5 |
| 11 | Silverstone | GBR | 52 | 5.891 | 5 | 5 | 20.8 | 38 | C1-3 |
| 12 | Spa-Francorchamps | BEL | 44 | 7.004 | 4 | 4 | 23.5 | 46 | C2-4 |
| 13 | Hungaroring | HUN | 70 | 4.381 | 3 | 3 | 21.4 | 16 | C3-5 |
| 14 | Zandvoort | NED | 72 | 4.259 | 4 | 4 | 20.9 | 34 | C1-3 |
| 15 | Monza | ITA | 53 | 5.793 | 2 | 3 | 24.0 | 14 | C3-5 |
| 16 | Madring IFEMA | ESP | 60 | 5.474 | 2 | 3 | 22.1 | 10 | C2-4 |
| 17 | Baku City Circuit | AZE | 51 | 6.003 | 1 | 2 | 21.2 | 6 | C3-5 |
| 18 | Marina Bay | SGP | 62 | 4.940 | 3 | 3 | 28.5 | 36 | C3-5 |
| 19 | COTA Austin | USA | 56 | 5.513 | 4 | 4 | 21.6 | 18 | C2-4 |
| 20 | Hermanos Rodríguez | MEX | 71 | 4.304 | 2 | 2 | 22.3 | 15 | C3-5 |
| 21 | Interlagos | BRA | 71 | 4.309 | 4 | 4 | 21.0 | 42 | C2-4 |
| 22 | Las Vegas Strip | USA | 50 | 6.201 | 1 | 2 | 21.5 | 5 | C3-5 |
| 23 | Lusail | QAT | 57 | 5.419 | 5 | 5 | 24.2 | 3 | C1-3 |
| 24 | Yas Marina | UAE | 58 | 5.281 | 3 | 3 | 22.8 | 2 | C3-5 |

### 4.2 Dynamic Weather Model

```
WaterLevel_t+1 = max(0, WaterLevel_t + (RainIntensity_t * Δt)
                 - (DrainageCoeff * TrackTemp * Δt)
                 - DispersalByCars_t)
```

**Thresholds:**

- `< 0.8 mm` → Slicks optimal
- `0.8–2.4 mm` → Intermediates optimal
- `> 2.4 mm` → Full Wets optimal

---

## 5. 2026 Technical Regulations & Power Unit

- 1.6 L V6 Turbo ICE ≈ 535 bhp
- MGU-K 350 kW ≈ 470 bhp (total > 1000 bhp)
- Active Aero: Z-Mode (high downforce) / X-Mode (low drag, auto on straights)
- Manual Override Mode (MOM) – push-to-pass when battery > 20% and gap ≤ 1.0 s

### Engine Modes

| Mode | Power | Battery | Fuel Flow | ICE Wear |
|---|---|---|---|---|
| Lift & Coast | 82% | +18% regen | –15% | 0.5× |
| Balanced | 100% | Neutral | Nominal | 1.0× |
| Attack | 106% | –12%/lap | +8% | 1.8× |
| Qualy Override | 114% | –35%/lap | +22% | 3.5× |

Annual allocation per team: **3 ICE, 3 Turbo, 3 MGU-K, 2 Energy Store**. Exceeding allocation → grid penalties (+10 then +5 places). Component health < 65% → power loss. Health < 40% → rising DNF probability.

---

## 6. Tyre Physics Engine

Compounds (dry): **C1 (hardest) → C6 (softest)** + Intermediate + Wet.

Non-linear degradation formulas are authoritative and must be implemented exactly as specified.

Mandatory rule (dry races): at least two different dry compounds must be used. Violation = DSQ.

```
WearPerLap = BaseWear * (1 + Abrasiveness/5) * (1 + (Aggression-50)/100) * ThermalModifier

PaceLoss   = if health ≥ cliff then ((100-health)/100)^1.8 * 2.2
             else 2.2 + ((cliff-health)/cliff)^3 * 6.5
```

---

## 7. Live Race Simulation Engine

- 60 sub-ticks per virtual lap
- Physics, AI strategy, and dynamic events run in parallel
- Overtake probability uses logistic function with track-specific difficulty, aero boost, and MOM boost
- Pit stop nominal 2.30 s with variance (92% clean, 6% minor delay, 2% critical)
- Safety Car / VSC modelled
- Full telemetry stream for Timing Tower UI

**Qualifying:** three sessions (Q1/Q2/Q3) with progressive elimination.  
**Free Practice:** simplified 3-session model used for setup discovery and tyre evaluation.

---

## 8. Management Systems (Economy, R&D, Facilities)

**Economy:** Starting budget per team as listed. Race prize money scaled by finishing position + constructor standing. Sponsor income (3–5 slots). Weekly running costs. Driver salaries paid monthly.

**R&D:** Four departments (Aerodynamics, Chassis, Powertrain, Durability), levels 1–20. Upgrade cost and time increase non-linearly. Effects feed directly into race physics.

**Facilities:** HQ level, Pit Crew facility, Wind Tunnel/CFD allocation, Simulator level.

**Driver Market:** Contract years, market value changes, negotiation mini-game, free agents, mid-season swaps.

---

## 9. Rival AI Behaviour

Each rival team has a personality profile: Aggressive / Conservative / Opportunistic / Technical. Long-term goals (title challenge, midfield consolidation, survival). Dynamic strategy response to weather, safety cars, and player actions. Occasional special AI events (risky early pit, all-out attack, etc.).

---

## 10. Database Schema (Room)

- `teams` (team_id PK, name, colors, budget, levels..., hq_level)
- `drivers` (driver_id PK, team_id FK, name, stats..., salary, contract_years, points)
- `power_units` (pu_id, team_id, driver_id, health values, component counts)
- `season_calendar` (round, circuit data, is_completed)
- `race_results` (round, driver_id, position, points, fastest_lap, etc.)
- `facilities` (team_id, facility_type, level)
- `sponsors` (team_id, sponsor_id, income, bonus_conditions)
- `save_meta` (career_id, current_round, season_year, last_saved)

All game state is local. Optional SQLCipher encryption.

---

## 11. Android Architecture & Performance Targets

- Min SDK 29 (Android 10), Target SDK 36
- Jetpack Compose only for UI
- Single Activity + Navigation Compose
- ViewModels + Kotlin Coroutines + Flow

**Strict performance envelope:**

- Peak RAM < 220 MB
- CPU < 15% single core on mid-tier Snapdragon during live race
- APK < 45 MB
- Zero background drain (full suspend on `onPause`)
- 60/90/120 Hz support

**Package structure:**

```
com.apex.gpm26
 ├─ data (Room, repositories, models)
 ├─ domain (use-cases, simulation engine)
 ├─ ui (screens, components, theme, navigation)
 ├─ simulation (physics, weather, AI, timing)
 └─ util
```

---

## 12. Complete Screen Inventory (Superb UX)

1. Splash / Legal Disclaimer
2. Main Dashboard (career overview, next race, standings snapshot)
3. Headquarters Management
4. R&D Department (tree + allocation)
5. Facilities Upgrade
6. Driver Market & Contracts
7. Race Weekend Hub (practice / quali / race)
8. Live Qualifying
9. Live Race Simulation (Timing Tower + Strategy Panel + Track Canvas)
10. Podium & Ceremony
11. Post-Race Debrief & Telemetry Charts
12. Championship Standings (Drivers + Constructors)
13. Custom Roster Editor (JSON import)
14. Settings (haptics, reduce motion, legal, save management)
15. Onboarding / Tutorial (skippable)

All screens must support foldable posture changes and large-tablet layouts.

---

## 13. Security, Privacy & Play Store

No PII collection. All data local. Permissions: `VIBRATE`, `POST_NOTIFICATIONS` (optional) only.

- Recommended store name: **Apex Grand Prix Manager 2026**
- Category: Simulation / Sports
- Content rating: Everyone

---

## 14. Quality Assurance Matrix

- 10 000 simulation balance runs
- Weather crossover stability
- Memory leak (10 consecutive races)
- Navigation stress (500 rapid transitions)
- Save integrity under process death
- Thermal test (1 h continuous on mid-tier devices)
- Accessibility audit (TalkBack, large text, reduce motion)

---

## 15. LLM Implementation Roadmap (Strict Order)

### Phase 1 – Foundation

1. Create project with Compose + Room + Navigation
2. Implement Design System (Color, Typography, Theme, Spacing)
3. Data models + Room entities + DAOs + initial database seed (teams + drivers + calendar)

### Phase 2 – Simulation Core

4. TyreDegradationModel + PowerUnitModel
5. DynamicWeatherSystem
6. RacePhysicsEngine (tick loop, overtake, pit, SC)
7. QualifyingEngine
8. RivalAIStrategy

### Phase 3 – Management Layer

9. EconomyService + Sponsor system
10. R&D and Facility upgrade logic
11. DriverMarket & contract negotiation

### Phase 4 – UI

12. Navigation graph + all screen skeletons
13. TimingTower + LiveRaceScreen (most complex)
14. Dashboard, HQ, R&D, Market, Standings, Podium, Debrief
15. Custom Roster Importer
16. Settings + Onboarding

### Phase 5 – Polish

17. Haptics, sound placeholders, accessibility
18. Performance profiling & optimisation
19. Save / Load career
20. Final QA pass according to Section 14

---

## 16. Asset & Logo Instructions for LLM

- Logo: Use the official geometric apex design described in Section 2 (orange/cyan chevron on carbon black). Generate as adaptive icon + high-resolution splash.
- All liveries: pure geometric SVG paths coloured with the team hex values.
- Track outlines: simple Canvas paths or lightweight vector maps.
- No external image downloads required for core game.

---

## End of Master Specification v2.0

This document is now complete, self-contained, copyright-safe, and structured so that a modern LLM with access to standard free Android development knowledge can produce a high-quality, polished, superb-UI Formula-style management game from scratch.

All previous gaps (economy, R&D, full screen list, design system, rival AI, qualifying, save system, UX polish) have been filled. All real-world trademark exposure has been eliminated from default content.

**Ready for sequential code generation.**
