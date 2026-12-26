package com.vibeworld.app.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.vibeworld.app.R
import com.vibeworld.app.data.repository.DemoRepository

class GiftsFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val ctx = requireContext()
        val scroll = ScrollView(ctx).apply { setBackgroundColor(ContextCompat.getColor(ctx, R.color.vw_bg)) }
        val box = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
        }
        box.addView(TextView(ctx).apply {
            text = getString(R.string.nav_gifts)
            textSize = 22f
            setTextColor(ContextCompat.getColor(ctx, R.color.vw_text_primary))
            setPadding(0, 0, 0, 24)
        })
        DemoRepository.gifts.forEach { gift ->
            val row = TextView(ctx).apply {
                text = "${gift.emoji}  ${gift.name}  —  ${gift.coins} Coins"
                textSize = 16f
                background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_rounded)
                setPadding(36, 28, 36, 28)
                val lp = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 20 }
                layoutParams = lp
                setOnClickListener {
                    Toast.makeText(ctx, "${gift.emoji} ${gift.name} (${gift.coins} Coins)", Toast.LENGTH_SHORT).show()
                }
            }
            box.addView(row)
        }
        scroll.addView(box)
        return scroll
    }
}
