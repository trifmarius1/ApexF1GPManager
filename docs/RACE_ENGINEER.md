# Race engineer update

Apex Grand Prix Manager 2026. Fictional teams, drivers and circuits. The sporting ideas below are how a pit wall has worked for years. They are not copied timing screens, names, or track maps.

## What was already in the game

The weekend could already run practice, Q1–Q3, a live race, a podium and a debrief. The strategy sheet had engine mode, aggression, a pit compound, Manual Override and a pit confirm. Rivals already undercut, boxed under a safety car, and fitted a second dry tyre. The player could not see those calls, could only order the first car, and could not set the wing or fit a new power-unit part. The splash still said a missed two-compound rule was a disqualification. The race itself already applied a 30 second penalty instead.

## What history says a manager actually needs

Checked against the way the sport has been run, then matched to the rules already in this project.

| Call | Since | What the player has to know |
|---|---|---|
| Undercut | Tyre-war era, dominant from 2011 | If the gap to the car ahead is smaller than the time a fresh tyre gains before they stop, box first. |
| Overcut | Same era, on gentle tyres or when the chaser is the one who is hurting | Staying out is the call when the car behind is on the older tyre. |
| Safety car and virtual safety car | Safety car formalised in 1993. Virtual safety car from 2015. | While the field is bunched the pit stop is cheap. That is the window. |
| Two dry compounds | Sporting rule since 2007 | A dry race that uses one dry compound is illegal. This game times it as 30 seconds, not exclusion. |
| Fastest-lap point | Brought back in 2019 | One point, and only if that car is classified in the top ten. |
| Team orders | Banned 2002–2010, allowed again from 2011 | "Hold station" means do not pass your team-mate. |
| Parc fermé | Since 2003 | Setup is free in practice and sealed when qualifying starts. |
| Power-unit pool | Hybrid era from 2014, tightened since | This season's pool is 3 ICE, 3 turbo, 3 MGU-K, 2 energy stores. First extra part is 10 places, then 5. |
| Manual Override | This game's 2026 power unit | Legal only with battery above 20% and a gap of 1.0 second or less. |

## What was added

- Pit wall on the live race. It names the car, states one call, and can send "box for this tyre".
- Both cars can be selected. Hold station and Push lap are on the same sheet.
- The lap banner shows the call for the car that is still running.
- The timing tower shows compound and laps on that set.
- Weekend page: wing slider until parc fermé, then the value is locked. Practice can no longer rewrite the setup after Q1.
- Weekend page: power-unit counts, health, pending grid places, and a button per part.
- Debrief says whether the fastest lap scored the extra point.
- Splash and onboarding now describe the 30 second penalty.

## What was fixed while testing

- P1–P10 points were correct. The fastest lap did not add the point the debrief promised was absent. It now adds 1, and only inside the top ten.
- The 10 000-race balance run always left the same driver on pole, and the nominated player team never pitted, so one car won about 70% of the races. Pole now rotates and every car runs a strategy. That check is about the field, not a silent player.

## How it was checked

Run on 28 September 2026, offline Gradle.

- `RaceEngineerTest`: safety-car window, compound warning, undercut, overcut, Manual Override, fastest-lap offer, hold station, the point, and the parc fermé lock. All passed.
- Race, debrief, save, roster, economy, weather, tyre and the 24-circuit layout tests passed again.
- Load: 10 000 races in 128 seconds. The busiest winner took 36.7% of races (limit 45%). Average DNF 13.0%. No disqualifications. Ten races back to back passed. Five hundred navigation transitions passed.
- `:app:compileDebugKotlin` succeeded after a smart-cast fix on the "box for" button.

Not run: a handset pass, TalkBack, or an hour-long thermal soak. Those need the Pixel.

## Left alone on purpose

Real series names, liveries and circuit maps stay out. The roster was not renamed in this pass. A full hour on a handset, TalkBack, and a Play Store listing were not run here.
