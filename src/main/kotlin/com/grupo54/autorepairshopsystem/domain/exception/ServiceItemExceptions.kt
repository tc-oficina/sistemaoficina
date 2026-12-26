package com.grupo54.autorepairshopsystem.domain.exception

import java.util.UUID

class ServiceItemNotFoundException(id: UUID) : ResourceNotFoundException("Serviço não encontrado: $id")

class ServiceItemNameAlreadyExistsException(name: String, inactive: Boolean = false) :
    BusinessConflictException(
        if (inactive) "Já existe um serviço inativo cadastrado com o nome $name"
        else "Já existe um serviço cadastrado com o nome $name",
    )
