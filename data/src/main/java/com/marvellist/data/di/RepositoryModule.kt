package com.marvellist.data.di

import com.marvellist.data.repository.OfflineFirstCharacterRepository
import com.marvellist.domain.repository.CharacterRepository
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
