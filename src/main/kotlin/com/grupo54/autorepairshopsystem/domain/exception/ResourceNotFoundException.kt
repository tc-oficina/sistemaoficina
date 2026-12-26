package com.grupo54.autorepairshopsystem.domain.exception

/** Recurso solicitado não existe (ou não está disponível). */
open class ResourceNotFoundException(message: String) : DomainException(message)
