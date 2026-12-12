package com.grupo54.autorepairshopsystem.domain.exception

/** Exceção base de domínio, sem dependência de HTTP/Spring. */
abstract class DomainException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)
