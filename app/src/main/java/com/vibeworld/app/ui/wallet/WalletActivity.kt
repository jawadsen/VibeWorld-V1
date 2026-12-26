package com.vibeworld.app.ui.wallet

import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.vibeworld.app.R
import com.vibeworld.app.data.repository.DemoRepository
import com.vibeworld.app.databinding.ActivityWalletBinding

class WalletActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWalletBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWalletBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvWalletCoins.text = "%,d Coins".format(DemoRepository.memberCoins)

        DemoRepository.coinPacks.forEach { pack ->
            val tv = TextView(this).apply {
                val bonus = if (pack.bonusLabel.isNotEmpty()) " (${pack.bonusLabel})" else ""
                text = "🪙 ${pack.coins} Coins$bonus — ${pack.priceUsd}"
                textSize = 16f
                background = ContextCompat.getDrawable(context, R.drawable.bg_card_rounded)
                setPadding(36, 28, 36, 28)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 16 }
                setOnClickListener {
                    Toast.makeText(context, "Google Play Billing: ${pack.priceUsd}", Toast.LENGTH_SHORT).show()
                }
            }
            binding.packsContainer.addView(tv)
        }

        DemoRepository.ledger.forEach { entry ->
            val tv = TextView(this).apply {
                text = "${entry.title}  •  ${entry.date}  •  ${entry.amountText}"
                textSize = 14f
                setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (entry.isPositive) R.color.vw_green_online else R.color.vw_coral
                    )
                )
                background = ContextCompat.getDrawable(context, R.drawable.bg_card_rounded)
                setPadding(32, 24, 32, 24)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 12 }
            }
            binding.ledgerContainer.addView(tv)
        }
    }
}
