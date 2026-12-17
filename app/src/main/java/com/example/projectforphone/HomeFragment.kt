package com.example.projectforphone

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.projectforphone.databinding.FragmentHomeBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.NumberFormat
import java.util.Locale

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var gamePrefs: GamePrefs

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)
        gamePrefs = GamePrefs(requireContext())

        setupUI()
        loadStats()
    }

    private fun setupUI() {
        updateSoundButtonIcon()
        updateVibrationButtonIcon()
        updateThemeButtonIcon()

        binding.btnThemeToggle.setOnClickListener {
            gamePrefs.isDarkMode = !gamePrefs.isDarkMode
            val mode = if (gamePrefs.isDarkMode) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }
            AppCompatDelegate.setDefaultNightMode(mode)
            updateThemeButtonIcon()
            SoundHelper.playClick(gamePrefs.soundEnabled)
        }

        binding.btnSoundToggle.setOnClickListener {
            gamePrefs.soundEnabled = !gamePrefs.soundEnabled
            updateSoundButtonIcon()
            SoundHelper.playClick(gamePrefs.soundEnabled)
        }

        binding.btnVibrationToggle.setOnClickListener {
            gamePrefs.vibrationEnabled = !gamePrefs.vibrationEnabled
            updateVibrationButtonIcon()
            SoundHelper.playClick(gamePrefs.soundEnabled)
        }

        binding.card2048.setOnClickListener {
            SoundHelper.playClick(gamePrefs.soundEnabled)
            findNavController().navigate(R.id.action_homeFragment_to_game2048Fragment)
        }

        binding.cardTicTacToe.setOnClickListener {
            SoundHelper.playClick(gamePrefs.soundEnabled)
            findNavController().navigate(R.id.action_homeFragment_to_ticTacToeFragment)
        }

        binding.cardFifteen.setOnClickListener {
            SoundHelper.playClick(gamePrefs.soundEnabled)
            findNavController().navigate(R.id.action_homeFragment_to_fifteenPuzzleFragment)
        }

        binding.btnResetStats.setOnClickListener {
            SoundHelper.playClick(gamePrefs.soundEnabled)
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.reset_stats)
                .setMessage(R.string.reset_stats_confirm)
                .setPositiveButton(R.string.ok) { _, _ ->
                    gamePrefs.resetAllStats()
                    loadStats()
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }

    private fun loadStats() {
        val best2048 = gamePrefs.bestScore2048
        binding.tvStat2048.text = getString(R.string.best_score, best2048)

        val xWins = gamePrefs.tictactoeWinsX
        val oWins = gamePrefs.tictactoeWinsO
        val draws = gamePrefs.tictactoeDraws
        binding.tvStatTicTacToe.text = getString(R.string.tictactoe_stats, xWins, oWins, draws)

        val bestTimeSec = gamePrefs.fifteenBestTimeSeconds
        val fewestMoves = gamePrefs.fifteenFewestMoves
        val bestTimeStr = if (bestTimeSec == Int.MAX_VALUE) "--" else formatTime(bestTimeSec)
        val fewestMovesStr = if (fewestMoves == Int.MAX_VALUE) {
            getString(R.string.not_available)
        } else {
            NumberFormat.getIntegerInstance().format(fewestMoves)
        }
        binding.tvStatFifteen.text = getString(
            R.string.fifteen_stats,
            getString(R.string.best_time, bestTimeStr),
            getString(R.string.moves, fewestMovesStr)
        )
    }

    private fun updateSoundButtonIcon() {
        val icon = if (gamePrefs.soundEnabled) R.drawable.ic_sound else android.R.drawable.ic_lock_silent_mode
        binding.btnSoundToggle.setIconResource(icon)
    }

    private fun updateVibrationButtonIcon() {
        val iconRes = if (gamePrefs.vibrationEnabled) R.drawable.ic_vibration else R.drawable.ic_vibration_off
        binding.btnVibrationToggle.setIconResource(iconRes)
    }

    private fun updateThemeButtonIcon() {
        val iconRes = if (gamePrefs.isDarkMode) R.drawable.ic_sun else R.drawable.ic_moon
        binding.btnThemeToggle.setIconResource(iconRes)
    }

    private fun formatTime(seconds: Int): String {
        val mins = seconds / 60
        val secs = seconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
    }

    override fun onResume() {
        super.onResume()
        loadStats()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
