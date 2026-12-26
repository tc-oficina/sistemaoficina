package com.grupo54.autorepairshopsystem.application.service

import com.grupo54.autorepairshopsystem.application.dto.CreateVehicleCommand
import com.grupo54.autorepairshopsystem.application.dto.UpdateVehicleCommand
import com.grupo54.autorepairshopsystem.application.dto.VehicleFilter
import com.grupo54.autorepairshopsystem.domain.exception.CustomerNotFoundException
import com.grupo54.autorepairshopsystem.domain.exception.VehicleLicensePlateAlreadyExistsException
import com.grupo54.autorepairshopsystem.domain.exception.VehicleNotFoundException
import com.grupo54.autorepairshopsystem.domain.model.Customer
import com.grupo54.autorepairshopsystem.domain.model.Document
import com.grupo54.autorepairshopsystem.domain.model.LicensePlate
import com.grupo54.autorepairshopsystem.domain.model.Vehicle
import com.grupo54.autorepairshopsystem.domain.repository.VehicleRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FakeVehicleRepository : VehicleRepository {
    val store = LinkedHashMap<UUID, Vehicle>()

    override fun save(vehicle: Vehicle): Vehicle = vehicle.also { store[it.id] = it }

    override fun findActiveById(id: UUID): Vehicle? = store[id]?.takeIf { it.active }

    override fun findByLicensePlate(licensePlate: LicensePlate): Vehicle? =
        store.values.firstOrNull { it.licensePlate == licensePlate }

    override fun findAllActiveByCustomerId(customerId: UUID): List<Vehicle> =
        store.values.filter { it.active && it.customerId == customerId }

    override fun findAllActive(
        licensePlate: LicensePlate?,
        customerId: UUID?,
        brand: String?,
        model: String?,
    ): List<Vehicle> =
        store.values.filter { it.active }
            .filter { licensePlate == null || it.licensePlate == licensePlate }
            .filter { customerId == null || it.customerId == customerId }
            .filter { brand.isNullOrBlank() || it.brand.contains(brand.trim(), ignoreCase = true) }
            .filter { model.isNullOrBlank() || it.model.contains(model.trim(), ignoreCase = true) }
}

class VehicleAppServiceTest {
    private lateinit var vehicleRepo: FakeVehicleRepository
    private lateinit var customerRepo: FakeCustomerRepository
    private lateinit var service: VehicleAppService
    private lateinit var maria: Customer
    private lateinit var joao: Customer

    @BeforeEach
    fun setUp() {
        vehicleRepo = FakeVehicleRepository()
        customerRepo = FakeCustomerRepository()
        service = VehicleAppService(vehicleRepo, customerRepo)
        maria = customerRepo.save(Customer.create("Maria", Document.of("12345678909"), "m@x.com", "11999"))
        joao = customerRepo.save(Customer.create("Joao", Document.of("11222333000181"), "j@x.com", "11888"))
    }

    private fun createVehicle(
        customerId: UUID = maria.id,
        plate: String = "abc-1234",
        brand: String = "Toyota",
        model: String = "Corolla",
        year: Int = 2022,
    ) = service.create(CreateVehicleCommand(customerId, plate, brand, model, year))

    @Test
    fun `cria veiculo normalizando placa e recupera por id`() {
        val v = createVehicle(plate = "abc-1234")
        assertEquals("ABC1234", v.licensePlate.value)
        assertEquals(maria.id, v.customerId)
        assertEquals(v.id, service.findById(v.id).id)
    }

    @Test
    fun `create rejeita cliente inexistente ou inativo com 404`() {
        assertThrows<CustomerNotFoundException> { createVehicle(customerId = UUID.randomUUID()) }

        maria.deactivate()
        customerRepo.save(maria)
        assertThrows<CustomerNotFoundException> { createVehicle(customerId = maria.id) }
    }

    @Test
    fun `create rejeita placa duplicada em veiculo ativo ou inativo com 409`() {
        val v = createVehicle(plate = "ABC-1234")
        val activeEx = assertThrows<VehicleLicensePlateAlreadyExistsException> {
            createVehicle(customerId = joao.id, plate = "abc1234")
        }
        assertEquals("Já existe um veículo cadastrado com a placa ABC1234", activeEx.message)

        service.delete(v.id)
        val inactiveEx = assertThrows<VehicleLicensePlateAlreadyExistsException> {
            createVehicle(customerId = joao.id, plate = "ABC1234")
        }
        assertEquals("Já existe um veículo inativo cadastrado com a placa ABC1234", inactiveEx.message)
    }

    @Test
    fun `create rejeita placa invalida`() {
        assertThrows<IllegalArgumentException> { createVehicle(plate = "INVALIDA") }
    }

