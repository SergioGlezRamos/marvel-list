package com.marvellist.core.data.di

import com.marvellist.core.data.manager.ContextNetworkManager
import com.marvellist.core.data.net.ApiErrorHandler
import com.marvellist.core.data.net.SuperheroApi
import com.marvellist.core.data.net.SuperheroApiFactory
import com.marvellist.core.domain.exception.ErrorHandler
import com.marvellist.core.domain.manager.NetworkManager
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {

    @Binds
    abstract fun bindNetworkManager(networkManager: ContextNetworkManager): NetworkManager

    @Binds
    abstract fun bindErrorHandler(errorHandler: ApiErrorHandler): ErrorHandler

    companion object {

        @Provides
        @Singleton
        fun provideSuperheroApi(factory: SuperheroApiFactory): SuperheroApi = factory.create()
    }
}
