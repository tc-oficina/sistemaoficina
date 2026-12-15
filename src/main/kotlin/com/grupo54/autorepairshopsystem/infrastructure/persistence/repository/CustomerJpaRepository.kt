package com.grupo54.autorepairshopsystem.infrastructure.persistence.repository

import com.grupo54.autorepairshopsystem.infrastructure.persistence.entity.CustomerJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface CustomerJpaRepository : JpaRepository<CustomerJpaEntity, UUID> {
    fun findByIdAndActiveTrue(id: UUID): CustomerJpaEntity?

    fun findByDocument(document: String): CustomerJpaEntity?

    fun findByActiveTrueOrderByName(): List<CustomerJpaEntity>

    fun findByDocumentAndActiveTrue(document: String): List<CustomerJpaEntity>

    fun findByActiveTrueAndNameContainingIgnoreCaseOrderByName(name: String): List<CustomerJpaEntity>

    fun findByDocumentAndActiveTrueAndNameContainingIgnoreCase(document: String, name: String): List<CustomerJpaEntity>
}
