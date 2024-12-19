package com.community.helmef.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.community.helmef.IAActivity
import com.community.helmef.MapsActivity
import com.community.helmef.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null

    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root

        //navigation vers l'activite de l'IA
        binding.sectionIA.setOnClickListener {
            Intent(requireContext(), IAActivity::class.java).also {
                startActivity(it)
            }
        }

        // Lorsqu'on click sur la barre de recherche
        binding.layout2.setOnClickListener {
            binding.layoutPresentation.visibility = View.GONE
        }

        //supprimer le texte de recherche lorsqu'on clique sur la croix
        binding.boutonDeleteSearch.setOnClickListener {
            binding.searchBarHome.text.clear()
        }

        binding.idMaps.setOnClickListener{
            val intent = Intent(requireContext(), MapsActivity::class.java)
            startActivity(intent)
        }

        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}