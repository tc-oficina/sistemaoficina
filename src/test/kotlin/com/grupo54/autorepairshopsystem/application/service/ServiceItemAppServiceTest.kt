package com.grupo54.autorepairshopsystem.application.service

import com.grupo54.autorepairshopsystem.application.dto.CreateServiceItemCommand
import com.grupo54.autorepairshopsystem.application.dto.ServiceItemFilter
import com.grupo54.autorepairshopsystem.application.dto.UpdateServiceItemCommand
import com.grupo54.autorepairshopsystem.domain.exception.ServiceItemNameAlreadyExistsException
import com.grupo54.autorepairshopsystem.domain.exception.ServiceItemNotFoundException
import com.grupo54.autorepairshopsystem.domain.model.ServiceItem
import com.grupo54.autorepairshopsystem.domain.repository.ServiceItemRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal
import java.util.UUID
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class FakeServiceItemRepository : ServiceItemRepository {
    val store = LinkedHashMap<UUID, ServiceItem>()

    override fun save(serviceItem: ServiceItem): ServiceItem = serviceItem.also { store[it.id] = it }

    override fun findActiveById(id: UUID): ServiceItem? = store[id]?.takeIf { it.active }

    override fun findByName(name: String): ServiceItem? =
        store.values.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }

    override fun findAllActive(name: String?): List<ServiceItem> =
        store.values.filter { it.active }
            .filter { name.isNullOrBlank() || it.name.contains(name.trim(), ignoreCase = true) }
}

class ServiceItemAppServiceTest {
    private lateinit var repo: FakeServiceItemRepository
    private lateinit var service: ServiceItemAppService

    @BeforeEach
    fun setUp() {
        repo = FakeServiceItemRepository()
        service = ServiceItemAppService(repo)
    }

    private fun create(name: String = "Troca de óleo", price: String = "150.00") =
        service.create(CreateServiceItemCommand(name, null, BigDecimal(price)))

    private fun update(id: UUID, name: String, price: String = "150.00") =
        service.update(id, UpdateServiceItemCommand(name, "Nova descrição", BigDecimal(price)))

    @Test
    fun `cria servico e recupera por id`() {
        val s = create()
        assertEquals(s, service.findById(s.id))
    }

    @Test
    fun `create rejeita dados invalidos sem salvar`() {
        assertThrows<IllegalArgumentException> { create(name = "  ") }
        assertThrows<IllegalArgumentException> { create(price = "0") }
        assertEquals(0, repo.store.size)
    }

    @Test
    fun `create rejeita nome duplicado em servico ativo ou inativo`() {
        val s = create("Troca de óleo")
        assertThrows<ServiceItemNameAlreadyExistsException> { create(" TROCA DE ÓLEO ") }

        service.delete(s.id)
        val ex = assertThrows<ServiceItemNameAlreadyExistsException> { create("Troca de óleo") }
        assertContains(ex.message!!, "inativo")
    }

    @Test
    fun `findById lanca nao encontrado para inexistente ou inativo`() {
        assertThrows<ServiceItemNotFoundException> { service.findById(UUID.randomUUID()) }
        val s = create()
        service.delete(s.id)
        assertThrows<ServiceItemNotFoundException> { service.findById(s.id) }
    }

    @Test
    fun `lista apenas ativos com filtro opcional por nome`() {
        create("Troca de óleo")
        create("Troca de pneu")
        create("Alinhamento")
        service.delete(create("Troca de filtro").id)

        assertEquals(3, service.list().size)
        assertEquals(2, service.list(ServiceItemFilter("troca")).size)
        assertEquals(3, service.list(ServiceItemFilter("  ")).size)
    }

    @Test
    fun `update altera dados e permite manter o proprio nome`() {
        val s = create("Troca de óleo")
        val updated = update(s.id, "troca de óleo", "180")

        assertEquals("troca de óleo", updated.name)
        assertEquals("Nova descrição", updated.description)
        assertEquals(BigDecimal("180.00"), updated.price)
    }

    @Test
    fun `update rejeita nome de outro servico ativo ou inativo`() {
        val s = create("Troca de óleo")
        val other = create("Alinhamento")
        assertThrows<ServiceItemNameAlreadyExistsException> { update(s.id, "ALINHAMENTO") }

        service.delete(other.id)
        assertThrows<ServiceItemNameAlreadyExistsException> { update(s.id, "Alinhamento") }
    }

    @Test
    fun `update e delete lancam nao encontrado para inexistente ou inativo`() {
        assertThrows<ServiceItemNotFoundException> { update(UUID.randomUUID(), "Alinhamento") }
        assertThrows<ServiceItemNotFoundException> { service.delete(UUID.randomUUID()) }

        val s = create()
        service.delete(s.id)
        assertFalse(repo.store.getValue(s.id).active)
        assertThrows<ServiceItemNotFoundException> { update(s.id, "Alinhamento") }
        assertThrows<ServiceItemNotFoundException> { service.delete(s.id) }
    }
}
