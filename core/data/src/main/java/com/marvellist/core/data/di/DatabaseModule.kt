package com.marvellist.core.data.di

import android.content.Context
import androidx.room.Room
import com.marvellist.core.data.local.CharacterDao
import com.marvellist.core.data.local.MarvelDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private const val DATABASE_NAME = "marvel.db"

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MarvelDatabase =
        Room.databaseBuilder(context, MarvelDatabase::class.java, DATABASE_NAME).build()

    @Provides
    fun provideCharacterDao(database: MarvelDatabase): CharacterDao = database.characterDao()
}
