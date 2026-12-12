package com.grupo54.autorepairshopsystem.domain.repository

import com.grupo54.autorepairshopsystem.domain.model.Customer
import com.grupo54.autorepairshopsystem.domain.model.Document
import java.util.UUID

interface CustomerRepository {
    fun save(customer: Customer): Customer

    /** Busca apenas clientes ativos. */
    fun findActiveById(id: UUID): Customer?

    /** Unicidade global: busca cliente (ativo ou inativo) pelo documento exato. */
    fun findByDocument(document: Document): Customer?

    /** Lista clientes ativos, filtrando opcionalmente por documento exato e/ou trecho do nome. */
    fun findAllActive(document: Document? = null, name: String? = null): List<Customer>
}
