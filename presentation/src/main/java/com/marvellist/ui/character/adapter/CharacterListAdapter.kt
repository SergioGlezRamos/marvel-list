package com.marvellist.ui.character.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.marvellist.databinding.ItemCharacterBinding
import com.marvellist.domain.model.CharacterModel

class CharacterListAdapter(
    private val onCharacterClick: (CharacterModel) -> Unit
) : ListAdapter<CharacterModel, CharacterListViewHolder>(CharacterDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CharacterListViewHolder {
        val binding = ItemCharacterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CharacterListViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CharacterListViewHolder, position: Int) {
        holder.render(getItem(position), onCharacterClick)
    }
}

class CharacterListViewHolder(
    private val binding: ItemCharacterBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun render(item: CharacterModel, onCharacterClick: (CharacterModel) -> Unit) {
        binding.button.text = item.name
        binding.button.setOnClickListener { onCharacterClick(item) }
    }
}

private object CharacterDiffCallback : DiffUtil.ItemCallback<CharacterModel>() {

    override fun areItemsTheSame(oldItem: CharacterModel, newItem: CharacterModel): Boolean =
        oldItem.id == newItem.id

    override fun areContentsTheSame(oldItem: CharacterModel, newItem: CharacterModel): Boolean =
        oldItem == newItem
}
