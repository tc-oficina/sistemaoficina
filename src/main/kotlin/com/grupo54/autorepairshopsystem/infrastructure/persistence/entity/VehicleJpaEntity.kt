package com.grupo54.autorepairshopsystem.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "vehicles")
class VehicleJpaEntity(
    @Id
    @Column(name = "id")
    var id: UUID,
    @Column(name = "customer_id", nullable = false)
    var customerId: UUID,
    @Column(name = "license_plate", nullable = false, length = 7, unique = true)
    var licensePlate: String,
    @Column(name = "brand", nullable = false, length = 100)
    var brand: String,
    @Column(name = "model", nullable = false, length = 100)
    var model: String,
    @Column(name = "year", nullable = false)
    var year: Int,
    @Column(name = "active", nullable = false)
    var active: Boolean,
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant,
    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant,
)
