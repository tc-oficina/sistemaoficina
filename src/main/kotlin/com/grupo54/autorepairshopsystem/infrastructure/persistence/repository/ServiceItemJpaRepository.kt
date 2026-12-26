package com.grupo54.autorepairshopsystem.infrastructure.persistence.repository

import com.grupo54.autorepairshopsystem.infrastructure.persistence.entity.ServiceItemJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ServiceItemJpaRepository : JpaRepository<ServiceItemJpaEntity, UUID> {
    fun findByIdAndActiveTrue(id: UUID): ServiceItemJpaEntity?

    fun findByNameIgnoreCase(name: String): ServiceItemJpaEntity?

    fun findByActiveTrueOrderByName(): List<ServiceItemJpaEntity>

    fun findByActiveTrueAndNameContainingIgnoreCaseOrderByName(name: String): List<ServiceItemJpaEntity>
}
