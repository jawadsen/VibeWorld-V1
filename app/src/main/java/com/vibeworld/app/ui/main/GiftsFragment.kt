package com.vibeworld.app.ui.main

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import coil.load
import com.google.firebase.firestore.FirebaseFirestore
import com.vibeworld.app.R
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class GiftsFragment : Fragment() {
    private val db by lazy { FirebaseFirestore.getInstance() }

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

        val listContainer = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
        }
        box.addView(listContainer)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val snapshot = db.collection("gifts").get().await()
                if (snapshot.isEmpty) {
                    listContainer.addView(TextView(ctx).apply {
                        text = "لا توجد هدايا مضافة حالياً"
                        textSize = 15f
                        setTextColor(ContextCompat.getColor(ctx, R.color.vw_text_secondary))
                        setPadding(0, 16, 0, 0)
                    })
                    return@launch
                }

                val gifts = snapshot.documents
                    .mapNotNull { doc ->
                        val name = doc.getString("name").orEmpty()
                        val coins = doc.getLong("coins") ?: 0L
                        val imageUrl = doc.getString("imageUrl").orEmpty()
                        if (name.isBlank()) null else Triple(name, coins, imageUrl)
                    }
                    .sortedBy { it.second }

                gifts.forEach { (name, coins, imageUrl) ->
                    val row = LinearLayout(ctx).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_rounded)
                        setPadding(28, 22, 28, 22)
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = 16 }
                        setOnClickListener {
                            Toast.makeText(ctx, "$name — $coins Coins", Toast.LENGTH_SHORT).show()
                        }
                    }

                    val iconSize = (52 * resources.displayMetrics.density).toInt()
                    val iv = ImageView(ctx).apply {
                        layoutParams = LinearLayout.LayoutParams(iconSize, iconSize).apply { marginEnd = 24 }
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        if (imageUrl.startsWith("http")) {
                            load(imageUrl) { crossfade(true) }
                        } else {
                            setImageResource(R.drawable.logo_vibeworld)
                        }
                    }
                    row.addView(iv)

                    val tv = TextView(ctx).apply {
                        text = "$name\n🪙 %,d Coins".format(coins)
                        textSize = 16f
                        setTextColor(ContextCompat.getColor(ctx, R.color.vw_text_primary))
                    }
                    row.addView(tv)

                    listContainer.addView(row)
                }
            } catch (e: Exception) {
                Toast.makeText(ctx, "خطأ في جلب الهدايا: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }

        scroll.addView(box)
        return scroll
    }
}
