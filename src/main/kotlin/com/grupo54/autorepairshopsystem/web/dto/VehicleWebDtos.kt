package com.grupo54.autorepairshopsystem.web.dto

import com.grupo54.autorepairshopsystem.application.dto.CreateVehicleCommand
import com.grupo54.autorepairshopsystem.application.dto.UpdateVehicleCommand
import com.grupo54.autorepairshopsystem.domain.model.Vehicle
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

@Schema(description = "Dados para criação ou atualização de veículo")
data class VehicleRequest(
    @field:Schema(description = "Identificador UUID do cliente proprietário ativo", example = "550e8400-e29b-41d4-a716-446655440000")
    @field:NotNull(message = "Cliente é obrigatório")
    val customerId: UUID?,
    @field:Schema(description = "Placa brasileira no padrão antigo (ABC-1234) ou Mercosul (ABC1D23)", example = "ABC-1234")
    @field:NotBlank(message = "Placa é obrigatória")
    val licensePlate: String?,
    @field:Schema(description = "Marca do veículo", example = "Toyota")
    @field:NotBlank(message = "Marca é obrigatória")
    @field:Size(max = 100, message = "Marca deve ter no máximo 100 caracteres")
    val brand: String?,
    @field:Schema(description = "Modelo do veículo", example = "Corolla")
    @field:NotBlank(message = "Modelo é obrigatório")
    @field:Size(max = 100, message = "Modelo deve ter no máximo 100 caracteres")
    val model: String?,
    @field:Schema(description = "Ano de fabricação/modelo (entre 1900 e ano atual + 1)", example = "2022")
    @field:NotNull(message = "Ano é obrigatório")
    @field:Min(value = 1900, message = "Ano deve ser maior ou igual a 1900")
    val year: Int?,
) {
    fun toCreateCommand() = CreateVehicleCommand(
        customerId = requireNotNull(customerId) { "Cliente é obrigatório" },
        licensePlate = requireNotNull(licensePlate) { "Placa é obrigatória" },
        brand = requireNotNull(brand) { "Marca é obrigatória" },
        model = requireNotNull(model) { "Modelo é obrigatório" },
        year = requireNotNull(year) { "Ano é obrigatório" },
    )

    fun toUpdateCommand() = UpdateVehicleCommand(
        customerId = requireNotNull(customerId) { "Cliente é obrigatório" },
        licensePlate = requireNotNull(licensePlate) { "Placa é obrigatória" },
        brand = requireNotNull(brand) { "Marca é obrigatória" },
        model = requireNotNull(model) { "Modelo é obrigatório" },
        year = requireNotNull(year) { "Ano é obrigatório" },
    )
}

@Schema(description = "Veículo (sem exposição de dados pessoais sensíveis do cliente)")
data class VehicleResponse(
    val id: UUID,
    @field:Schema(description = "Identificador UUID do cliente proprietário")
    val customerId: UUID,
    @field:Schema(description = "Placa normalizada em maiúsculas e sem hífen", example = "ABC1234")
    val licensePlate: String,
    val brand: String,
    val model: String,
    val year: Int,
    val active: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun from(v: Vehicle) = VehicleResponse(
            id = v.id,
            customerId = v.customerId,
            licensePlate = v.licensePlate.value,
            brand = v.brand,
            model = v.model,
            year = v.year,
            active = v.active,
            createdAt = v.createdAt,
            updatedAt = v.updatedAt,
        )
    }
}
