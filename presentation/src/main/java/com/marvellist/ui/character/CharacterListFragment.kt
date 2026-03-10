package com.marvellist.ui.character

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.marvellist.R
import com.marvellist.databinding.FragmentCharacterListBinding
import com.marvellist.ui.character.adapter.CharacterListAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CharacterListFragment : Fragment() {

    private var _binding: FragmentCharacterListBinding? = null
    private val binding get() = checkNotNull(_binding)

    private val viewModel: CharacterViewModel by viewModels()

    private val characterListAdapter = CharacterListAdapter { character ->
        val action = CharacterListFragmentDirections.actionNavCharacterListToNavCharDetail(character.id)
        findNavController().navigate(action)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCharacterListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvCharacters.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCharacters.adapter = characterListAdapter
        setupObservers()
        viewModel.loadCharacterList()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupObservers() {
        viewModel.characterList.observe(viewLifecycleOwner) {
            characterListAdapter.submitList(it)
        }

        viewModel.loadingState.observe(viewLifecycleOwner) {
            binding.clProgressBarContainer.isVisible = it
        }
    }
}
