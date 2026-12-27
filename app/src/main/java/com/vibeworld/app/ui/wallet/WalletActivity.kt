package com.vibeworld.app.ui.wallet

import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.firebase.firestore.FirebaseFirestore
import com.vibeworld.app.R
import com.vibeworld.app.data.repository.AuthRepository
import com.vibeworld.app.data.repository.UserRepository
import com.vibeworld.app.databinding.ActivityWalletBinding
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class WalletActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWalletBinding
    private val db by lazy { FirebaseFirestore.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWalletBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvWalletCoins.text = "0 Coins"
        loadRealBalance()
        loadCoinPackages()
    }

    private fun loadRealBalance() {
        val uid = AuthRepository.currentUid ?: return
        lifecycleScope.launch {
            val user = UserRepository.getUser(uid).getOrNull() ?: return@launch
            binding.tvWalletCoins.text = "%,d Coins".format(user.coinsBalance)
        }
    }

    private fun loadCoinPackages() {
        lifecycleScope.launch {
            try {
                val snapshot = db.collection("coin_packages").get().await()
                binding.packsContainer.removeAllViews()

                if (snapshot.isEmpty) {
                    val emptyTv = TextView(this@WalletActivity).apply {
                        text = "لا توجد باقات حالياً"
                        textSize = 15f
                        setPadding(36, 28, 36, 28)
                    }
                    binding.packsContainer.addView(emptyTv)
                    return@launch
                }

                val packs = snapshot.documents
                    .mapNotNull { doc ->
                        val coins = doc.getLong("coins") ?: 0L
                        val priceMad = doc.getDouble("priceMad") ?: 0.0
                        val discount = doc.getString("discount").orEmpty()
                        if (coins <= 0L) null else Triple(coins, priceMad, discount)
                    }
                    .sortedBy { it.first }

                packs.forEach { (coins, priceMad, discount) ->
                    val tv = TextView(this@WalletActivity).apply {
                        val bonus = if (discount.isNotBlank()) " ($discount)" else ""
                        text = "🪙 %,d Coins%s — %.2f MAD".format(coins, bonus, priceMad)
                        textSize = 16f
                        background = ContextCompat.getDrawable(context, R.drawable.bg_card_rounded)
                        setPadding(36, 28, 36, 28)
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = 16 }
                        setOnClickListener {
                            Toast.makeText(
                                context,
                                "قريباً: دفع %.2f MAD مقابل %,d Coins".format(priceMad, coins),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    binding.packsContainer.addView(tv)
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@WalletActivity,
                    "خطأ في جلب الباقات: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
