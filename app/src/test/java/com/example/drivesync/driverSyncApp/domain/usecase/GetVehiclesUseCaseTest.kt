package com.example.drivesync.driverSyncApp.domain.usecase

import com.example.drivesync.driverSyncApp.core.UiState
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class GetVehiclesUseCaseTest {

    @Test
    fun `emits Loading then Success with the repository's vehicles`() = runBlocking {
        val vehicles = listOf(testVehicle(id = "1"), testVehicle(id = "2", name = "Kia EV6"))
        val useCase = GetVehiclesUseCase(FakeVehicleListRepository(vehicles = vehicles))

        val states = useCase().toList()

        assertEquals(2, states.size)
        assertTrue(states[0] is UiState.Loading)
        assertTrue(states[1] is UiState.Success)
        assertEquals(vehicles, states[1].data)
    }

    @Test
    fun `network failure emits a 'Couldn't reach server' error`() = runBlocking {
        val useCase = GetVehiclesUseCase(
            FakeVehicleListRepository(error = IOException("timeout"))
        )

        val states = useCase().toList()

        assertTrue(states[0] is UiState.Loading)
        val error = states[1]
        assertTrue(error is UiState.Error)
        assertEquals("Couldn't reach server", error.message)
    }

    @Test
    fun `unexpected failure emits an error carrying the exception message`() = runBlocking {
        val useCase = GetVehiclesUseCase(
            FakeVehicleListRepository(error = IllegalStateException("Malformed response"))
        )

        val error = useCase().toList().last()

        assertTrue(error is UiState.Error)
        assertEquals("Malformed response", error.message)
    }

    @Test
    fun `forceRefresh is passed to the repository so a refresh can bypass the cache`() = runBlocking {
        val repository = FakeVehicleListRepository(vehicles = listOf(testVehicle()))
        val useCase = GetVehiclesUseCase(repository)

        useCase().toList()
        assertEquals(false, repository.lastForceRefresh)

        useCase(forceRefresh = true).toList()
        assertEquals(true, repository.lastForceRefresh)
    }
}
