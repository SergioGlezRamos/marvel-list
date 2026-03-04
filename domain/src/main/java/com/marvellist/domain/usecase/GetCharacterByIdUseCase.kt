package com.marvellist.domain.usecase

import com.marvellist.domain.model.CharacterModel
import com.marvellist.domain.repository.CharacterRepository

class GetCharacterByIdUseCase(
    private val characterRepository: CharacterRepository
) : BaseUseCase<Int, CharacterModel>() {

    override suspend fun useCaseFunction(input: Int): CharacterModel {
        return characterRepository.getCharacterById(input)
    }
}
