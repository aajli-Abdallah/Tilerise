# Tilerise

<p align="center">
  <strong>Offline 2048-style sliding puzzle for Android with x2/x3/Fibonacci rules, Blitz & Daily modes, power-ups, and Material 3 art direction.</strong>
</p>

<p align="center">
  <a href="https://github.com/aajli-Abdallah/Tilerise/releases/tag/v1.5.02"><img src="https://img.shields.io/badge/Release-v1.5.02-indigo.svg" alt="Version 1.5.02" /></a>
  <img src="https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%E2%80%9334)-blue.svg" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose%20%7C%20Material%203-blueviolet.svg" alt="Jetpack Compose & Material 3" />
  <img src="https://img.shields.io/badge/Internet-0%20Permissions%20(100%25%20Private)-success.svg" alt="No Internet Required" />
  <img src="https://img.shields.io/badge/License-Copyright%20%C2%A9%202026-amber.svg" alt="Copyright AAJLI Abdallah" />
</p>

---

**Tilerise** is a 100% offline, ad-free sliding number puzzle game for Android built with **Kotlin** and **Jetpack Compose (Material 3)**. Requiring zero accounts and zero permissions, it expands the classic `4x4` `2048` formula with multiple board sizes (`3x3` to `6x6`), `x2` / `x3` / `Fibonacci` merge rules, obstacle cells, a 3-minute Blitz mode, deterministic date-seeded Daily challenges, power-ups, 19+ achievements, and full accessibility support.

---

