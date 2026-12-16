package com.grupo54.autorepairshopsystem.infrastructure.persistence.repository

import com.grupo54.autorepairshopsystem.domain.model.LicensePlate
import com.grupo54.autorepairshopsystem.domain.model.Vehicle
import com.grupo54.autorepairshopsystem.domain.repository.VehicleRepository
import com.grupo54.autorepairshopsystem.infrastructure.persistence.entity.VehicleJpaEntity
import com.grupo54.autorepairshopsystem.infrastructure.persistence.mapper.VehiclePersistenceMapper
import jakarta.persistence.criteria.Predicate
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
import org.springframework.data.jpa.repository.query.EscapeCharacter
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class VehicleRepositoryImpl(
    private val jpa: VehicleJpaRepository,
    private val mapper: VehiclePersistenceMapper,
) : VehicleRepository {

    override fun save(vehicle: Vehicle): Vehicle =
        mapper.toDomain(jpa.saveAndFlush(mapper.toEntity(vehicle)))

    override fun findActiveById(id: UUID): Vehicle? =
        jpa.findByIdAndActiveTrue(id)?.let(mapper::toDomain)

    override fun findByLicensePlate(licensePlate: LicensePlate): Vehicle? =
        jpa.findByLicensePlate(licensePlate.value)?.let(mapper::toDomain)

    override fun findAllActiveByCustomerId(customerId: UUID): List<Vehicle> =
        jpa.findByCustomerIdAndActiveTrueOrderByBrandAscModelAscLicensePlateAsc(customerId).map(mapper::toDomain)

    override fun findAllActive(
        licensePlate: LicensePlate?,
        customerId: UUID?,
        brand: String?,
        model: String?,
    ): List<Vehicle> {
        val brandTerm = brand?.trim()?.ifBlank { null }
        val modelTerm = model?.trim()?.ifBlank { null }

        val spec = Specification<VehicleJpaEntity> { root, _, cb ->
            val esc = EscapeCharacter.DEFAULT
            val predicates = mutableListOf<Predicate>(cb.isTrue(root.get("active")))
            licensePlate?.let { predicates += cb.equal(root.get<String>("licensePlate"), it.value) }
            customerId?.let { predicates += cb.equal(root.get<UUID>("customerId"), it) }
            brandTerm?.let {
                predicates += cb.like(cb.lower(root.get("brand")), "%${esc.escape(it.lowercase())}%", esc.escapeCharacter)
            }
            modelTerm?.let {
                predicates += cb.like(cb.lower(root.get("model")), "%${esc.escape(it.lowercase())}%", esc.escapeCharacter)
            }
            cb.and(*predicates.toTypedArray())
        }

        return jpa.findAll(spec, Sort.by("brand", "model", "licensePlate")).map(mapper::toDomain)
    }
}
