package com.marvellist.core.domain.usecase

import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ObserveCharactersUseCase @Inject constructor(
    private val characterRepository: CharacterRepository
) {
    operator fun invoke(filter: CharacterFilter = CharacterFilter.EMPTY): Flow<List<CharacterModel>> =
        characterRepository.observeCharacters(filter.name.trim())
            .map { characters -> filter.sort(characters.filter(filter::matches)) }
}
