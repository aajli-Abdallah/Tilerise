// Tilerise — © 2026 AAJLI Abdallah <ingenieur.aajli@gmail.com> · github.com/aajli-Abdallah · aajli.com · All rights reserved.
package com.aajli.tilerise.ui

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aajli.tilerise.GameViewModel
import com.aajli.tilerise.R
import com.aajli.tilerise.TileUi
import com.aajli.tilerise.UiState
import com.aajli.tilerise.game.Dir
import com.aajli.tilerise.game.GameEngine
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GameScreen(vm: GameViewModel, onSettings: () -> Unit) {
    val ui by vm.ui.collectAsState()
    val haptics by vm.settings.haptics.collectAsState()
    val skin by vm.settings.tileSkin.collectAsState()
    val large by vm.settings.largeText.collectAsState()
    val reduce by vm.settings.reduceMotion.collectAsState()
    val view = LocalView.current
    var showNew by remember { mutableStateOf(false) }

    val modeName = stringResource(
        when (ui.mode) {
            GameViewModel.ZEN -> R.string.mode_zen
            GameViewModel.DAILY -> R.string.mode_daily
            GameViewModel.BLITZ -> R.string.mode_blitz
            else -> R.string.mode_classic
        }
    )
    val tagX3 = stringResource(R.string.tag_x3)
    val tagFib = stringResource(R.string.tag_fib)
    val tagObst = stringResource(R.string.tag_obst)
    val tagPw = stringResource(R.string.tag_pw)
    val secs = (ui.timeLeftMs + 999) / 1000
    val label = modeName +
        (if (ui.rule == GameEngine.RULE_X3) " · $tagX3" else if (ui.rule == GameEngine.RULE_FIB) " · $tagFib" else "") +
        (if (ui.obstacles) " · $tagObst" else "") +
        (if (ui.powerups) " · $tagPw" else "") +
        (if (ui.mode == GameViewModel.BLITZ) " · %d:%02d".format(secs / 60, secs % 60) else "")

    BoxWithConstraints(Modifier.fillMaxSize().artBackground().systemBarsPadding().padding(16.dp)) {
        if (maxWidth > maxHeight) {
            // Landscape / tablet: controls on the left, square board on the right.
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    Panel(ui, label, vm, { showNew = true }, onSettings)
                }
                BoardArea(ui, vm, skin, large, reduce, haptics, view, { showNew = true }, Modifier.fillMaxHeight().aspectRatio(1f))
            }
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(Modifier.widthIn(max = 520.dp).fillMaxWidth()) {
                    Panel(ui, label, vm, { showNew = true }, onSettings)
                    Spacer(Modifier.height(18.dp))
                    BoardArea(ui, vm, skin, large, reduce, haptics, view, { showNew = true }, Modifier)
                }
            }
        }
    }

    if (showNew) {
        NewGameDialog(
            curSize = ui.size,
            curMode = ui.mode,
            curRule = ui.rule,
            curObst = ui.obstacles,
            curPw = ui.powerups,
            inProgress = ui.score > 0 && !ui.over,
            onStart = { sz, md, rl, ob, pw -> showNew = false; vm.newGame(sz, md, rl, ob, pw) },
            onDismiss = { showNew = false }
        )
    }
}

@Composable
private fun Panel(ui: UiState, label: String, vm: GameViewModel, onNew: () -> Unit, onSettings: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val settingsDesc = stringResource(R.string.btn_settings_desc)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f)) {
            BrandTitle(stringResource(R.string.app_name), 30)
            Text(
                stringResource(R.string.board_label_fmt, ui.size, label),
                style = MaterialTheme.typography.labelMedium,
                color = c.onSurfaceVariant
            )
        }
        ScoreBox(stringResource(R.string.score), ui.score, c.primary, c.onPrimary, ui.gain, ui.gainId)
        ScoreBox(stringResource(R.string.best), ui.best, c.secondary, c.onSecondary)
    }
    Spacer(Modifier.height(16.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ToolButton(onClick = { vm.undo() }, modifier = Modifier.weight(1f), enabled = ui.canUndo) {
            Text(stringResource(R.string.btn_undo), maxLines = 1)
        }
        ToolButton(onClick = onNew, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.btn_new), maxLines = 1)
        }
        ToolButton(onClick = { vm.endGame() }, modifier = Modifier.weight(1f), enabled = !ui.over && ui.score > 0) {
            Text(stringResource(R.string.btn_end), maxLines = 1)
        }
        ToolButton(onClick = onSettings, modifier = Modifier.weight(1f)) {
            Text("⚙", maxLines = 1, modifier = Modifier.clearAndSetSemantics { contentDescription = settingsDesc })
        }
    }
    if (ui.powerups) {
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PowerButton(stringResource(R.string.btn_remove_fmt, ui.removes), ui.pick == 1, ui.removes > 0 && !ui.over, Modifier.weight(1f)) { vm.startPick(1) }
            PowerButton(stringResource(R.string.btn_swap_fmt, ui.swaps), ui.pick == 2, ui.swaps > 0 && !ui.over, Modifier.weight(1f)) { vm.startPick(2) }
        }
        if (ui.pick != 0) {
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(
                    when {
                        ui.pick == 1 -> R.string.pick_remove
                        ui.pickFirst >= 0 -> R.string.pick_swap2
                        else -> R.string.pick_swap1
                    }
                ),
                style = MaterialTheme.typography.bodySmall,
                color = c.primary
            )
        }
    }
}

