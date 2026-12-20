package com.marvellist.core.data.ai

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.search.AiStatus
import com.marvellist.core.domain.search.KeywordInterpreter
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

private const val TAG = "SearchPhrases"
private const val MIN_KEYWORD_HITS = 6
private const val MIN_AI_HITS = 8

/** Counts how many of the ten phrases are understood in each language. The details are in the logcat */
@RunWith(AndroidJUnit4::class)
class SearchPhrasesTest {

    @Test
    fun keywords() = runBlocking {
        val interpreter = KeywordInterpreter()

        assertHits("Keywords", MIN_KEYWORD_HITS) { interpreter.interpret(it) }
    }

    /** Only runs on the phones that have Gemini Nano */
    @Test
    fun geminiNano() = runBlocking {
        val interpreter = GeminiNanoInterpreter(FilterResponseParser())
        assumeTrue(interpreter.getStatus() == AiStatus.READY)

        assertHits("Gemini Nano", MIN_AI_HITS) { interpreter.interpret(it) }
    }

    private suspend fun assertHits(name: String, minimum: Int, interpret: suspend (String) -> CharacterFilter?) {
        val languages = mapOf(
            "English" to SearchPhrase::english,
            "Spanish" to SearchPhrase::spanish,
            "French" to SearchPhrase::french
        )
        languages.forEach { (language, text) ->
            val missed = SearchPhrases.filter { interpret(text(it)) != it.expected }
            val hits = SearchPhrases.size - missed.size
            Log.i(TAG, "$name, $language: $hits/${SearchPhrases.size}. Missed: ${missed.map(text)}")
            assertTrue("$name only understood $hits phrases in $language", hits >= minimum)
        }
    }
}
