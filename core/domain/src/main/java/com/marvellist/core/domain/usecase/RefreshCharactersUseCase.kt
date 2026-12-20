package com.marvellist.core.domain.usecase

import com.marvellist.core.domain.repository.CharacterRepository
import javax.inject.Inject

class RefreshCharactersUseCase @Inject constructor(
    private val characterRepository: CharacterRepository
) {
    suspend operator fun invoke() = characterRepository.refreshCharacters()
}
