// Tilerise — © 2026 AAJLI Abdallah <ingenieur.aajli@gmail.com> · github.com/aajli-Abdallah · aajli.com · All rights reserved.
package com.aajli.tilerise

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aajli.tilerise.data.BestScore
import com.aajli.tilerise.data.GameRun
import com.aajli.tilerise.data.SavedGame
import com.aajli.tilerise.data.SettingsStore
import com.aajli.tilerise.data.TileriseDb
import com.aajli.tilerise.game.Dir
import com.aajli.tilerise.game.GameEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.util.UUID
import kotlin.random.Random

/** A tile on screen. dying = merging into another tile, removed right after its slide. */
data class TileUi(val id: Int, val value: Int, val cell: Int, val dying: Boolean = false, val fresh: Boolean = false)

data class UiState(
    val loaded: Boolean = false,
    val tiles: List<TileUi> = emptyList(),
    val blocked: List<Int> = emptyList(),
    val size: Int = GameEngine.DEFAULT_SIZE,
    val mode: Int = 0,
    val rule: Int = 0,
    val obstacles: Boolean = false,
    val powerups: Boolean = false,
    val removes: Int = 0,
    val swaps: Int = 0,
    val pick: Int = 0,
    val pickFirst: Int = -1,
    val gain: Int = 0,
    val gainId: Int = 0,
    val timeLeftMs: Int = 0,
    val score: Int = 0,
    val best: Int = 0,
    val canUndo: Boolean = false,
    val over: Boolean = false,
    val stuck: Boolean = false,
    val won: Boolean = false,
    val target: Int = 2048
)

/** spawns = -1 means "unknown" (history written by an older version): keep the current spawn index on undo. */
private class Snap(val board: IntArray, val score: Int, val spawns: Int)

class GameViewModel(app: Application) : AndroidViewModel(app) {
    companion object {
        const val CLASSIC = 0
        const val ZEN = 1
        const val DAILY = 2
        const val BLITZ = 3
        private const val ZEN_UNDO_CAP = 100
        private const val BLITZ_MS = 180_000
    }

    private val dao = TileriseDb.get(app).dao()
    val settings = SettingsStore(app)

    private val saveLock = Mutex() // FIFO: keeps rapid writes in order

    // Authoritative state lives here, never read back from the StateFlow.
    private var loaded = false
    private var foreground = false
    private var size = GameEngine.DEFAULT_SIZE
    private var mode = CLASSIC
    private var rule = GameEngine.RULE_POW2
    private var obstacles = false
    private var timeLeftMs = 0
    private var powerups = false
    private var removes = 0
    private var swaps = 0
    private var pick = 0 // 0 none, 1 remove, 2 swap
    private var pickFirst = -1
    private var gain = 0
    private var gainId = 0
    private var board = IntArray(size * size)
    private var score = 0
    private val bests = HashMap<String, Int>()
    private val history = ArrayDeque<Snap>()
    private var over = false
    private var keepGoing = false
    private var seed = 0L
    private var spawns = 0
    private var gameId = UUID.randomUUID().toString()
    private var tiles: List<TileUi> = emptyList()
    private var nextId = 1
    private var purgeJob: Job? = null
    private var tickJob: Job? = null

    private val _ui = MutableStateFlow(UiState())
    val ui: StateFlow<UiState> = _ui.asStateFlow()

    private val _runs = MutableStateFlow<List<GameRun>>(emptyList())
    val runs: StateFlow<List<GameRun>> = _runs.asStateFlow()

    /** Keys written by older versions ("4-0") stay valid for the plain x2 game without obstacles. */
    private fun bestKey() = when {
        mode == DAILY -> "d-$seed"
        rule == 0 && !obstacles && !powerups -> "$size-$mode"
        else -> "$size-$mode-$rule-${if (obstacles) 1 else 0}${if (powerups) "-p" else ""}"
    }
    private val best: Int get() = bests[bestKey()] ?: 0

    /** Win prompt (reach the target, keep going) applies to Classic and Daily only. */
    private fun classicRules() = mode == CLASSIC || mode == DAILY

    init {
        viewModelScope.launch {
            dao.loadBests().forEach { bests[it.id] = it.best }
            val saved = dao.loadGame()
            val sz = saved?.size ?: 0
            val parsed = if (saved != null && sz in GameEngine.MIN_SIZE..GameEngine.MAX_SIZE) parse(saved.board, sz) else null
            if (saved != null && parsed != null) {
                size = sz
                mode = if (saved.mode in CLASSIC..BLITZ) saved.mode else CLASSIC
                rule = saved.rule.coerceIn(0, 2)
                obstacles = saved.obstacles
                timeLeftMs = saved.timeLeft
                powerups = saved.powerups
                removes = saved.removes
                swaps = saved.swaps
                board = parsed
                score = saved.score
                over = saved.gameOver
                keepGoing = saved.keepGoing
                seed = saved.seed
                spawns = saved.spawns
                gameId = saved.gameId.ifBlank { UUID.randomUUID().toString() }
                history.addAll(decodeHistory(saved.history))
                tilesFromBoard()
            } else {
                startFresh(GameEngine.DEFAULT_SIZE, CLASSIC, 0, false, false)
                persist()
            }
            loaded = true
            publish()
            updateTicking()
        }
    }

