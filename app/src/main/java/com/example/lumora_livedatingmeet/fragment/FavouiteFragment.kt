package com.example.lumora_livedatingmeet.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.lumora_livedatingmeet.R
import com.example.lumora_livedatingmeet.databinding.FragmentFavouiteBinding


class FavouiteFragment : Fragment() {

    private var _binding: FragmentFavouiteBinding? = null
    private val binding get() = _binding!!


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
     _binding = FragmentFavouiteBinding.inflate(inflater,container,false)
     return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


}