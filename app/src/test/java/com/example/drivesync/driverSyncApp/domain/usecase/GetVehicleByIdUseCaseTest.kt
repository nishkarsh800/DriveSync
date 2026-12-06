package com.example.drivesync.driverSyncApp.domain.usecase

import com.example.drivesync.driverSyncApp.core.UiState
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class GetVehicleByIdUseCaseTest {

    @Test
    fun `requests the given id and emits that vehicle`() = runBlocking {
        val nexon = testVehicle(id = "2", name = "Tata Nexon EV")
        val repository = FakeVehicleListRepository(vehicles = listOf(testVehicle(id = "1"), nexon))
        val useCase = GetVehicleByIdUseCase(repository)

        val states = useCase("2").toList()

        assertEquals("2", repository.lastRequestedId)
        assertTrue(states[0] is UiState.Loading)
        assertTrue(states[1] is UiState.Success)
        assertEquals(nexon, states[1].data)
    }

    @Test
    fun `network failure emits an error instead of crashing`() = runBlocking {
        val useCase = GetVehicleByIdUseCase(
            FakeVehicleListRepository(error = IOException("offline"))
        )

        val error = useCase("1").toList().last()

        assertTrue(error is UiState.Error)
        assertEquals("Couldn't reach server", error.message)
    }
}
