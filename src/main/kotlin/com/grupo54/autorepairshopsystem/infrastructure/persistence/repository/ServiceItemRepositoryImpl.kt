package com.grupo54.autorepairshopsystem.infrastructure.persistence.repository

import com.grupo54.autorepairshopsystem.domain.model.ServiceItem
import com.grupo54.autorepairshopsystem.domain.repository.ServiceItemRepository
import com.grupo54.autorepairshopsystem.infrastructure.persistence.mapper.ServiceItemPersistenceMapper
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class ServiceItemRepositoryImpl(
    private val jpa: ServiceItemJpaRepository,
    private val mapper: ServiceItemPersistenceMapper,
) : ServiceItemRepository {

    override fun save(serviceItem: ServiceItem): ServiceItem =
        mapper.toDomain(jpa.saveAndFlush(mapper.toEntity(serviceItem)))

    override fun findActiveById(id: UUID): ServiceItem? =
        jpa.findByIdAndActiveTrue(id)?.let(mapper::toDomain)

    override fun findByName(name: String): ServiceItem? =
        jpa.findByNameIgnoreCase(name.trim())?.let(mapper::toDomain)

    override fun findAllActive(name: String?): List<ServiceItem> {
        val term = name?.trim()?.ifBlank { null }
        val entities =
            if (term != null) jpa.findByActiveTrueAndNameContainingIgnoreCaseOrderByName(term)
            else jpa.findByActiveTrueOrderByName()
        return entities.map(mapper::toDomain)
    }
}
