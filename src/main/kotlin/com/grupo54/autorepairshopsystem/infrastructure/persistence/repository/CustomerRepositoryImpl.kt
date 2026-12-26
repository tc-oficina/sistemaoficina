package com.grupo54.autorepairshopsystem.infrastructure.persistence.repository

import com.grupo54.autorepairshopsystem.domain.model.Customer
import com.grupo54.autorepairshopsystem.domain.model.Document
import com.grupo54.autorepairshopsystem.domain.repository.CustomerRepository
import com.grupo54.autorepairshopsystem.infrastructure.persistence.mapper.CustomerPersistenceMapper
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class CustomerRepositoryImpl(
    private val jpa: CustomerJpaRepository,
    private val mapper: CustomerPersistenceMapper,
) : CustomerRepository {

    override fun save(customer: Customer): Customer =
        mapper.toDomain(jpa.saveAndFlush(mapper.toEntity(customer)))

    override fun findActiveById(id: UUID): Customer? =
        jpa.findByIdAndActiveTrue(id)?.let(mapper::toDomain)

    override fun findByDocument(document: Document): Customer? =
        jpa.findByDocument(document.number)?.let(mapper::toDomain)

    override fun findAllActive(document: Document?, name: String?): List<Customer> {
        val term = name?.trim()?.ifBlank { null }
        val entities = when {
            document != null && term != null ->
                jpa.findByDocumentAndActiveTrueAndNameContainingIgnoreCase(document.number, term)
            document != null -> jpa.findByDocumentAndActiveTrue(document.number)
            term != null -> jpa.findByActiveTrueAndNameContainingIgnoreCaseOrderByName(term)
            else -> jpa.findByActiveTrueOrderByName()
        }
        return entities.map(mapper::toDomain)
    }
}