@Composable
private fun ToolButton(onClick: () -> Unit, modifier: Modifier, enabled: Boolean = true, content: @Composable RowScope.() -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 4.dp),
        content = content
    )
}

@Composable
private fun PowerButton(label: String, active: Boolean, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val pad = PaddingValues(horizontal = 4.dp)
    val shape = RoundedCornerShape(16.dp)
    if (active) {
        Button(onClick = onClick, enabled = enabled, modifier = modifier.height(48.dp), shape = shape, contentPadding = pad) { Text(label, maxLines = 1) }
    } else {
        FilledTonalButton(onClick = onClick, enabled = enabled, modifier = modifier.height(48.dp), shape = shape, contentPadding = pad) { Text(label, maxLines = 1) }
    }
}

@Composable
private fun BoardArea(
    ui: UiState, vm: GameViewModel, skin: Int, large: Boolean, reduce: Boolean, haptics: Boolean,
    view: View, onNew: () -> Unit, modifier: Modifier
) {
    // Text description of the board for screen readers.
    val n = ui.size
    val emptyW = stringResource(R.string.a_empty)
    val blockedW = stringResource(R.string.a_blocked)
    val grid = IntArray(n * n)
    for (t in ui.tiles) if (!t.dying) grid[t.cell] = t.value
    for (b in ui.blocked) grid[b] = -1
    val rows = (0 until n).map { r ->
        stringResource(
            R.string.a_row_fmt, r + 1,
            (0 until n).joinToString(", ") { c ->
                when (val v = grid[r * n + c]) {
                    0 -> emptyW
                    -1 -> blockedW
                    else -> v.toString()
                }
            }
        )
    }
    val desc = stringResource(R.string.a_board_fmt, n, ui.score, grid.max(), rows.joinToString(" "))
    val zen = ui.mode == GameViewModel.ZEN

    Box(modifier) {
        Board(
            ui.tiles, n, ui.blocked, ui.rule, skin, large, reduce, ui.target, desc,
            onMove = { dir -> if (vm.move(dir) && haptics) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) },
            onTap = { cell -> vm.tapCell(cell) }
        )
        if (ui.over) {
            if (zen && ui.stuck && ui.canUndo) {
                Overlay("🌿", stringResource(R.string.zen_full_title), stringResource(R.string.zen_full_action), { vm.undo() }, Modifier.matchParentSize())
            } else {
                Overlay("🏁", stringResource(R.string.over_fmt, ui.score), stringResource(R.string.over_new), onNew, Modifier.matchParentSize())
            }
        } else if (ui.won) {
            Overlay("🏆", stringResource(R.string.win_title_fmt, ui.target), stringResource(R.string.win_continue), { vm.continueAfterWin() }, Modifier.matchParentSize())
            if (!reduce) Confetti(Modifier.matchParentSize())
        }
    }
}

