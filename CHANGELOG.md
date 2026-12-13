# Changelog (newest first)

## 1.5.02
- Fix build error: missing import `androidx.compose.animation.core.animateFloat` in GameScreen (golden pulse).

## 1.5.01
- Art direction pass: gradient and shadowed tiles with rounded corners that scale with the board, carved inset slots, framed board, soft gradient backdrop with colour blooms on every screen.
- Two-tone brand title, gradient score pills with count-up and a floating +N after each merge.
- Golden pulse on tiles at or above the target; confetti burst on a win (off with Reduce motion); emoji overlays for win, game over and full Zen board.
- Welcome screen: the pixel A (app icon) assembles itself tile by tile.
- Settings in section cards, with a live swatch for each tile style. Rounded buttons and dialogs.

## 1.5.0 (1.4.0 hints/replay skipped by request)
- Power-ups option: Remove a tile and Swap two tiles (2 uses each per game). Classic and Zen only; separate best scores.
- Tile styles: phone colors, Ember, Ocean, Forest, Color-blind safe (yellow-to-brown ramp). New AMOLED black theme.
- Accessibility: screen-reader board description with live updates and move actions, large tile numbers, reduce motion (defaults to the system animation setting).
- Landscape and tablet layout (controls left, square board right); rotation is now allowed.
- Room schema 5, migration 4 -> 5 (power-ups on the saved game).

## 1.3.0
- Rules: x2 (classic), x3 (equal tiles merge into the triple), Fibonacci (sequence neighbours merge). Win tile per size and rule.
- Obstacles option: blocked cells that tiles cannot cross (layout seeded, so a daily-style seed gives the same layout).
- Blitz mode: 3 minutes, no undo, clock starts at the first move and pauses when the app is hidden.
- "Endless" was not built: Zen (and "Keep going" after a win) already cover it.
- Best scores are kept per size, mode, rule and obstacles. Old keys stay valid.
- 4 new achievements. Stats history shows the rule/obstacles tags.
- Room schema 4, migration 3 -> 4 (rule/obstacles/timeLeft on saved game, rule/obstacles on runs).
- Tests for x3, Fibonacci, obstacles and levels.
- Known: random obstacle layouts can wall off a corner cell; a tile spawning there stays stuck.

## 1.2.0
- Daily challenge (4x4, seeded by date: same tiles for everyone that day). Best score kept per day; resume survives app restarts.
- Stats and history screen (Settings -> Stats & history): games, best score/tile, average, moves, daily streak, last 30 games.
- 15 achievements, derived from the game history (nothing extra stored).
- Tiles now spawn from (seed, spawn index), so undo rewinds the tile sequence too.
- Room schema 3, migration 2 -> 3 (saved_game gets seed/spawns/gameId; new game_run table).
- Unit tests for streaks, achievements and seeded spawns.

## 1.1.02
- New "End" button: ends the current game at any time (score kept, Undo can resume). Game-over overlay now shows the final score and opens the New game dialog.
- Zen "Board is full / Undo" overlay only when the board is really stuck.
- New icon and splash: a pixel "A" (initial of AAJLI Abdallah) built from rising tiles, with a monochrome layer for themed icons.
- Buttons row shortened to fit four buttons (+ New, ■ End, ⚙).

## 1.1.01
- Fix build error: `IntArray` has no `mapIndexedNotNull`; converted with `toList()` in `GameViewModel.tilesFromBoard`.

## 1.1.0
- Board sizes 3x3, 4x4, 5x5, 6x6 (win tile: 256 / 2048 / 4096 / 8192).
- Zen mode: unlimited undo (last 100 moves), no win prompt. Classic keeps one-step undo.
- Best score is kept per size and mode. The old best becomes 4x4 Classic.
- New game dialog (size, mode) replaces the confirm dialog.
- Slide and merge animation (tiles keep their identity).
- Room schema 2 with migration 1 -> 2 (saved game keeps its board; undo history format changed). Old data is preserved.
- Engine returns tile movements; more unit tests.
- Known: portrait only; Zen "Board is full" overlay offers Undo.

## 1.0.0
- Classic 4x4 board, swipe controls, score, best score, one-step undo.
- Game in progress is saved on every move and restored after the app is killed (Room, schema exported).
- Welcome screen on first launch; system splash screen with the app icon.
- Adaptive icon with a monochrome layer (themed icon on Android 13+).
- Material You colors (Android 12+, switchable), light/dark/system theme, vibration option.
- About section with version (BuildConfig) and copyright.
- Engine unit tests. No permissions. All UI text in string resources.
- Known: no slide animation yet (tiles pop in place); portrait only.

---
Tilerise © 2026 AAJLI Abdallah. All rights reserved.
