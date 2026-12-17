package com.example.projectforphone

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class Game2048ViewModel(application: Application) : AndroidViewModel(application) {
    private val engine = Game2048Engine()
    private val prefs = GamePrefs(application)

    private val _boardLiveData = MutableLiveData<Array<IntArray>>()
    val boardLiveData: LiveData<Array<IntArray>> get() = _boardLiveData

    private val _scoreLiveData = MutableLiveData<Int>()
    val scoreLiveData: LiveData<Int> get() = _scoreLiveData

    private val _bestScoreLiveData = MutableLiveData<Int>()
    val bestScoreLiveData: LiveData<Int> get() = _bestScoreLiveData

    private val _winLiveData = MutableLiveData<Boolean>()
    val winLiveData: LiveData<Boolean> get() = _winLiveData

    private val _gameOverLiveData = MutableLiveData<Boolean>()
    val gameOverLiveData: LiveData<Boolean> get() = _gameOverLiveData

    init {
        refreshState()
        _bestScoreLiveData.value = prefs.bestScore2048
    }

    fun makeMove(direction: Game2048Engine.Direction) {
        val moved = engine.move(direction)
        if (moved) {
            refreshState()
            checkBestScore()
            if (engine.hasWon) {
                _winLiveData.value = true
            }
            if (engine.isGameOver) {
                _gameOverLiveData.value = true
            }
        }
    }

    fun undo() {
        if (engine.undo()) {
            refreshState()
            checkBestScore()
        }
    }

    fun restart() {
        engine.reset()
        refreshState()
    }

    private fun refreshState() {
        _boardLiveData.value = engine.board
        _scoreLiveData.value = engine.score
    }

    private fun checkBestScore() {
        if (engine.score > prefs.bestScore2048) {
            prefs.bestScore2048 = engine.score
            _bestScoreLiveData.value = engine.score
        }
    }
}
