package com.grupo54.autorepairshopsystem.application.service

import com.grupo54.autorepairshopsystem.application.dto.CreateVehicleCommand
import com.grupo54.autorepairshopsystem.application.dto.UpdateVehicleCommand
import com.grupo54.autorepairshopsystem.application.dto.VehicleFilter
import com.grupo54.autorepairshopsystem.domain.exception.CustomerNotFoundException
import com.grupo54.autorepairshopsystem.domain.exception.VehicleLicensePlateAlreadyExistsException
import com.grupo54.autorepairshopsystem.domain.exception.VehicleNotFoundException
import com.grupo54.autorepairshopsystem.domain.model.LicensePlate
import com.grupo54.autorepairshopsystem.domain.model.Vehicle
import com.grupo54.autorepairshopsystem.domain.repository.CustomerRepository
import com.grupo54.autorepairshopsystem.domain.repository.VehicleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class VehicleAppService(
    private val vehicleRepository: VehicleRepository,
    private val customerRepository: CustomerRepository,
) {

    fun create(command: CreateVehicleCommand): Vehicle {
        val plate = LicensePlate.of(command.licensePlate)
        ensureActiveCustomer(command.customerId)
        vehicleRepository.findByLicensePlate(plate)?.let {
            throw VehicleLicensePlateAlreadyExistsException(plate.value, inactive = !it.active)
        }
        return vehicleRepository.save(
            Vehicle.create(command.customerId, plate, command.brand, command.model, command.year),
        )
    }

    @Transactional(readOnly = true)
    fun findById(id: UUID): Vehicle = vehicleRepository.findActiveById(id) ?: throw VehicleNotFoundException(id)

    @Transactional(readOnly = true)
    fun list(filter: VehicleFilter = VehicleFilter()): List<Vehicle> {
        val plate = filter.plate?.takeIf { it.isNotBlank() }?.let { LicensePlate.of(it) }
        return vehicleRepository.findAllActive(plate, filter.customerId, filter.brand, filter.model)
    }

    @Transactional(readOnly = true)
    fun listByCustomerId(customerId: UUID): List<Vehicle> {
        ensureActiveCustomer(customerId)
        return vehicleRepository.findAllActiveByCustomerId(customerId)
    }

    fun update(id: UUID, command: UpdateVehicleCommand): Vehicle {
        val vehicle = findById(id)
        val plate = LicensePlate.of(command.licensePlate)
        ensureActiveCustomer(command.customerId)
        vehicleRepository.findByLicensePlate(plate)?.takeIf { it.id != id }?.let {
            throw VehicleLicensePlateAlreadyExistsException(plate.value, inactive = !it.active)
        }
        vehicle.update(command.customerId, plate, command.brand, command.model, command.year)
        return vehicleRepository.save(vehicle)
    }

    fun delete(id: UUID) {
        val vehicle = findById(id)
        vehicle.deactivate()
        vehicleRepository.save(vehicle)
    }

    private fun ensureActiveCustomer(customerId: UUID) {
        if (customerRepository.findActiveById(customerId) == null) {
            throw CustomerNotFoundException(customerId)
        }
    }
}
