package com.grupo54.autorepairshopsystem.web.dto

import com.grupo54.autorepairshopsystem.application.dto.CreateCustomerCommand
import com.grupo54.autorepairshopsystem.application.dto.UpdateCustomerCommand
import com.grupo54.autorepairshopsystem.domain.model.Customer
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

@Schema(description = "Dados para criação ou atualização de cliente")
data class CustomerRequest(
    @field:Schema(description = "Nome ou razão social", example = "Maria Silva")
    @field:NotBlank(message = "Nome é obrigatório")
    @field:Size(max = 150, message = "Nome deve ter no máximo 150 caracteres")
    val name: String?,
    @field:Schema(description = "CPF ou CNPJ, com ou sem máscara", example = "123.456.789-09")
    @field:NotBlank(message = "Documento é obrigatório")
    val document: String?,
    @field:Schema(description = "E-mail de contato", example = "maria@example.com")
    @field:NotBlank(message = "E-mail é obrigatório")
    @field:Email(message = "E-mail inválido")
    @field:Size(max = 150, message = "E-mail deve ter no máximo 150 caracteres")
    val email: String?,
    @field:Schema(description = "Telefone de contato", example = "11999999999")
    @field:NotBlank(message = "Telefone é obrigatório")
    @field:Size(max = 20, message = "Telefone deve ter no máximo 20 caracteres")
    val phone: String?,
) {
    fun toCreateCommand() = CreateCustomerCommand(
        name = requireNotNull(name) { "Nome é obrigatório" },
        document = requireNotNull(document) { "Documento é obrigatório" },
        email = requireNotNull(email) { "E-mail é obrigatório" },
        phone = requireNotNull(phone) { "Telefone é obrigatório" },
    )

    fun toUpdateCommand() = UpdateCustomerCommand(
        name = requireNotNull(name) { "Nome é obrigatório" },
        document = requireNotNull(document) { "Documento é obrigatório" },
        email = requireNotNull(email) { "E-mail é obrigatório" },
        phone = requireNotNull(phone) { "Telefone é obrigatório" },
    )
}

@Schema(description = "Cliente")
data class CustomerResponse(
    val id: UUID,
    val name: String,
    @field:Schema(description = "Documento normalizado (sem máscara)", example = "12345678909")
    val document: String,
    @field:Schema(description = "Tipo do documento", allowableValues = ["CPF", "CNPJ"])
    val documentType: String,
    val email: String,
    val phone: String,
    val active: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun from(c: Customer) = CustomerResponse(
            c.id, c.name, c.document.number, c.document.type.name, c.email, c.phone, c.active, c.createdAt, c.updatedAt,
        )
    }
}
