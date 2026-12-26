package com.grupo54.autorepairshopsystem.integration

import com.grupo54.autorepairshopsystem.domain.model.Customer
import com.grupo54.autorepairshopsystem.domain.model.Document
import com.grupo54.autorepairshopsystem.domain.repository.CustomerRepository
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@IntegrationTest
@Transactional
class CustomerRepositoryIntegrationTest {
    @Autowired
    lateinit var repository: CustomerRepository

    private fun doc(s: String) = Document.of(s)

    @Test
    fun `persiste e recupera cliente ativo`() {
        val saved = repository.save(Customer.create("Maria", doc("12345678909"), "m@x.com", "11999"))
        val found = assertNotNull(repository.findActiveById(saved.id))
        assertEquals("12345678909", found.document.number)
        assertEquals("m@x.com", found.email)
    }

    @Test
    fun `nao retorna inativo e mantem unicidade global`() {
        val c = repository.save(Customer.create("Maria", doc("12345678909"), "a@b.com", "11999"))
        c.deactivate()
        repository.save(c)
        assertNull(repository.findActiveById(c.id))
        val inactive = assertNotNull(repository.findByDocument(doc("12345678909")))
        assertFalse(inactive.active)
        assertNull(repository.findByDocument(doc("11222333000181")))
        assertNull(repository.findActiveById(UUID.randomUUID()))
    }

    @Test
    fun `filtra por documento e nome apenas entre ativos`() {
        repository.save(Customer.create("Maria Silva", doc("12345678909"), "a@b.com", "11999"))
        repository.save(Customer.create("Empresa Silva", doc("11222333000181"), "a@b.com", "11999"))
        val gone = repository.save(Customer.create("Silva Inativo", doc("52998224725"), "a@b.com", "11999"))
        gone.deactivate()
        repository.save(gone)

        assertEquals(2, repository.findAllActive().size)
        assertEquals(2, repository.findAllActive(name = "SILVA").size)
        assertEquals(1, repository.findAllActive(document = doc("11222333000181")).size)
        assertEquals(1, repository.findAllActive(doc("12345678909"), "maria").size)
        assertEquals(0, repository.findAllActive(doc("12345678909"), "empresa").size)
    }
}
