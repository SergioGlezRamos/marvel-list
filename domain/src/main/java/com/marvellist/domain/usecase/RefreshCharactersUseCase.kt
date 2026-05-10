package com.marvellist.domain.usecase

import com.marvellist.domain.repository.CharacterRepository
import javax.inject.Inject

class RefreshCharactersUseCase @Inject constructor(
    private val characterRepository: CharacterRepository
) {
    suspend operator fun invoke() = characterRepository.refreshCharacters()
}