@Composable
private fun NewGameDialog(
    curSize: Int, curMode: Int, curRule: Int, curObst: Boolean, curPw: Boolean, inProgress: Boolean,
    onStart: (Int, Int, Int, Boolean, Boolean) -> Unit, onDismiss: () -> Unit
) {
    var size by remember { mutableIntStateOf(curSize) }
    var mode by remember { mutableIntStateOf(curMode) }
    var rule by remember { mutableIntStateOf(curRule) }
    var obst by remember { mutableStateOf(curObst) }
    var pw by remember { mutableStateOf(curPw) }
    val daily = mode == GameViewModel.DAILY
    val noPw = daily || mode == GameViewModel.BLITZ
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text(stringResource(R.string.new_game_title), fontWeight = FontWeight.Black) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.board_size), style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (s in GameEngine.MIN_SIZE..GameEngine.MAX_SIZE) {
                        Choice(stringResource(R.string.size_fmt, s), size == s && !daily, Modifier.weight(1f)) {
                            size = s
                            if (daily) mode = GameViewModel.CLASSIC
                        }
                    }
                }
                Text(stringResource(R.string.rules_label), style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Choice(stringResource(R.string.rule_pow2), rule == GameEngine.RULE_POW2 && !daily, Modifier.weight(1f)) {
                        rule = GameEngine.RULE_POW2
                        if (daily) mode = GameViewModel.CLASSIC
                    }
                    Choice(stringResource(R.string.rule_x3), rule == GameEngine.RULE_X3 && !daily, Modifier.weight(1f)) {
                        rule = GameEngine.RULE_X3
                        if (daily) mode = GameViewModel.CLASSIC
                    }
                    Choice(stringResource(R.string.rule_fib), rule == GameEngine.RULE_FIB && !daily, Modifier.weight(1f)) {
                        rule = GameEngine.RULE_FIB
                        if (daily) mode = GameViewModel.CLASSIC
                    }
                }
                if (rule == GameEngine.RULE_X3 && !daily) {
                    Text(stringResource(R.string.rule_hint_x3), style = MaterialTheme.typography.bodySmall)
                } else if (rule == GameEngine.RULE_FIB && !daily) {
                    Text(stringResource(R.string.rule_hint_fib), style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.obstacles_label), Modifier.weight(1f))
                    Switch(
                        checked = obst && !daily,
                        onCheckedChange = { obst = it; if (it && daily) mode = GameViewModel.CLASSIC }
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.powerups_label), Modifier.weight(1f))
                    Switch(
                        checked = pw && !noPw,
                        onCheckedChange = { pw = it; if (it && noPw) mode = GameViewModel.CLASSIC }
                    )
                }
                Text(stringResource(R.string.mode_label), style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Choice(stringResource(R.string.mode_classic), mode == GameViewModel.CLASSIC, Modifier.weight(1f)) { mode = GameViewModel.CLASSIC }
                    Choice(stringResource(R.string.mode_zen), mode == GameViewModel.ZEN, Modifier.weight(1f)) { mode = GameViewModel.ZEN }
                    Choice(stringResource(R.string.mode_daily), mode == GameViewModel.DAILY, Modifier.weight(1f)) { mode = GameViewModel.DAILY }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Choice(stringResource(R.string.mode_blitz), mode == GameViewModel.BLITZ, Modifier.weight(1f)) { mode = GameViewModel.BLITZ }
                    Spacer(Modifier.weight(2f))
                }
                if (mode == GameViewModel.ZEN) {
                    Text(stringResource(R.string.mode_zen_hint), style = MaterialTheme.typography.bodySmall)
                } else if (daily) {
                    Text(stringResource(R.string.mode_daily_hint), style = MaterialTheme.typography.bodySmall)
                } else if (mode == GameViewModel.BLITZ) {
                    Text(stringResource(R.string.mode_blitz_hint), style = MaterialTheme.typography.bodySmall)
                }
                if (inProgress) {
                    Text(
                        stringResource(R.string.new_game_warn),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onStart(if (daily) 4 else size, mode, rule, obst, pw) }) {
                Text(stringResource(R.string.start), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

@Composable
private fun Choice(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    if (selected) {
        Button(onClick = onClick, modifier = modifier, shape = shape, contentPadding = PaddingValues(horizontal = 4.dp)) {
            Text(label, maxLines = 1)
        }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier, shape = shape, contentPadding = PaddingValues(horizontal = 4.dp)) {
            Text(label, maxLines = 1)
        }
    }
}

/** Score pill with a count-up animation and a floating "+N" after each merge. */
@Composable
private fun ScoreBox(label: String, value: Int, container: Color, content: Color, gain: Int = 0, gainId: Int = 0) {
    val shown by animateIntAsState(value, tween(350), label = "score")
    val shape = RoundedCornerShape(14.dp)
    Box {
        Column(
            Modifier
                .shadow(3.dp, shape)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(lerp(container, Color.White, 0.18f), container)))
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = content.copy(alpha = 0.85f))
            Text(shown.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = content)
        }
        if (gainId > 0 && gain > 0) GainPop(gain, gainId, Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun GainPop(gain: Int, id: Int, modifier: Modifier) {
    val p = remember { Animatable(1f) }
    LaunchedEffect(id) {
        p.snapTo(0f)
        p.animateTo(1f, tween(750))
    }
    if (p.value < 1f) {
        Text(
            "+$gain",
            modifier = modifier.graphicsLayer {
                translationY = -(6.dp.toPx() + 30.dp.toPx() * p.value)
                alpha = 1f - p.value
            },
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Black,
            fontSize = 16.sp
        )
    }
}

@Composable
private fun Board(
    tiles: List<TileUi>, size: Int, blocked: List<Int>, rule: Int, skin: Int, large: Boolean, reduce: Boolean,
    target: Int, desc: String, onMove: (Dir) -> Unit, onTap: (Int) -> Unit
) {
    val move by rememberUpdatedState(onMove)
    val tap by rememberUpdatedState(onTap)
    val c = MaterialTheme.colorScheme
    val frame = c.surfaceVariant
    val aLeft = stringResource(R.string.a_left)
    val aRight = stringResource(R.string.a_right)
    val aUp = stringResource(R.string.a_up)
    val aDown = stringResource(R.string.a_down)
    // The golden pulse only runs while a tile at or above the target is on the board.
    val needGlow = !reduce && tiles.any { it.value >= target }
    val glow: State<Float> = if (needGlow) {
        rememberInfiniteTransition(label = "glow").animateFloat(
            0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "pulse"
        )
    } else remember { mutableFloatStateOf(0f) }
    val frameShape = RoundedCornerShape(20.dp)
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .shadow(8.dp, frameShape)
            .clip(frameShape)
            .background(Brush.verticalGradient(listOf(lerp(frame, Color.White, 0.08f), lerp(frame, Color.Black, 0.10f))))
            .clearAndSetSemantics {
                contentDescription = desc
                liveRegion = LiveRegionMode.Polite
                customActions = listOf(
                    CustomAccessibilityAction(aLeft) { move(Dir.LEFT); true },
                    CustomAccessibilityAction(aRight) { move(Dir.RIGHT); true },
                    CustomAccessibilityAction(aUp) { move(Dir.UP); true },
                    CustomAccessibilityAction(aDown) { move(Dir.DOWN); true }
                )
            }
            .pointerInput(Unit) {
                var total = Offset.Zero
                var fired = false
                val threshold = 28.dp.toPx()
                detectDragGestures(
                    onDragStart = { total = Offset.Zero; fired = false },
                    onDrag = { change, amount ->
                        change.consume()
                        if (!fired) {
                            total += amount
                            if (abs(total.x) > threshold || abs(total.y) > threshold) {
                                fired = true
                                move(
                                    if (abs(total.x) > abs(total.y)) {
                                        if (total.x > 0) Dir.RIGHT else Dir.LEFT
                                    } else {
                                        if (total.y > 0) Dir.DOWN else Dir.UP
                                    }
                                )
                            }
                        }
                    }
                )
            }
            .pointerInput(size) {
                // Taps select tiles for the power-ups (ignored by the game when no power-up is active).
                val gapPx = (if (size >= 5) 6.dp else 8.dp).toPx()
                detectTapGestures { p ->
                    val pitch = (this.size.width - gapPx) / size
                    val col = ((p.x - gapPx / 2f) / pitch).toInt().coerceIn(0, size - 1)
                    val row = ((p.y - gapPx / 2f) / pitch).toInt().coerceIn(0, size - 1)
                    tap(row * size + col)
                }
            }
    ) {
        val gap = if (size >= 5) 6.dp else 8.dp
        val cell = (maxWidth - gap * (size + 1)) / size
        val corner = (cell.value * 0.16f).dp
        val slotShape = RoundedCornerShape(corner)
        // Inset slots: darker at the top, like carved into the board.
        val slotBrush = Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.16f), Color.Black.copy(alpha = 0.06f)))
        for (i in 0 until size * size) {
            Box(
                Modifier
                    .offset(gap + (cell + gap) * (i % size), gap + (cell + gap) * (i / size))
                    .size(cell)
                    .clip(slotShape)
                    .background(if (i in blocked) c.onSurface.copy(alpha = 0.28f) else Color.Transparent)
                    .background(if (i in blocked) Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent)) else slotBrush),
                contentAlignment = Alignment.Center
            ) {
                if (i in blocked) {
                    Text("✕", color = c.surface.copy(alpha = 0.6f), fontWeight = FontWeight.Black, fontSize = (cell.value * 0.4f).sp)
                }
            }
        }
        for (t in tiles) {
            key(t.id) { TileView(t, size, cell, gap, corner, rule, skin, large, reduce, target, glow) }
        }
    }
}

