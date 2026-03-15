package com.marvellist.ui.characterdetail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.marvellist.R
import com.marvellist.databinding.FragmentCharacterDetailBinding
import com.marvellist.databinding.ItemPowerStatBinding
import com.marvellist.domain.model.BiographyModel
import com.marvellist.domain.model.CharacterModel
import com.marvellist.domain.model.PowerStatsModel
import com.marvellist.ui.common.UiState
import com.marvellist.ui.common.collectWhenStarted
import com.squareup.picasso.Callback
import com.squareup.picasso.Picasso
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CharacterDetailFragment : Fragment() {

    private var _binding: FragmentCharacterDetailBinding? = null
    private val binding get() = checkNotNull(_binding)

    private val viewModel: CharacterDetailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCharacterDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewError.btnRetry.setOnClickListener { viewModel.loadCharacter() }
        collectWhenStarted(viewModel.uiState, ::render)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun render(state: UiState<CharacterModel>) {
        binding.clProgressBarContainer.isVisible = state is UiState.Loading
        binding.viewError.root.isVisible = state is UiState.Error
        binding.svContent.isVisible = state is UiState.Success

        when (state) {
            is UiState.Loading -> Unit
            is UiState.Success -> setupView(state.data)
            is UiState.Error -> binding.viewError.tvErrorMessage.setText(state.message)
        }
    }

    private fun setupView(character: CharacterModel) {
        binding.tvName.text = character.name
        setupImage(character.imageUrl)
        setupPowerStats(character.powerStats)
        setupBiography(character.biography)

        binding.tvAffiliationsTitle.isVisible = character.affiliations != null
        binding.tvAffiliationsText.isVisible = character.affiliations != null
        binding.tvAffiliationsText.text = character.affiliations
    }

    private fun setupImage(imageUrl: String?) {
        val progressBar = binding.progressBarCharacterImage
        Picasso.get()
            .load(imageUrl)
            .error(R.drawable.ic_placeholder)
            .into(binding.ivDetailHeader, object : Callback {
                override fun onSuccess() {
                    progressBar.isVisible = false
                }

                override fun onError(e: Exception?) {
                    progressBar.isVisible = false
                }
            })
    }

    private fun setupPowerStats(powerStats: PowerStatsModel) {
        binding.statIntelligence.render(R.string.character_detail_intelligence, powerStats.intelligence)
        binding.statStrength.render(R.string.character_detail_strength, powerStats.strength)
        binding.statSpeed.render(R.string.character_detail_speed, powerStats.speed)
        binding.statDurability.render(R.string.character_detail_durability, powerStats.durability)
        binding.statPower.render(R.string.character_detail_power, powerStats.power)
        binding.statCombat.render(R.string.character_detail_combat, powerStats.combat)
    }

    private fun ItemPowerStatBinding.render(@StringRes name: Int, value: Int) {
        tvStatName.setText(name)
        tvStatValue.text = value.toString()
        progressBarStat.progress = value
    }

    private fun setupBiography(biography: BiographyModel) {
        val lines = listOfNotNull(
            biography.fullName?.let { getString(R.string.character_detail_full_name, it) },
            biography.aliases.takeIf { it.isNotEmpty() }
                ?.let { getString(R.string.character_detail_aliases, it.joinToString()) },
            biography.placeOfBirth?.let { getString(R.string.character_detail_place_of_birth, it) },
            biography.firstAppearance?.let { getString(R.string.character_detail_first_appearance, it) },
            biography.alignment?.let { getString(R.string.character_detail_alignment, it) }
        )
        binding.tvBiographyTitle.isVisible = lines.isNotEmpty()
        binding.tvBiographyText.isVisible = lines.isNotEmpty()
        binding.tvBiographyText.text = lines.joinToString("\n")
    }
}
