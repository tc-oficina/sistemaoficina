package com.grupo54.autorepairshopsystem.domain

import com.grupo54.autorepairshopsystem.domain.model.Customer
import com.grupo54.autorepairshopsystem.domain.model.Document
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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
        val c = Customer.create("Maria", cpf, "a@b.com", "11999")
        val before = c.updatedAt
        Thread.sleep(2)
        c.update("Empresa", cnpj, "a@b.com", "11999999999")
        assertEquals("Empresa", c.name)
        assertEquals(cnpj, c.document)
        assertEquals("a@b.com", c.email)
        assertTrue(c.updatedAt.isAfter(before))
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
        val c = Customer.create("Maria", cpf, "a@b.com", "11999")
        c.deactivate()
        assertFalse(c.active)
    }
}
