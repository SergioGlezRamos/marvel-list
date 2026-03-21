package com.marvellist.domain.usecase

import com.marvellist.domain.model.CharacterModel
import com.marvellist.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCharactersUseCase @Inject constructor(
    private val characterRepository: CharacterRepository
) {
    operator fun invoke(query: String = ""): Flow<List<CharacterModel>> =
        characterRepository.observeCharacters(query.trim())
}
