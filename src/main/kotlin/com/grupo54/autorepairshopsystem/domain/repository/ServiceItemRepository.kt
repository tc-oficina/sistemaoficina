package com.grupo54.autorepairshopsystem.domain.repository

import com.grupo54.autorepairshopsystem.domain.model.ServiceItem
import java.util.UUID

interface ServiceItemRepository {
    fun save(serviceItem: ServiceItem): ServiceItem

    /** Busca apenas serviços ativos. */
    fun findActiveById(id: UUID): ServiceItem?

    /** Unicidade global: busca serviço (ativo ou inativo) pelo nome, sem diferenciar maiúsculas/minúsculas. */
    fun findByName(name: String): ServiceItem?

    /** Lista serviços ativos, filtrando opcionalmente por trecho do nome. */
    fun findAllActive(name: String? = null): List<ServiceItem>
}
