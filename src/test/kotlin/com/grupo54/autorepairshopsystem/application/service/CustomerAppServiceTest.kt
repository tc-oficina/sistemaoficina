package com.grupo54.autorepairshopsystem.application.service

import com.grupo54.autorepairshopsystem.application.dto.CreateCustomerCommand
import com.grupo54.autorepairshopsystem.application.dto.CustomerFilter
import com.grupo54.autorepairshopsystem.application.dto.UpdateCustomerCommand
import com.grupo54.autorepairshopsystem.domain.exception.CustomerDocumentAlreadyExistsException
import com.grupo54.autorepairshopsystem.domain.exception.CustomerNotFoundException
import com.grupo54.autorepairshopsystem.domain.model.Customer
import com.grupo54.autorepairshopsystem.domain.model.Document
import com.grupo54.autorepairshopsystem.domain.repository.CustomerRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class FakeCustomerRepository : CustomerRepository {
    val store = LinkedHashMap<UUID, Customer>()

    override fun save(customer: Customer): Customer = customer.also { store[it.id] = it }

    override fun findActiveById(id: UUID): Customer? = store[id]?.takeIf { it.active }

    override fun findByDocument(document: Document): Customer? =
        store.values.firstOrNull { it.document == document }

    override fun findAllActive(document: Document?, name: String?): List<Customer> =
        store.values.filter { it.active }
            .filter { document == null || it.document == document }
            .filter { name.isNullOrBlank() || it.name.contains(name, ignoreCase = true) }
}

class CustomerAppServiceTest {
    private val repo = FakeCustomerRepository()
    private val service = CustomerAppService(repo)
    private val cpf = "123.456.789-09"
    private val cnpj = "11.222.333/0001-81"

    private fun create(name: String = "Maria", doc: String = cpf) =
        service.create(CreateCustomerCommand(name, doc, "m@x.com", "11999"))

    @Test
    fun `cria cliente normalizando documento`() {
        val c = create()
        assertEquals("12345678909", c.document.number)
        assertEquals(c.id, service.findById(c.id).id)
    }

    @Test
    fun `create rejeita documento duplicado ativo ou inativo`() {
        val c = create()
        val activeEx = assertThrows<CustomerDocumentAlreadyExistsException> { create("Outro", "12345678909") }
        assertEquals("Já existe um cliente cadastrado com o documento 12345678909", activeEx.message)
        service.delete(c.id)
        val inactiveEx = assertThrows<CustomerDocumentAlreadyExistsException> { create("Outro") }
        assertEquals("Já existe um cliente inativo cadastrado com o documento 12345678909", inactiveEx.message)
    }

    @Test
    fun `create rejeita documento invalido`() {
        assertThrows<IllegalArgumentException> { create(doc = "11111111111") }
    }

    @Test
    fun `findById lanca 404 para inexistente e inativo`() {
        assertThrows<CustomerNotFoundException> { service.findById(UUID.randomUUID()) }
        val c = create()
        service.delete(c.id)
        assertThrows<CustomerNotFoundException> { service.findById(c.id) }
    }

    @Test
    fun `lista apenas ativos com filtros`() {
        val a = create("Maria Silva")
        create("Joao", cnpj)
        val removed = create("Ana Silva", "52998224725")
        service.delete(removed.id)

        assertEquals(2, service.list().size)
        assertEquals(listOf(a.id), service.list(CustomerFilter(document = "123.456.789-09")).map { it.id })
        assertEquals(listOf(a.id), service.list(CustomerFilter(name = "silva")).map { it.id })
        assertEquals(2, service.list(CustomerFilter(document = " ")).size)
    }

    @Test
    fun `atualiza cliente mantendo o proprio documento`() {
        val c = create()
        val u = service.update(c.id, UpdateCustomerCommand("Maria Souza", cpf, "m@x.com", "11999"))
        assertEquals("Maria Souza", u.name)
        assertEquals("m@x.com", u.email)
    }

    @Test
    fun `update rejeita documento de outro cliente`() {
        val a = create()
        create("Joao", cnpj)
        assertThrows<CustomerDocumentAlreadyExistsException> {
            service.update(a.id, UpdateCustomerCommand("Maria", cnpj, "m@x.com", "11999"))
        }
    }

    @Test
    fun `update e delete lancam 404 para inexistente ou inativo`() {
        assertThrows<CustomerNotFoundException> {
            service.update(UUID.randomUUID(), UpdateCustomerCommand("X", cpf, "m@x.com", "11999"))
        }
        val c = create()
        service.delete(c.id)
        assertThrows<CustomerNotFoundException> { service.update(c.id, UpdateCustomerCommand("X", cpf, "m@x.com", "11999")) }
        assertThrows<CustomerNotFoundException> { service.delete(c.id) }
    }

    @Test
    fun `delete preserva registro como inativo`() {
        val c = create()
        service.delete(c.id)
        assertFalse(repo.store.getValue(c.id).active)
    }
}
