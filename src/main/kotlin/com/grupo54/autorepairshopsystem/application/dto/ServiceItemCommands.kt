package com.grupo54.autorepairshopsystem.application.dto

import java.math.BigDecimal

data class CreateServiceItemCommand(
    val name: String,
    val description: String?,
    val price: BigDecimal,
)

data class UpdateServiceItemCommand(
    val name: String,
    val description: String?,
    val price: BigDecimal,
)

data class ServiceItemFilter(
    val name: String? = null,
)
