package com.marvellist.core.data.di

import com.marvellist.core.data.ai.GeminiNanoInterpreter
import com.marvellist.core.domain.search.AiInterpreter
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class AiModule {

    @Binds
    @Singleton
    abstract fun bindAiInterpreter(interpreter: GeminiNanoInterpreter): AiInterpreter
}
