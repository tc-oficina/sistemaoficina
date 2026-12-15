package com.grupo54.autorepairshopsystem.domain.model

import java.time.Instant
import java.util.UUID

/** Aggregate Root do contexto de Cadastro. */
class Customer(
    val id: UUID,
    name: String,
    document: Document,
    email: String,
    phone: String,
    active: Boolean,
    val createdAt: Instant,
    updatedAt: Instant,
) {
    var name: String = name
        private set
    var document: Document = document
        private set
    var email: String = email
        private set
    var phone: String = phone
        private set
    var active: Boolean = active
        private set
    var updatedAt: Instant = updatedAt
        private set

    init {
        validate(name, email, phone)
        this.name = name.trim()
        this.email = email.trim()
        this.phone = phone.trim()
    }

    fun update(name: String, document: Document, email: String, phone: String, now: Instant = Instant.now()) {
        validate(name, email, phone)
        this.name = name.trim()
        this.document = document
        this.email = email.trim()
        this.phone = phone.trim()
        this.updatedAt = now
    }

    fun deactivate(now: Instant = Instant.now()) {
        active = false
        updatedAt = now
    }

    override fun equals(other: Any?): Boolean = this === other || (other is Customer && other.id == id)

    override fun hashCode(): Int = id.hashCode()

    companion object {
        private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
        const val NAME_MAX = 150
        const val EMAIL_MAX = 150
        const val PHONE_MAX = 20

        fun create(name: String, document: Document, email: String, phone: String, now: Instant = Instant.now()): Customer =
            Customer(UUID.randomUUID(), name, document, email, phone, true, now, now)

        private fun validate(name: String, email: String, phone: String) {
            require(name.isNotBlank()) { "Nome é obrigatório" }
            require(name.trim().length <= NAME_MAX) { "Nome deve ter no máximo $NAME_MAX caracteres" }
            val e = email.trim()
            require(e.isNotEmpty()) { "E-mail é obrigatório" }
            require(e.length <= EMAIL_MAX && EMAIL_REGEX.matches(e)) { "E-mail inválido" }
            val p = phone.trim()
            require(p.isNotEmpty()) { "Telefone é obrigatório" }
            require(p.length <= PHONE_MAX) { "Telefone deve ter no máximo $PHONE_MAX caracteres" }
        }
    }
}
