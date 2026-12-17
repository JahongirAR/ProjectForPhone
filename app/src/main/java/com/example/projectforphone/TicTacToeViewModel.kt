package com.example.projectforphone

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class TicTacToeViewModel(application: Application) : AndroidViewModel(application) {
    private val engine = TicTacToeEngine()
    private val prefs = GamePrefs(application)

    var isBotMode = false
    var isHardDifficulty = true

    private val _boardLiveData = MutableLiveData<Array<CharArray>>()
    val boardLiveData: LiveData<Array<CharArray>> get() = _boardLiveData

    private val _turnLiveData = MutableLiveData<Char>()
    val turnLiveData: LiveData<Char> get() = _turnLiveData

    private val _winnerLiveData = MutableLiveData<Char?>()
    val winnerLiveData: LiveData<Char?> get() = _winnerLiveData

    private val _scoresLiveData = MutableLiveData<Triple<Int, Int, Int>>() // X, O, Draws
    val scoresLiveData: LiveData<Triple<Int, Int, Int>> get() = _scoresLiveData

    init {
        refreshState()
        loadScores()
    }

    fun makeMove(row: Int, col: Int) {
        if (engine.winner != null) return

        val moved = engine.makeMove(row, col)
        if (moved) {
            refreshState()
            checkWinner()

            if (isBotMode && engine.winner == null && engine.currentPlayer == 'O') {
                makeBotMove()
            }
        }
    }

    private fun makeBotMove() {
        val move = if (isHardDifficulty) {
            engine.findBestMove()
        } else {
            // Easy bot: random empty cell
            val emptyCells = mutableListOf<Pair<Int, Int>>()
            for (r in 0..2) {
                for (c in 0..2) {
                    if (engine.board[r][c] == ' ') emptyCells.add(Pair(r, c))
                }
            }
            if (emptyCells.isNotEmpty()) emptyCells.random() else null
        }

        move?.let { (r, c) ->
            engine.makeMove(r, c)
            refreshState()
            checkWinner()
        }
    }

    fun newRound() {
        engine.reset()
        refreshState()
        // If bot mode and O goes first (optional, but X always starts here)
    }

    private fun checkWinner() {
        val w = engine.winner
        if (w != null) {
            _winnerLiveData.value = w
            updateScores(w)
        }
    }

    private fun updateScores(winner: Char) {
        when (winner) {
            'X' -> prefs.tictactoeWinsX++
            'O' -> prefs.tictactoeWinsO++
            'D' -> prefs.tictactoeDraws++
        }
        loadScores()
    }

    private fun loadScores() {
        _scoresLiveData.value = Triple(prefs.tictactoeWinsX, prefs.tictactoeWinsO, prefs.tictactoeDraws)
    }

    private fun refreshState() {
        _boardLiveData.value = engine.board
        _turnLiveData.value = engine.currentPlayer
        _winnerLiveData.value = engine.winner
    }
}
