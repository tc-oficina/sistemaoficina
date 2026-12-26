package com.grupo54.autorepairshopsystem.integration

import com.grupo54.autorepairshopsystem.domain.model.Customer
import com.grupo54.autorepairshopsystem.domain.model.Document
import com.grupo54.autorepairshopsystem.domain.model.LicensePlate
import com.grupo54.autorepairshopsystem.domain.model.Vehicle
import com.grupo54.autorepairshopsystem.domain.repository.CustomerRepository
import com.grupo54.autorepairshopsystem.domain.repository.VehicleRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@IntegrationTest
@Transactional
class VehicleRepositoryIntegrationTest {
    @Autowired
    lateinit var vehicleRepository: VehicleRepository

    @Autowired
    lateinit var customerRepository: CustomerRepository

    private fun saveCustomer(name: String, doc: String): Customer =
        customerRepository.save(Customer.create(name, Document.of(doc), "c@x.com", "11999"))

    @Test
    fun `persiste e recupera veiculo ativo`() {
        val customer = saveCustomer("Maria", "12345678909")
        val saved = vehicleRepository.save(
            Vehicle.create(customer.id, LicensePlate.of("abc-1234"), "Toyota", "Corolla", 2022),
        )

        val found = assertNotNull(vehicleRepository.findActiveById(saved.id))
        assertEquals(customer.id, found.customerId)
        assertEquals("ABC1234", found.licensePlate.value)
        assertEquals("Toyota", found.brand)
        assertEquals("Corolla", found.model)
        assertEquals(2022, found.year)
    }

    @Test
    fun `nao retorna inativo e mantem unicidade global de placa`() {
        val customer = saveCustomer("Maria", "12345678909")
        val v = vehicleRepository.save(
            Vehicle.create(customer.id, LicensePlate.of("ABC1D23"), "Honda", "Civic", 2023),
        )
        v.deactivate()
        vehicleRepository.save(v)

        assertNull(vehicleRepository.findActiveById(v.id))
        val inactive = assertNotNull(vehicleRepository.findByLicensePlate(LicensePlate.of("ABC1D23")))
        assertFalse(inactive.active)
        assertNull(vehicleRepository.findByLicensePlate(LicensePlate.of("XYZ9876")))
        assertNull(vehicleRepository.findActiveById(UUID.randomUUID()))
    }

    @Test
    fun `impõe integridade referencial de customer_id no banco`() {
        assertThrows<DataIntegrityViolationException> {
            vehicleRepository.save(
                Vehicle.create(UUID.randomUUID(), LicensePlate.of("ABC1234"), "Toyota", "Corolla", 2022),
            )
        }
    }

    @Test
    fun `impõe unicidade global de placa no banco`() {
        val customer = saveCustomer("Maria", "12345678909")
        vehicleRepository.save(
            Vehicle.create(customer.id, LicensePlate.of("ABC1234"), "Toyota", "Corolla", 2022),
        )

        assertThrows<DataIntegrityViolationException> {
            vehicleRepository.save(
                Vehicle.create(customer.id, LicensePlate.of("ABC-1234"), "Honda", "Civic", 2023),
            )
        }
    }

    @Test
    fun `lista por cliente e filtra por placa, cliente, marca e modelo apenas entre ativos`() {
        val maria = saveCustomer("Maria", "12345678909")
        val joao = saveCustomer("Joao", "11222333000181")

        vehicleRepository.save(Vehicle.create(maria.id, LicensePlate.of("ABC1234"), "Toyota", "Corolla", 2022))
        vehicleRepository.save(Vehicle.create(maria.id, LicensePlate.of("ABC1D23"), "Toyota", "Hilux", 2023))
        vehicleRepository.save(Vehicle.create(joao.id, LicensePlate.of("XYZ9876"), "Honda", "Civic", 2024))
        val inactive = vehicleRepository.save(
            Vehicle.create(maria.id, LicensePlate.of("BRA2E19"), "Toyota", "Corolla Cross", 2025),
        )
        inactive.deactivate()
        vehicleRepository.save(inactive)

        assertEquals(2, vehicleRepository.findAllActiveByCustomerId(maria.id).size)
        assertEquals(1, vehicleRepository.findAllActiveByCustomerId(joao.id).size)
        assertEquals(3, vehicleRepository.findAllActive().size)
        assertEquals(1, vehicleRepository.findAllActive(licensePlate = LicensePlate.of("ABC-1234")).size)
        assertEquals(2, vehicleRepository.findAllActive(customerId = maria.id).size)
        assertEquals(2, vehicleRepository.findAllActive(brand = "toy").size)
        assertEquals(1, vehicleRepository.findAllActive(model = "coro").size)
        assertEquals(1, vehicleRepository.findAllActive(customerId = maria.id, brand = "toyota", model = "hil").size)
        assertEquals(0, vehicleRepository.findAllActive(customerId = joao.id, brand = "toyota").size)
        assertEquals(0, vehicleRepository.findAllActive(brand = "%").size)
        assertEquals(0, vehicleRepository.findAllActive(model = "_").size)
    }
}
