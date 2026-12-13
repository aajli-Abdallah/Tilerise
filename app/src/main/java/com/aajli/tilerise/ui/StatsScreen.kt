// Tilerise — © 2026 AAJLI Abdallah <ingenieur.aajli@gmail.com> · github.com/aajli-Abdallah · aajli.com · All rights reserved.
package com.aajli.tilerise.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aajli.tilerise.GameViewModel
import com.aajli.tilerise.R
import com.aajli.tilerise.game.Ach
import com.aajli.tilerise.game.Stats
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private fun achTitle(a: Ach): Int = when (a) {
    Ach.FIRST_GAME -> R.string.ach_first
    Ach.TEN_GAMES -> R.string.ach_ten
    Ach.FIFTY_GAMES -> R.string.ach_fifty
    Ach.TILE_512 -> R.string.ach_512
    Ach.TILE_1024 -> R.string.ach_1024
    Ach.TILE_2048 -> R.string.ach_2048
    Ach.TILE_4096 -> R.string.ach_4096
    Ach.SCORE_10K -> R.string.ach_score10k
    Ach.SCORE_30K -> R.string.ach_score30k
    Ach.WIN_3X3 -> R.string.ach_win3
    Ach.BIG_2048 -> R.string.ach_big2048
    Ach.DAILY_FIRST -> R.string.ach_daily1
    Ach.DAILY_STREAK_3 -> R.string.ach_daily3
    Ach.DAILY_STREAK_7 -> R.string.ach_daily7
    Ach.ZEN_200 -> R.string.ach_zen200
    Ach.BLITZ_FIRST -> R.string.ach_blitz
    Ach.OBSTACLES_FIRST -> R.string.ach_obst
    Ach.X3_FIRST -> R.string.ach_x3
    Ach.FIB_FIRST -> R.string.ach_fib
}

@Composable
fun StatsScreen(vm: GameViewModel, onBack: () -> Unit) {
    val runs by vm.runs.collectAsState()
    LaunchedEffect(Unit) { vm.refreshRuns() }
    val today = remember { LocalDate.now() }
    val sum = remember(runs) { Stats.summary(runs, today) }
    val got = remember(runs) { Stats.unlocked(runs, today) }
    val fmt = remember { DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT) }
    val classic = stringResource(R.string.mode_classic)
    val zen = stringResource(R.string.mode_zen)
    val daily = stringResource(R.string.mode_daily)
    val blitz = stringResource(R.string.mode_blitz)
    val tagX3 = stringResource(R.string.tag_x3)
    val tagFib = stringResource(R.string.tag_fib)
    val tagObst = stringResource(R.string.tag_obst)

    Column(Modifier.fillMaxSize().artBackground().systemBarsPadding().padding(16.dp).verticalScroll(rememberScrollState())) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        Text(stringResource(R.string.stats_title), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        if (runs.isEmpty()) {
            Text(stringResource(R.string.stats_empty))
        } else {
            Text(stringResource(R.string.stats_games, sum.games))
            Text(stringResource(R.string.stats_best_score, sum.bestScore))
            Text(stringResource(R.string.stats_best_tile, sum.bestTile))
            Text(stringResource(R.string.stats_avg, sum.avgScore))
            Text(stringResource(R.string.stats_moves, sum.totalMoves))
            Text(stringResource(R.string.stats_streak, sum.currentStreak, sum.bestStreak))
        }

        Spacer(Modifier.height(20.dp))
        Text(
            stringResource(R.string.ach_title, got.size, Ach.values().size),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(4.dp))
        for (a in Ach.values()) {
            Text((if (a in got) "✅ " else "🔒 ") + stringResource(achTitle(a)), Modifier.padding(vertical = 2.dp))
        }

        if (runs.isNotEmpty()) {
            Spacer(Modifier.height(20.dp))
            Text(stringResource(R.string.recent_title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            for (r in runs.take(30)) {
                val date = Instant.ofEpochMilli(r.endedAt).atZone(ZoneId.systemDefault()).toLocalDate().format(fmt)
                val base = when (r.mode) {
                    GameViewModel.ZEN -> zen
                    GameViewModel.DAILY -> daily
                    GameViewModel.BLITZ -> blitz
                    else -> classic
                }
                val modeName = base +
                    (if (r.rule == 1) " $tagX3" else if (r.rule == 2) " $tagFib" else "") +
                    (if (r.obstacles) " $tagObst" else "")
                Text(
                    stringResource(R.string.run_fmt, date, r.size, modeName, r.score, r.maxTile),
                    Modifier.padding(vertical = 2.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
