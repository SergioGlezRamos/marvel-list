package com.marvellist.core.domain.usecase

import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCharactersUseCase @Inject constructor(
    private val characterRepository: CharacterRepository
) {
    operator fun invoke(query: String = ""): Flow<List<CharacterModel>> =
        characterRepository.observeCharacters(query.trim())
}
