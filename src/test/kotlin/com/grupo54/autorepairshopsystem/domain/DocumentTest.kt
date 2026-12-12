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
    fun `aceita CNPJ alfanumerico valido com mascara e normaliza para maiusculas`() {
        val doc = Document.of("12.abc.345/01de-35")
        assertEquals("12ABC34501DE35", doc.number)
        assertEquals(DocumentType.CNPJ, doc.type)
    }

    @Test
    fun `rejeita letras ou caracteres invalidos em CPF e simbolos invalidos em CNPJ`() {
        assertThrows<IllegalArgumentException> { Document.of("abc123.456.789-09") }
        assertThrows<IllegalArgumentException> { Document.of("123.456.789/09") }
        assertThrows<IllegalArgumentException> { Document.of("1234567890A") }
        assertThrows<IllegalArgumentException> { Document.of("12.ABC.345/01DE-3A") }
        assertThrows<IllegalArgumentException> { Document.of("12@ABC.345/01DE-35") }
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
        assertThrows<IllegalArgumentException> { Document.of("12.ABC.345/01DE-36") }
    }

    @Test
    fun `documentos com mesmo numero sao iguais`() {
        assertEquals(Document.of("123.456.789-09"), Document.of("12345678909"))
    }
}
