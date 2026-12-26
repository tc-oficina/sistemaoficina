package com.grupo54.autorepairshopsystem.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "customers")
class CustomerJpaEntity(
    @Id
    @Column(name = "id")
    var id: UUID,
    @Column(name = "name", nullable = false, length = 150)
    var name: String,
    @Column(name = "document", nullable = false, length = 14, unique = true)
    var document: String,
    @Column(name = "document_type", nullable = false, length = 4)
    var documentType: String,
    @Column(name = "email", nullable = false, length = 150)
    var email: String,
    @Column(name = "phone", nullable = false, length = 20)
    var phone: String,
    @Column(name = "active", nullable = false)
    var active: Boolean,
    @Column(name = "created_at", nullable = false)
    var createdAt: Instant,
    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant,
)
