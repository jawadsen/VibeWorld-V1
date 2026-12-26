package com.vibeworld.app.ui.main

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.vibeworld.app.R

class SimpleTextFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val textArg = arguments?.getString("text") ?: ""
        return TextView(requireContext()).apply {
            text = textArg
            gravity = Gravity.CENTER
            textSize = 16f
            setPadding(48, 48, 48, 48)
            setTextColor(ContextCompat.getColor(requireContext(), R.color.vw_text_secondary))
        }
    }

    companion object {
        fun newInstance(text: String) = SimpleTextFragment().apply {
            arguments = Bundle().apply { putString("text", text) }
        }
    }
}
