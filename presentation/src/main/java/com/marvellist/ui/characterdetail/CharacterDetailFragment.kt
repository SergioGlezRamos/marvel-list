package com.marvellist.ui.characterdetail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.navArgs
import com.marvellist.R
import com.marvellist.base.BaseFragment
import com.marvellist.databinding.FragmentCharacterDetailBinding
import com.marvellist.databinding.ItemPowerStatBinding
import com.marvellist.domain.model.BiographyModel
import com.marvellist.domain.model.CharacterModel
import com.marvellist.domain.model.PowerStatsModel
import com.squareup.picasso.Callback
import com.squareup.picasso.Picasso
import org.kodein.di.generic.instance

class CharacterDetailFragment : BaseFragment<FragmentCharacterDetailBinding, CharacterDetailViewModel>() {

    override fun layoutId(): Int = R.layout.fragment_character_detail

    override fun getViewModelClass(): Class<CharacterDetailViewModel> = CharacterDetailViewModel::class.java

    private val viewModelFactory: ViewModelProvider.Factory by instance()
    private val args: CharacterDetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(this, viewModelFactory).get(getViewModelClass())
        binding = FragmentCharacterDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupObservers()
        viewModel.loadCharacter(args.characterId)
    }

    private fun setupObservers() {
        viewModel.character.observe(viewLifecycleOwner) {
            setupView(it)
        }

        viewModel.loadingState.observe(viewLifecycleOwner) {
            binding.clProgressBarContainer.isVisible = it
        }
    }

    private fun setupView(character: CharacterModel) {
        binding.svContent.isVisible = true
        binding.tvName.text = character.name
        setupImage(character.imageUrl)
        setupPowerStats(character.powerStats)
        setupBiography(character.biography)

        binding.tvAffiliationsTitle.isVisible = character.affiliations != null
        binding.tvAffiliationsText.isVisible = character.affiliations != null
        binding.tvAffiliationsText.text = character.affiliations
    }

    private fun setupImage(imageUrl: String?) {
        Picasso.get()
            .load(imageUrl)
            .error(R.drawable.ic_placeholder)
            .into(binding.ivDetailHeader, object : Callback {
                override fun onSuccess() {
                    binding.progressBarCharacterImage.isVisible = false
                }

                override fun onError(e: Exception?) {
                    binding.progressBarCharacterImage.isVisible = false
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
