package com.asemlab.quakes.ui.update

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.asemlab.quakes.databinding.FragmentForceUpdateBinding
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.net.toUri

@AndroidEntryPoint
class ForceUpdateFragment : Fragment() {

    private lateinit var binding: FragmentForceUpdateBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentForceUpdateBinding.inflate(inflater, container, false)

        val updateIntent = Intent(
            Intent.ACTION_VIEW,
            "https://play.google.com/store/apps/details?id=${requireContext().packageName}".toUri()
        )

        with(binding) {
            updateButton.setOnClickListener {
                startActivity(updateIntent)
            }
        }

        return binding.root
    }

}