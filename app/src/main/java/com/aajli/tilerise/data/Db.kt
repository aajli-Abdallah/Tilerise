// Tilerise — © 2026 AAJLI Abdallah <ingenieur.aajli@gmail.com> · github.com/aajli-Abdallah · aajli.com · All rights reserved.
package com.aajli.tilerise.data

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Single-row table: the game in progress. board = "2,0,4,..." ; history = "score:spawns:board;..." (oldest first).
 * Tiles spawn from (seed, spawns) so a game can be resumed and the daily challenge is identical for everyone.
 */
@Entity(tableName = "saved_game")
data class SavedGame(
    @PrimaryKey val id: Int = 1,
    val size: Int,
    val mode: Int,
    val board: String,
    val score: Int,
    val history: String,
    val gameOver: Boolean,
    val keepGoing: Boolean,
    val seed: Long,
    val spawns: Int,
    val gameId: String,
    val rule: Int,
    val obstacles: Boolean,
    val timeLeft: Int,
    @ColumnInfo(defaultValue = "0") val powerups: Boolean,
    @ColumnInfo(defaultValue = "0") val removes: Int,
    @ColumnInfo(defaultValue = "0") val swaps: Int
)

/** Best score per size and mode; id = "<size>-<mode>" (e.g. "4-0"), or "d-<yyyyMMdd>" for a daily challenge. */
@Entity(tableName = "best_score")
data class BestScore(
    @PrimaryKey val id: String,
    val best: Int
)

/** One row per game (UUID), updated after each move. Own snapshot values: never recomputed from settings. */
@Entity(tableName = "game_run")
data class GameRun(
    @PrimaryKey val id: String,
    val endedAt: Long,
    val size: Int,
    val mode: Int,
    val seed: Long,
    val score: Int,
    val maxTile: Int,
    val moves: Int,
    val rule: Int,
    val obstacles: Boolean
)

@Dao
interface GameDao {
    @Query("SELECT * FROM saved_game WHERE id = 1")
    suspend fun loadGame(): SavedGame?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveGame(game: SavedGame)

    @Query("SELECT * FROM best_score")
    suspend fun loadBests(): List<BestScore>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBest(entry: BestScore)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveRun(runRow: GameRun)

    @Query("SELECT * FROM game_run ORDER BY endedAt DESC")
    suspend fun loadRuns(): List<GameRun>
}

/** 1 -> 2: size/mode/history on the saved game, per-size best scores (old best becomes 4x4 Classic). */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE saved_game_new (id INTEGER NOT NULL, size INTEGER NOT NULL, mode INTEGER NOT NULL, " +
                "board TEXT NOT NULL, score INTEGER NOT NULL, history TEXT NOT NULL, " +
                "gameOver INTEGER NOT NULL, keepGoing INTEGER NOT NULL, PRIMARY KEY(id))"
        )
        db.execSQL(
            "INSERT INTO saved_game_new (id, size, mode, board, score, history, gameOver, keepGoing) " +
                "SELECT id, 4, 0, board, score, " +
                "CASE WHEN prevBoard = '' THEN '' ELSE prevScore || ':' || prevBoard END, " +
                "gameOver, keepGoing FROM saved_game"
        )
        db.execSQL("DROP TABLE saved_game")
        db.execSQL("ALTER TABLE saved_game_new RENAME TO saved_game")
        db.execSQL("CREATE TABLE best_score (id TEXT NOT NULL, best INTEGER NOT NULL, PRIMARY KEY(id))")
        db.execSQL("INSERT INTO best_score (id, best) SELECT '4-0', bestScore FROM stats")
        db.execSQL("DROP TABLE stats")
    }
}

