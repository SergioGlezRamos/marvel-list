package com.marvellist.data.net

import com.marvellist.data.net.model.CharacterApiModel
import retrofit2.http.GET
import retrofit2.http.Path

interface SuperheroApi {

    @GET("all.json")
    suspend fun getCharacterList(): List<CharacterApiModel>

    @GET("id/{id}.json")
    suspend fun getCharacterById(@Path("id") id: Int): CharacterApiModel
}
