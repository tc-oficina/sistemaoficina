package com.grupo54.autorepairshopsystem.domain.model

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class CustomerTest {
    private val cpf = Document.of("12345678909")
    private val cnpj = Document.of("11222333000181")

    @Test
    fun `cria cliente ativo com contato obrigatorio`() {
        val c = Customer.create("  Maria  ", cpf, " a@b.com ", " 11999 ")
        assertEquals("Maria", c.name)
        assertTrue(c.active)
        assertEquals("a@b.com", c.email)
        assertEquals("11999", c.phone)
        assertEquals(c.createdAt, c.updatedAt)
    }

    @Test
    fun `rejeita nome em branco`() {
        assertThrows<IllegalArgumentException> { Customer.create(" ", cpf, "a@b.com", "11999") }
    }

    @Test
    fun `rejeita email invalido`() {
        assertThrows<IllegalArgumentException> { Customer.create("A", cpf, "invalido", "11999") }
    }

    @Test
    fun `rejeita nome e telefone longos`() {
        assertThrows<IllegalArgumentException> { Customer.create("a".repeat(151), cpf, "a@b.com", "11999") }
        assertThrows<IllegalArgumentException> { Customer.create("A", cpf, "a@b.com", "1".repeat(21)) }
    }

    @Test
    fun `atualiza dados e timestamp`() {
        val createdAt = Instant.parse("2026-01-01T10:00:00Z")
        val updatedAt = createdAt.plusSeconds(10)
        val c = Customer.create("Maria", cpf, "a@b.com", "11999", now = createdAt)
        c.update("Empresa", cnpj, "a@b.com", "11999999999", now = updatedAt)
        assertEquals("Empresa", c.name)
        assertEquals(cnpj, c.document)
        assertEquals("a@b.com", c.email)
        assertEquals(updatedAt, c.updatedAt)
        assertTrue(c.updatedAt.isAfter(c.createdAt))
    }

    @Test
    fun `update invalido nao altera estado`() {
        val c = Customer.create("Maria", cpf, "a@b.com", "11999")
        assertThrows<IllegalArgumentException> { c.update("", cnpj, "a@b.com", "11999") }
        assertEquals("Maria", c.name)
        assertEquals(cpf, c.document)
    }

    @Test
    fun `desativa cliente`() {
        val createdAt = Instant.parse("2026-01-01T10:00:00Z")
        val deactivatedAt = createdAt.plusSeconds(30)
        val c = Customer.create("Maria", cpf, "a@b.com", "11999", now = createdAt)
        c.deactivate(now = deactivatedAt)
        assertFalse(c.active)
        assertEquals(deactivatedAt, c.updatedAt)
    }

    @Test
    fun `igualdade de entidade baseada no id`() {
        val now = Instant.parse("2026-01-01T10:00:00Z")
        val original = Customer.create("Maria", cpf, "a@b.com", "11999", now = now)
        val sameId = Customer(original.id, "Maria Alterada", cnpj, "x@y.com", "11888", false, now, now)
        val other = Customer.create("Maria", cpf, "a@b.com", "11999", now = now)
        assertEquals(original, sameId)
        assertEquals(original.hashCode(), sameId.hashCode())
        assertNotEquals(original, other)
    }
}
