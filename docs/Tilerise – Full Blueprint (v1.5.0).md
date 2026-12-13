# Tilerise – Full Blueprint (v1.5.0)

By AAJLI Abdallah · ingenieur.aajli@gmail.com · github.com/aajli-Abdallah · aajli.com

© 2026 AAJLI Abdallah. All rights reserved. This document supersedes the earlier "Blueprint and Changelog" doc.

## 1. Overview

- **Product:** Tilerise, an offline sliding-and-merging tile puzzle (2048 family) for Android, built to be played on flights. No account, no ads, no network, no permissions.
- **Identity:** applicationId com.aajli.tilerise, versionName 1.5.0, versionCode 10500, minSdk 26, compile/target SDK 34.
- **Goals:** fast to open, resumable at any moment, ad-free, personal; many modes so it stays fun on long trips.
- **Non-goals (now):** online features, accounts, leaderboards, in-app purchases, photos or attachments.
- **Constraint:** the assistant cannot compile or run Android code. The owner builds and tests every version, so every release is delivered as a full project zip (Tilerise-v\<version>.zip) with minimal, targeted patches.

## 2. Product specification

### 2.1 Game basics

- Board is square, 3x3 to 6x6 (default 4x4). Swipe in four directions; all tiles slide as far as possible and merge by the active rule. After each effective move one new tile spawns (small tile 90%, bigger 10%).
- A move that changes nothing is ignored (no spawn, no vibration).
- Score increases by the value of each tile created by a merge. Best score is kept per configuration (see 5.3).
- A game is over when no move is possible, when the player taps End, or when the Blitz clock reaches zero.

### 2.2 Rules (variants)

| Rule | Merge condition | Result | Spawn (90% / 10%) |
| --- | --- | --- | --- |
| x2 (classic) | two equal tiles | sum (double) | 2 / 4 |
| x3 | two equal tiles | triple (3+3 gives 9) | 3 / 9 |
| Fibonacci | neighbours in 1,2,3,5,8,13... (and 1+1) | sum | 1 / 2 |

Two equal tiles other than 1+1 do not merge in Fibonacci. A tile merges at most once per move.

### 2.3 Win tile per size and rule

| Size | x2 | x3 | Fibonacci |
| --- | --- | --- | --- |
| 3x3 | 256 | 81 | 89 |
| 4x4 | 2048 | 729 | 610 |
| 5x5 | 4096 | 2187 | 987 |
| 6x6 | 8192 | 6561 | 2584 |

In Classic and Daily, reaching the target shows "You reached N!" with Keep going (play continues, no more prompts for that game). Zen and Blitz never show the prompt.

### 2.4 Modes

| Mode | Rules of the mode |
| --- | --- |
| Classic | Chosen size, rule and options. One-step undo. Win prompt. |
| Zen | Same board options. Unlimited-style undo (last 100 moves). No win prompt. When stuck, overlay "Board is full" with Undo. |
| Daily | Always 4x4, x2, no obstacles, no power-ups. Seeded by the device's local date (yyyyMMdd), so the tile sequence is the same for everyone that day. One-step undo that also rewinds the tile sequence. Best score per day. |
| Blitz | 3 minutes, no undo. Clock starts at the first move and runs only while the app is visible. Time shown in the header subtitle. No win prompt. |

### 2.5 Options (New game dialog)

- **Board size** 3x3 to 6x6 (Daily forces 4x4).
- **Rules** x2, x3, Fibonacci.
- **Obstacles:** blocked cells tiles cannot cross (1 on 3x3, 2 on 4x4, 3 on 5x5, 4 on 6x6). Placement is seeded.
- **Power-ups:** Classic and Zen only. Each game starts with 2 Remove and 2 Swap uses. Remove deletes one tile; Swap exchanges two tiles. Select the power-up button, then tap the tile(s). Tapping the active button cancels; a swipe also cancels. Power-ups are undoable but uses are not refunded. Power-up games keep their own best score.
- Choosing an option incompatible with Daily switches the mode to Classic. Blitz and Daily ignore power-ups.

