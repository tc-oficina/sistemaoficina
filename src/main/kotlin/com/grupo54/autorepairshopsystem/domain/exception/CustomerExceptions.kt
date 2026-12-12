package com.grupo54.autorepairshopsystem.domain.exception

import java.util.UUID

class CustomerNotFoundException(id: UUID) : ResourceNotFoundException("Cliente não encontrado: $id")

class CustomerDocumentAlreadyExistsException(document: String, inactive: Boolean = false) :
    BusinessConflictException(
        if (inactive) "Já existe um cliente inativo cadastrado com o documento $document"
        else "Já existe um cliente cadastrado com o documento $document",
    )
