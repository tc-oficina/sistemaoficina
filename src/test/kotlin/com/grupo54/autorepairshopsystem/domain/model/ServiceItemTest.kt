package com.grupo54.autorepairshopsystem.domain.model

import com.grupo54.autorepairshopsystem.domain.exception.BusinessRuleException
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ServiceItemTest {
    private val price = BigDecimal("150.00")

    @Test
    fun `cria servico ativo normalizando nome, descricao e preco`() {
        val now = Instant.parse("2026-01-01T10:00:00Z")
        val s = ServiceItem.create("  Troca de óleo  ", "  Óleo e filtro  ", BigDecimal("150"), now)

        assertEquals("Troca de óleo", s.name)
        assertEquals("Óleo e filtro", s.description)
        assertEquals(price, s.price)
        assertTrue(s.active)
        assertEquals(now, s.createdAt)
        assertEquals(now, s.updatedAt)
    }

    @Test
    fun `descricao e opcional e em branco vira nula`() {
        assertNull(ServiceItem.create("Alinhamento", null, price).description)
        assertNull(ServiceItem.create("Alinhamento", "   ", price).description)
    }

    @Test
    fun `rejeita nome em branco ou muito longo e descricao muito longa`() {
        assertThrows<IllegalArgumentException> { ServiceItem.create("   ", null, price) }
        assertThrows<IllegalArgumentException> { ServiceItem.create("a".repeat(101), null, price) }
        assertThrows<IllegalArgumentException> { ServiceItem.create("Alinhamento", "a".repeat(501), price) }
        assertEquals(100, ServiceItem.create("a".repeat(100), "b".repeat(500), price).name.length)
    }

    @Test
    fun `rejeita preco zero, negativo, acima do limite ou com mais de duas casas`() {
        for (invalid in listOf("0", "0.00", "-1", "100000000.00", "10.001")) {
            assertThrows<IllegalArgumentException> { ServiceItem.create("Alinhamento", null, BigDecimal(invalid)) }
        }
    }

    @Test
    fun `aceita preco nos limites e com zeros a direita`() {
        assertEquals(BigDecimal("0.01"), ServiceItem.create("A", null, BigDecimal("0.01")).price)
        assertEquals(ServiceItem.PRICE_MAX, ServiceItem.create("A", null, ServiceItem.PRICE_MAX).price)
        assertEquals(BigDecimal("10.50"), ServiceItem.create("A", null, BigDecimal("10.5000")).price)
    }

    @Test
    fun `atualiza dados e timestamp`() {
        val s = ServiceItem.create("Alinhamento", null, price, Instant.parse("2026-01-01T10:00:00Z"))
        val later = Instant.parse("2026-01-02T10:00:00Z")
        s.update(" Alinhamento 3D ", "Quatro rodas", BigDecimal("200"), later)

        assertEquals("Alinhamento 3D", s.name)
        assertEquals("Quatro rodas", s.description)
        assertEquals(BigDecimal("200.00"), s.price)
        assertEquals(later, s.updatedAt)
    }

    @Test
    fun `update invalido nao altera estado`() {
        val s = ServiceItem.create("Alinhamento", "Original", price)
        assertThrows<IllegalArgumentException> { s.update("Outro", "Outra", BigDecimal.ZERO) }

        assertEquals("Alinhamento", s.name)
        assertEquals("Original", s.description)
        assertEquals(price, s.price)
    }

    @Test
    fun `desativa de forma idempotente e rejeita atualizacao de inativo`() {
        val s = ServiceItem.create("Alinhamento", null, price)
        val later = Instant.parse("2030-01-01T00:00:00Z")
        s.deactivate(later)
        s.deactivate(later.plusSeconds(60))

        assertFalse(s.active)
        assertEquals(later, s.updatedAt)
        assertThrows<BusinessRuleException> { s.update("Outro", null, price) }
    }

    @Test
    fun `igualdade de entidade baseada no id`() {
        val s = ServiceItem.create("Alinhamento", null, price)
        val same = ServiceItem(s.id, "Outro", null, BigDecimal.ONE, false, s.createdAt, s.updatedAt)

        assertEquals(s, same)
        assertEquals(s.hashCode(), same.hashCode())
        assertNotEquals(s, ServiceItem.create("Alinhamento", null, price))
    }
}