### 2.6 Controls

Toolbar: **Undo**, **+ New** (opens the dialog; warns when a game is in progress), **End** (finishes the game, keeps the score; Undo can resume it), **Settings**. The game-over overlay shows the final score and opens the New game dialog.

### 2.7 Stats, history, achievements

Open from Settings, Stats and history. Shows games played, best score, best tile, average score, total moves, daily streak (current and best) and the 30 latest games (date, size, mode and tags, score, top tile). 19 achievements, all derived from the history: first game, 10 and 50 games, tiles 512/1024/2048/4096, scores 10,000 and 30,000, 256 on 3x3, 2048 on 5x5, first daily, daily streaks 3 and 7, Zen 200 moves, first Blitz, first game with obstacles, first x3 game, first Fibonacci game.

## 3. Architecture

### 3.1 Stack

Kotlin 2.0.20, Jetpack Compose (BOM 2024.09.00) with Material 3, Room 2.6.1 via KSP 2.0.20-1.0.25, AGP 8.5.2, Gradle 8.7, JDK 17, core-splashscreen 1.0.1, activity-compose 1.9.2, lifecycle-viewmodel-ktx 2.8.6, JUnit 4.13.2. Only stable Compose APIs are used. One ViewModel, StateFlows, offline first.

### 3.2 Source map (package com.aajli.tilerise)

- **MainActivity.kt:** installs the splash (held until the ViewModel has loaded), edge-to-edge, forwards onStart/onStop to the ViewModel (Blitz clock), hosts TileriseApp: Welcome (first launch), Game, Settings, Stats (Settings and Stats use rememberSaveable flags plus BackHandler).
- **GameViewModel.kt:** all game state and persistence orchestration; UiState and TileUi models.
- **game/GameEngine.kt:** pure rules (no Android).
- **game/Stats.kt:** pure statistics, streaks and achievements.
- **data/Db.kt:** Room entities, DAO, migrations, database.
- **data/SettingsStore.kt:** SharedPreferences exposed as StateFlows.
- **ui/Theme.kt:** colour schemes, AMOLED, tile colours and skins.
- **ui/WelcomeScreen.kt, GameScreen.kt, SettingsScreen.kt, StatsScreen.kt.**
- **res:** strings (all UI text), themes (splash + app), colours, adaptive icon vectors.
- **test:** GameEngineTest, GameEngineTraceTest, RulesTest, StatsTest (21 unit tests, written but never run by the assistant).

### 3.3 State flow

1. Authoritative state lives in private fields of GameViewModel. It is never read back from the StateFlow (avoids stale reads after rapid writes).
2. After every change the ViewModel calls publish(), which builds an immutable UiState (tiles, blocked cells, score, best, flags, power-up counts, clock) and emits it.
3. persist() builds a SavedGame, a BestScore and (after the first move) a GameRun, and writes them in one coroutine under a FIFO Mutex so rapid moves are stored in order.
4. The UI only observes UiState and settings flows and calls ViewModel functions: move, undo, newGame, endGame, continueAfterWin, startPick, tapCell, refreshRuns, setForeground.

### 3.4 Tiles and animation

The engine returns tile movements (from, to, merged). The ViewModel keeps a mirror list of TileUi (id, value, cell, dying, fresh). Surviving tiles keep their id and slide (110 ms tween). Merging tiles are marked dying and removed after 140 ms while the merged tile pops in. Spawned tiles pop in. If the mirror ever disagrees with the board, it is rebuilt from the board. Reduce motion replaces the slide with an instant move and disables the pop.

### 3.5 Blitz clock

A coroutine ticks every 500 ms using SystemClock.elapsedRealtime, only while the app is in the foreground, the game is not over and the first move has been made. At zero the game ends. The remaining time is persisted at each move and when the app goes to the background.

## 4. Game engine specification

