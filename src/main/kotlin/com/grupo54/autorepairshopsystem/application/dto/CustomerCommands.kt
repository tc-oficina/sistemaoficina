package com.grupo54.autorepairshopsystem.application.dto

data class CreateCustomerCommand(
    val name: String,
    val document: String,
    val email: String,
    val phone: String,
)

data class UpdateCustomerCommand(
    val name: String,
    val document: String,
    val email: String,
    val phone: String,
)

data class CustomerFilter(
    val document: String? = null,
    val name: String? = null,
)
