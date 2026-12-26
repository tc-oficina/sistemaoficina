package com.grupo54.autorepairshopsystem.infrastructure.persistence.mapper

import com.grupo54.autorepairshopsystem.domain.model.ServiceItem
import com.grupo54.autorepairshopsystem.infrastructure.persistence.entity.ServiceItemJpaEntity
import org.springframework.stereotype.Component

@Component
class ServiceItemPersistenceMapper {
    fun toEntity(s: ServiceItem) = ServiceItemJpaEntity(
        id = s.id,
        name = s.name,
        description = s.description,
        price = s.price,
        active = s.active,
        createdAt = s.createdAt,
        updatedAt = s.updatedAt,
    )

    fun toDomain(e: ServiceItemJpaEntity) = ServiceItem(
        id = e.id,
        name = e.name,
        description = e.description,
        price = e.price,
        active = e.active,
        createdAt = e.createdAt,
        updatedAt = e.updatedAt,
    )
}