    private fun parse(s: String, n: Int): IntArray? =
        runCatching { s.split(',').map { it.trim().toInt() }.toIntArray() }
            .getOrNull()?.takeIf { it.size == n * n }

    private fun encodeHistory(): String =
        history.joinToString(";") { "${it.score}:${it.spawns}:${it.board.joinToString(",")}" }

    /** Accepts "score:spawns:board" and the older "score:board". */
    private fun decodeHistory(s: String): List<Snap> =
        if (s.isBlank()) emptyList() else s.split(';').mapNotNull { e ->
            val p = e.split(':', limit = 3)
            val sc = p.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
            if (p.size == 3) {
                val sp = p[1].toIntOrNull() ?: return@mapNotNull null
                val b = parse(p[2], size) ?: return@mapNotNull null
                Snap(b, sc, sp)
            } else {
                val b = parse(p.getOrNull(1) ?: return@mapNotNull null, size) ?: return@mapNotNull null
                Snap(b, sc, -1)
            }
        }

    private fun todaySeed(): Long =
        LocalDate.now().let { it.year * 10000L + it.monthValue * 100 + it.dayOfMonth }

    private fun spawnNext(b: IntArray): IntArray = GameEngine.spawnAt(b, seed, spawns++, rule)

    private fun tilesFromBoard(fresh: Boolean = false) {
        tiles = board.toList().mapIndexedNotNull { i, v -> if (v <= 0) null else TileUi(nextId++, v, i, fresh = fresh) }
    }

    private fun startFresh(sz: Int, md: Int, rl: Int, ob: Boolean, pw: Boolean) {
        purgeJob?.cancel()
        val daily = md == DAILY
        mode = md
        size = if (daily) 4 else sz
        rule = if (daily) 0 else rl
        obstacles = if (daily) false else ob
        powerups = pw && (md == CLASSIC || md == ZEN)
        removes = if (powerups) 2 else 0
        swaps = if (powerups) 2 else 0
        pick = 0
        pickFirst = -1
        seed = if (daily) todaySeed() else Random.nextLong()
        spawns = 0
        gameId = UUID.randomUUID().toString()
        board = if (obstacles) GameEngine.placeObstacles(size, seed) else IntArray(size * size)
        board = spawnNext(spawnNext(board))
        score = 0
        history.clear()
        over = false
        keepGoing = false
        timeLeftMs = if (md == BLITZ) BLITZ_MS else 0
        tilesFromBoard(fresh = true)
    }

    private fun publish() {
        _ui.value = UiState(
            loaded = loaded,
            tiles = tiles,
            blocked = board.indices.filter { board[it] == GameEngine.BLOCKED },
            size = size,
            mode = mode,
            rule = rule,
            obstacles = obstacles,
            powerups = powerups,
            removes = removes,
            swaps = swaps,
            pick = pick,
            pickFirst = pickFirst,
            gain = gain,
            gainId = gainId,
            timeLeftMs = timeLeftMs,
            score = score,
            best = best,
            canUndo = history.isNotEmpty(),
            over = over,
            stuck = !GameEngine.canMove(board, size, rule),
            won = classicRules() && !keepGoing && board.max() >= GameEngine.target(size, rule),
            target = GameEngine.target(size, rule)
        )
    }

    private fun persist() {
        val game = SavedGame(
            size = size, mode = mode, board = board.joinToString(","), score = score,
            history = encodeHistory(), gameOver = over, keepGoing = keepGoing,
            seed = seed, spawns = spawns, gameId = gameId,
            rule = rule, obstacles = obstacles, timeLeft = timeLeftMs,
            powerups = powerups, removes = removes, swaps = swaps
        )
        val entry = BestScore(bestKey(), best)
        val moves = spawns - 2
        val runRow = if (moves > 0) {
            GameRun(gameId, System.currentTimeMillis(), size, mode, seed, score, board.max(), moves, rule, obstacles)
        } else null
        viewModelScope.launch {
            saveLock.withLock {
                dao.saveGame(game)
                dao.saveBest(entry)
                if (runRow != null) dao.saveRun(runRow)
            }
        }
    }

    /** Loads the game history for the stats screen (waits for pending writes first). */
    fun refreshRuns() {
        viewModelScope.launch { saveLock.withLock { _runs.value = dao.loadRuns() } }
    }

    /** Called from the activity (onStart/onStop): the Blitz clock only runs while the app is visible. */
    fun setForeground(f: Boolean) {
        foreground = f
        updateTicking()
        if (!f && loaded && mode == BLITZ) persist()
    }

