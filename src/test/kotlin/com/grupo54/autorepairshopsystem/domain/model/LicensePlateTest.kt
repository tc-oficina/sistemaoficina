package com.grupo54.autorepairshopsystem.domain.model

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class LicensePlateTest {

    @Test
    fun `aceita placa padrao antigo com hifen e minusculas e normaliza`() {
        val plate = LicensePlate.of("  abc-1234  ")
        assertEquals("ABC1234", plate.value)
        assertEquals("ABC1234", plate.toString())
    }

    @Test
    fun `aceita placa padrao antigo sem hifen`() {
        val plate = LicensePlate.of("XYZ9876")
        assertEquals("XYZ9876", plate.value)
    }

    @Test
    fun `aceita placa padrao Mercosul em minusculas e com hifen`() {
        val plate = LicensePlate.of("abc1d23")
        assertEquals("ABC1D23", plate.value)

        val plateWithHyphen = LicensePlate.of("BRA-2E19")
        assertEquals("BRA2E19", plateWithHyphen.value)
    }

    @Test
    fun `rejeita placa vazia ou nula`() {
        assertThrows<IllegalArgumentException> { LicensePlate.of(null) }
        assertThrows<IllegalArgumentException> { LicensePlate.of("") }
        assertThrows<IllegalArgumentException> { LicensePlate.of("   ") }
    }

    @Test
    fun `rejeita caracteres invalidos`() {
        assertThrows<IllegalArgumentException> { LicensePlate.of("ABC@1234") }
        assertThrows<IllegalArgumentException> { LicensePlate.of("ABC 1234") }
        assertThrows<IllegalArgumentException> { LicensePlate.of("ABC/1234") }
        assertThrows<IllegalArgumentException> { LicensePlate.of("ÁBC1234") }
    }

    @Test
    fun `rejeita tamanho incorreto e formatos fora dos padroes brasileiros`() {
        assertThrows<IllegalArgumentException> { LicensePlate.of("AB1234") }
        assertThrows<IllegalArgumentException> { LicensePlate.of("ABCD1234") }
        assertThrows<IllegalArgumentException> { LicensePlate.of("1234ABC") }
        assertThrows<IllegalArgumentException> { LicensePlate.of("ABC12D3") }
        assertThrows<IllegalArgumentException> { LicensePlate.of("AB12C34") }
        assertThrows<IllegalArgumentException> { LicensePlate.of("ABCDEFG") }
        assertThrows<IllegalArgumentException> { LicensePlate.of("1234567") }
    }

    @Test
    fun `rejeita hifens multiplos ou fora da posicao esperada`() {
        assertThrows<IllegalArgumentException> { LicensePlate.of("---A-B-C-1-2-3-4---") }
        assertThrows<IllegalArgumentException> { LicensePlate.of("AB-C1234") }
        assertThrows<IllegalArgumentException> { LicensePlate.of("ABC--1234") }
        assertThrows<IllegalArgumentException> { LicensePlate.of("-ABC1234") }
        assertThrows<IllegalArgumentException> { LicensePlate.of("ABC1234-") }
        assertThrows<IllegalArgumentException> { LicensePlate.of("ABC1-D23") }
    }

    @Test
    fun `placas com mesmo valor normalizado sao iguais`() {
        val p1 = LicensePlate.of("abc-1234")
        val p2 = LicensePlate.of("ABC1234")
        val p3 = LicensePlate.of("ABC1D23")

        assertEquals(p1, p2)
        assertEquals(p1.hashCode(), p2.hashCode())
        assertNotEquals(p1, p3)
    }
}
