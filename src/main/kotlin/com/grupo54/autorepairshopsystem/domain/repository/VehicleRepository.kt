package com.grupo54.autorepairshopsystem.domain.repository

import com.grupo54.autorepairshopsystem.domain.model.LicensePlate
import com.grupo54.autorepairshopsystem.domain.model.Vehicle
import java.util.UUID

interface VehicleRepository {
    fun save(vehicle: Vehicle): Vehicle

    /** Busca apenas veículos ativos. */
    fun findActiveById(id: UUID): Vehicle?

    /** Unicidade global: busca veículo (ativo ou inativo) pela placa normalizada exata. */
    fun findByLicensePlate(licensePlate: LicensePlate): Vehicle?

    /** Lista todos os veículos ativos vinculados a um cliente específico. */
    fun findAllActiveByCustomerId(customerId: UUID): List<Vehicle>

    /** Lista veículos ativos aplicando filtros opcionais por placa exata, cliente, trecho de marca e/ou trecho de modelo. */
    fun findAllActive(
        licensePlate: LicensePlate? = null,
        customerId: UUID? = null,
        brand: String? = null,
        model: String? = null,
    ): List<Vehicle>
}
