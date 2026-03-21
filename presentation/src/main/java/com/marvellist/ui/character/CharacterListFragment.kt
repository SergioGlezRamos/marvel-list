package com.marvellist.ui.character

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.core.view.MenuProvider
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.marvellist.R
import com.marvellist.databinding.FragmentCharacterListBinding
import com.marvellist.domain.model.CharacterModel
import com.marvellist.ui.character.adapter.CharacterListAdapter
import com.marvellist.ui.common.UiState
import com.marvellist.ui.common.collectWhenStarted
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
        binding.viewError.btnRetry.setOnClickListener { viewModel.refresh() }
        setupSearch()
        collectWhenStarted(viewModel.uiState, ::render)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupSearch() {
        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.character_list, menu)
                val searchItem = menu.findItem(R.id.action_search)
                val searchView = searchItem.actionView as SearchView
                searchView.queryHint = getString(R.string.character_list_search)

                val query = viewModel.query.value
                if (query.isNotEmpty()) {
                    searchItem.expandActionView()
                    searchView.setQuery(query, false)
                }
                searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                    override fun onQueryTextSubmit(query: String): Boolean {
                        searchView.clearFocus()
                        return true
                    }

                    override fun onQueryTextChange(newText: String): Boolean {
                        // The view is also cleared when leaving the screen
                        if (isResumed) viewModel.onQueryChange(newText)
                        return true
                    }
                })
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean = false
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    private fun render(state: UiState<List<CharacterModel>>) {
        binding.clProgressBarContainer.isVisible = state is UiState.Loading
        binding.viewError.root.isVisible = state is UiState.Error
        binding.tvNoResults.isVisible = state is UiState.Success && state.data.isEmpty()

        when (state) {
            is UiState.Loading -> Unit
            is UiState.Success -> characterListAdapter.submitList(state.data)
            is UiState.Error -> binding.viewError.tvErrorMessage.setText(state.message)
        }
    }
}
