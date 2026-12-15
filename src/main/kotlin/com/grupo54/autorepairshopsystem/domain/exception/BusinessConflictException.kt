package com.grupo54.autorepairshopsystem.domain.exception

/** Operação conflita com o estado atual (ex.: unicidade violada). */
open class BusinessConflictException(message: String) : DomainException(message)