/** 2 -> 3: seed/spawns/gameId on the saved game (daily challenge, resume) and the game_run history table. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE saved_game_new (id INTEGER NOT NULL, size INTEGER NOT NULL, mode INTEGER NOT NULL, " +
                "board TEXT NOT NULL, score INTEGER NOT NULL, history TEXT NOT NULL, " +
                "gameOver INTEGER NOT NULL, keepGoing INTEGER NOT NULL, seed INTEGER NOT NULL, " +
                "spawns INTEGER NOT NULL, gameId TEXT NOT NULL, PRIMARY KEY(id))"
        )
        db.execSQL(
            "INSERT INTO saved_game_new (id, size, mode, board, score, history, gameOver, keepGoing, seed, spawns, gameId) " +
                "SELECT id, size, mode, board, score, history, gameOver, keepGoing, 0, 2, '' FROM saved_game"
        )
        db.execSQL("DROP TABLE saved_game")
        db.execSQL("ALTER TABLE saved_game_new RENAME TO saved_game")
        db.execSQL(
            "CREATE TABLE game_run (id TEXT NOT NULL, endedAt INTEGER NOT NULL, size INTEGER NOT NULL, " +
                "mode INTEGER NOT NULL, seed INTEGER NOT NULL, score INTEGER NOT NULL, " +
                "maxTile INTEGER NOT NULL, moves INTEGER NOT NULL, PRIMARY KEY(id))"
        )
    }
}

/** 3 -> 4: rule/obstacles/timeLeft on the saved game, rule/obstacles snapshot on each run. */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE saved_game_new (id INTEGER NOT NULL, size INTEGER NOT NULL, mode INTEGER NOT NULL, " +
                "board TEXT NOT NULL, score INTEGER NOT NULL, history TEXT NOT NULL, " +
                "gameOver INTEGER NOT NULL, keepGoing INTEGER NOT NULL, seed INTEGER NOT NULL, " +
                "spawns INTEGER NOT NULL, gameId TEXT NOT NULL, rule INTEGER NOT NULL, " +
                "obstacles INTEGER NOT NULL, timeLeft INTEGER NOT NULL, PRIMARY KEY(id))"
        )
        db.execSQL(
            "INSERT INTO saved_game_new (id, size, mode, board, score, history, gameOver, keepGoing, seed, spawns, gameId, rule, obstacles, timeLeft) " +
                "SELECT id, size, mode, board, score, history, gameOver, keepGoing, seed, spawns, gameId, 0, 0, 0 FROM saved_game"
        )
        db.execSQL("DROP TABLE saved_game")
        db.execSQL("ALTER TABLE saved_game_new RENAME TO saved_game")
        db.execSQL(
            "CREATE TABLE game_run_new (id TEXT NOT NULL, endedAt INTEGER NOT NULL, size INTEGER NOT NULL, " +
                "mode INTEGER NOT NULL, seed INTEGER NOT NULL, score INTEGER NOT NULL, " +
                "maxTile INTEGER NOT NULL, moves INTEGER NOT NULL, rule INTEGER NOT NULL, obstacles INTEGER NOT NULL, PRIMARY KEY(id))"
        )
        db.execSQL(
            "INSERT INTO game_run_new (id, endedAt, size, mode, seed, score, maxTile, moves, rule, obstacles) " +
                "SELECT id, endedAt, size, mode, seed, score, maxTile, moves, 0, 0 FROM game_run"
        )
        db.execSQL("DROP TABLE game_run")
        db.execSQL("ALTER TABLE game_run_new RENAME TO game_run")
    }
}

/** 4 -> 5: power-ups (enabled flag and remaining remove/swap uses) on the saved game. */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE saved_game ADD COLUMN powerups INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE saved_game ADD COLUMN removes INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE saved_game ADD COLUMN swaps INTEGER NOT NULL DEFAULT 0")
    }
}

// Rule: every schema change bumps `version` and adds a Migration. Never use destructive fallback.
@Database(entities = [SavedGame::class, BestScore::class, GameRun::class], version = 5, exportSchema = true)
abstract class TileriseDb : RoomDatabase() {
    abstract fun dao(): GameDao

    companion object {
        @Volatile private var instance: TileriseDb? = null

        fun get(context: Context): TileriseDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, TileriseDb::class.java, "tilerise.db"
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5).build().also { instance = it }
        }
    }
}
