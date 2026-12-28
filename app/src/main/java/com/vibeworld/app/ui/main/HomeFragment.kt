package com.vibeworld.app.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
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
    private var profileReminderShown = false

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
        loadUserDataAndReminder()
        refreshHosts()
    }

    override fun onResume() {
        super.onResume()
        loadUserDataAndReminder()
    }

    private fun loadUserDataAndReminder() {
        val uid = AuthRepository.currentUid ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val user = UserRepository.getUser(uid).getOrNull() ?: return@launch
            _binding?.tvCoinsBalance?.text = "🪙 %,d +".format(user.coinsBalance)

            if (!user.profileCompleted && !profileReminderShown && isAdded) {
                profileReminderShown = true
                AlertDialog.Builder(requireContext())
                    .setTitle("أكمل ملفك الشخصي")
                    .setMessage("ملفك الشخصي لا يزال غير مكتمل. يرجى إضافة باقي معلوماتك الأساسية (البلد، النبذة، والمهنة) لزيادة فرص التفاعل.")
                    .setPositiveButton("لاحقاً", null)
                    .setNeutralButton("حسناً", null)
                    .show()
            }
        }
    }

    private fun setupFilters() {
        val filters = listOf(
            "ALL" to getString(R.string.filter_all),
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
                val params = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { marginEnd = 16 }
                layoutParams = params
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
        val countryFilter = if (selectedFilter == "ALL") null else selectedFilter
        viewLifecycleOwner.lifecycleScope.launch {
            val hosts = HostRepository.getApprovedHosts(countryFilter).getOrDefault(emptyList())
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

    private class HostAdapter(
        private val items: List<HostModel>,
        private val onClick: (HostModel) -> Unit
    ) : RecyclerView.Adapter<HostAdapter.VH>() {

        inner class VH(val b: ItemHostCardBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemHostCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val ctx = holder.itemView.context

            if (item.photoUrl.isNotBlank() && item.photoUrl.startsWith("http")) {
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

            if (item.isOnline) {
                holder.b.tvStatusBadge.text = "● متصل الآن"
                holder.b.tvStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.vw_green_online))
            } else {
                holder.b.tvStatusBadge.text = "○ غير متصل"
                holder.b.tvStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.vw_text_secondary))
            }

            if (item.goal.isNotBlank()) {
                holder.b.tvGoalBadge.visibility = View.VISIBLE
                holder.b.tvGoalBadge.text = item.goal
            } else {
                holder.b.tvGoalBadge.visibility = View.GONE
            }

            val verified = if (item.isVerified) " ✓" else ""
            holder.b.tvHostName.text = "${item.name}, ${item.age}$verified"
            holder.b.tvHostMeta.text = "${item.flag} ${item.country} • ★ ${item.rating}"
            holder.b.tvVideoRate.text = ctx.getString(R.string.video_rate, item.videoCoinsPerMin)
            holder.b.tvVoiceRate.text = ctx.getString(R.string.voice_rate, item.voiceCoinsPerMin)
            holder.itemView.setOnClickListener { onClick(item) }
        }

        override fun getItemCount(): Int = items.size
    }
}
