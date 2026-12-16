package com.grupo54.autorepairshopsystem.application.dto

import java.util.UUID

data class CreateVehicleCommand(
    val customerId: UUID,
    val licensePlate: String,
    val brand: String,
    val model: String,
    val year: Int,
)

data class UpdateVehicleCommand(
    val customerId: UUID,
    val licensePlate: String,
    val brand: String,
    val model: String,
    val year: Int,
)

data class VehicleFilter(
    val plate: String? = null,
    val customerId: UUID? = null,
    val brand: String? = null,
    val model: String? = null,
)