    @Test
    fun `findById lanca 404 para veiculo inexistente ou inativo`() {
        assertThrows<VehicleNotFoundException> { service.findById(UUID.randomUUID()) }
        val v = createVehicle()
        service.delete(v.id)
        assertThrows<VehicleNotFoundException> { service.findById(v.id) }
    }

    @Test
    fun `lista apenas ativos com filtros opcionais`() {
        val a = createVehicle(maria.id, "ABC-1234", "Toyota", "Corolla", 2022)
        createVehicle(joao.id, "ABC1D23", "Honda", "Civic", 2024)
        val removed = createVehicle(maria.id, "XYZ-9876", "Toyota", "Hilux", 2023)
        service.delete(removed.id)

        assertEquals(2, service.list().size)
        assertEquals(listOf(a.id), service.list(VehicleFilter(plate = "abc1234")).map { it.id })
        assertEquals(listOf(a.id), service.list(VehicleFilter(customerId = maria.id)).map { it.id })
        assertEquals(listOf(a.id), service.list(VehicleFilter(brand = "toy", model = "coro")).map { it.id })
        assertEquals(2, service.list(VehicleFilter(plate = "   ")).size)
        assertThrows<IllegalArgumentException> { service.list(VehicleFilter(plate = "invalida")) }
    }

    @Test
    fun `listByCustomerId retorna ativos do cliente e lanca 404 para cliente inexistente ou inativo`() {
        val v1 = createVehicle(maria.id, "ABC-1234")
        val v2 = createVehicle(maria.id, "ABC1D23")
        createVehicle(joao.id, "XYZ-9876")
        service.delete(v2.id)

        assertEquals(listOf(v1.id), service.listByCustomerId(maria.id).map { it.id })
        assertThrows<CustomerNotFoundException> { service.listByCustomerId(UUID.randomUUID()) }

        maria.deactivate()
        customerRepo.save(maria)
        assertThrows<CustomerNotFoundException> { service.listByCustomerId(maria.id) }
    }

    @Test
    fun `update atualiza dados mantendo propria placa e permite transferir proprietario`() {
        val v = createVehicle(maria.id, "ABC-1234", "Toyota", "Corolla", 2022)
        val updated = service.update(
            v.id,
            UpdateVehicleCommand(joao.id, "abc1234", "Toyota", "Corolla Altis", 2023),
        )

        assertEquals(joao.id, updated.customerId)
        assertEquals("ABC1234", updated.licensePlate.value)
        assertEquals("Corolla Altis", updated.model)
        assertEquals(2023, updated.year)
    }

    @Test
    fun `update rejeita placa de outro veiculo ativo ou inativo com 409`() {
        val a = createVehicle(maria.id, "ABC-1234")
        val b = createVehicle(joao.id, "ABC1D23")

        assertThrows<VehicleLicensePlateAlreadyExistsException> {
            service.update(a.id, UpdateVehicleCommand(maria.id, "ABC1D23", "Toyota", "Corolla", 2022))
        }

        service.delete(b.id)
        val inactiveEx = assertThrows<VehicleLicensePlateAlreadyExistsException> {
            service.update(a.id, UpdateVehicleCommand(maria.id, "ABC1D23", "Toyota", "Corolla", 2022))
        }
        assertEquals("Já existe um veículo inativo cadastrado com a placa ABC1D23", inactiveEx.message)
    }

    @Test
    fun `update lanca 404 para veiculo ou cliente destino inexistente ou inativo`() {
        assertThrows<VehicleNotFoundException> {
            service.update(UUID.randomUUID(), UpdateVehicleCommand(maria.id, "ABC1234", "Toyota", "Corolla", 2022))
        }

        val v = createVehicle(maria.id, "ABC-1234")
        assertThrows<CustomerNotFoundException> {
            service.update(v.id, UpdateVehicleCommand(UUID.randomUUID(), "ABC1234", "Toyota", "Corolla", 2022))
        }

        joao.deactivate()
        customerRepo.save(joao)
        assertThrows<CustomerNotFoundException> {
            service.update(v.id, UpdateVehicleCommand(joao.id, "ABC1234", "Toyota", "Corolla", 2022))
        }

        service.delete(v.id)
        assertThrows<VehicleNotFoundException> {
            service.update(v.id, UpdateVehicleCommand(maria.id, "ABC1234", "Toyota", "Corolla", 2022))
        }
    }

    @Test
    fun `delete executa soft delete independente sem alterar cliente e lanca 404 se ja inativo`() {
        val v = createVehicle(maria.id, "ABC-1234")
        service.delete(v.id)

        assertFalse(vehicleRepo.store.getValue(v.id).active)
        assertTrue(customerRepo.store.getValue(maria.id).active)
        assertThrows<VehicleNotFoundException> { service.delete(v.id) }
        assertThrows<VehicleNotFoundException> { service.delete(UUID.randomUUID()) }
    }
}