- **Board:** row-major IntArray; 0 empty, -1 blocked, greater than 0 a tile.
- **Line processing:** for a swipe, each row or column is read in the movement direction. Obstacles split the line into independent segments. Inside a segment the tiles are compacted and adjacent mergeable pairs are merged left to right, once each.
- **Results:** new board, points gained, and a list of movements for animation. A move returns null when the board does not change.
- **Tile spawning is stateless:** tile number i of a game uses Random(splitmix64(seed + i)). Same seed, same index and same board always give the same tile, so games can be resumed, undo can rewind the sequence, and the Daily is identical for everyone.
- **Obstacle placement:** a seeded shuffle of the cell indices, taking the first N. A layout can wall off a corner cell (known limitation).
- **Levels:** each value maps to a level (x2: log2, x3: log3, Fibonacci: index) used for colours.
- **canMove:** true if any of the four directions changes the board.

## 5. Persistence

### 5.1 Tables (Room schema version 5, exportSchema on)

| Table | Columns |
| --- | --- |
| saved\_game (one row, id 1) | id, size, mode, board (csv), score, history, gameOver, keepGoing, seed, spawns, gameId, rule, obstacles, timeLeft, powerups, removes, swaps |
| best\_score | id (text key), best |
| game\_run (one row per game, UUID) | id, endedAt, size, mode, seed, score, maxTile, moves, rule, obstacles |

GameRun stores its own snapshot values; statistics are never recomputed from current settings. Games are recorded after their first move and updated after each move. Mode codes: 0 Classic, 1 Zen, 2 Daily, 3 Blitz. Rule codes: 0 x2, 1 x3, 2 Fibonacci.

### 5.2 History format

Undo history is a text column: entries separated by semicolons, each "score:spawns:board" with the board as comma-separated values, oldest first. The decoder also accepts the older "score:board" form (spawns unknown, the current spawn index is kept). Caps: Classic and Daily 1 entry, Zen 100, Blitz 0.

### 5.3 Best score keys

Daily: d-\<yyyyMMdd>. Plain x2 without options: \<size>-\<mode> (the format used by older versions). Otherwise: \<size>-\<mode>-\<rule>-<0 or 1 obstacles>, with -p appended for power-ups.

### 5.4 Migrations (never destructive)

| From to | Change |
| --- | --- |
| 1 to 2 | saved\_game rebuilt with size, mode, history; best\_score created from the old stats table (old best becomes 4x4 Classic); stats dropped |
| 2 to 3 | saved\_game gets seed, spawns, gameId; game\_run created |
| 3 to 4 | saved\_game gets rule, obstacles, timeLeft; game\_run gets rule, obstacles |
| 4 to 5 | saved\_game gets powerups, removes, swaps (ALTER with defaults, matching the entity defaults) |

Rule: every schema change bumps the version and adds a Migration. None of the migrations has been run through an instrumented test yet.

### 5.5 Settings (SharedPreferences)

theme (0 system, 1 light, 2 dark, 3 AMOLED black), dynamic colour, haptics, welcome\_seen, skin, large\_text, reduce\_motion (defaults to the system animation setting).

## 6. UI and UX

