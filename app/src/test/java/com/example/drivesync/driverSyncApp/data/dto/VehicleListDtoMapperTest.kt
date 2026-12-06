package com.example.drivesync.driverSyncApp.data.dto

import com.example.drivesync.driverSyncApp.domain.model.VehicleListModel
import org.junit.Assert.assertEquals
import org.junit.Test

class VehicleListDtoMapperTest {

    @Test
    fun `toVehicle maps the API's url field to imageUrl and copies every other field`() {
        val dto = VehicleListDto.VehicleListDtoItem(
            batteryPercentage = 65,
            currentSpeed = 0,
            id = "2",
            isOnline = false,
            lastUpdated = "2026-12-06T10:25:00Z",
            model = "2023",
            name = "Tata Nexon EV",
            odometer = 8500,
            range = 280,
            url = "https://example.com/nexon.jpg",
        )

        val vehicle = dto.toVehicle()

        assertEquals(
            VehicleListModel(
                batteryPercentage = 65,
                currentSpeed = 0,
                id = "2",
                isOnline = false,
                lastUpdated = "2026-12-06T10:25:00Z",
                model = "2023",
                name = "Tata Nexon EV",
                odometer = 8500,
                range = 280,
                imageUrl = "https://example.com/nexon.jpg",
            ),
            vehicle,
        )
    }
}
