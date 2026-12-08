// Database table for vehicles.
package com.vehiclerent.vehicle

import com.vehiclerent.user.UsersTable
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.LongIdTable

/**
 * Table `vehicles`: single-table inheritance.
 *
 * [type] is the discriminator. The car columns are filled only for cars; [details] holds the one
 * value of bike, motor and other vehicles.
 */
object VehiclesTable : LongIdTable("vehicles") {
    val ownerId = reference("owner_id", UsersTable, onDelete = ReferenceOption.CASCADE)
    val type = varchar("type", 16)
    val name = varchar("name", 64)
    val brand = varchar("brand", 64)
    val model = varchar("model", 64)
    val pricePerDay = decimal("price_per_day", 10, 2)
    val status = varchar("status", 16)
    val pickupAddress = varchar("pickup_address", 255)
    val pickupLatitude = double("pickup_latitude")
    val pickupLongitude = double("pickup_longitude")
    val minimumRenterAge = varchar("minimum_renter_age", 16)
    val deductible = decimal("deductible", 10, 2)
    val details = varchar("details", 255).nullable()
    // Car-only columns (null for other types).
    val seats = integer("seats").nullable()
    val doors = integer("doors").nullable()
    val fuelType = varchar("fuel_type", 16).nullable()
    val transmission = varchar("transmission", 16).nullable()
    val hasTowHitch = bool("has_tow_hitch").nullable()
    val licensePlate = varchar("license_plate", 16).nullable()
    val odometerKm = integer("odometer_km").nullable()
}
