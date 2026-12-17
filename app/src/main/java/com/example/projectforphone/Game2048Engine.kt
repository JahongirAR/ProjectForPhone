package com.example.projectforphone

import kotlin.random.Random

class Game2048Engine {
    val board = Array(4) { IntArray(4) }
    var score = 0
        private set
    var hasWon = false
        private set
    var isGameOver = false
        private set

    // For Undo
    private var previousBoard = Array(4) { IntArray(4) }
    private var previousScore = 0
    private var canUndo = false

    init {
        reset()
    }

    fun reset() {
        for (r in 0..3) {
            for (c in 0..3) {
                board[r][c] = 0
                previousBoard[r][c] = 0
            }
        }
        score = 0
        previousScore = 0
        hasWon = false
        isGameOver = false
        canUndo = false

        spawnTile()
        spawnTile()
        saveState()
    }

    private fun saveState() {
        for (r in 0..3) {
            for (c in 0..3) {
                previousBoard[r][c] = board[r][c]
            }
        }
        previousScore = score
        canUndo = true
    }

    fun undo(): Boolean {
        if (!canUndo) return false
        for (r in 0..3) {
            for (c in 0..3) {
                board[r][c] = previousBoard[r][c]
            }
        }
        score = previousScore
        canUndo = false
        isGameOver = false
        return true
    }

    private fun spawnTile() {
        val emptyCells = mutableListOf<Pair<Int, Int>>()
        for (r in 0..3) {
            for (c in 0..3) {
                if (board[r][c] == 0) {
                    emptyCells.add(Pair(r, c))
                }
            }
        }
        if (emptyCells.isNotEmpty()) {
            val (r, c) = emptyCells.random()
            board[r][c] = if (Random.nextDouble() < 0.9) 2 else 4
        }
    }

    fun move(direction: Direction): Boolean {
        if (isGameOver) return false

        saveState()
        var moved = false

        when (direction) {
            Direction.LEFT -> {
                for (r in 0..3) {
                    if (slideAndMergeRow(board[r])) moved = true
                }
            }
            Direction.RIGHT -> {
                for (r in 0..3) {
                    val reversed = board[r].reversed().toIntArray()
                    if (slideAndMergeRow(reversed)) {
                        moved = true
                        board[r] = reversed.reversed().toIntArray()
                    }
                }
            }
            Direction.UP -> {
                for (c in 0..3) {
                    val col = IntArray(4) { r -> board[r][c] }
                    if (slideAndMergeRow(col)) {
                        moved = true
                        for (r in 0..3) board[r][c] = col[r]
                    }
                }
            }
            Direction.DOWN -> {
                for (c in 0..3) {
                    val col = IntArray(4) { r -> board[3 - r][c] }
                    if (slideAndMergeRow(col)) {
                        moved = true
                        for (r in 0..3) board[3 - r][c] = col[r]
                    }
                }
            }
        }

        if (moved) {
            spawnTile()
            checkWinState()
            checkGameOverState()
        } else {
            canUndo = false // no state saved change if didn't move
        }

        return moved
    }

    private fun slideAndMergeRow(row: IntArray): Boolean {
        val original = row.clone()
        // 1. Compress (shift non-zeros to left)
        var writer = 0
        for (reader in 0..3) {
            if (row[reader] != 0) {
                row[writer++] = row[reader]
            }
        }
        while (writer < 4) {
            row[writer++] = 0
        }

        // 2. Merge
        var merged = false
        for (i in 0..2) {
            if (row[i] != 0 && row[i] == row[i + 1]) {
                row[i] *= 2
                score += row[i]
                row[i + 1] = 0
                merged = true
                if (row[i] == 2048) {
                    hasWon = true
                }
            }
        }

        // 3. Compress again after merging
        if (merged) {
            writer = 0
            for (reader in 0..3) {
                if (row[reader] != 0) {
                    row[writer++] = row[reader]
                }
            }
            while (writer < 4) {
                row[writer++] = 0
            }
        }

        return !original.contentEquals(row)
    }

    private fun checkWinState() {
        // hasWon is set during merge when 2048 is hit
    }

    private fun checkGameOverState() {
        for (r in 0..3) {
            for (c in 0..3) {
                if (board[r][c] == 0) return
                if (c < 3 && board[r][c] == board[r][c + 1]) return
                if (r < 3 && board[r][c] == board[r + 1][c]) return
            }
        }
        isGameOver = true
    }

    enum class Direction { UP, DOWN, LEFT, RIGHT }
}