@Composable
private fun TileView(
    t: TileUi, size: Int, cell: Dp, gap: Dp, corner: Dp, rule: Int, skin: Int, large: Boolean, reduce: Boolean,
    target: Int, glow: State<Float>
) {
    val (bg, fg) = tileColors(t.value, MaterialTheme.colorScheme, rule, skin)
    val density = LocalDensity.current
    val dest = with(density) {
        IntOffset(
            (gap + (cell + gap) * (t.cell % size)).roundToPx(),
            (gap + (cell + gap) * (t.cell / size)).roundToPx()
        )
    }
    val off by animateIntOffsetAsState(dest, if (reduce) snap<IntOffset>() else tween<IntOffset>(110), label = "slide")
    val pop = t.fresh && !reduce
    val scale = remember { Animatable(if (pop) 0.6f else 1f) }
    LaunchedEffect(Unit) {
        if (pop) scale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 500f))
    }
    val digits = t.value.toString().length
    val factor = when {
        digits <= 2 -> 0.46f
        digits == 3 -> 0.38f
        digits == 4 -> 0.31f
        else -> 0.25f
    } * (if (large) 1.2f else 1f)
    val shape = RoundedCornerShape(corner)
    val gold = Color(0xFFFFD54F)
    Box(
        Modifier
            .offset { off }
            .size(cell)
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .shadow(2.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(lerp(bg, Color.White, 0.16f), lerp(bg, Color.Black, 0.06f))))
            .drawBehind {
                if (t.value >= target) {
                    drawRoundRect(
                        color = gold.copy(alpha = 0.3f + 0.7f * glow.value),
                        cornerRadius = CornerRadius(corner.toPx()),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            t.value.toString(),
            color = fg,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            softWrap = false,
            fontSize = (cell.value * factor).sp
        )
    }
}

