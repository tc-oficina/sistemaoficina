package com.grupo54.autorepairshopsystem.infrastructure.persistence.mapper

import com.grupo54.autorepairshopsystem.domain.model.LicensePlate
import com.grupo54.autorepairshopsystem.domain.model.Vehicle
import com.grupo54.autorepairshopsystem.infrastructure.persistence.entity.VehicleJpaEntity
import org.springframework.stereotype.Component

@Component
class VehiclePersistenceMapper {
    fun toEntity(v: Vehicle) = VehicleJpaEntity(
        id = v.id,
        customerId = v.customerId,
        licensePlate = v.licensePlate.value,
        brand = v.brand,
        model = v.model,
        year = v.year,
        active = v.active,
        createdAt = v.createdAt,
        updatedAt = v.updatedAt,
    )

    fun toDomain(e: VehicleJpaEntity) = Vehicle(
        id = e.id,
        customerId = e.customerId,
        licensePlate = LicensePlate.of(e.licensePlate),
        brand = e.brand,
        model = e.model,
        year = e.year,
        active = e.active,
        createdAt = e.createdAt,
        updatedAt = e.updatedAt,
    )
}
