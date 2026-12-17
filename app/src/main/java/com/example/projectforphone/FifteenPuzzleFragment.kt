package com.example.projectforphone

import android.content.Context
import android.os.Bundle
import android.os.Vibrator
import android.view.View
import android.widget.Button
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.projectforphone.databinding.FragmentFifteenPuzzleBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.NumberFormat
import java.util.Locale

class FifteenPuzzleFragment : Fragment(R.layout.fragment_fifteen_puzzle) {

    private var _binding: FragmentFifteenPuzzleBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FifteenPuzzleViewModel by viewModels()
    private lateinit var gamePrefs: GamePrefs
    private val tileButtons = Array(4) { arrayOfNulls<Button>(4) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentFifteenPuzzleBinding.bind(view)
        gamePrefs = GamePrefs(requireContext())

        setupToolbar()
        setupGrid()
        setupControls()
        observeViewModel()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            SoundHelper.playClick(gamePrefs.soundEnabled)
            findNavController().navigateUp()
        }
    }

    private fun setupGrid() {
        binding.gridLayoutFifteen.removeAllViews()
        val context = requireContext()

        for (r in 0..3) {
            for (c in 0..3) {
                val btn = Button(context).apply {
                    layoutParams = android.widget.GridLayout.LayoutParams().apply {
                        width = 0
                        height = 0
                        rowSpec = android.widget.GridLayout.spec(r, 1f)
                        columnSpec = android.widget.GridLayout.spec(c, 1f)
                        setMargins(6, 6, 6, 6)
                    }
                    textSize = 22f
                    setTypeface(android.graphics.Typeface.create("sans-serif-rounded", android.graphics.Typeface.BOLD))
                    setOnClickListener {
                        viewModel.slideTile(r, c)
                        triggerFeedback()
                    }
                }
                tileButtons[r][c] = btn
                binding.gridLayoutFifteen.addView(btn)
            }
        }
    }

    private fun setupControls() {
        binding.btnRestartFifteen.setOnClickListener {
            viewModel.startNewGame()
            triggerFeedback()
        }
    }

    private fun observeViewModel() {
        viewModel.boardLiveData.observe(viewLifecycleOwner) { board ->
            for (r in 0..3) {
                for (c in 0..3) {
                    val value = board[r][c]
                    val btn = tileButtons[r][c]!!
                    if (value == 0) {
                        btn.text = ""
                        btn.visibility = View.INVISIBLE
                    } else {
                        btn.text = NumberFormat.getIntegerInstance().format(value)
                        btn.visibility = View.VISIBLE
                        btn.backgroundTintList = ContextCompat.getColorStateList(requireContext(), R.color.colorPrimaryContainer)
                        btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorOnPrimaryContainer))
                    }
                }
            }
        }

        viewModel.movesLiveData.observe(viewLifecycleOwner) { moves ->
            binding.tvMoves.text = NumberFormat.getIntegerInstance().format(moves)
        }

        viewModel.timeLiveData.observe(viewLifecycleOwner) { seconds ->
            binding.tvTimer.text = getString(R.string.time, formatTime(seconds))
        }

        viewModel.winLiveData.observe(viewLifecycleOwner) { won ->
            if (won) {
                SoundHelper.playSuccess(gamePrefs.soundEnabled)
                val movesCount = viewModel.movesLiveData.value ?: 0
                val timeStr = binding.tvTimer.text.toString()
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.puzzle_solved)
                    .setMessage(getString(R.string.puzzle_solved_message, movesCount, timeStr))
                    .setPositiveButton(R.string.play_again) { _, _ -> viewModel.startNewGame() }
                    .setNegativeButton(R.string.home) { _, _ -> findNavController().navigateUp() }
                    .show()
            }
        }
    }

    private fun formatTime(seconds: Int): String {
        val mins = seconds / 60
        val secs = seconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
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
