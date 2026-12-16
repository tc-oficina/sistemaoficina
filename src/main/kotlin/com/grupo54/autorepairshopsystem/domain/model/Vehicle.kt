package com.grupo54.autorepairshopsystem.domain.model

import com.grupo54.autorepairshopsystem.domain.exception.BusinessRuleException
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID

/** Aggregate Root do contexto de Cadastro, independente de Customer (referência apenas por customerId). */
class Vehicle(
    val id: UUID,
    customerId: UUID,
    licensePlate: LicensePlate,
    brand: String,
    model: String,
    year: Int,
    active: Boolean,
    val createdAt: Instant,
    updatedAt: Instant,
) {
    var customerId: UUID = customerId
        private set
    var licensePlate: LicensePlate = licensePlate
        private set
    var brand: String = brand
        private set
    var model: String = model
        private set
    var year: Int = year
        private set
    var active: Boolean = active
        private set
    var updatedAt: Instant = updatedAt
        private set

    init {
        validate(brand, model, year, updatedAt)
        this.brand = brand.trim()
        this.model = model.trim()
    }

    fun update(
        customerId: UUID,
        licensePlate: LicensePlate,
        brand: String,
        model: String,
        year: Int,
        now: Instant = Instant.now(),
    ) {
        if (!active) throw BusinessRuleException("Não é possível atualizar um veículo inativo")
        validate(brand, model, year, now)
        this.customerId = customerId
        this.licensePlate = licensePlate
        this.brand = brand.trim()
        this.model = model.trim()
        this.year = year
        this.updatedAt = now
    }

    fun deactivate(now: Instant = Instant.now()) {
        if (!active) return
        active = false
        updatedAt = now
    }

    override fun equals(other: Any?): Boolean = this === other || (other is Vehicle && other.id == id)

    override fun hashCode(): Int = id.hashCode()

    companion object {
        const val BRAND_MAX = 100
        const val MODEL_MAX = 100
        const val MIN_YEAR = 1900

        fun maxYear(now: Instant = Instant.now()): Int = now.atZone(ZoneOffset.UTC).year + 1

        fun create(
            customerId: UUID,
            licensePlate: LicensePlate,
            brand: String,
            model: String,
            year: Int,
            now: Instant = Instant.now(),
        ): Vehicle = Vehicle(UUID.randomUUID(), customerId, licensePlate, brand, model, year, true, now, now)

        private fun validate(brand: String, model: String, year: Int, referenceTime: Instant) {
            val b = brand.trim()
            require(b.isNotEmpty()) { "Marca é obrigatória" }
            require(b.length <= BRAND_MAX) { "Marca deve ter no máximo $BRAND_MAX caracteres" }

            val m = model.trim()
            require(m.isNotEmpty()) { "Modelo é obrigatório" }
            require(m.length <= MODEL_MAX) { "Modelo deve ter no máximo $MODEL_MAX caracteres" }

            val upperYear = maxYear(referenceTime)
            require(year in MIN_YEAR..upperYear) { "Ano deve estar entre $MIN_YEAR e $upperYear" }
        }
    }
}
