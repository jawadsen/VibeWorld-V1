package com.vibeworld.app.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import coil.load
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

        if (hostId.isNotBlank()) {
            lifecycleScope.launch {
                val remoteHost = HostRepository.getHostById(hostId).getOrNull()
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
        val verified = if (host.isVerified) " ✓" else ""
        val online = if (host.isOnline) " • متاحة الآن" else ""
        binding.tvProfileName.text = "${host.name}, ${host.age}$verified  ★ ${host.rating}$online"
        binding.tvProfileFlag.text = host.flag

        if (host.goal.isNotBlank()) {
            binding.tvProfileGoal.visibility = View.VISIBLE
            binding.tvProfileGoal.text = "الهدف: ${host.goal}"
        } else {
            binding.tvProfileGoal.visibility = View.GONE
        }

        // جمع الصور بحد أقصى 6
        val gallery = buildList {
            if (host.photoUrl.isNotBlank()) add(host.photoUrl)
            addAll(host.photos.filter { it.isNotBlank() && it != host.photoUrl })
        }.take(6)

        if (gallery.isNotEmpty()) {
            binding.tvProfileFlag.visibility = View.GONE
            binding.ivMainPhoto.load(gallery.first()) { crossfade(true) }
        } else {
            binding.tvProfileFlag.visibility = View.VISIBLE
        }

        binding.galleryContainer.removeAllViews()
        gallery.forEach { url ->
            val thumb = ImageView(this).apply {
                val size = (56 * resources.displayMetrics.density).toInt()
                layoutParams = LinearLayout.LayoutParams(size, size).apply { marginEnd = 16 }
                scaleType = ImageView.ScaleType.CENTER_CROP
                setBackgroundResource(R.drawable.bg_pill_white)
                setPadding(4, 4, 4, 4)
                load(url) { crossfade(true) }
                setOnClickListener { binding.ivMainPhoto.load(url) { crossfade(true) } }
            }
            binding.galleryContainer.addView(thumb)
        }

        binding.tvProfileDetails.text = buildString {
            appendLine("${getString(R.string.label_country)}: ${host.country}")
            if (host.city.isNotBlank()) appendLine("المدينة: ${host.city}")
            if (host.languages.isNotBlank()) appendLine("${getString(R.string.label_languages)}: ${host.languages}")
            if (host.job.isNotBlank()) appendLine("${getString(R.string.label_job)}: ${host.job}")
            if (host.education.isNotBlank()) appendLine("المستوى الدراسي: ${host.education}")
            if (host.maritalStatus.isNotBlank()) appendLine("الحالة الاجتماعية: ${host.maritalStatus}")
            if (host.heightCm > 0) appendLine("الطول: ${host.heightCm} سم")
            if (host.weightKg > 0) appendLine("الوزن: ${host.weightKg} كغ")
            if (host.religion.isNotBlank()) appendLine("الديانة: ${host.religion}")
            if (host.smoking.isNotBlank()) appendLine("التدخين: ${host.smoking}")
        }.trimEnd()

        binding.tvProfileBio.text = host.bio
        binding.btnVideoCall.text = getString(R.string.video_rate, host.videoCoinsPerMin)
        binding.btnVoiceCall.text = getString(R.string.voice_rate, host.voiceCoinsPerMin)
    }
}
