package com.marvellist.core.data.net

import com.marvellist.core.data.net.model.CharacterApiModel
import retrofit2.http.GET

interface SuperheroApi {

    @GET("all.json")
    suspend fun getCharacterList(): List<CharacterApiModel>
}
