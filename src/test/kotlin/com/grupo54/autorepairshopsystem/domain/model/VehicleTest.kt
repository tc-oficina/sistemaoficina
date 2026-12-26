package com.grupo54.autorepairshopsystem.domain.model

import com.grupo54.autorepairshopsystem.domain.exception.BusinessRuleException
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.time.Year
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class VehicleTest {
    private val customerId = UUID.randomUUID()
    private val otherCustomerId = UUID.randomUUID()
    private val oldPlate = LicensePlate.of("ABC-1234")
    private val mercosulPlate = LicensePlate.of("ABC1D23")

    @Test
    fun `cria veiculo ativo normalizando marca e modelo`() {
        val now = Instant.parse("2026-01-01T10:00:00Z")
        val v = Vehicle.create(customerId, oldPlate, "  Toyota  ", "  Corolla  ", 2022, now = now)

        assertEquals(customerId, v.customerId)
        assertEquals(oldPlate, v.licensePlate)
        assertEquals("Toyota", v.brand)
        assertEquals("Corolla", v.model)
        assertEquals(2022, v.year)
        assertTrue(v.active)
        assertEquals(now, v.createdAt)
        assertEquals(now, v.updatedAt)
    }

    @Test
    fun `aceita anos nos limites inferior e superior`() {
        val minVehicle = Vehicle.create(customerId, oldPlate, "Ford", "Model T", 1900)
        assertEquals(1900, minVehicle.year)

        val maxYear = Year.now().value + 1
        val maxVehicle = Vehicle.create(customerId, mercosulPlate, "Honda", "Civic", maxYear)
        assertEquals(maxYear, maxVehicle.year)
    }

    @Test
    fun `rejeita marca ou modelo em branco ou muito longos`() {
        assertThrows<IllegalArgumentException> { Vehicle.create(customerId, oldPlate, "   ", "Corolla", 2022) }
        assertThrows<IllegalArgumentException> { Vehicle.create(customerId, oldPlate, "Toyota", "   ", 2022) }
        assertThrows<IllegalArgumentException> { Vehicle.create(customerId, oldPlate, "a".repeat(101), "Corolla", 2022) }
        assertThrows<IllegalArgumentException> { Vehicle.create(customerId, oldPlate, "Toyota", "b".repeat(101), 2022) }
    }

    @Test
    fun `rejeita ano fora da faixa permitida`() {
        val fixedNow = Instant.parse("2026-06-01T00:00:00Z")
        assertThrows<IllegalArgumentException> { Vehicle.create(customerId, oldPlate, "Toyota", "Corolla", 1899, now = fixedNow) }
        assertThrows<IllegalArgumentException> {
            Vehicle.create(customerId, oldPlate, "Toyota", "Corolla", 2028, now = fixedNow)
        }
        assertEquals(2027, Vehicle.create(customerId, oldPlate, "Toyota", "Corolla", 2027, now = fixedNow).year)
    }

    @Test
    fun `atualiza dados incluindo troca de customerId e timestamp`() {
        val createdAt = Instant.parse("2026-01-01T10:00:00Z")
        val updatedAt = createdAt.plusSeconds(60)
        val v = Vehicle.create(customerId, oldPlate, "Toyota", "Corolla", 2022, now = createdAt)

        v.update(otherCustomerId, mercosulPlate, "  Honda  ", "  Civic  ", 2024, now = updatedAt)

        assertEquals(otherCustomerId, v.customerId)
        assertEquals(mercosulPlate, v.licensePlate)
        assertEquals("Honda", v.brand)
        assertEquals("Civic", v.model)
        assertEquals(2024, v.year)
        assertEquals(updatedAt, v.updatedAt)
        assertTrue(v.updatedAt.isAfter(v.createdAt))
    }

    @Test
    fun `update invalido nao altera estado`() {
        val v = Vehicle.create(customerId, oldPlate, "Toyota", "Corolla", 2022)

        assertThrows<IllegalArgumentException> { v.update(otherCustomerId, mercosulPlate, "", "Civic", 2024) }
        assertThrows<IllegalArgumentException> { v.update(otherCustomerId, mercosulPlate, "Honda", "Civic", 1800) }

        assertEquals(customerId, v.customerId)
        assertEquals(oldPlate, v.licensePlate)
        assertEquals("Toyota", v.brand)
        assertEquals("Corolla", v.model)
        assertEquals(2022, v.year)
    }

    @Test
    fun `desativa veiculo preservando dados e atualizando timestamp de forma idempotente`() {
        val createdAt = Instant.parse("2026-01-01T10:00:00Z")
        val deactivatedAt = createdAt.plusSeconds(30)
        val v = Vehicle.create(customerId, oldPlate, "Toyota", "Corolla", 2022, now = createdAt)

        v.deactivate(now = deactivatedAt)
        v.deactivate(now = deactivatedAt.plusSeconds(60))

        assertFalse(v.active)
        assertEquals(deactivatedAt, v.updatedAt)
    }

    @Test
    fun `rejeita atualizacao de veiculo inativo`() {
        val v = Vehicle.create(customerId, oldPlate, "Toyota", "Corolla", 2022)
        v.deactivate()

        assertThrows<BusinessRuleException> {
            v.update(otherCustomerId, mercosulPlate, "Honda", "Civic", 2024)
        }
        assertEquals("Toyota", v.brand)
    }

    @Test
    fun `igualdade de entidade baseada no id`() {
        val now = Instant.parse("2026-01-01T10:00:00Z")
        val original = Vehicle.create(customerId, oldPlate, "Toyota", "Corolla", 2022, now = now)
        val sameId = Vehicle(original.id, otherCustomerId, mercosulPlate, "Honda", "Civic", 2024, false, now, now)
        val other = Vehicle.create(customerId, oldPlate, "Toyota", "Corolla", 2022, now = now)

        assertEquals(original, sameId)
        assertEquals(original.hashCode(), sameId.hashCode())
        assertNotEquals(original, other)
    }
}
