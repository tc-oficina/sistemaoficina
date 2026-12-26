package com.grupo54.autorepairshopsystem.web.controller

import com.grupo54.autorepairshopsystem.application.dto.VehicleFilter
import com.grupo54.autorepairshopsystem.application.service.VehicleAppService
import com.grupo54.autorepairshopsystem.web.dto.VehicleRequest
import com.grupo54.autorepairshopsystem.web.dto.VehicleResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import java.util.UUID

@RestController
@RequestMapping("/api")
@Tag(name = "Veículos", description = "Gerenciamento de veículos da oficina")
class VehicleController(private val service: VehicleAppService) {

    @PostMapping("/vehicles")
    @Operation(summary = "Cadastra um veículo vinculado a um cliente ativo")
    @ApiResponses(
        ApiResponse(responseCode = "201", description = "Veículo criado"),
        ApiResponse(
            responseCode = "400",
            description = "Dados ou placa inválidos",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
        ApiResponse(
            responseCode = "404",
            description = "Cliente proprietário não encontrado ou inativo",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
        ApiResponse(
            responseCode = "409",
            description = "Placa já cadastrada",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
    )
    fun create(@Valid @RequestBody request: VehicleRequest): ResponseEntity<VehicleResponse> {
        val vehicle = service.create(request.toCreateCommand())
        val location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(vehicle.id).toUri()
        return ResponseEntity.created(location).body(VehicleResponse.from(vehicle))
    }

    @GetMapping("/vehicles")
    @Operation(summary = "Lista veículos ativos, com filtros opcionais")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Lista de veículos ativos"),
        ApiResponse(
            responseCode = "400",
            description = "Filtro inválido",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
    )
    fun list(
        @Parameter(description = "Placa no padrão antigo ou Mercosul, com ou sem hífen")
        @RequestParam(required = false) plate: String?,
        @Parameter(description = "UUID do cliente proprietário")
        @RequestParam(required = false) customerId: UUID?,
        @Parameter(description = "Trecho da marca (case-insensitive)")
        @RequestParam(required = false) brand: String?,
        @Parameter(description = "Trecho do modelo (case-insensitive)")
        @RequestParam(required = false) model: String?,
    ): List<VehicleResponse> =
        service.list(VehicleFilter(plate, customerId, brand, model)).map(VehicleResponse::from)

    @GetMapping("/vehicles/{id}")
    @Operation(summary = "Consulta um veículo ativo por id")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Veículo encontrado"),
        ApiResponse(
            responseCode = "400",
            description = "Identificador inválido",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
        ApiResponse(
            responseCode = "404",
            description = "Veículo não encontrado",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
    )
    fun get(@PathVariable id: UUID): VehicleResponse = VehicleResponse.from(service.findById(id))

    @GetMapping("/customers/{id}/vehicles")
    @Operation(summary = "Lista veículos ativos vinculados a um cliente ativo")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Lista de veículos ativos do cliente"),
        ApiResponse(
            responseCode = "400",
            description = "Identificador inválido",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
        ApiResponse(
            responseCode = "404",
            description = "Cliente não encontrado ou inativo",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
    )
    fun listByCustomer(@PathVariable id: UUID): List<VehicleResponse> =
        service.listByCustomerId(id).map(VehicleResponse::from)

    @PutMapping("/vehicles/{id}")
    @Operation(summary = "Atualiza um veículo ativo (incluindo transferência de proprietário)")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Veículo atualizado"),
        ApiResponse(
            responseCode = "400",
            description = "Dados ou placa inválidos",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
        ApiResponse(
            responseCode = "404",
            description = "Veículo ou cliente proprietário não encontrado",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
        ApiResponse(
            responseCode = "409",
            description = "Placa já cadastrada",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
    )
    fun update(@PathVariable id: UUID, @Valid @RequestBody request: VehicleRequest): VehicleResponse =
        VehicleResponse.from(service.update(id, request.toUpdateCommand()))

    @DeleteMapping("/vehicles/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove (soft delete) um veículo")
    @ApiResponses(
        ApiResponse(responseCode = "204", description = "Veículo removido"),
        ApiResponse(
            responseCode = "400",
            description = "Identificador inválido",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
        ApiResponse(
            responseCode = "404",
            description = "Veículo não encontrado",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
    )
    fun delete(@PathVariable id: UUID) = service.delete(id)
}
