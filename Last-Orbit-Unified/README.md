# LAST ORBIT - Advanced Arcade & Dreadnought Boss Edition

A fast-paced, high-performance 2D space survival arcade game built with Java Swing and Graphics2D.

---

## What's New in This Release

### 1. True Continuous Laser Beam (Feature 1)
- **Continuous Sustained Beam**: When the LASER power-up is activated, the spaceship projects a solid, continuous vertical energy beam extending from the ship's nose all the way to the top of the screen for the full 8-second duration (400 ticks).
- **Geometric Weapon Replacement**: Does not spawn ordinary forward bullets while active; the continuous beam itself acts as the primary weapon. Automatic forward blasters resume immediately upon beam expiration.
- **Continuous & Sustained Damage**: Destroys intersecting regular enemies and inflicts continuous tick-based sustained damage on Mid-Bosses.
- **Per-Target Damage Cooldown**: A per-target cooldown system prevents excessive damage on consecutive frames, ensuring fair and balanced boss encounters without instant deletion.
- **Efficient Vector Rendering**: Rendered using concentric geometric layers (outer cyan glow, inner bright cyan core, and white center filament) with ship emitter flares, eliminating expensive alpha blending and maintaining 50 FPS with zero lag.
- **Synergy with Spread & Pierce**: Triple Shot widens the beam and allows angled side blasters to fire alongside it; Pierce Through adds extra sustained damage.

### 2. Unique Boss Designs for Every Stage (Feature 2)
Every boss encounter now features a unique visual identity, distinct silhouette, custom weapon patterns, and unique entrance animation:
- **STAGE 1: ASTRO LEVIATHAN**
  * *Armor & Colors*: Violet thrusters, deep purple fuselage, and crimson wing plating with a glowing crimson/yellow core eye.
  * *Silhouette*: Swept-back aerodynamic fighter wings (140x76).
  * *Attack Pattern*: Heavy targeted plasma cannon aimed directly at the player with periodic twin flanking shots.
  * *Entrance*: Descends straight down from top center orbit.
- **STAGE 2: VOID DESTROYER**
  * *Armor & Colors*: Dark gunmetal hull with emerald green armor shells and a large glowing green reactor core.
  * *Silhouette*: Broad, heavy armored battleship outriggers (160x84).
  * *Attack Pattern*: Twin forward railgun cannons combined with angled lateral projectile salvos.
  * *Entrance*: Glides diagonally into the arena from the top-left quadrant.
- **STAGE 3: INFERNO WRAITH**
  * *Armor & Colors*: Aggressive dark crimson and fiery orange razor plating with an orange fusion reactor.
  * *Silhouette*: Forward-swept razor delta blades with a sharp stiletto needle nose (136x88).
  * *Attack Pattern*: Fast, multi-directional 5-way spread attacks.
  * *Entrance*: High-speed angled sweep from top right.
- **STAGE 4: COSMIC TYRANT**
  * *Armor & Colors*: Midnight navy and silver/platinum tiered armor plates with a brilliant blue energy core.
  * *Silhouette*: Massive symmetrical dreadnought hull with five rear engine flares and twin bombardment turrets (170x92).
  * *Attack Pattern*: Heavy 3-way spread patterns plus dual targeted forward cannon salvos.
  * *Entrance*: Slow, imposing descent from high orbit.
- **Progressive Difficulty & Scaling**:
  * Health scales cumulatively with stage (Stage 1: 41 HP, Stage 2: 57 HP, Stage 3: 73 HP, Stage 4: 97 HP).
  * Score rewards scale with stage (Stage 1: 3,000 pts, Stage 2: 4,000 pts, Stage 3: 5,000 pts, Stage 4: 6,000 pts).
  * Exactly one active boss at any time; 5,000-point spawning milestones are strictly preserved.
  * Health bar HUD displays the boss name, stage number, and current/maximum HP.

### 3. Persistent High Score System (Feature 3)
- **Top HUD Integration**: Displays `SCORE`, `HIGH`, and `LEVEL` clearly in the upper HUD area alongside the graphical heart icons.
- **Persistent Storage**: Utilizes the Java Preferences API (`Preferences.userNodeForPackage`) with an automatic local file fallback (`~/.last_orbit_highscore.dat`) to ensure reliability across all operating systems.
- **Immediate Record Updates**: The high score is updated and saved immediately whenever the player's score exceeds the record.
- **Session Preservation**: Restarting the game (pressing `[R]`) or closing and reopening the application preserves the high score without resetting.
- **Safe Defaults**: Defaults safely to 0 if no record exists or if storage is uninitialized.

---

## Controls

| Key | Action |
| :--- | :--- |
| **Arrow Keys / W, A, S, D** | Move Spaceship (Up, Down, Left, Right) |
| **Automatic Fire** | Enabled by default (fires continuously) |
| **Spacebar** | Manual blaster trigger |
| **[1], [2], [3], [4], [5]** | Activate Power-Up in Inventory Slot 1 through 5 |
| **R** | Restart game from Game Over screen |

---

## Power-Up Arsenal (5-Slot Inventory)

1. **LASER (L)**: Projects a continuous vertical energy beam extending from the ship to the top of the screen for 8 seconds.
2. **RAPID FIRE (R)**: Cuts weapon firing delay from ~280ms down to ~100ms for 8 seconds.
3. **PIERCE THROUGH (P)**: Blaster projectiles penetrate and destroy multiple sequential enemies in a single trajectory for 8 seconds.
4. **TRIPLE SHOT (T)**: Fires a 3-way angled spread (-15°, 0°, +15°) for 8 seconds.
5. **ENERGY SHIELD (S)**: Full invulnerability barrier deflecting all enemy collisions and projectile hits for 6 seconds.
6. **REVIVE (♥)**: Instantly restores 1 heart (up to maximum 5 hearts).

---

## Compilation & Execution

### Prerequisites
- JDK 8 or higher (tested with OpenJDK 21).

### Compiling
From the workspace root:
```powershell
& "$env:LOCALAPPDATA\Programs\jdk-21\bin\javac.exe" -d "Last-Orbit-Unified\bin" (Get-ChildItem "Last-Orbit-Unified\src\*.java").FullName
```
Or if `javac` is on PATH:
```bash
cd Last-Orbit-Unified
javac -d bin src/*.java
```

### Running
```powershell
& "$env:LOCALAPPDATA\Programs\jdk-21\bin\java.exe" -cp "Last-Orbit-Unified\bin" SpaceShooter
```
Or:
```bash
cd Last-Orbit-Unified
java -cp bin SpaceShooter
```

### Running Test Verification Suite
```powershell
& "$env:LOCALAPPDATA\Programs\jdk-21\bin\javac.exe" -cp "Last-Orbit-Unified\bin" -d "Last-Orbit-Unified\bin" "Last-Orbit-Unified\test\TestGameSuite.java"
& "$env:LOCALAPPDATA\Programs\jdk-21\bin\java.exe" -cp "Last-Orbit-Unified\bin" TestGameSuite
```
All 149 automated tests execute across 21 test categories and verify all features with 100% pass rate.
