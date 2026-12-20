package com.marvellist.core.data.ai

import android.util.Log
import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.TextPart
import com.google.mlkit.genai.prompt.generateContentRequest
import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.search.AiInterpreter
import com.marvellist.core.domain.search.AiStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import javax.inject.Inject

private const val TAG = "GeminiNano"
private const val MAX_OUTPUT_TOKENS = 128

/** Gemini Nano is part of Android on some phones, so the text never leaves the device */
internal class GeminiNanoInterpreter @Inject constructor(
    private val parser: FilterResponseParser
) : AiInterpreter {

    private val model by lazy { Generation.getClient() }

    override suspend fun getStatus(): AiStatus = orDefault(AiStatus.UNAVAILABLE) {
        when (model.checkStatus()) {
            FeatureStatus.AVAILABLE -> AiStatus.READY
            FeatureStatus.DOWNLOADING -> AiStatus.DOWNLOADING
            FeatureStatus.DOWNLOADABLE -> AiStatus.DOWNLOADABLE
            else -> AiStatus.UNAVAILABLE
        }
    }

    override suspend fun download(): Boolean = orDefault(false) {
        val end = model.download().first {
            it is DownloadStatus.DownloadCompleted || it is DownloadStatus.DownloadFailed
        }
        end is DownloadStatus.DownloadCompleted
    }

    override suspend fun interpret(text: String): CharacterFilter? = orDefault(null) {
        val request = generateContentRequest(TextPart("$FILTER_INSTRUCTIONS\n\n${searchPrompt(text)}")) {
            // Always the most likely answer, so the same search gives the same result
            temperature = 0f
            topK = 1
            maxOutputTokens = MAX_OUTPUT_TOKENS
        }
        model.generateContent(request).candidates.firstOrNull()?.text?.let(parser::parse)
    }

    // The library can fail in many ways that depend on the phone, and there is always another way to search
    @Suppress("TooGenericExceptionCaught")
    private suspend fun <T> orDefault(default: T, block: suspend () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "Gemini Nano is not working on this phone", e)
        default
    }
}
