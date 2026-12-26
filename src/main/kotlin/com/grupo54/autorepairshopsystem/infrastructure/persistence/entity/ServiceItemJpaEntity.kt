package com.grupo54.autorepairshopsystem.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "service_items")
class ServiceItemJpaEntity(
    @Id
    @Column(name = "id")
    var id: UUID,
    @Column(name = "name", nullable = false, length = 100)
    var name: String,
    @Column(name = "description", length = 500)
    var description: String?,
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    var price: BigDecimal,
    @Column(name = "active", nullable = false)
    var active: Boolean,
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant,
    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant,
)
