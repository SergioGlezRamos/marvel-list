package com.marvellist.core.domain.usecase

import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.model.SearchResult
import com.marvellist.core.domain.search.KeywordInterpreter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Names always go first. The text is only read as a phrase when nobody is called like that */
class SearchCharactersUseCase @Inject constructor(
    private val observeCharacters: ObserveCharactersUseCase,
    private val keywordInterpreter: KeywordInterpreter
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(query: String): Flow<SearchResult> {
        val filter = keywordInterpreter.interpret(query)
        return observeCharacters(CharacterFilter(name = query)).flatMapLatest { characters ->
            if (characters.isNotEmpty() || filter == null) {
                flowOf(SearchResult(characters))
            } else {
                invoke(filter)
            }
        }
    }

    /** For a filter that is already known, like one the user has edited */
    operator fun invoke(filter: CharacterFilter): Flow<SearchResult> =
        observeCharacters(filter).map { SearchResult(it, filter) }
}
