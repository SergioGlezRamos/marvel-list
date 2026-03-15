package com.marvellist.data.di

import com.marvellist.data.manager.ContextNetworkManager
import com.marvellist.data.net.ApiErrorHandler
import com.marvellist.data.net.SuperheroApi
import com.marvellist.data.net.SuperheroApiFactory
import com.marvellist.domain.exception.ErrorHandler
import com.marvellist.domain.manager.NetworkManager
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
