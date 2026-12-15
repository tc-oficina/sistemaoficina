package com.grupo54.autorepairshopsystem.infrastructure.persistence.mapper

import com.grupo54.autorepairshopsystem.domain.model.Customer
import com.grupo54.autorepairshopsystem.domain.model.Document
import com.grupo54.autorepairshopsystem.infrastructure.persistence.entity.CustomerJpaEntity
import org.springframework.stereotype.Component

@Component
class CustomerPersistenceMapper {
    fun toEntity(c: Customer) = CustomerJpaEntity(
        id = c.id,
        name = c.name,
        document = c.document.number,
        documentType = c.document.type.name,
        email = c.email,
        phone = c.phone,
        active = c.active,
        createdAt = c.createdAt,
        updatedAt = c.updatedAt,
    )

    fun toDomain(e: CustomerJpaEntity) = Customer(
        id = e.id,
        name = e.name,
        document = Document.of(e.document),
        email = e.email,
        phone = e.phone,
        active = e.active,
        createdAt = e.createdAt,
        updatedAt = e.updatedAt,
    )
}
