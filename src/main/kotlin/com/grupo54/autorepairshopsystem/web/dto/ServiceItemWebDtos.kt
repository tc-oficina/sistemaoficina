package com.grupo54.autorepairshopsystem.web.dto

import com.grupo54.autorepairshopsystem.application.dto.CreateServiceItemCommand
import com.grupo54.autorepairshopsystem.application.dto.UpdateServiceItemCommand
import com.grupo54.autorepairshopsystem.domain.model.ServiceItem
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Schema(description = "Dados para criação ou atualização de serviço")
data class ServiceItemRequest(
    @field:Schema(description = "Nome do serviço (único)", example = "Troca de óleo")
    @field:NotBlank(message = "Nome é obrigatório")
    @field:Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    val name: String?,
    @field:Schema(description = "Descrição do serviço (opcional)", example = "Troca do óleo do motor e do filtro")
    @field:Size(max = 500, message = "Descrição deve ter no máximo 500 caracteres")
    val description: String?,
    @field:Schema(description = "Preço de referência em reais", example = "150.00")
    @field:NotNull(message = "Preço é obrigatório")
    @field:DecimalMin(value = "0.01", message = "Preço deve ser maior que zero")
    @field:Digits(integer = 8, fraction = 2, message = "Preço deve ter no máximo 8 dígitos inteiros e 2 casas decimais")
    val price: BigDecimal?,
) {
    fun toCreateCommand() = CreateServiceItemCommand(
        name = requireNotNull(name) { "Nome é obrigatório" },
        description = description,
        price = requireNotNull(price) { "Preço é obrigatório" },
    )

    fun toUpdateCommand() = UpdateServiceItemCommand(
        name = requireNotNull(name) { "Nome é obrigatório" },
        description = description,
        price = requireNotNull(price) { "Preço é obrigatório" },
    )
}

@Schema(description = "Serviço oferecido pela oficina")
data class ServiceItemResponse(
    val id: UUID,
    val name: String,
    val description: String?,
    @field:Schema(description = "Preço de referência em reais", example = "150.00")
    val price: BigDecimal,
    val active: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun from(s: ServiceItem) = ServiceItemResponse(
            id = s.id,
            name = s.name,
            description = s.description,
            price = s.price,
            active = s.active,
            createdAt = s.createdAt,
            updatedAt = s.updatedAt,
        )
    }
}
