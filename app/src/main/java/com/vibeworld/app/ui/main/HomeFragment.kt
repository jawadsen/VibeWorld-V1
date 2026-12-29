package com.vibeworld.app.ui.main

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.vibeworld.app.R
import com.vibeworld.app.data.model.HostModel
import com.vibeworld.app.data.repository.AuthRepository
import com.vibeworld.app.data.repository.HostRepository
import com.vibeworld.app.data.repository.UserRepository
import com.vibeworld.app.databinding.FragmentHomeBinding
import com.vibeworld.app.databinding.ItemHostCardBinding
import com.vibeworld.app.ui.profile.ProfileActivity
import com.vibeworld.app.ui.wallet.WalletActivity
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private var selectedFilter = "ALL"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.tvCoinsBalance.text = "🪙 0 +"
        binding.pillCoins.setOnClickListener {
            startActivity(Intent(requireContext(), WalletActivity::class.java))
        }

        binding.rvHosts.layoutManager = GridLayoutManager(requireContext(), 2)
        setupFilters()
        loadUserBalance()
        refreshHosts()
    }

    override fun onResume() {
        super.onResume()
        loadUserBalance()
    }

    private fun loadUserBalance() {
        val uid = AuthRepository.currentUid ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val user = UserRepository.getUser(uid).getOrNull() ?: return@launch
            _binding?.tvCoinsBalance?.text = "🪙 %,d +".format(user.coinsBalance)
        }
    }

    private fun setupFilters() {
        val filters = listOf(
            "ALL" to "الكل",
            "ONLINE" to "متصل الآن",
            "المغرب" to "🇲🇦 المغرب",
            "الجزائر" to "🇩🇿 الجزائر",
            "مصر" to "🇪🇬 مصر",
            "تونس" to "🇹🇳 تونس"
        )
        binding.chipContainer.removeAllViews()
        filters.forEach { (key, label) ->
            val tv = TextView(requireContext()).apply {
                text = label
                textSize = 13f
                setPadding(36, 16, 36, 16)
                val isSelected = key == selectedFilter
                background = ContextCompat.getDrawable(
                    requireContext(),
                    if (isSelected) R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected
                )
                setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        if (isSelected) android.R.color.white else R.color.vw_text_primary
                    )
                )
                layoutParams = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { marginEnd = 14 }
                setOnClickListener {
                    selectedFilter = key
                    setupFilters()
                    refreshHosts()
                }
            }
            binding.chipContainer.addView(tv)
        }
    }

    private fun refreshHosts() {
        val countryFilter = when (selectedFilter) {
            "ALL", "ONLINE" -> null
            else -> selectedFilter
        }
        viewLifecycleOwner.lifecycleScope.launch {
            var hosts = HostRepository.getApprovedHosts(countryFilter).getOrDefault(emptyList())
            if (selectedFilter == "ONLINE") {
                hosts = hosts.filter { isTrulyOnline(it) }
            }
            val b = _binding ?: return@launch
            b.rvHosts.adapter = HostAdapter(hosts) { host ->
                startActivity(Intent(requireContext(), ProfileActivity::class.java).apply {
                    putExtra("host_id", host.id)
                })
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun isTrulyOnline(h: HostModel): Boolean {
            if (!h.isOnline) return false
            if (h.lastSeen <= 0L) return false
            val diffMin = (System.currentTimeMillis() - h.lastSeen) / 60_000L
            return diffMin <= 5L
        }

        fun formatStatus(h: HostModel): Pair<String, Boolean> {
            if (isTrulyOnline(h)) return "● متصل الآن" to true
            if (h.lastSeen <= 0L) return "غير متصل" to false
            val diffMin = ((System.currentTimeMillis() - h.lastSeen) / 60_000L).coerceAtLeast(1L)
            return when {
                diffMin < 60 -> "منذ $diffMin د" to false
                diffMin < 1440 -> "منذ ${diffMin / 60} س" to false
                else -> "منذ ${diffMin / 1440} ي" to false
            }
        }
    }

    private class HostAdapter(
        private val items: List<HostModel>,
        private val onClick: (HostModel) -> Unit
    ) : RecyclerView.Adapter<HostAdapter.VH>() {

        private val likedIds = mutableSetOf<String>()

        inner class VH(val b: ItemHostCardBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemHostCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val ctx = holder.itemView.context

            val photoCount = buildList {
                if (item.photoUrl.startsWith("http")) add(item.photoUrl)
                addAll(item.photos.filter { it.startsWith("http") && it != item.photoUrl })
            }.size
            holder.b.tvPhotosCount.text = "📷 ${photoCount.coerceAtLeast(0)}"

            if (item.photoUrl.startsWith("http")) {
                holder.b.tvFlagAvatar.visibility = View.GONE
                holder.b.ivHostPhoto.visibility = View.VISIBLE
                holder.b.ivHostPhoto.load(item.photoUrl) {
                    crossfade(true)
                    placeholder(R.drawable.avatar_female)
                    error(R.drawable.avatar_female)
                }
            } else {
                holder.b.ivHostPhoto.visibility = View.GONE
                holder.b.tvFlagAvatar.visibility = View.VISIBLE
                holder.b.tvFlagAvatar.text = item.flag.ifBlank { "🌍" }
            }

            val (statusText, online) = formatStatus(item)
            holder.b.tvStatusBadge.text = statusText
            holder.b.tvStatusBadge.setTextColor(
                if (online) ContextCompat.getColor(ctx, R.color.vw_green_online)
                else Color.parseColor("#64748B")
            )

            val isLiked = likedIds.contains(item.id)
            holder.b.btnLike.text = if (isLiked) "♥" else "♡"
            holder.b.btnLike.setOnClickListener {
                if (likedIds.contains(item.id)) likedIds.remove(item.id) else likedIds.add(item.id)
                holder.b.btnLike.text = if (likedIds.contains(item.id)) "♥" else "♡"
            }

            val verified = if (item.isVerified) " ✓" else ""
            holder.b.tvHostName.text = "${item.name}, ${item.age}$verified"
            holder.b.tvHostMeta.text = "📍 ${item.city.ifBlank { item.country }} • ★ ${item.rating}"
            holder.b.tvHostJob.text = item.job.ifBlank { item.goal }
            holder.b.tvVideoRate.text = "فيديو ${item.videoCoinsPerMin}/د"
            holder.b.tvVoiceRate.text = "صوت ${item.voiceCoinsPerMin}/د"
            holder.itemView.setOnClickListener { onClick(item) }
        }

        override fun getItemCount(): Int = items.size
    }
}
