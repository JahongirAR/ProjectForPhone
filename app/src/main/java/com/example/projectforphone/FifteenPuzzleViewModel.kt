package com.example.projectforphone

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import android.os.Handler
import android.os.Looper

class FifteenPuzzleViewModel(application: Application) : AndroidViewModel(application) {
    private val engine = FifteenPuzzleEngine()
    private val prefs = GamePrefs(application)

    private val _boardLiveData = MutableLiveData<Array<IntArray>>()
    val boardLiveData: LiveData<Array<IntArray>> get() = _boardLiveData

    private val _movesLiveData = MutableLiveData<Int>()
    val movesLiveData: LiveData<Int> get() = _movesLiveData

    private val _timeLiveData = MutableLiveData<Int>() // seconds elapsed
    val timeLiveData: LiveData<Int> get() = _timeLiveData

    private val _winLiveData = MutableLiveData<Boolean>()
    val winLiveData: LiveData<Boolean> get() = _winLiveData

    private var secondsElapsed = 0
    private var timerRunning = false
    private val handler = Handler(Looper.getMainLooper())
    private val timerRunnable = object : Runnable {
        override fun run() {
            if (timerRunning) {
                secondsElapsed++
                _timeLiveData.value = secondsElapsed
                handler.postDelayed(this, 1000)
            }
        }
    }

    init {
        startNewGame()
    }

    fun startNewGame() {
        engine.reset()
        secondsElapsed = 0
        _timeLiveData.value = 0
        stopTimer()
        startTimer()
        refreshState()
    }

    fun slideTile(r: Int, c: Int) {
        if (engine.isWon) return

        if (!timerRunning) {
            startTimer()
        }

        val moved = engine.slideTile(r, c)
        if (moved) {
            refreshState()
            if (engine.isWon) {
                stopTimer()
                checkRecords()
                _winLiveData.value = true
            }
        }
    }

    private fun startTimer() {
        if (!timerRunning) {
            timerRunning = true
            handler.postDelayed(timerRunnable, 1000)
        }
    }

    private fun stopTimer() {
        timerRunning = false
        handler.removeCallbacks(timerRunnable)
    }

    private fun refreshState() {
        _boardLiveData.value = engine.board
        _movesLiveData.value = engine.movesCount
    }

    private fun checkRecords() {
        if (secondsElapsed < prefs.fifteenBestTimeSeconds) {
            prefs.fifteenBestTimeSeconds = secondsElapsed
        }
        if (engine.movesCount < prefs.fifteenFewestMoves) {
            prefs.fifteenFewestMoves = engine.movesCount
        }
    }

    override fun onCleared() {
        stopTimer()
    }
}
