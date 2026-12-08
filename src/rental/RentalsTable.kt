// Table `rentals`.
package com.vehiclerent.rental

import com.vehiclerent.user.UsersTable
import com.vehiclerent.vehicle.VehiclesTable
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.LongIdTable
import org.jetbrains.exposed.v1.javatime.datetime

/**
 * Table `rentals`.
 *
 * The vehicle foreign key is `RESTRICT`: a vehicle with rentals cannot be deleted.
 * `pickup_address` and the coordinates are copied from the vehicle when the owner confirms,
 * so a later change of the vehicle does not change an existing rental.
 */
object RentalsTable : LongIdTable("rentals") {
    val vehicleId = reference("vehicle_id", VehiclesTable, onDelete = ReferenceOption.RESTRICT)
    val renterId = reference("renter_id", UsersTable, onDelete = ReferenceOption.CASCADE)
    val pickupAt = datetime("pickup_at")
    val returnAt = datetime("return_at")
    val status = varchar("status", 16)
    val deductibleAtBooking = decimal("deductible_at_booking", 10, 2)
    val totalPrice = decimal("total_price", 10, 2)
    val pickupAddress = varchar("pickup_address", 255).nullable()
    val pickupLatitude = double("pickup_latitude").nullable()
    val pickupLongitude = double("pickup_longitude").nullable()
    val pickupNotified = bool("pickup_notified").default(false)
}
