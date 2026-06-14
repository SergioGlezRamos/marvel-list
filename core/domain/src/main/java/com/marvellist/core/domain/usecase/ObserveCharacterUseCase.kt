package com.marvellist.core.domain.usecase

import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCharacterUseCase @Inject constructor(
    private val characterRepository: CharacterRepository
) {
    operator fun invoke(id: Int): Flow<CharacterModel?> = characterRepository.observeCharacter(id)
}
