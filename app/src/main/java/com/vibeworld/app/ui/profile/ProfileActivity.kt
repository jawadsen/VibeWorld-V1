package com.vibeworld.app.ui.profile

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.vibeworld.app.R
import com.vibeworld.app.data.model.HostModel
import com.vibeworld.app.data.repository.DemoRepository
import com.vibeworld.app.data.repository.HostRepository
import com.vibeworld.app.databinding.ActivityProfileBinding
import com.vibeworld.app.ui.call.CallActivity
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        val hostId = intent.getStringExtra("host_id").orEmpty()

        // 1. نعرضو بيانات مبدئية سريعة (Demo) باش ما تبقاش الشاشة خاوية
        val demoHost = DemoRepository.hosts.firstOrNull { it.id == hostId } ?: DemoRepository.hosts.first()
        bindHost(
            HostModel(
                id = demoHost.id,
                name = demoHost.name,
                age = demoHost.age,
                country = demoHost.country,
                flag = demoHost.flag,
                languages = demoHost.languages,
                job = demoHost.job,
                bio = demoHost.bio,
                rating = demoHost.rating,
                videoCoinsPerMin = demoHost.videoCoinsPerMin.toLong(),
                voiceCoinsPerMin = demoHost.voiceCoinsPerMin.toLong()
            )
        )

        // 2. نجلبو البيانات الحقيقية من Firestore ونحدثو الواجهة
        if (hostId.isNotBlank()) {
            lifecycleScope.launch {
                val result = HostRepository.getHostById(hostId)
                val remoteHost = result.getOrNull()
                if (remoteHost != null) {
                    bindHost(remoteHost)
                }
            }
        }

        binding.btnVideoCall.setOnClickListener {
            startActivity(Intent(this, CallActivity::class.java).apply {
                putExtra("is_video", true)
                putExtra("host_id", hostId)
            })
        }
        binding.btnVoiceCall.setOnClickListener {
            startActivity(Intent(this, CallActivity::class.java).apply {
                putExtra("is_video", false)
                putExtra("host_id", hostId)
            })
        }
    }

    private fun bindHost(host: HostModel) {
        binding.tvProfileFlag.text = host.flag
        binding.tvProfileName.text = "${host.name}, ${host.age}  ★ ${host.rating}"
        binding.tvProfileDetails.text = buildString {
            appendLine("${getString(R.string.label_country)}: ${host.country}")
            appendLine("${getString(R.string.label_languages)}: ${host.languages}")
            append("${getString(R.string.label_job)}: ${host.job}")
        }
        binding.tvProfileBio.text = host.bio
        binding.btnVideoCall.text = getString(R.string.video_rate, host.videoCoinsPerMin)
        binding.btnVoiceCall.text = getString(R.string.voice_rate, host.voiceCoinsPerMin)
    }
}
