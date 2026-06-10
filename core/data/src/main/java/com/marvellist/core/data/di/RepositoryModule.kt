package com.marvellist.core.data.di

import com.marvellist.core.data.repository.OfflineFirstCharacterRepository
import com.marvellist.core.domain.repository.CharacterRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCharacterRepository(repository: OfflineFirstCharacterRepository): CharacterRepository
}
