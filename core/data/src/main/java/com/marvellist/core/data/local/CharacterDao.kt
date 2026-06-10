package com.marvellist.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.marvellist.core.data.local.model.CharacterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterDao {

    // instr is used instead of LIKE so % and _ are treated as plain text
    @Query("SELECT * FROM characters WHERE instr(lower(name), lower(:query)) > 0 ORDER BY name")
    fun observeCharacters(query: String): Flow<List<CharacterEntity>>

    @Query("SELECT * FROM characters WHERE id = :id")
    fun observeCharacter(id: Int): Flow<CharacterEntity?>

    @Insert
    suspend fun insertAll(characters: List<CharacterEntity>)

    @Query("DELETE FROM characters")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(characters: List<CharacterEntity>) {
        deleteAll()
        insertAll(characters)
    }
}
