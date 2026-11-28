# Age of Clicking

Age of Clicking is an Android auto-clicker that plays the mobile game **We Are Warriors** for you.

It ships with several **strategies**. Each one is a scripted sequence of taps that plays a battle or dungeon in a specific way and then repeats it. Different strategies farm different rewards, such as trophies, potions and dungeon skulls. The app runs as a floating overlay on top of the game, so you can start, pause and stop a strategy without leaving the game.

---

## How it works

The app is built from three parts:

| Component | Role |
|-----------|------|
| **`MainActivity`** | Launch screen. Requests the permissions the app needs and has two buttons: **Start Clicker** and **Start sharing screen**. |
| **`ClickerService`** | An Accessibility Service. It draws the floating overlays and sends tap gestures to the game with `dispatchGesture`. |
| **`ClickerMediaProjection`** | A foreground service that captures the screen through `MediaProjection`. It takes a new frame about once a second, so strategies can wait for buttons, pop-ups and wave banners by checking pixel colours instead of using fixed timers. |

A strategy (see [`Strategy.java`](app/src/main/java/com/jb/ageofclicking/Strategy.java)) is made of:

- **`setup`**: steps that run once when the strategy starts.
- **`strategy`**: steps that run in a loop until you stop it. The loop waits `delayBetweenRuns` seconds before each run.
- **Hooks**: `preSetupHook()` and `postExecutionHook()`. They run before setup and after each run, for example to update an extra overlay.

Each step is a method in [`StrategySteps.java`](app/src/main/java/com/jb/ageofclicking/StrategySteps.java). Some steps are simple taps (`spawnHero`, `clickThirdSkill`, `beginGame`, and so on). Others are detection steps that wait for something on screen: `detectGameEndPixel`, `detectFinalWave`, `detectWaveCrest` and `launchNewTimeline`.

### Screen detection

- **Pixel checks**: `ClickerMediaProjection` saves the colour of key pixels, such as the end-game button and the wave banner, to `SharedPreferences` on every frame. Strategies wait until a pixel turns a known colour. The colours are defined in [`Constants.java`](app/src/main/java/com/jb/ageofclicking/Constants.java).
- **Area search**: `ScreenImage.searchForPixelWithinRange` scans a rectangle of the screen for the first pixel of a given colour. This is how the app finds buttons whose position can change, like the close button on the results screen.
- **Light gate**: [`LightGate`](app/src/main/java/com/jb/ageofclicking/LightGate.java) watches a column of pixels and reports when any of them changes. This shows when a wave of enemies has reached a given point.

---

## Strategies

These strategies are available from the strategy selection overlay:

| Button | Strategy | What it does | Best for |
|:------:|----------|--------------|----------|
| 🔄 | **Basic** (`BasicStrategy`) | Starts the battle and waits for the usual game length (~85 s). Then it uses the third skill and spawns the hero, waits for the results screen, closes it, goes back to the previous battle and starts again. | Replaying a battle you can already win. Put a **push** skill in slot 3. |
| 🏰 | **Dungeon farm** (`DungeonFarmStrategy`) | Opens the Dungeons menu and enters the **Legends** dungeon. It waits for the enemy wave to reach a set point (light gate) and uses the third skill to wipe it, then leaves the battle and starts over. | Farming skulls quickly without finishing the dungeon. The skill in slot 3 must be able to kill the enemies on its own. |
| 🗺️ | **All skills** (`AllSkillsStrategy`) | Spawns the first unit, uses all three skills and spawns the hero. It then waits for the results screen and replays the previous battle. | General farming when every unit and skill is unlocked. |
| 👟 | **Timeline rush** (`TimelineRushStrategy`) | Starts the first battle of a timeline, spawns the hero right away and waits for the win. Then it skips the rest of the timeline and moves on to the next one. An extra overlay shows an estimate of the trophies (15 per timeline) and potions (57 per timeline) earned so far. | Farming trophies and potions by moving through timelines quickly. |
| 🏗️ | **Test** (`EmptyStrategy`) | Does nothing. Used during development to test the overlay and services. | Development only. |

### Running overlay

While a strategy runs, the overlay shows:

- **Step**: the step being executed right now.
- **Start time**: when the strategy was started.
- **Average time**: the average length of one run in seconds, not counting time spent paused.
- **Count**: how many runs have finished.

It also has a **⏸ pause/resume** button and a **❌ stop** button. Stop takes you back to the strategy selection overlay.

---

## Permissions

The app needs these permissions to work:

1. **Display over other apps** (`SYSTEM_ALERT_WINDOW`): shows the floating overlays on top of the game. The app asks for it on first launch.
2. **Accessibility service**: lets the app send taps to the game. Turn on *Age of Clicking* in **Settings → Accessibility**. The app opens this page if accessibility is off.
3. **Screen recording** (`MediaProjection`): lets the app see the screen to detect buttons, pop-ups and waves. Android asks for this when you press **Start sharing screen**.
4. **Notifications and foreground services** (`POST_NOTIFICATIONS`, `FOREGROUND_SERVICE_*`): keep the clicker and the screen capture running in the background. Each one shows an ongoing notification.

---

## Usage

1. Install the app and open **Age of Clicking**.
2. Allow **Display over other apps** and turn on the **Accessibility service** when asked.
3. Press **Start sharing screen** and accept the system prompt. Choose to share the entire screen.
4. Press **Start Clicker**. The strategy selection overlay appears in the top-left corner.
5. Open **We Are Warriors** and go to the screen the strategy expects. For most battle strategies this is the battle start screen. For Dungeon farm it is the main menu.
6. Tap a strategy button. It starts after about a second.
7. Use **⏸** to pause or resume and **❌** to stop. Press **⤾** on the selection overlay to close the clicker and go back to the app.

> **Note:** Tap positions and detection areas are fixed pixel coordinates in [`Coordinates.java`](app/src/main/java/com/jb/ageofclicking/Coordinates.java). They were set up for one particular phone screen (portrait, about 1080 px wide). On a device with a different resolution or aspect ratio, you will probably need to change these values.

---

## Building

**Requirements**

- Android Studio (recent version) with the Android SDK 35
- A device or emulator running **Android 7.0 (API 24)** or later

**Build from the command line**

```bash
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`. You can also open the project in Android Studio and run the `app` configuration.

**Project details**

| | |
|---|---|
| Package | `com.jb.ageofclicking` |
| Language | Java 8 |
| `minSdk` / `targetSdk` | 24 / 35 |

---

## Adding a strategy

1. Create a class in `Strategies/` that extends `Strategy`.
2. In the constructor, fill in `setup` and `strategy` with method references from `strategySteps`, and set `delayBetweenRuns` if needed.
3. Add any new tap or detection steps to `StrategySteps` and `BasicSteps`. Add their coordinates and colours to `Coordinates` and `Constants`.
4. Add a button to `res/layout/clicker_strategy_select.xml` and link it to the strategy in `ClickerService.launchStrategySelectionView()`.

---

## Disclaimer

This is a personal project and is not affiliated with or endorsed by the developers of We Are Warriors. Automating gameplay may break the game's terms of service. Use it at your own risk.
