package com.grupo54.autorepairshopsystem.web.controller

import com.grupo54.autorepairshopsystem.application.dto.CustomerFilter
import com.grupo54.autorepairshopsystem.application.service.CustomerAppService
import com.grupo54.autorepairshopsystem.web.dto.CustomerRequest
import com.grupo54.autorepairshopsystem.web.dto.CustomerResponse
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
@RequestMapping("/api/customers")
@Tag(name = "Clientes", description = "Gerenciamento de clientes da oficina")
class CustomerController(private val service: CustomerAppService) {

    @PostMapping
    @Operation(summary = "Cadastra um cliente")
    @ApiResponses(
        ApiResponse(responseCode = "201", description = "Cliente criado"),
        ApiResponse(
            responseCode = "400",
            description = "Dados inválidos",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
        ApiResponse(
            responseCode = "409",
            description = "Documento já cadastrado",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
    )
    fun create(@Valid @RequestBody request: CustomerRequest): ResponseEntity<CustomerResponse> {
        val customer = service.create(request.toCreateCommand())
        val location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(customer.id).toUri()
        return ResponseEntity.created(location).body(CustomerResponse.from(customer))
    }

    @GetMapping
    @Operation(summary = "Lista clientes ativos, com filtros opcionais")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Lista de clientes"),
        ApiResponse(
            responseCode = "400",
            description = "Filtro inválido",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
    )
    fun list(
        @Parameter(description = "CPF/CNPJ com ou sem máscara") @RequestParam(required = false) document: String?,
        @Parameter(description = "Trecho do nome (case-insensitive)") @RequestParam(required = false) name: String?,
    ): List<CustomerResponse> =
        service.list(CustomerFilter(document, name)).map(CustomerResponse::from)

    @GetMapping("/{id}")
    @Operation(summary = "Consulta um cliente ativo por id")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Cliente encontrado"),
        ApiResponse(
            responseCode = "400",
            description = "Identificador inválido",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
        ApiResponse(
            responseCode = "404",
            description = "Cliente não encontrado",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
    )
    fun get(@PathVariable id: UUID): CustomerResponse = CustomerResponse.from(service.findById(id))

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um cliente ativo")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Cliente atualizado"),
        ApiResponse(
            responseCode = "400",
            description = "Dados inválidos",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
        ApiResponse(
            responseCode = "404",
            description = "Cliente não encontrado",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
        ApiResponse(
            responseCode = "409",
            description = "Documento já cadastrado",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
    )
    fun update(@PathVariable id: UUID, @Valid @RequestBody request: CustomerRequest): CustomerResponse =
        CustomerResponse.from(service.update(id, request.toUpdateCommand()))

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove (soft delete) um cliente")
    @ApiResponses(
        ApiResponse(responseCode = "204", description = "Cliente removido"),
        ApiResponse(
            responseCode = "404",
            description = "Cliente não encontrado",
            content = [Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = Schema(implementation = ProblemDetail::class))],
        ),
    )
    fun delete(@PathVariable id: UUID) = service.delete(id)
}
