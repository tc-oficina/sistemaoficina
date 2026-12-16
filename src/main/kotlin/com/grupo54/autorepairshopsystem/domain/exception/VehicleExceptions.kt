package com.grupo54.autorepairshopsystem.domain.exception

import java.util.UUID

class VehicleNotFoundException(id: UUID) : ResourceNotFoundException("Veículo não encontrado: $id")

class VehicleLicensePlateAlreadyExistsException(licensePlate: String, inactive: Boolean = false) :
    BusinessConflictException(
        if (inactive) "Já existe um veículo inativo cadastrado com a placa $licensePlate"
        else "Já existe um veículo cadastrado com a placa $licensePlate",
    )
