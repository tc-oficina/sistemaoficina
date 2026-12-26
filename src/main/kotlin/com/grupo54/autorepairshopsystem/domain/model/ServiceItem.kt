package com.grupo54.autorepairshopsystem.domain.model

import com.grupo54.autorepairshopsystem.domain.exception.BusinessRuleException
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/** Aggregate Root do contexto de Cadastro: serviço oferecido pela oficina (catálogo), com preço de referência. */
class ServiceItem(
    val id: UUID,
    name: String,
    description: String?,
    price: BigDecimal,
    active: Boolean,
    val createdAt: Instant,
    updatedAt: Instant,
) {
    var name: String = name
        private set
    var description: String? = description
        private set
    var price: BigDecimal = price
        private set
    var active: Boolean = active
        private set
    var updatedAt: Instant = updatedAt
        private set

    init {
        validate(name, description, price)
        assign(name, description, price)
    }

    fun update(name: String, description: String?, price: BigDecimal, now: Instant = Instant.now()) {
        if (!active) throw BusinessRuleException("Não é possível atualizar um serviço inativo")
        validate(name, description, price)
        assign(name, description, price)
        this.updatedAt = now
    }

    fun deactivate(now: Instant = Instant.now()) {
        if (!active) return
        active = false
        updatedAt = now
    }

    private fun assign(name: String, description: String?, price: BigDecimal) {
        this.name = name.trim()
        this.description = description?.trim()?.ifEmpty { null }
        this.price = price.setScale(PRICE_SCALE)
    }

    override fun equals(other: Any?): Boolean = this === other || (other is ServiceItem && other.id == id)

    override fun hashCode(): Int = id.hashCode()

    companion object {
        const val NAME_MAX = 100
        const val DESCRIPTION_MAX = 500
        const val PRICE_SCALE = 2
        val PRICE_MAX = BigDecimal("99999999.99")

        fun create(name: String, description: String?, price: BigDecimal, now: Instant = Instant.now()): ServiceItem =
            ServiceItem(UUID.randomUUID(), name, description, price, true, now, now)

        private fun validate(name: String, description: String?, price: BigDecimal) {
            require(name.isNotBlank()) { "Nome é obrigatório" }
            require(name.trim().length <= NAME_MAX) { "Nome deve ter no máximo $NAME_MAX caracteres" }
            require((description?.trim()?.length ?: 0) <= DESCRIPTION_MAX) {
                "Descrição deve ter no máximo $DESCRIPTION_MAX caracteres"
            }
            require(price > BigDecimal.ZERO) { "Preço deve ser maior que zero" }
            require(price <= PRICE_MAX) { "Preço deve ser no máximo $PRICE_MAX" }
            require(price.stripTrailingZeros().scale() <= PRICE_SCALE) {
                "Preço deve ter no máximo $PRICE_SCALE casas decimais"
            }
        }
    }
}
