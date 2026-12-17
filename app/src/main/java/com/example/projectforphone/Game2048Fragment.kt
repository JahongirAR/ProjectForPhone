package com.example.projectforphone

import android.content.Context
import android.os.Bundle
import android.os.Vibrator
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.projectforphone.databinding.FragmentGame2048Binding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.NumberFormat
import kotlin.math.abs

class Game2048Fragment : Fragment(R.layout.fragment_game_2048) {

    private var _binding: FragmentGame2048Binding? = null
    private val binding get() = _binding!!
    private val viewModel: Game2048ViewModel by viewModels()
    private lateinit var gamePrefs: GamePrefs
    private val tileTextViews = Array(4) { arrayOfNulls<TextView>(4) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentGame2048Binding.bind(view)
        gamePrefs = GamePrefs(requireContext())

        setupToolbar()
        setupGrid()
        setupGestures()
        setupButtons()
        observeViewModel()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            SoundHelper.playClick(gamePrefs.soundEnabled)
            findNavController().navigateUp()
        }
    }

    private fun setupGrid() {
        binding.gridLayout2048.removeAllViews()
        val context = requireContext()

        for (r in 0..3) {
            for (c in 0..3) {
                val tv = TextView(context).apply {
                    layoutParams = android.widget.GridLayout.LayoutParams().apply {
                        width = 0
                        height = 0
                        rowSpec = android.widget.GridLayout.spec(r, 1f)
                        columnSpec = android.widget.GridLayout.spec(c, 1f)
                        setMargins(6, 6, 6, 6)
                    }
                    gravity = android.view.Gravity.CENTER
                    textSize = 24f
                    setTypeface(android.graphics.Typeface.create("sans-serif-rounded", android.graphics.Typeface.BOLD))
                }
                tileTextViews[r][c] = tv
                binding.gridLayout2048.addView(tv)
            }
        }
    }

    private fun setupGestures() {
        val gestureDetector = GestureDetector(requireContext(), object : GestureDetector.SimpleOnGestureListener() {
            private val SWIPE_THRESHOLD = 100
            private val SWIPE_VELOCITY_THRESHOLD = 100

            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                if (e1 == null) return false
                val diffX = e2.x - e1.x
                val diffY = e2.y - e1.y
                if (abs(diffX) > abs(diffY)) {
                    if (abs(diffX) > SWIPE_THRESHOLD && abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                        if (diffX > 0) {
                            viewModel.makeMove(Game2048Engine.Direction.RIGHT)
                        } else {
                            viewModel.makeMove(Game2048Engine.Direction.LEFT)
                        }
                        triggerFeedback()
                        return true
                    }
                } else {
                    if (abs(diffY) > SWIPE_THRESHOLD && abs(velocityY) > SWIPE_VELOCITY_THRESHOLD) {
                        if (diffY > 0) {
                            viewModel.makeMove(Game2048Engine.Direction.DOWN)
                        } else {
                            viewModel.makeMove(Game2048Engine.Direction.UP)
                        }
                        triggerFeedback()
                        return true
                    }
                }
                return false
            }
        })

        binding.gridLayout2048.setOnTouchListener { v, event ->
            val handled = gestureDetector.onTouchEvent(event)
            if (event.action == MotionEvent.ACTION_UP && !handled) {
                v.performClick()
            }
            true
        }
    }

    private fun setupButtons() {
        binding.btnUndo.setOnClickListener {
            viewModel.undo()
            triggerFeedback()
        }
        binding.btnRestart.setOnClickListener {
            viewModel.restart()
            triggerFeedback()
        }
    }

    private fun observeViewModel() {
        viewModel.boardLiveData.observe(viewLifecycleOwner) { board ->
            updateBoardUI(board)
        }
        viewModel.scoreLiveData.observe(viewLifecycleOwner) { score ->
            binding.tvScore.text = NumberFormat.getIntegerInstance().format(score)
        }
        viewModel.bestScoreLiveData.observe(viewLifecycleOwner) { best ->
            binding.tvBestScore.text = NumberFormat.getIntegerInstance().format(best)
        }
        viewModel.winLiveData.observe(viewLifecycleOwner) { won ->
            if (won) {
                SoundHelper.playSuccess(gamePrefs.soundEnabled)
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.you_won)
                    .setMessage(R.string.you_won_message)
                    .setPositiveButton(R.string.keep_playing, null)
                    .setNegativeButton(R.string.restart) { _, _ -> viewModel.restart() }
                    .show()
            }
        }
        viewModel.gameOverLiveData.observe(viewLifecycleOwner) { over ->
            if (over) {
                SoundHelper.playSuccess(gamePrefs.soundEnabled)
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.game_over)
                    .setMessage(R.string.game_over_message)
                    .setPositiveButton(R.string.restart) { _, _ -> viewModel.restart() }
                    .setNegativeButton(R.string.home) { _, _ -> findNavController().navigateUp() }
                    .show()
            }
        }
    }

    private fun updateBoardUI(board: Array<IntArray>) {
        for (r in 0..3) {
            for (c in 0..3) {
                val value = board[r][c]
                val tv = tileTextViews[r][c]!!
                tv.text = if (value == 0) "" else NumberFormat.getIntegerInstance().format(value)
                tv.setBackgroundColor(getTileColor(value))
                val textColor = if (value <= 64) R.color.colorOnSurface else R.color.colorOnPrimary
                tv.setTextColor(ContextCompat.getColor(requireContext(), textColor))
            }
        }
    }

    private fun getTileColor(value: Int): Int {
        val colorRes = when (value) {
            0 -> R.color.tile_empty
            2 -> R.color.tile_2
            4 -> R.color.tile_4
            8 -> R.color.tile_8
            16 -> R.color.tile_16
            32 -> R.color.tile_32
            64 -> R.color.tile_64
            128 -> R.color.tile_128
            256 -> R.color.tile_256
            512 -> R.color.tile_512
            1024 -> R.color.tile_1024
            2048 -> R.color.tile_2048
            else -> R.color.tile_super
        }
        return ContextCompat.getColor(requireContext(), colorRes)
    }

    private fun triggerFeedback() {
        SoundHelper.playClick(gamePrefs.soundEnabled)
        if (gamePrefs.vibrationEnabled) {
            val vibrator = requireContext().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            vibrator.vibrate(android.os.VibrationEffect.createOneShot(30, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
