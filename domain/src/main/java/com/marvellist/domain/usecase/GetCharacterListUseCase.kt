package com.marvellist.domain.usecase

import com.marvellist.domain.model.CharacterModel
import com.marvellist.domain.repository.CharacterRepository

class GetCharacterListUseCase(
    private val characterRepository: CharacterRepository
) : BaseUseCase<Unit, List<CharacterModel>>() {

    override suspend fun useCaseFunction(input: Unit): List<CharacterModel> {
        return characterRepository.getCharacterList()
    }
}
