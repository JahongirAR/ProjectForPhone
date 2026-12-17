package com.example.projectforphone

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class GamePrefs(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("mini_games_hub_prefs", Context.MODE_PRIVATE)

    var soundEnabled: Boolean
        get() = prefs.getBoolean("sound_enabled", true)
        set(value) = prefs.edit { putBoolean("sound_enabled", value) }

    var vibrationEnabled: Boolean
        get() = prefs.getBoolean("vibration_enabled", true)
        set(value) = prefs.edit { putBoolean("vibration_enabled", value) }

    var isDarkMode: Boolean
        get() = prefs.getBoolean("is_dark_mode", false)
        set(value) = prefs.edit { putBoolean("is_dark_mode", value) }

    // 2048 Stats
    var bestScore2048: Int
        get() = prefs.getInt("best_score_2048", 0)
        set(value) = prefs.edit { putInt("best_score_2048", value) }

    // Tic Tac Toe Stats
    var tictactoeWinsX: Int
        get() = prefs.getInt("tictactoe_wins_x", 0)
        set(value) = prefs.edit { putInt("tictactoe_wins_x", value) }

    var tictactoeWinsO: Int
        get() = prefs.getInt("tictactoe_wins_o", 0)
        set(value) = prefs.edit { putInt("tictactoe_wins_o", value) }

    var tictactoeDraws: Int
        get() = prefs.getInt("tictactoe_draws", 0)
        set(value) = prefs.edit { putInt("tictactoe_draws", value) }

    // 15 Puzzle Stats
    var fifteenBestTimeSeconds: Int
        get() = prefs.getInt("fifteen_best_time", Int.MAX_VALUE)
        set(value) = prefs.edit { putInt("fifteen_best_time", value) }

    var fifteenFewestMoves: Int
        get() = prefs.getInt("fifteen_fewest_moves", Int.MAX_VALUE)
        set(value) = prefs.edit { putInt("fifteen_fewest_moves", value) }

    fun resetAllStats() {
        prefs.edit {
            remove("best_score_2048")
            remove("tictactoe_wins_x")
            remove("tictactoe_wins_o")
            remove("tictactoe_draws")
            remove("fifteen_best_time")
            remove("fifteen_fewest_moves")
        }
    }
}
