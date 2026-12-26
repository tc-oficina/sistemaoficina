package com.grupo54.autorepairshopsystem.integration

import com.grupo54.autorepairshopsystem.domain.model.ServiceItem
import com.grupo54.autorepairshopsystem.domain.repository.ServiceItemRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@IntegrationTest
@Transactional
class ServiceItemRepositoryIntegrationTest {
    @Autowired
    lateinit var repository: ServiceItemRepository

    private fun save(name: String, price: String = "150.00") =
        repository.save(ServiceItem.create(name, "Descrição", BigDecimal(price)))

    @Test
    fun `persiste e recupera servico ativo`() {
        val saved = save("Troca de óleo", "99999999.99")

        val found = assertNotNull(repository.findActiveById(saved.id))
        assertEquals("Troca de óleo", found.name)
        assertEquals("Descrição", found.description)
        assertEquals(BigDecimal("99999999.99"), found.price)
        assertNull(repository.findActiveById(UUID.randomUUID()))
    }

    @Test
    fun `nao retorna inativo por id mas encontra por nome sem diferenciar maiusculas`() {
        val s = save("Troca de Óleo")
        s.deactivate()
        repository.save(s)

        assertNull(repository.findActiveById(s.id))
        assertFalse(assertNotNull(repository.findByName("TROCA DE ÓLEO")).active)
        assertNull(repository.findByName("Troca"))
    }

    @Test
    fun `impõe unicidade de nome no banco sem diferenciar maiusculas`() {
        save("Troca de óleo")
        assertThrows<DataIntegrityViolationException> { save("TROCA DE ÓLEO") }
    }

    @Test
    fun `lista ativos ordenados e filtra por trecho do nome`() {
        save("Troca de pneu")
        save("Alinhamento")
        save("Troca de óleo")
        val inactive = save("Troca de filtro")
        inactive.deactivate()
        repository.save(inactive)

        assertEquals("Alinhamento", repository.findAllActive().first().name)
        assertEquals(3, repository.findAllActive().size)
        assertEquals(2, repository.findAllActive("TROCA").size)
        assertEquals(3, repository.findAllActive(" ").size)
        assertEquals(0, repository.findAllActive("%").size)
    }
}
