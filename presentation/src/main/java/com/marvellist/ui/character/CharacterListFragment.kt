package com.marvellist.ui.character

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.marvellist.R
import com.marvellist.base.BaseFragment
import com.marvellist.databinding.FragmentCharacterListBinding
import com.marvellist.ui.character.adapter.CharacterListAdapter
import org.kodein.di.generic.instance

class CharacterListFragment : BaseFragment<FragmentCharacterListBinding, CharacterViewModel>() {

    override fun layoutId(): Int = R.layout.fragment_character_list

    override fun getViewModelClass(): Class<CharacterViewModel> = CharacterViewModel::class.java

    private val viewModelFactory: ViewModelProvider.Factory by instance()

    private val characterListAdapter = CharacterListAdapter { character ->
        val action = CharacterListFragmentDirections.actionNavCharacterListToNavCharDetail(character.id)
        findNavController().navigate(action)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(this, viewModelFactory).get(getViewModelClass())
        binding = FragmentCharacterListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvCharacters.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCharacters.adapter = characterListAdapter
        setupObservers()
        viewModel.loadCharacterList()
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
