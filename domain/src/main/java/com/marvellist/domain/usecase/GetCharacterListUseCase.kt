package com.marvellist.domain.usecase

import com.marvellist.domain.model.CharacterModel
import com.marvellist.domain.repository.CharacterRepository
import javax.inject.Inject

class GetCharacterListUseCase @Inject constructor(
    private val characterRepository: CharacterRepository
) : BaseUseCase<Unit, List<CharacterModel>>() {

    override suspend fun useCaseFunction(input: Unit): List<CharacterModel> {
        return characterRepository.getCharacterList()
    }
}
