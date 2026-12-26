package com.vibeworld.app.ui.earnings

import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.vibeworld.app.R
import com.vibeworld.app.core.AppConfig
import com.vibeworld.app.data.repository.DemoRepository
import com.vibeworld.app.databinding.ActivityEarningsBinding

class HostEarningsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEarningsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEarningsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        renderRates()

        binding.btnEditRates.setOnClickListener { showEditRatesDialog() }
        binding.btnRequestPayout.setOnClickListener {
            Toast.makeText(this, getString(R.string.payout_submitted), Toast.LENGTH_LONG).show()
        }
    }

    private fun renderRates() {
        val v = getString(R.string.video_rate, DemoRepository.hostVideoRate)
        val a = getString(R.string.voice_rate, DemoRepository.hostVoiceRate)
        binding.tvCurrentRates.text = "$v   |   $a"
    }

    private fun showEditRatesDialog() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 0)
        }
        val etVideo = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(DemoRepository.hostVideoRate.toString())
            hint = getString(R.string.video_rate, AppConfig.MIN_VIDEO_COINS_PER_MIN)
        }
        val etVoice = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(DemoRepository.hostVoiceRate.toString())
            hint = getString(R.string.voice_rate, AppConfig.MIN_VOICE_COINS_PER_MIN)
        }
        box.addView(etVideo)
        box.addView(etVoice)

        AlertDialog.Builder(this)
            .setTitle(R.string.edit_rates)
            .setView(box)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                val v = etVideo.text.toString().toIntOrNull() ?: 0
                val a = etVoice.text.toString().toIntOrNull() ?: 0
                if (v < AppConfig.MIN_VIDEO_COINS_PER_MIN || a < AppConfig.MIN_VOICE_COINS_PER_MIN) {
                    Toast.makeText(
                        this,
                        getString(R.string.rate_floor_error, AppConfig.MIN_VIDEO_COINS_PER_MIN, AppConfig.MIN_VOICE_COINS_PER_MIN),
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    DemoRepository.hostVideoRate = v
                    DemoRepository.hostVoiceRate = a
                    renderRates()
                    Toast.makeText(this, getString(R.string.rate_saved), Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}