    /** Blitz clock: starts at the first move, stops when the app is hidden or the game is over. */
    private fun updateTicking() {
        tickJob?.cancel()
        tickJob = null
        if (!loaded || !foreground || mode != BLITZ || over || spawns <= 2) return
        tickJob = viewModelScope.launch {
            var last = SystemClock.elapsedRealtime()
            while (!over) {
                delay(500)
                val now = SystemClock.elapsedRealtime()
                timeLeftMs -= (now - last).toInt()
                last = now
                if (timeLeftMs <= 0) {
                    timeLeftMs = 0
                    over = true
                    publish()
                    persist()
                    break
                }
                publish()
            }
        }
    }

    /** Returns true when the move changed the board. */
    fun move(dir: Dir): Boolean {
        if (!loaded || over || (classicRules() && !keepGoing && board.max() >= GameEngine.target(size, rule))) return false
        val r = GameEngine.move(board, size, dir, rule) ?: return false
        pick = 0
        pickFirst = -1
        purgeJob?.cancel()
        val byCell = tiles.filter { !it.dying }.associateBy { it.cell }

        history.addLast(Snap(board, score, spawns))
        val cap = when (mode) { ZEN -> ZEN_UNDO_CAP; BLITZ -> 0; else -> 1 }
        while (history.size > cap) history.removeFirst()

        val dead = ArrayList<TileUi>()
        val next = ArrayList<TileUi>()
        for (m in r.moves) {
            val t = byCell[m.from] ?: continue
            if (m.merged) dead.add(t.copy(cell = m.to, dying = true, fresh = false))
            else next.add(t.copy(cell = m.to, fresh = false))
        }
        r.moves.filter { it.merged }.map { it.to }.distinct().forEach { to ->
            next.add(TileUi(nextId++, r.board[to], to, fresh = true))
        }
        val after = spawnNext(r.board)
        val cell = after.indices.firstOrNull { r.board[it] == 0 && after[it] != 0 }
        if (cell != null) next.add(TileUi(nextId++, after[cell], cell, fresh = true))

        board = after
        score += r.gained
        gain = r.gained
        gainId++
        if (score > best) bests[bestKey()] = score
        over = !GameEngine.canMove(board, size, rule)

        // Safety net: if the tile mirror ever disagrees with the board, rebuild it from the board.
        if (next.size != board.count { it > 0 } || next.any { board[it.cell] != it.value }) tilesFromBoard()
        else tiles = dead + next
        if (tiles.any { it.dying }) {
            purgeJob = viewModelScope.launch {
                delay(140)
                tiles = tiles.filter { !it.dying }
                publish()
            }
        }
        publish()
        persist()
        if (mode == BLITZ && tickJob?.isActive != true) updateTicking()
        return true
    }

    fun undo() {
        val s = history.removeLastOrNull() ?: return
        purgeJob?.cancel()
        board = s.board
        score = s.score
        if (s.spawns >= 0) spawns = s.spawns
        over = false
        tilesFromBoard()
        publish()
        persist()
    }

    fun newGame(sz: Int, md: Int, rl: Int, ob: Boolean, pw: Boolean) {
        startFresh(
            sz.coerceIn(GameEngine.MIN_SIZE, GameEngine.MAX_SIZE),
            if (md in CLASSIC..BLITZ) md else CLASSIC,
            rl.coerceIn(0, 2),
            ob,
            pw
        )
        publish()
        persist()
        updateTicking()
    }

    /** Power-ups: kind 1 = remove a tile, 2 = swap two tiles. Tapping the active button again cancels. */
    fun startPick(kind: Int) {
        if (!powerups || over || !loaded) return
        if ((kind == 1 && removes <= 0) || (kind == 2 && swaps <= 0)) return
        pick = if (pick == kind) 0 else kind
        pickFirst = -1
        publish()
    }

    /** A tap on a board cell while a power-up is active. */
    fun tapCell(cell: Int) {
        if (pick == 0 || over || cell !in board.indices || board[cell] <= 0) return
        if (pick == 1) {
            snapshot()
            board = board.copyOf().also { it[cell] = 0 }
            removes--
            finishPower()
        } else {
            if (pickFirst < 0) {
                pickFirst = cell
                publish()
                return
            }
            if (pickFirst == cell) {
                pickFirst = -1
                publish()
                return
            }
            snapshot()
            val b = board.copyOf()
            val t = b[cell]
            b[cell] = b[pickFirst]
            b[pickFirst] = t
            board = b
            swaps--
            finishPower()
        }
    }

    private fun snapshot() {
        history.addLast(Snap(board, score, spawns))
        val cap = when (mode) { ZEN -> ZEN_UNDO_CAP; BLITZ -> 0; else -> 1 }
        while (history.size > cap) history.removeFirst()
    }

    private fun finishPower() {
        purgeJob?.cancel()
        pick = 0
        pickFirst = -1
        over = !GameEngine.canMove(board, size, rule)
        tilesFromBoard()
        publish()
        persist()
    }

    /** Ends the current game (score is kept). Undo can still resume it. */
    fun endGame() {
        if (over) return
        over = true
        publish()
        persist()
    }

    fun continueAfterWin() {
        keepGoing = true
        publish()
        persist()
    }
}
