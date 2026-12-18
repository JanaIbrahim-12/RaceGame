<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&height=240&color=0:0b0d12,50:ff2e63,100:08d9d6&text=ULTIMATE%20TOP-DOWN%20RACING&fontColor=ffffff&fontSize=46&fontAlignY=38&desc=Two%20players.%20One%20keyboard.%20Zero%20mercy.&descAlignY=60&descSize=20&animation=fadeIn" alt="Ultimate Top-Down Racing" width="100%"/>

<br/>

<img src="https://readme-typing-svg.demolab.com?font=Orbitron&weight=700&size=22&duration=3200&pause=900&color=08D9D6&center=true&vCenter=true&width=720&lines=16+vehicles.+8+circuits.+0+image+files.;Handbrake+drifts.+Nitro+bursts.+Real+damage.;Built+in+pure+JavaFX%2C+drawn+entirely+in+code." alt="typing animation"/>

<br/><br/>

![Java](https://img.shields.io/badge/Java-17-ff2e63?style=for-the-badge&logo=openjdk&logoColor=white&labelColor=0b0d12)
![JavaFX](https://img.shields.io/badge/JavaFX-17-08d9d6?style=for-the-badge&logo=java&logoColor=white&labelColor=0b0d12)
![Players](https://img.shields.io/badge/Players-2%20local-f5c542?style=for-the-badge&labelColor=0b0d12)
![Assets](https://img.shields.io/badge/Image%20assets-0-84cc16?style=for-the-badge&labelColor=0b0d12)
![Course](https://img.shields.io/badge/Programming%20II-Final%20Project-a855f7?style=for-the-badge&labelColor=0b0d12)

<br/>

[**Play it**](#-getting-it-running) &nbsp;·&nbsp; [**Controls**](#-controls) &nbsp;·&nbsp; [**Garage**](#-the-garage) &nbsp;·&nbsp; [**Circuits**](#-the-circuits) &nbsp;·&nbsp; [**Under the hood**](#-under-the-hood)

</div>

<br/>

<div align="center">

```text
 ┌──────────────────────────────────────────────────────────┐
 │   🔴   🔴   🔴   🔴   🔴        GET READY        🟢 GO!   │
 └──────────────────────────────────────────────────────────┘
```

| 🚗 **16** | 🌍 **8** | 📦 **76** | 📝 **5,000+** | 🎞️ **120** | 🖼️ **0** |
|:--:|:--:|:--:|:--:|:--:|:--:|
| vehicles | circuits | Java classes | lines of code | physics steps / sec | image files |

</div>

<br/>

<img src="https://capsule-render.vercel.app/api?type=rect&height=3&color=0:ff2e63,50:f5c542,100:08d9d6" width="100%" alt=""/>

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=soft&height=90&color=0:ff2e63,100:0b0d12&text=WHAT%20IS%20THIS%3F&fontColor=ffffff&fontSize=30&fontAlignY=55" alt="WHAT%20IS%20THIS%3F" width="100%"/>

</div>

It's a top-down racing game for two people sharing one keyboard. You pick a car, pick a circuit, pick how many laps, and then try to put your friend into a wall.

We built it for our Programming II final project. The assignment asked for a simple two-player racer. We got a bit carried away, so now it has a handbrake, nitro, a damage system that actually slows your car down, a garage of sixteen vehicles, eight circuits with their own look, and an engine sound that is generated from scratch while you drive.

The part we're proudest of: **there isn't a single image or audio file in this repo.** Every car, every tree, every skid mark and every engine note is drawn or synthesised in code. Open the project folder and you'll only find `.java` files.

<br/>

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=soft&height=90&color=0:f5c542,100:ff2e63&text=HIGHLIGHTS&fontColor=ffffff&fontSize=30&fontAlignY=55" alt="HIGHLIGHTS" width="100%"/>

</div>

<table>
<tr>
<td width="50%" valign="top">

### 🚗 &nbsp;A proper garage
Sixteen vehicles, from a go-kart that turns on a coin to a dragster that only really wants to go in a straight line. Every one has its own speed, acceleration, handling and weight.

### 🔥 &nbsp;Handbrake and nitro
Hold the handbrake into a corner and the car breaks loose and drifts. Hit nitro and you get a real burst of top speed and acceleration, as long as you have the tank for it.

### 💥 &nbsp;Damage that matters
Hit things hard enough and your car suffers. Damage lowers your top speed, your acceleration *and* your handling, so a sloppy first lap follows you all race.

</td>
<td width="50%" valign="top">

### 🗺️ &nbsp;Eight circuits
Each track has its own surface colours, scenery and mood. Four of them are lit by day, and two are night races.

### 🧱 &nbsp;Surfaces you can feel
Road, grass, sand, snow, concrete and walls all change how the car behaves. Cutting a corner across the grass costs you.

### 🔊 &nbsp;Sound with no sound files
Engine notes and effects are generated live by synthesiser classes, so the engine pitch follows what your car is actually doing.

</td>
</tr>
</table>

<br/>

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=soft&height=90&color=0:08d9d6,100:0b0d12&text=CONTROLS&fontColor=ffffff&fontSize=30&fontAlignY=55" alt="CONTROLS" width="100%"/>

</div>

Both players drive at the same time on the same keyboard.

<div align="center">

| | <img src="https://img.shields.io/badge/PLAYER%201-ff2e63?style=flat-square&labelColor=0b0d12"/> | <img src="https://img.shields.io/badge/PLAYER%202-08d9d6?style=flat-square&labelColor=0b0d12"/> |
|:--|:--:|:--:|
| **Accelerate** | <kbd>W</kbd> | <kbd>↑</kbd> |
| **Brake / Reverse** | <kbd>S</kbd> | <kbd>↓</kbd> |
| **Steer left** | <kbd>A</kbd> | <kbd>←</kbd> |
| **Steer right** | <kbd>D</kbd> | <kbd>→</kbd> |
| **Handbrake** | <kbd>Space</kbd> | <kbd>.</kbd> |
| **Nitro** | <kbd>Shift</kbd> | <kbd>/</kbd> |
| **Respawn on the road** | <kbd>R</kbd> | <kbd>Enter</kbd> |

</div>

| Key | What it does |
|:--:|:--|
| <kbd>Esc</kbd> | Pause the race |
| <kbd>F1</kbd> | Show gates and hit circles (handy when you're debugging, or just curious) |
| <kbd>F11</kbd> | Full screen |

> [!TIP]
> Stuck against a wall? Don't wait it out. Hit your respawn key and the game puts you back on the road.

<br/>

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=soft&height=90&color=0:a855f7,100:ff2e63&text=HOW%20A%20LAP%20WORKS&fontColor=ffffff&fontSize=30&fontAlignY=55" alt="HOW%20A%20LAP%20WORKS" width="100%"/>

</div>

The rules are simple, but the game is strict about them.

1. Drive through **every checkpoint, in order**.
2. Cross the **finish line**.
3. That's one lap.

Driving back and forth over the line gives you nothing, and neither does going through a gate the wrong way. The first player to finish the chosen number of laps (**1, 3 or 5**) wins. A lap validator keeps everyone honest.

<br/>

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=soft&height=90&color=0:ff2e63,100:f5c542&text=THE%20GARAGE&fontColor=ffffff&fontSize=30&fontAlignY=55" alt="THE%20GARAGE" width="100%"/>

</div>

Sixteen vehicles. The bars are relative to the best in each stat, so you can see at a glance what each one is good at.

<div align="center">

| Vehicle | Top speed | Acceleration | Handling |
|:--|:--|:--|:--|
| **Sports Car** | `▰▰▰▰▰▰▰▱` | `▰▰▰▰▰▰▰▱` | `▰▰▰▰▰▰▰▱` |
| **Supercar** | `▰▰▰▰▰▰▰▱` | `▰▰▰▰▰▰▱▱` | `▰▰▰▰▱▱▱▱` |
| **Tesla** | `▰▰▰▰▰▰▰▱` | `▰▰▰▰▰▰▰▰` | `▰▰▰▰▰▰▱▱` |
| **Formula Car** | `▰▰▰▰▰▰▰▱` | `▰▰▰▰▰▰▱▱` | `▰▰▰▰▰▰▱▱` |
| **Dragster** | `▰▰▰▰▰▰▰▰` | `▰▰▰▰▰▰▰▰` | `▰▰▰▱▱▱▱▱` |
| **Muscle Car** | `▰▰▰▰▰▰▱▱` | `▰▰▰▰▰▰▰▱` | `▰▰▰▰▰▱▱▱` |
| **Rally Car** | `▰▰▰▰▰▰▱▱` | `▰▰▰▰▰▱▱▱` | `▰▰▰▰▰▰▱▱` |
| **Drift Car** | `▰▰▰▰▰▰▱▱` | `▰▰▰▰▰▱▱▱` | `▰▰▰▰▰▰▰▱` |
| **Street Racer** | `▰▰▰▰▰▰▱▱` | `▰▰▰▰▰▱▱▱` | `▰▰▰▰▰▰▱▱` |
| **Electric Car** | `▰▰▰▰▰▰▱▱` | `▰▰▰▰▰▰▰▱` | `▰▰▰▰▰▱▱▱` |
| **Police Car** | `▰▰▰▰▰▰▰▱` | `▰▰▰▰▰▰▱▱` | `▰▰▰▰▰▰▱▱` |
| **Buggy** | `▰▰▰▰▰▱▱▱` | `▰▰▰▰▱▱▱▱` | `▰▰▰▰▰▰▰▱` |
| **Go-Kart** | `▰▰▰▰▰▱▱▱` | `▰▰▰▰▰▰▰▱` | `▰▰▰▰▰▰▰▰` |
| **Bike** | `▰▰▰▰▰▱▱▱` | `▰▰▰▰▱▱▱▱` | `▰▰▰▰▰▰▱▱` |
| **Truck** | `▰▰▰▰▰▱▱▱` | `▰▰▰▰▱▱▱▱` | `▰▰▰▰▱▱▱▱` |
| **Monster Truck** | `▰▰▰▰▱▱▱▱` | `▰▰▰▱▱▱▱▱` | `▰▰▰▰▱▱▱▱` |

</div>

A few we'd point you to first: the **Dragster** is the fastest thing in the game and a nightmare in corners, the **Go-Kart** has the best handling by far, and the **Monster Truck** is slow but heavy enough to shrug off a lot.

<br/>

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=soft&height=90&color=0:08d9d6,100:a855f7&text=THE%20CIRCUITS&fontColor=ffffff&fontSize=30&fontAlignY=55" alt="THE%20CIRCUITS" width="100%"/>

</div>

<div align="center">

| Circuit | Difficulty | Vibe |
|:--|:--|:--|
| <img src="https://img.shields.io/badge/Green%20Valley-88e07f?style=flat-square&labelColor=0b0d12" alt="Green Valley"/> | Easy | Classic daylight circuit, the one to learn on |
| <img src="https://img.shields.io/badge/Desert%20Speedway-e9c46a?style=flat-square&labelColor=0b0d12" alt="Desert Speedway"/> | Easy | Wide sandy straights, rocks waiting for mistakes |
| <img src="https://img.shields.io/badge/Snow%20Mountain-bfe3ff?style=flat-square&labelColor=0b0d12" alt="Snow Mountain"/> | Medium | Pale road, low grip, no forgiveness |
| <img src="https://img.shields.io/badge/Coral%20Bay-ff7f50?style=flat-square&labelColor=0b0d12" alt="Coral Bay"/> | Medium | Bright coastline, tight rhythm |
| <img src="https://img.shields.io/badge/Redwood%20Pass-f59e0b?style=flat-square&labelColor=0b0d12" alt="Redwood Pass"/> | Medium | Dark timber and a narrow warm-lit road |
| <img src="https://img.shields.io/badge/Neon%20City-22d3ee?style=flat-square&labelColor=0b0d12" alt="Neon City"/> | Hard | Night race, tight turns, glowing everything |
| <img src="https://img.shields.io/badge/Industrial%20Circuit-ff7b00?style=flat-square&labelColor=0b0d12" alt="Industrial Circuit"/> | Hard | Concrete, hazard orange, zero room |
| <img src="https://img.shields.io/badge/Magma%20Run-ff6a1a?style=flat-square&labelColor=0b0d12" alt="Magma Run"/> | Hard | Night race beside the lava |

</div>

The badge colour on each track is its accent colour in the game. Tracks also place obstacles (cones, tyre stacks, rocks), **boost pads** that kick you forward, and **oil spills** that take your grip away.

<br/>

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=soft&height=90&color=0:84cc16,100:08d9d6&text=PIT%20STOP%20%E2%80%94%20GET%20IT%20RUNNING&fontColor=ffffff&fontSize=30&fontAlignY=55" alt="PIT%20STOP%20%E2%80%94%20GET%20IT%20RUNNING" width="100%"/>

</div>

You need **JDK 17** and the **JavaFX 17 SDK** (the `controls` and `media` modules). That's it, there is no Maven or Gradle to fight with.

### Option 1: IntelliJ IDEA

1. Open the `RaceGame` folder as a project.
2. Make sure the JavaFX library points at your JavaFX SDK `lib` folder (*File → Project Structure → Libraries*).
3. Run the **Main** configuration.

### Option 2: Windows, one click

Double-click `run-intellij.bat`. It compiles everything and launches the game.

If your JavaFX SDK isn't at the default path, set `JAVA_FX_LIB` first:

```bat
set JAVA_FX_LIB=C:\path\to\javafx-sdk-17\lib
run-intellij.bat
```

### Option 3: Any OS, by hand

```bash
# from the project root
find src/main/java -name "*.java" > sources.txt

javac --release 17 \
      --module-path /path/to/javafx-sdk-17/lib \
      --add-modules javafx.controls,javafx.media \
      -d out/classes @sources.txt

java  --module-path /path/to/javafx-sdk-17/lib \
      --add-modules javafx.controls,javafx.media \
      -cp out/classes app.Main
```

<br/>

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=soft&height=90&color=0:ff7b00,100:ff2e63&text=UNDER%20THE%20HOOD&fontColor=ffffff&fontSize=30&fontAlignY=55" alt="UNDER%20THE%20HOOD" width="100%"/>

</div>

The code is split into small packages that each do one job.

```mermaid
flowchart LR
    A[app<br/>Main · GameManager · Settings] --> U[ui<br/>menus · HUD · renderers]
    A --> R[race<br/>controller · lap validator · timer]
    R --> P[physics<br/>engine · collisions · hitboxes]
    P --> V[vehicles<br/>16 types · stats · damage]
    P --> T[tracks<br/>geometry · surfaces · checkpoints]
    T --> O[objects<br/>obstacles · boosts · oil]
    U --> F[fx<br/>particles · skid marks · shake]
    A --> AU[audio<br/>engine + sound synth]
    PL[players<br/>input manager] --> P
```

| Package | What lives there |
|:--|:--|
| `app` | Entry point, game state machine, scene switching, saved settings |
| `ui` | Main menu, race setup, HUD, pause and results panels, track and vehicle drawing |
| `race` | Race flow, lap and checkpoint validation, timing, results |
| `physics` | Movement, drift, surface handling, collision response |
| `vehicles` | The `Vehicle` base class and all sixteen cars, each with its own stats |
| `tracks` | Track geometry built from corner points, themes, gates, checkpoints, surfaces |
| `objects` | Obstacles, boost pads and oil spills |
| `fx` | Particles, skid marks and screen shake |
| `audio` | Engine and effect synthesis |
| `players` | Key bindings for both players |

**A few details we enjoyed building:**

- **Fixed physics step.** The simulation runs at 120 steps per second no matter how fast your screen is, so the game feels the same on any machine.
- **Resolution independent.** The game is designed at 1280 × 800 and scales to whatever window or full screen you give it.
- **Tracks from corners.** Each circuit is a list of corner points with a radius, and the road, shoulders and checkpoints are generated from that.
- **Remembers your settings.** Music and effect volume, mute, screen shake, particles and the controls hint are saved between runs.

<br/>


### 🔀 The game flow

```mermaid
stateDiagram-v2
    [*] --> MENU
    MENU --> RACE_SETUP: Play
    MENU --> HOW_TO_PLAY: How to play
    MENU --> SETTINGS: Settings
    HOW_TO_PLAY --> MENU: Back
    SETTINGS --> MENU: Back
    RACE_SETUP --> RACE: Pick cars, track, laps
    RACE --> RESULTS: Someone finishes
    RESULTS --> MENU
    RESULTS --> RACE_SETUP: Race again
```

### 🏎️💨 A race, step by step

```mermaid
sequenceDiagram
    participant P as Players
    participant I as InputManager
    participant E as PhysicsEngine
    participant R as RaceController
    participant H as HUD
    loop every 1/120 s
        P->>I: keys pressed
        I->>E: steer, throttle, handbrake, nitro
        E->>E: surface, drift, collisions, damage
        E->>R: new positions
        R->>R: checkpoints and laps validated
        R->>H: speed, nitro, damage, lap
    end
    R-->>P: results screen
```

<br/>

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=soft&height=90&color=0:94a3b8,100:0b0d12&text=SETTINGS&fontColor=ffffff&fontSize=30&fontAlignY=55" alt="SETTINGS" width="100%"/>

</div>

From the main menu you can change music volume, effects volume, mute everything, and switch **screen shake**, **particles** and the **controls hint** on or off. If your PC is struggling, turn particles off first.

<br/>

<!--
## 📸 Screenshots
Drop your screenshots in a docs/ folder and uncomment this block.

<div align="center">
<img src="docs/menu.png" width="49%"/> <img src="docs/garage.png" width="49%"/>
<img src="docs/race.png" width="49%"/> <img src="docs/results.png" width="49%"/>
</div>
-->


<div align="center">

<img src="https://capsule-render.vercel.app/api?type=soft&height=90&color=0:a855f7,100:08d9d6&text=FAQ&fontColor=ffffff&fontSize=30&fontAlignY=55" alt="FAQ" width="100%"/>

</div>

<details>
<summary><b>The game won't start and says JavaFX is missing.</b></summary>
<br/>

JavaFX isn't bundled with the JDK any more. Download the JavaFX 17 SDK, then point `JAVA_FX_LIB` (for the `.bat` file) or the IntelliJ library at its `lib` folder.

</details>

<details>
<summary><b>Do I need to install any audio or image files?</b></summary>
<br/>

No. Everything you see is drawn in code and everything you hear is synthesised live. That's the point of the project.

</details>

<details>
<summary><b>It runs slowly on my laptop.</b></summary>
<br/>

Open Settings and turn **particles** and **screen shake** off. The physics runs on a fixed step, so the gameplay stays the same either way.

</details>

<details>
<summary><b>Can I play on my own?</b></summary>
<br/>

Right now it's built for two players on one keyboard. Solo play with AI opponents is on the list below.

</details>

<details>
<summary><b>What are those circles and lines when I press F1?</b></summary>
<br/>

The checkpoint gates and the hit circles used for collisions. Press it again to hide them.

</details>

<br/>

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=soft&height=90&color=0:22d3ee,100:0b0d12&text=PROJECT%20LAYOUT&fontColor=ffffff&fontSize=30&fontAlignY=55" alt="PROJECT%20LAYOUT" width="100%"/>

</div>

```text
RaceGame/
├── src/main/java/
│   ├── app/        ├── audio/      ├── fx/
│   ├── objects/    ├── physics/    ├── players/
│   ├── race/       ├── tracks/     ├── ui/
│   └── vehicles/
├── run-intellij.bat
└── RaceGame.iml
```

<br/>

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=soft&height=90&color=0:f5c542,100:ff2e63&text=NEXT%20LAP&fontColor=ffffff&fontSize=30&fontAlignY=55" alt="NEXT%20LAP" width="100%"/>

</div>

- AI opponents for solo play
- Ghost laps and best-time records per circuit
- Gamepad support
- More circuits and a track editor

<br/>

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=soft&height=90&color=0:ff2e63,100:08d9d6&text=THE%20CREW&fontColor=ffffff&fontSize=30&fontAlignY=55" alt="THE%20CREW" width="100%"/>

<br/>

### Made by

<table>
<tr>
<td align="center" width="20%"><img src="https://img.shields.io/badge/-JI-ff2e63?style=for-the-badge&labelColor=0b0d12" alt="JI"/><br/><br/><b>Jana Ibrahim</b></td>
<td align="center" width="20%"><img src="https://img.shields.io/badge/-AG-f5c542?style=for-the-badge&labelColor=0b0d12" alt="AG"/><br/><br/><b>Asmaa Gamal</b></td>
<td align="center" width="20%"><img src="https://img.shields.io/badge/-ME-08d9d6?style=for-the-badge&labelColor=0b0d12" alt="ME"/><br/><br/><b>Mostafa Elsayed</b></td>
<td align="center" width="20%"><img src="https://img.shields.io/badge/-HE-a855f7?style=for-the-badge&labelColor=0b0d12" alt="HE"/><br/><br/><b>Hala Eslam</b></td>
<td align="center" width="20%"><img src="https://img.shields.io/badge/-MH-84cc16?style=for-the-badge&labelColor=0b0d12" alt="MH"/><br/><br/><b>Mohammed Hany</b></td>
</tr>
</table>

<br/>

*Five people, one codebase, a lot of arguing over whose car is fastest.*

If you got this far, thanks for reading. Now go and beat your friend.

</div>

<br/>

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&height=120&color=0:08d9d6,50:ff2e63,100:0b0d12&section=footer" width="100%" alt=""/>

**Made with too much caffeine and one very loud keyboard.** 🏁

`Jana Ibrahim` · `Asmaa Gamal` · `Mostafa Elsayed` · `Hala Eslam` · `Mohammed Hany`

</div>
