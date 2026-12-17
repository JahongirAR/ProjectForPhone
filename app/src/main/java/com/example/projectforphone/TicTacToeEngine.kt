package com.example.projectforphone

class TicTacToeEngine {
    val board = Array(3) { CharArray(3) { ' ' } }
    var currentPlayer = 'X' // 'X' or 'O'
        private set
    var winner: Char? = null // 'X', 'O', or 'D' (Draw), null if ongoing
        private set
    var winningLine: List<Pair<Int, Int>>? = null
        private set

    fun reset() {
        for (r in 0..2) {
            for (c in 0..2) {
                board[r][c] = ' '
            }
        }
        currentPlayer = 'X'
        winner = null
        winningLine = null
    }

    fun makeMove(row: Int, col: Int): Boolean {
        if (board[row][col] != ' ' || winner != null) return false

        board[row][col] = currentPlayer
        checkGameState()

        if (winner == null) {
            currentPlayer = if (currentPlayer == 'X') 'O' else 'X'
        }
        return true
    }

    private fun checkGameState() {
        // Check rows
        for (r in 0..2) {
            if (board[r][0] != ' ' && board[r][0] == board[r][1] && board[r][1] == board[r][2]) {
                winner = board[r][0]
                winningLine = listOf(Pair(r, 0), Pair(r, 1), Pair(r, 2))
                return
            }
        }

        // Check cols
        for (c in 0..2) {
            if (board[0][c] != ' ' && board[0][c] == board[1][c] && board[1][c] == board[2][c]) {
                winner = board[0][c]
                winningLine = listOf(Pair(0, c), Pair(1, c), Pair(2, c))
                return
            }
        }

        // Check diagonals
        if (board[0][0] != ' ' && board[0][0] == board[1][1] && board[1][1] == board[2][2]) {
            winner = board[0][0]
            winningLine = listOf(Pair(0, 0), Pair(1, 1), Pair(2, 2))
            return
        }
        if (board[0][2] != ' ' && board[0][2] == board[1][1] && board[1][1] == board[2][0]) {
            winner = board[0][2]
            winningLine = listOf(Pair(0, 2), Pair(1, 1), Pair(2, 0))
            return
        }

        // Check draw
        var isFull = true
        for (r in 0..2) {
            for (c in 0..2) {
                if (board[r][c] == ' ') isFull = false
            }
        }
        if (isFull && winner == null) {
            winner = 'D'
        }
    }

    // Minimax Algorithm for Hard Bot ('O')
    fun findBestMove(): Pair<Int, Int>? {
        var bestVal = -1000
        var bestMove: Pair<Int, Int>? = null

        for (r in 0..2) {
            for (c in 0..2) {
                if (board[r][c] == ' ') {
                    board[r][c] = 'O'
                    val moveVal = minimax(board, 0, false)
                    board[r][c] = ' '
                    if (moveVal > bestVal) {
                        bestVal = moveVal
                        bestMove = Pair(r, c)
                    }
                }
            }
        }
        return bestMove
    }

    private fun minimax(b: Array<CharArray>, depth: Int, isMax: Boolean): Int {
        val score = evaluate(b)
        if (score == 10) return score - depth
        if (score == -10) return score + depth
        if (isBoardFull(b)) return 0

        if (isMax) {
            var best = -1000
            for (r in 0..2) {
                for (c in 0..2) {
                    if (b[r][c] == ' ') {
                        b[r][c] = 'O'
                        best = maxOf(best, minimax(b, depth + 1, false))
                        b[r][c] = ' '
                    }
                }
            }
            return best
        } else {
            var best = 1000
            for (r in 0..2) {
                for (c in 0..2) {
                    if (b[r][c] == ' ') {
                        b[r][c] = 'X'
                        best = minOf(best, minimax(b, depth + 1, true))
                        b[r][c] = ' '
                    }
                }
            }
            return best
        }
    }

    private fun evaluate(b: Array<CharArray>): Int {
        for (r in 0..2) {
            if (b[r][0] == b[r][1] && b[r][1] == b[r][2]) {
                if (b[r][0] == 'O') return +10
                if (b[r][0] == 'X') return -10
            }
        }
        for (c in 0..2) {
            if (b[0][c] == b[1][c] && b[1][c] == b[2][c]) {
                if (b[0][c] == 'O') return +10
                if (b[0][c] == 'X') return -10
            }
        }
        if (b[0][0] == b[1][1] && b[1][1] == b[2][2]) {
            if (b[0][0] == 'O') return +10
            if (b[0][0] == 'X') return -10
        }
        if (b[0][2] == b[1][1] && b[1][1] == b[2][0]) {
            if (b[0][2] == 'O') return +10
            if (b[0][2] == 'X') return -10
        }
        return 0
    }

    private fun isBoardFull(b: Array<CharArray>): Boolean {
        for (r in 0..2) {
            for (c in 0..2) {
                if (b[r][c] == ' ') return false
            }
        }
        return true
    }
}