## 📖 Table of Contents
- [Highlights & Principles](#-highlights--principles)
- [Key Features](#-key-features)
  - [Board Sizes, Rules & Obstacles](#-board-sizes-rules--obstacles)
  - [Game Modes: Classic, Zen, Blitz & Daily](#-game-modes-classic-zen-blitz--daily)
  - [Power-Ups, Stats & Achievements](#-power-ups-stats--achievements)
  - [Accessibility & Tablet Layout](#-accessibility--tablet-layout)
- [Design & User Experience](#-design--user-experience)
- [Privacy & Offline First](#-privacy--offline-first)
- [Technical Architecture](#-technical-architecture)
- [Documentation & Blueprint](#-documentation--blueprint)
- [Changelog & Releases](#-changelog--releases)
- [Roadmap](#-roadmap)
- [Author](#-author)

---

## 💡 Highlights & Principles

- **100% Offline & Zero Permissions:** No internet permission, no ads, no accounts, and no analytics. Every game state, daily streak, and run history stays on your device.
- **Deterministic Seeded Spawns:** Tiles spawn from `(seed, spawnIndex)` so undo rewinds the exact tile sequence and Daily challenges produce identical boards on every phone without network access.
- **Safe Schema Evolution:** Room database (Schema v5) with explicit migrations (`1 -> 5`), exported schemas in `app/schemas/`, and zero destructive fallbacks.
- **Preserved State:** Every move is saved automatically so you can resume mid-game after closing or restarting the app.

---

## 🎯 Key Features

### 🧩 Board Sizes, Rules & Obstacles
- **Four Board Sizes:** `3x3` (win tile `256`), `4x4` (`2048`), `5x5` (`4096`), and `6x6` (`8192`).
- **Three Merge Rules:** Classic `x2`, `x3` (equal tiles merge into triples), and `Fibonacci` (adjacent sequence numbers merge).
- **Obstacles Option:** Seeded blocked cells that tiles cannot cross, tracked with separate best scores per size, mode, rule, and obstacle setting.

### 🎮 Game Modes: Classic, Zen, Blitz & Daily
- **Classic Mode:** Standard win target with one-step undo and option to keep going after reaching the target tile.
- **Zen Mode:** Unlimited undo (last 100 moves) with no win prompt for relaxed play.
- **Blitz Mode:** 3-minute timed challenge (no undo) where the clock starts on your first move and pauses when the app is hidden.
- **Daily Challenge:** Deterministic `4x4` board seeded by calendar date with per-day best score, streak tracking, and full restart survival.

### ⚡ Power-Ups, Stats & Achievements
- **Optional Power-Ups:** Remove a tile or Swap two tiles (2 uses each per game in Classic and Zen, tracked with separate best scores).
- **Stats & History:** Tracks games played, best score/tile, averages, move counts, daily streaks, and the last 30 runs with rule/obstacle tags.
- **Achievements:** Unlockable achievements derived directly from game history (15 core + 4 rule/obstacle achievements).

### ♿ Accessibility & Tablet Layout
- **Screen-Reader Support:** Live board descriptions and accessible move actions.
- **Visual & Motion Controls:** Large tile numbers option, Color-blind safe palette (yellow-to-brown ramp), and Reduce Motion (defaults to system animation setting).
- **Adaptive Orientation:** Supports landscape and tablet split layout (controls on the left, square board on the right).

---

## 🎨 Design & User Experience

- **Art Direction:** Carved inset slots, framed board, gradient and shadowed tiles with board-scaled rounded corners, soft gradient backdrop with colour blooms, and a two-tone brand title.
- **Celebrations & Feedback:** Gradient score pills with count-up and floating `+N` merge indicators, golden pulse on target+ tiles, confetti burst on win, and custom pixel **"A"** rising-tile icon with adaptive monochrome layer.
- **Tile Styles & Themes:** Material You phone colors, Ember, Ocean, Forest, and Color-blind safe styles, plus Light, Dark, System, and **AMOLED Black** themes.

---

## 🔒 Privacy & Offline First

Tilerise requests **zero permissions** and zero internet access. All Room tables (`saved_game`, `game_run`) and preferences stay strictly in local device storage.

---

## 🏗️ Technical Architecture

- **Language:** Kotlin `2.0.20` (JVM 17)
- **UI Toolkit:** Jetpack Compose (BOM `2024.09.00`) with Material 3
- **Local Persistence:** Room `2.6.1` with KSP, Schema v5 (migrations `1 -> 5`, exported to `app/schemas/`)
- **Build & Signing:** Gradle `8.7` / AGP `8.5.2`, optional release signing via `keystore.properties` (`keystore.properties.example` included)
- **SDK Target:** Minimum SDK 26 (Android 8.0) &middot; Target SDK 34 (Android 14)
- **Application ID:** `com.aajli.tilerise` (`versionCode = 10502`, `versionName = "1.5.02"`)

---

## 📚 Documentation & Blueprint

Technical blueprints and release notes are maintained in [`docs/`](docs/) and the project root:
- [`docs/Tilerise – Full Blueprint (v1.5.0).md`](docs/Tilerise%20%E2%80%93%20Full%20Blueprint%20(v1.5.0).md) &ndash; Complete architectural specification and design blueprint.
- [`docs/Tilerise – Blueprint and Changelog.md`](docs/Tilerise%20%E2%80%93%20Blueprint%20and%20Changelog.md) &ndash; Blueprint summary and changelog overview (also available in PDF/DOCX).
- [`CHANGELOG.md`](CHANGELOG.md) &ndash; Full version history from `v1.0.0` to `v1.5.02`.
- [`LICENSE`](LICENSE) &ndash; License terms.

---

## 📦 Changelog & Releases

All packaged version archives (`Tilerise-v1.0.0.zip` through `Tilerise-v1.5.02.zip`) are stored in [`releases/`](releases/) and published under GitHub [Releases](https://github.com/aajli-Abdallah/Tilerise/releases):
- [Tilerise v1.5.02](https://github.com/aajli-Abdallah/Tilerise/releases/tag/v1.5.02) &ndash; Fix missing `animateFloat` import in `GameScreen` golden pulse.
- [Tilerise v1.5.01](https://github.com/aajli-Abdallah/Tilerise/releases/tag/v1.5.01) &ndash; Art direction pass: gradient tiles, carved slots, confetti burst, golden pulse, and assembling pixel-A welcome icon.
- [Tilerise v1.5.0](https://github.com/aajli-Abdallah/Tilerise/releases/tag/v1.5.0) &ndash; Power-ups (Remove/Swap), tile styles, AMOLED black theme, accessibility, landscape/tablet layout, Room schema v5.
- [Tilerise v1.3.0](https://github.com/aajli-Abdallah/Tilerise/releases/tag/v1.3.0) &ndash; `x2`/`x3`/`Fibonacci` rules, obstacles, 3-minute Blitz mode, Room schema v4.
- [Tilerise v1.2.0](https://github.com/aajli-Abdallah/Tilerise/releases/tag/v1.2.0) &ndash; Daily challenge, stats & history screen, 15 achievements, seeded spawns, Room schema v3.
- [Tilerise v1.1.01](https://github.com/aajli-Abdallah/Tilerise/releases/tag/v1.1.01) &ndash; Build fix for `GameViewModel.tilesFromBoard`.
- [Tilerise v1.1.0](https://github.com/aajli-Abdallah/Tilerise/releases/tag/v1.1.0) &ndash; `3x3`–`6x6` board sizes, Zen mode, slide/merge animations, Room schema v2.
- [Tilerise v1.0.0](https://github.com/aajli-Abdallah/Tilerise/releases/tag/v1.0.0) &ndash; Initial `4x4` sliding puzzle, Room v1 autosave, Material You colors, unit tests.

---

## 🗺️ Roadmap

- [x] **v1.0.0 – v1.1.01:** Core `4x4` engine, `3x3`–`6x6` boards, Zen mode, slide/merge animations, pixel-A icon.
- [x] **v1.2.0 – v1.3.0:** Daily challenge, stats & achievements, `x3`/Fibonacci rules, obstacles, Blitz mode.
- [x] **v1.5.0 – v1.5.02:** Power-ups, AMOLED & custom tile styles, accessibility, landscape/tablet UI, art direction polish.
- [ ] **v1.6.0 & Future:** Portable JSON backup/restore (`appVersion` schema) and additional board themes.

---

## 👤 Author

**AAJLI Abdallah**  
- 📧 Email: [ingenieur.aajli@gmail.com](mailto:ingenieur.aajli@gmail.com)  
- 🐙 GitHub: [@aajli-Abdallah](https://github.com/aajli-Abdallah)  
- 🌐 Website: [aajli.com](https://aajli.com)  

© 2026 AAJLI Abdallah. All rights reserved.
