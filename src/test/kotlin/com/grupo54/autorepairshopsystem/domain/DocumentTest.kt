package com.grupo54.autorepairshopsystem.domain

import com.grupo54.autorepairshopsystem.domain.model.Document
import com.grupo54.autorepairshopsystem.domain.model.DocumentType
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

class DocumentTest {

    @Test
    fun `aceita CPF valido com mascara e normaliza`() {
        val doc = Document.of("123.456.789-09")
        assertEquals("12345678909", doc.number)
        assertEquals(DocumentType.CPF, doc.type)
    }

    @Test
    fun `aceita CPF valido sem mascara`() {
        assertEquals(DocumentType.CPF, Document.of("52998224725").type)
    }

    @Test
    fun `aceita CNPJ valido com mascara`() {
        val doc = Document.of("11.222.333/0001-81")
        assertEquals("11222333000181", doc.number)
        assertEquals(DocumentType.CNPJ, doc.type)
    }

    @Test
    fun `rejeita tamanho incorreto`() {
        assertThrows<IllegalArgumentException> { Document.of("1234567890") }
        assertThrows<IllegalArgumentException> { Document.of("123456789012") }
    }

    @Test
    fun `rejeita vazio ou nulo`() {
        assertThrows<IllegalArgumentException> { Document.of("  ") }
        assertThrows<IllegalArgumentException> { Document.of(null) }
    }

    @Test
    fun `rejeita digitos repetidos`() {
        assertThrows<IllegalArgumentException> { Document.of("11111111111") }
        assertThrows<IllegalArgumentException> { Document.of("00000000000000") }
    }

    @Test
    fun `rejeita digito verificador invalido`() {
        assertThrows<IllegalArgumentException> { Document.of("12345678900") }
        assertThrows<IllegalArgumentException> { Document.of("11222333000182") }
    }

    @Test
    fun `documentos com mesmo numero sao iguais`() {
        assertEquals(Document.of("123.456.789-09"), Document.of("12345678909"))
    }
}
