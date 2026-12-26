package com.vibeworld.app.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.vibeworld.app.R
import com.vibeworld.app.data.model.HostProfile
import com.vibeworld.app.data.repository.DemoRepository
import com.vibeworld.app.databinding.FragmentHomeBinding
import com.vibeworld.app.databinding.ItemHostCardBinding
import com.vibeworld.app.ui.profile.ProfileActivity
import com.vibeworld.app.ui.wallet.WalletActivity

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private var selectedFilter = "ALL"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.tvCoinsBalance.text = "🪙 %,d".format(DemoRepository.memberCoins)
        binding.pillCoins.setOnClickListener {
            startActivity(Intent(requireContext(), WalletActivity::class.java))
        }

        binding.rvHosts.layoutManager = GridLayoutManager(requireContext(), 2)
        setupFilters()
        refreshHosts()
    }

    override fun onResume() {
        super.onResume()
        _binding?.tvCoinsBalance?.text = "🪙 %,d".format(DemoRepository.memberCoins)
    }

    private fun setupFilters() {
        val filters = listOf(
            "ALL" to getString(R.string.filter_all),
            "MARRIAGE" to getString(R.string.filter_marriage),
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
        val list = when (selectedFilter) {
            "ALL" -> DemoRepository.hosts
            "MARRIAGE" -> DemoRepository.hosts.filter { it.marriageIntent }
            else -> DemoRepository.hosts.filter { it.country == selectedFilter }
        }
        binding.rvHosts.adapter = HostAdapter(list) { host ->
            startActivity(Intent(requireContext(), ProfileActivity::class.java).apply {
                putExtra("host_id", host.id)
            })
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private class HostAdapter(
        private val items: List<HostProfile>,
        private val onClick: (HostProfile) -> Unit
    ) : RecyclerView.Adapter<HostAdapter.VH>() {

        inner class VH(val b: ItemHostCardBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemHostCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val ctx = holder.itemView.context
            holder.b.tvFlagAvatar.text = item.flag
            holder.b.tvHostName.text = "${item.name}, ${item.age}"
            holder.b.tvHostMeta.text = "${item.country} • ★ ${item.rating}"
            holder.b.tvVideoRate.text = ctx.getString(R.string.video_rate, item.videoCoinsPerMin)
            holder.b.tvVoiceRate.text = ctx.getString(R.string.voice_rate, item.voiceCoinsPerMin)
            holder.itemView.setOnClickListener { onClick(item) }
        }

        override fun getItemCount(): Int = items.size
    }
}
