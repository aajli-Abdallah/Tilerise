# Tilerise – Blueprint and Changelog

By AAJLI Abdallah · ingenieur.aajli@gmail.com · github.com/aajli-Abdallah · aajli.com

## Blueprint

- Offline 2048-style sliding puzzle for Android, no account, no ads, no permissions.
- Stack: Kotlin, Jetpack Compose (Material 3), Room + KSP, one ViewModel, StateFlows. Pure Kotlin game engine with a seeded Random (unit-tested). Settings in SharedPreferences.
- applicationId com.aajli.tilerise, minSdk 26, versionCode = major*10000 + minor*100 + patch.
- Data rules: Room migration for every schema change, no destructive fallback, backups carry appVersion (from 1.6.0).

## Roadmap

- 1.0.0 Classic 4x4, swipe, score, undo, auto-save, welcome, themed icon, About with copyright
- 1.1.0 Board sizes 3x3 to 6x6, Zen mode, slide animation
- 1.2.0 Daily seeded challenge, stats, achievements, history
- 1.3.0 Variants (x3, Fibonacci), Blitz, Obstacles, Endless
- 1.4.0 Hint engine and replay
- 1.5.0 Power-ups, themes, accessibility, tablet and landscape layouts
- 1.6.0 Backup with preview, share card, more unit tests
- 2.0.0 Polish and full blueprint

## Changelog

### 1.0.0

- Classic 4x4 board, swipe, score, best score, one-step undo, auto-save and resume.
- Welcome screen on first launch, system splash, adaptive icon with monochrome layer.
- Material You colors, light/dark/system theme, vibration option, About with copyright.
- Known: no slide animation yet, portrait only.
