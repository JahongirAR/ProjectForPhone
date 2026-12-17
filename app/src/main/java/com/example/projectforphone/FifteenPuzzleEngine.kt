package com.example.projectforphone

class FifteenPuzzleEngine {
    val board = Array(4) { IntArray(4) }
    var movesCount = 0
        private set
    var isWon = false
        private set

    init {
        reset()
    }

    fun reset() {
        movesCount = 0
        isWon = false

        // 1. Initialize solved state
        var num = 1
        for (r in 0..3) {
            for (c in 0..3) {
                board[r][c] = if (num <= 15) num else 0
                num++
            }
        }

        // 2. Shuffle by making 1000 random valid moves to ensure solvability
        var emptyR = 3
        var emptyC = 3

        val directions = listOf(Pair(-1, 0), Pair(1, 0), Pair(0, -1), Pair(0, 1))
        repeat(1000) {
            val validMoves = mutableListOf<Pair<Int, Int>>()
            for ((dr, dc) in directions) {
                val nr = emptyR + dr
                val nc = emptyC + dc
                if (nr in 0..3 && nc in 0..3) {
                    validMoves.add(Pair(nr, nc))
                }
            }
            if (validMoves.isNotEmpty()) {
                val (tr, tc) = validMoves.random()
                board[emptyR][emptyC] = board[tr][tc]
                board[tr][tc] = 0
                emptyR = tr
                emptyC = tc
            }
        }

        if (checkWin()) {
            reset()
        }
    }

    fun slideTile(r: Int, c: Int): Boolean {
        if (isWon) return false
        if (board[r][c] == 0) return false

        var emptyR = -1
        var emptyC = -1
        for (i in 0..3) {
            for (j in 0..3) {
                if (board[i][j] == 0) {
                    emptyR = i
                    emptyC = j
                }
            }
        }

        // Check if clicked tile shares the same row or column as the empty space
        if (r == emptyR) {
            if (c < emptyC) {
                // Slide tiles right-to-left into empty slot
                for (col in emptyC downTo c + 1) {
                    board[r][col] = board[r][col - 1]
                }
                board[r][c] = 0
                movesCount++
                isWon = checkWin()
                return true
            } else if (c > emptyC) {
                // Slide tiles left-to-right into empty slot
                for (col in emptyC until c) {
                    board[r][col] = board[r][col + 1]
                }
                board[r][c] = 0
                movesCount++
                isWon = checkWin()
                return true
            }
        } else if (c == emptyC) {
            if (r < emptyR) {
                // Slide tiles down-to-up into empty slot
                for (row in emptyR downTo r + 1) {
                    board[row][c] = board[row - 1][c]
                }
                board[r][c] = 0
                movesCount++
                isWon = checkWin()
                return true
            } else if (r > emptyR) {
                // Slide tiles up-to-down into empty slot
                for (row in emptyR until r) {
                    board[row][c] = board[row + 1][c]
                }
                board[r][c] = 0
                movesCount++
                isWon = checkWin()
                return true
            }
        }

        return false
    }

    private fun checkWin(): Boolean {
        var expected = 1
        for (r in 0..3) {
            for (c in 0..3) {
                if (r == 3 && c == 3) {
                    if (board[r][c] != 0) return false
                } else {
                    if (board[r][c] != expected) return false
                    expected++
                }
            }
        }
        return true
    }
}
