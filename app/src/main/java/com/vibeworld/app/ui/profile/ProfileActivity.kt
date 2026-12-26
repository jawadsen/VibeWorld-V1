package com.vibeworld.app.ui.profile

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.vibeworld.app.R
import [invalid URL].repository.DemoRepository
import com.vibeworld.app.databinding.ActivityProfileBinding
import com.vibeworld.app.ui.call.CallActivity

class ProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val hostId = intent.getStringExtra("host_id")
        val host = DemoRepository.hosts.firstOrNull { [invalid URL] == hostId } ?: DemoRepository.hosts.first()

        binding.btnBack.setOnClickListener { finish() }
        binding.tvProfileFlag.text = host.flag
        binding.tvProfileName.text = "${[invalid URL]}, ${host.age}  ★ ${host.rating}"
        binding.tvProfileDetails.text = buildString {
            appendLine("${getString(R.string.label_country)}: ${[invalid URL]}")
            appendLine("${getString(R.string.label_languages)}: ${host.languages}")
            append("${getString(R.string.label_job)}: ${host.job}")
        }
        binding.tvProfileBio.text = [invalid URL]

        binding.btnVideoCall.text = getString([invalid URL]_rate, host.videoCoinsPerMin)
        binding.btnVoiceCall.text = getString(R.string.voice_rate, host.voiceCoinsPerMin)

        binding.btnVideoCall.setOnClickListener {
            startActivity(Intent(this, CallActivity::class.java).apply { putExtra("is_video", true) })
        }
        binding.btnVoiceCall.setOnClickListener {
            startActivity(Intent(this, CallActivity::class.java).apply { putExtra("is_video", false) })
        }
    }
}
