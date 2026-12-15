package com.grupo54.autorepairshopsystem.web.exception

import com.grupo54.autorepairshopsystem.domain.exception.BusinessConflictException
import com.grupo54.autorepairshopsystem.domain.exception.BusinessRuleException
import com.grupo54.autorepairshopsystem.domain.exception.ResourceNotFoundException
import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@RestControllerAdvice
class GlobalExceptionHandler : ResponseEntityExceptionHandler() {
    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(ResourceNotFoundException::class)
    fun notFound(ex: ResourceNotFoundException) = problem(HttpStatus.NOT_FOUND, ex.message)

    @ExceptionHandler(BusinessConflictException::class)
    fun conflict(ex: BusinessConflictException) = problem(HttpStatus.CONFLICT, ex.message)

    @ExceptionHandler(BusinessRuleException::class)
    fun businessRule(ex: BusinessRuleException) = problem(HttpStatus.UNPROCESSABLE_ENTITY, ex.message)

    @ExceptionHandler(IllegalArgumentException::class)
    fun badRequest(ex: IllegalArgumentException) = problem(HttpStatus.BAD_REQUEST, ex.message)

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun integrity(ex: DataIntegrityViolationException): ResponseEntity<Any> {
        log.warn("Violação de integridade", ex)
        return problem(HttpStatus.CONFLICT, "Violação de integridade dos dados (registro duplicado)")
    }

    @ExceptionHandler(Exception::class)
    fun fallback(ex: Exception): ResponseEntity<Any> {
        log.error("Erro inesperado", ex)
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno do servidor")
    }

    override fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        val detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Dados da requisição inválidos")
        detail.setProperty(
            "errors",
            ex.bindingResult.fieldErrors.map { mapOf("field" to it.field, "message" to (it.defaultMessage ?: "inválido")) },
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(detail)
    }

    private fun problem(status: HttpStatus, message: String?): ResponseEntity<Any> =
        ResponseEntity.status(status).body(ProblemDetail.forStatusAndDetail(status, message ?: status.reasonPhrase))
}
