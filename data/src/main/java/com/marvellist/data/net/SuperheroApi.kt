package com.marvellist.data.net

import com.marvellist.data.net.model.CharacterApiModel
import retrofit2.http.GET

interface SuperheroApi {

    @GET("all.json")
    suspend fun getCharacterList(): List<CharacterApiModel>
}
