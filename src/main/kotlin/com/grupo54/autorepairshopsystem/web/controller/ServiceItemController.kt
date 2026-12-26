package com.grupo54.autorepairshopsystem.web.controller

import com.grupo54.autorepairshopsystem.application.dto.ServiceItemFilter
import com.grupo54.autorepairshopsystem.application.service.ServiceItemAppService
import com.grupo54.autorepairshopsystem.web.dto.ServiceItemRequest
import com.grupo54.autorepairshopsystem.web.dto.ServiceItemResponse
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
@RequestMapping("/api/services")
@Tag(name = "Serviços", description = "Gerenciamento do catálogo de serviços da oficina")
class ServiceItemController(private val service: ServiceItemAppService) {

    @PostMapping
    @Operation(summary = "Cadastra um serviço")
    @ApiResponses(
        ApiResponse(responseCode = "201", description = "Serviço criado"),
        ApiResponse(
            responseCode = "400",
            description = "Dados inválidos",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
        ApiResponse(
            responseCode = "409",
            description = "Nome já cadastrado",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
    )
    fun create(@Valid @RequestBody request: ServiceItemRequest): ResponseEntity<ServiceItemResponse> {
        val serviceItem = service.create(request.toCreateCommand())
        val location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(serviceItem.id).toUri()
        return ResponseEntity.created(location).body(ServiceItemResponse.from(serviceItem))
    }

    @GetMapping
    @Operation(summary = "Lista serviços ativos, com filtro opcional por nome")
    @ApiResponses(ApiResponse(responseCode = "200", description = "Lista de serviços ativos"))
    fun list(
        @Parameter(description = "Trecho do nome (case-insensitive)") @RequestParam(required = false) name: String?,
    ): List<ServiceItemResponse> =
        service.list(ServiceItemFilter(name)).map(ServiceItemResponse::from)

    @GetMapping("/{id}")
    @Operation(summary = "Consulta um serviço ativo por id")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Serviço encontrado"),
        ApiResponse(
            responseCode = "400",
            description = "Identificador inválido",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
        ApiResponse(
            responseCode = "404",
            description = "Serviço não encontrado",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
    )
    fun get(@PathVariable id: UUID): ServiceItemResponse = ServiceItemResponse.from(service.findById(id))

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um serviço ativo")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Serviço atualizado"),
        ApiResponse(
            responseCode = "400",
            description = "Dados inválidos",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
        ApiResponse(
            responseCode = "404",
            description = "Serviço não encontrado",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
        ApiResponse(
            responseCode = "409",
            description = "Nome já cadastrado",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
    )
    fun update(@PathVariable id: UUID, @Valid @RequestBody request: ServiceItemRequest): ServiceItemResponse =
        ServiceItemResponse.from(service.update(id, request.toUpdateCommand()))

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove (soft delete) um serviço")
    @ApiResponses(
        ApiResponse(responseCode = "204", description = "Serviço removido"),
        ApiResponse(
            responseCode = "400",
            description = "Identificador inválido",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
        ApiResponse(
            responseCode = "404",
            description = "Serviço não encontrado",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
    )
    fun delete(@PathVariable id: UUID) = service.delete(id)
}
