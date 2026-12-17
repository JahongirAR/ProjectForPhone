package com.example.projectforphone

import android.content.Context
import android.os.Bundle
import android.os.Vibrator
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.projectforphone.databinding.FragmentTicTacToeBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class TicTacToeFragment : Fragment(R.layout.fragment_tic_tac_toe) {

    private var _binding: FragmentTicTacToeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TicTacToeViewModel by viewModels()
    private lateinit var gamePrefs: GamePrefs
    private val boardButtons = Array(3) { arrayOfNulls<Button>(3) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentTicTacToeBinding.bind(view)
        gamePrefs = GamePrefs(requireContext())

        setupToolbar()
        setupBoardGrid()
        setupControls()
        observeViewModel()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            SoundHelper.playClick(gamePrefs.soundEnabled)
            findNavController().navigateUp()
        }
    }

    private fun setupBoardGrid() {
        binding.gridLayoutTicTacToe.removeAllViews()
        val context = requireContext()

        for (r in 0..2) {
            for (c in 0..2) {
                val btn = Button(context).apply {
                    layoutParams = android.widget.GridLayout.LayoutParams().apply {
                        width = 0
                        height = 0
                        rowSpec = android.widget.GridLayout.spec(r, 1f)
                        columnSpec = android.widget.GridLayout.spec(c, 1f)
                        setMargins(8, 8, 8, 8)
                    }
                    textSize = 36f
                    setTypeface(android.graphics.Typeface.create("sans-serif-rounded", android.graphics.Typeface.BOLD))
                    setOnClickListener {
                        viewModel.makeMove(r, c)
                        triggerFeedback()
                    }
                }
                boardButtons[r][c] = btn
                binding.gridLayoutTicTacToe.addView(btn)
            }
        }
    }

    private fun setupControls() {
        binding.toggleGroupMode.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                viewModel.isBotMode = (checkedId == R.id.btnModeBot)
                binding.layoutDifficulty.visibility = if (viewModel.isBotMode) View.VISIBLE else View.GONE
                viewModel.newRound()
                SoundHelper.playClick(gamePrefs.soundEnabled)
            }
        }
        binding.toggleGroupMode.check(R.id.btnMode2P)

        binding.toggleGroupDifficulty.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                viewModel.isHardDifficulty = (checkedId == R.id.btnDiffHard)
                viewModel.newRound()
                SoundHelper.playClick(gamePrefs.soundEnabled)
            }
        }
        binding.toggleGroupDifficulty.check(R.id.btnDiffHard)

        binding.btnNewRound.setOnClickListener {
            viewModel.newRound()
            triggerFeedback()
        }
    }

    private fun observeViewModel() {
        viewModel.boardLiveData.observe(viewLifecycleOwner) { board ->
            for (r in 0..2) {
                for (c in 0..2) {
                    val char = board[r][c]
                    boardButtons[r][c]?.text = if (char == ' ') "" else char.toString()
                    boardButtons[r][c]?.isEnabled = (char == ' ')
                }
            }
        }

        viewModel.turnLiveData.observe(viewLifecycleOwner) { turn ->
            binding.tvTurn.text = getString(R.string.turn, turn.toString())
        }

        viewModel.scoresLiveData.observe(viewLifecycleOwner) { (x, o, _) ->
            binding.tvScoreX.text = getString(R.string.x_wins, x)
            binding.tvScoreO.text = getString(R.string.o_wins, o)
        }

        viewModel.winnerLiveData.observe(viewLifecycleOwner) { winner ->
            if (winner != null) {
                SoundHelper.playSuccess(gamePrefs.soundEnabled)
                val message = when (winner) {
                    'D' -> getString(R.string.draw)
                    else -> getString(R.string.player_wins, winner.toString())
                }
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.round_over)
                    .setMessage(message)
                    .setPositiveButton(R.string.new_round) { _, _ -> viewModel.newRound() }
                    .setNegativeButton(R.string.home) { _, _ -> findNavController().navigateUp() }
                    .show()
            }
        }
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
