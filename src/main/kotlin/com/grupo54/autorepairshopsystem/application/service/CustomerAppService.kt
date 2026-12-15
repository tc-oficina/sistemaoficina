package com.grupo54.autorepairshopsystem.application.service

import com.grupo54.autorepairshopsystem.application.dto.CreateCustomerCommand
import com.grupo54.autorepairshopsystem.application.dto.CustomerFilter
import com.grupo54.autorepairshopsystem.application.dto.UpdateCustomerCommand
import com.grupo54.autorepairshopsystem.domain.exception.CustomerDocumentAlreadyExistsException
import com.grupo54.autorepairshopsystem.domain.exception.CustomerNotFoundException
import com.grupo54.autorepairshopsystem.domain.model.Customer
import com.grupo54.autorepairshopsystem.domain.model.Document
import com.grupo54.autorepairshopsystem.domain.repository.CustomerRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class CustomerAppService(private val repository: CustomerRepository) {

    fun create(command: CreateCustomerCommand): Customer {
        val document = Document.of(command.document)
        repository.findByDocument(document)?.let {
            throw CustomerDocumentAlreadyExistsException(document.number, inactive = !it.active)
        }
        return repository.save(Customer.create(command.name, document, command.email, command.phone))
    }

    @Transactional(readOnly = true)
    fun findById(id: UUID): Customer = repository.findActiveById(id) ?: throw CustomerNotFoundException(id)

    @Transactional(readOnly = true)
    fun list(filter: CustomerFilter = CustomerFilter()): List<Customer> {
        val document = filter.document?.takeIf { it.isNotBlank() }?.let { Document.of(it) }
        return repository.findAllActive(document, filter.name)
    }

    fun update(id: UUID, command: UpdateCustomerCommand): Customer {
        val customer = findById(id)
        val document = Document.of(command.document)
        repository.findByDocument(document)?.takeIf { it.id != id }?.let {
            throw CustomerDocumentAlreadyExistsException(document.number, inactive = !it.active)
        }
        customer.update(command.name, document, command.email, command.phone)
        return repository.save(customer)
    }

    fun delete(id: UUID) {
        val customer = findById(id)
        customer.deactivate()
        repository.save(customer)
    }
}
