package com.marvellist.data.di

import com.marvellist.data.net.SuperheroApi
import com.marvellist.data.net.SuperheroApiFactory
import com.marvellist.data.repository.ApiCharacterRepository
import com.marvellist.domain.repository.CharacterRepository
import org.kodein.di.Kodein
import org.kodein.di.generic.bind
import org.kodein.di.generic.instance
import org.kodein.di.generic.singleton

fun generateDataModule() = Kodein.Module(name = "DataModule") {

    bind<SuperheroApi>() with singleton { SuperheroApiFactory(instance(), instance()).create() }

    bind<CharacterRepository>() with singleton { ApiCharacterRepository(instance()) }
}
