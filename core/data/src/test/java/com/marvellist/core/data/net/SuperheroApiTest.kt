package com.marvellist.core.data.net

import com.marvellist.core.domain.exception.InternalServerException
import com.marvellist.core.domain.exception.NoInternetException
import com.marvellist.core.domain.exception.NotFoundException
import com.marvellist.core.domain.manager.NetworkManager
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SuperheroApiTest {

    private val server = MockWebServer()

    @Before
    fun setUp() {
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `parses the characters and ignores the fields it does not use`() = runTest {
        server.enqueue(MockResponse().setBody(readResource("characters.json")))

        val character = createApi().getCharacterList().single()

        assertEquals("/all.json", server.takeRequest().path)
        assertEquals("Captain America", character.name)
        assertEquals(100, character.powerStats.combat)
        assertEquals(listOf("Nomad", "The Captain"), character.biography.aliases)
        assertNull(character.biography.publisher)
    }

    @Test
    fun `throws NotFoundException on a 404`() = runTest {
        server.enqueue(MockResponse().setResponseCode(404))

        val result = runCatching { createApi().getCharacterList() }

        assertTrue(result.exceptionOrNull() is NotFoundException)
    }

    @Test
    fun `throws InternalServerException on a 500`() = runTest {
        server.enqueue(MockResponse().setResponseCode(500))

        val result = runCatching { createApi().getCharacterList() }

        assertTrue(result.exceptionOrNull() is InternalServerException)
    }

    @Test
    fun `throws NoInternetException without calling the server when offline`() = runTest {
        val result = runCatching { createApi(isOnline = false).getCharacterList() }

        assertTrue(result.exceptionOrNull() is NoInternetException)
        assertEquals(0, server.requestCount)
    }

    private fun createApi(isOnline: Boolean = true): SuperheroApi {
        val networkManager = object : NetworkManager {
            override fun isNetworkAvailable(): Boolean = isOnline
        }
        return SuperheroApiFactory(networkManager, ApiErrorHandler())
            .create(baseUrl = server.url("/").toString())
    }

    private fun readResource(name: String): String =
        checkNotNull(javaClass.classLoader).getResource(name).readText()
}