@Composable
private fun Overlay(emoji: String, title: String, action: String, onAction: () -> Unit, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(listOf(c.surface.copy(alpha = 0.95f), c.surface.copy(alpha = 0.82f)))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(emoji, fontSize = 48.sp, modifier = Modifier.clearAndSetSemantics { })
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
            Button(onClick = onAction, shape = RoundedCornerShape(16.dp), modifier = Modifier.height(52.dp)) { Text(action) }
        }
    }
}

private class Piece(val x: Float, val speed: Float, val size: Float, val color: Color, val spin: Float, val phase: Float, val delay: Float)

/** Short confetti burst when the target tile is reached. */
@Composable
private fun Confetti(modifier: Modifier) {
    val pieces = remember {
        val rnd = Random(7)
        val cols = listOf(Color(0xFFFFC107), Color(0xFFFF5C8A), Color(0xFF4DD0E1), Color(0xFF9CCC65), Color.White)
        List(46) {
            Piece(
                rnd.nextFloat(), 0.6f + rnd.nextFloat() * 0.8f, 6f + rnd.nextFloat() * 8f,
                cols[rnd.nextInt(cols.size)], rnd.nextFloat() * 720f - 360f, rnd.nextFloat() * 6.28f, rnd.nextFloat() * 0.3f
            )
        }
    }
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(2600, easing = LinearEasing)) }
    Canvas(modifier) {
        for (pc in pieces) {
            val local = ((t.value - pc.delay) / (1f - pc.delay)).coerceIn(0f, 1f)
            if (local <= 0f || local >= 1f) continue
            val x = pc.x * size.width + sin(local * 9f + pc.phase) * 14.dp.toPx()
            val y = -20f + local * pc.speed * (size.height + 40f)
            rotate(pc.spin * local, Offset(x, y)) {
                drawRect(
                    color = pc.color.copy(alpha = 1f - 0.6f * local),
                    topLeft = Offset(x - pc.size / 2f, y - pc.size / 2f),
                    size = Size(pc.size, pc.size * 0.6f)
                )
            }
        }
    }
}
