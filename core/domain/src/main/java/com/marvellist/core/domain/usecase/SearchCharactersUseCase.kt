package com.marvellist.core.domain.usecase

import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.model.SearchResult
import com.marvellist.core.domain.search.Interpretation
import com.marvellist.core.domain.search.InterpreterSource
import com.marvellist.core.domain.search.KeywordInterpreter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Search while typing. Names always go first and the text is only read as a phrase when nobody is called like
 * that. It only uses the keywords because they are immediate.
 */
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
                invoke(Interpretation(filter, InterpreterSource.KEYWORDS))
            }
        }
    }

    /** For a phrase that has already been read */
    operator fun invoke(interpretation: Interpretation): Flow<SearchResult> =
        observeCharacters(interpretation.filter).map { SearchResult(it, interpretation) }
}