- **Splash:** system splash with the icon on indigo (#283593, darker in night mode), held until the saved game is loaded.
- **Welcome:** first launch only. Four tiles rise in sequence, tagline "Slide. Merge. Rise.", short hint, "Let's play", copyright line.
- **Game screen:** header (title, mode subtitle with tags and Blitz time, Score and Best boxes), toolbar, optional power-up row with an instruction line, board with overlays.
- **Layouts:** portrait uses one column (max width 520 dp). Landscape and tablets (width greater than height) put controls on the left and a square board on the right. Rotation is allowed; the ViewModel survives it.
- **Gestures:** one move per drag once it passes 28 dp; taps are used for the power-ups (cell computed from the touch position and the board geometry).
- **Theme:** Material You dynamic colours on Android 12+ (switchable), light, dark, system, and AMOLED black. Tile colours derive from the active scheme (skin Phone colors) or one of four fixed ramps: Ember, Ocean, Forest, Color-blind safe (yellow to brown, strictly darker per level). Text colour is chosen by luminance.
- **Accessibility:** the board has a screen-reader description (rows, empty and blocked cells, score, highest tile) as a polite live region, plus custom actions Move left/right/up/down for users who cannot swipe. Large tile numbers (+20%) and Reduce motion options. Buttons are at least 48 dp tall. The settings button has a content description.
- **Icon:** adaptive icon with a pixel A (initial of AAJLI Abdallah) built from 10 rising tiles, amber ramp on indigo, plus a monochrome layer for Android 13+ themed icons. The splash uses the same artwork.
- **About (Settings):** name, version read from BuildConfig, copyright, tappable email, GitHub and website.

## 7. Build, test and release

- **Build:** open the folder in Android Studio (JDK 17), sync, run the app module. The Gradle wrapper (8.7) is included.
- **Unit tests:** run the test task for the app module (engine, rules, statistics).
- **Signing:** create a keystore with keytool, copy keystore.properties.example to keystore.properties (ignored by git), and back up the keystore outside the PC and the phone. A different key later means uninstalling and losing data.
- **Schemas:** Room exports JSON schemas to app/schemas; commit them.
- **Manifest:** no permissions, allowBackup false.

## 8. Versioning and working process

- Version x.y.z: x.y is the release, z is a correction or an owner remark (1.3.66 is valid; a corrected 1.4.0 becomes 1.4.01). versionCode = major*10000 + minor*100 + patch.
- Each version updates together: Gradle versionName and versionCode, README title, CHANGELOG.md (newest first), zip name Tilerise-v\<version>.zip, and this document.
- Patches are scripted and assert that each target string appears exactly once; files with many changes are rewritten once.
- Replies stay short because the owner is on a free plan; the owner tests, the assistant does not list manual tests.
- Every file carries the copyright header.

## 9. Release history

- **1.0.0:** classic 4x4, swipe, score, undo, auto-save, welcome and splash, adaptive icon, themes, About.
- **1.1.0 (1.1.01, 1.1.02):** board sizes, Zen, per-size best, New game dialog, slide animation; build fix (IntArray.mapIndexedNotNull); End button, game-over score, pixel A icon.
- **1.2.0:** Daily challenge, stats and history, 15 achievements, seeded stateless spawns.
- **1.3.0:** x3 and Fibonacci rules, obstacles, Blitz, 4 achievements. Endless was dropped because Zen and Keep going cover it.
- **1.4.0:** hints and replay, skipped by request.
- **1.5.0:** power-ups, tile skins, AMOLED theme, accessibility, landscape and tablet layouts, schema 5.

## 10. Key decisions

- Room for game state and history, SharedPreferences for settings (fewer moving parts than DataStore).
- Stateless seeded spawns instead of a running random stream: resume, undo and Daily all work.
- Statistics and achievements derived from game\_run: nothing extra to migrate.
- One saved game at a time; switching size or mode starts a new game.
- Soft rules for fairness: Daily has no options, Blitz has no undo or power-ups.
- Canvas-free UI built from Compose boxes, text and unicode glyphs instead of icon libraries.

## 11. Known limitations and risks

- Nothing has been compiled by the assistant; migrations and the Compose UI are untested by automation.
- Obstacle layouts can isolate a corner cell; a tile spawning there stays stuck.
- Daily uses the device's local date, so travelling across time zones can change the day, and the tile sequence differs from v1.2.0 daily games.
- If the app is killed during Blitz, the clock resumes from the last saved move.
- Undo after a power-up restores the board but not the power-up use.
- Status bar icon colours follow the system theme, not the in-app theme.
- No backup or export yet; the game history table is not capped.
- English only (strings are in resources, ready for translation).

## 12. Backlog and path to 2.0.0

- Backup and restore: JSON with appVersion, upgrade hook, import preview (new, updated, unchanged), Merge or Replace, daily automatic local backup, FileProvider share, reminder to keep a copy off the phone.
- Share card of a result (text, no network).
- Hint engine and replay (the skipped 1.4.0), made possible by the seeded spawns.
- Instrumented migration tests, ViewModel tests, French translation, release signing check.
- 2.0.0: polish, performance review, accessibility pass with TalkBack, final blueprint update.
