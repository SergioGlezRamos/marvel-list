package com.marvellist.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.marvellist.core.data.local.model.CharacterEntity

@Database(entities = [CharacterEntity::class], version = 1)
@TypeConverters(StringListConverter::class)
abstract class MarvelDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
}
