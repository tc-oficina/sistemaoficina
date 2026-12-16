package com.grupo54.autorepairshopsystem.infrastructure.persistence.repository

import com.grupo54.autorepairshopsystem.infrastructure.persistence.entity.VehicleJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import java.util.UUID

interface VehicleJpaRepository :
    JpaRepository<VehicleJpaEntity, UUID>,
    JpaSpecificationExecutor<VehicleJpaEntity> {

    fun findByIdAndActiveTrue(id: UUID): VehicleJpaEntity?

    fun findByLicensePlate(licensePlate: String): VehicleJpaEntity?

    fun findByCustomerIdAndActiveTrueOrderByBrandAscModelAscLicensePlateAsc(customerId: UUID): List<VehicleJpaEntity>
}
