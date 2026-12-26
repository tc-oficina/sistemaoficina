package com.grupo54.autorepairshopsystem.application.service

import com.grupo54.autorepairshopsystem.application.dto.CreateServiceItemCommand
import com.grupo54.autorepairshopsystem.application.dto.ServiceItemFilter
import com.grupo54.autorepairshopsystem.application.dto.UpdateServiceItemCommand
import com.grupo54.autorepairshopsystem.domain.exception.ServiceItemNameAlreadyExistsException
import com.grupo54.autorepairshopsystem.domain.exception.ServiceItemNotFoundException
import com.grupo54.autorepairshopsystem.domain.model.ServiceItem
import com.grupo54.autorepairshopsystem.domain.repository.ServiceItemRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class ServiceItemAppService(private val repository: ServiceItemRepository) {

    fun create(command: CreateServiceItemCommand): ServiceItem {
        val serviceItem = ServiceItem.create(command.name, command.description, command.price)
        repository.findByName(serviceItem.name)?.let {
            throw ServiceItemNameAlreadyExistsException(it.name, inactive = !it.active)
        }
        return repository.save(serviceItem)
    }

    @Transactional(readOnly = true)
    fun findById(id: UUID): ServiceItem = repository.findActiveById(id) ?: throw ServiceItemNotFoundException(id)

    @Transactional(readOnly = true)
    fun list(filter: ServiceItemFilter = ServiceItemFilter()): List<ServiceItem> = repository.findAllActive(filter.name)

    fun update(id: UUID, command: UpdateServiceItemCommand): ServiceItem {
        val serviceItem = findById(id)
        repository.findByName(command.name)?.takeIf { it.id != id }?.let {
            throw ServiceItemNameAlreadyExistsException(it.name, inactive = !it.active)
        }
        serviceItem.update(command.name, command.description, command.price)
        return repository.save(serviceItem)
    }

    fun delete(id: UUID) {
        val serviceItem = findById(id)
        serviceItem.deactivate()
        repository.save(serviceItem)
    }
}
