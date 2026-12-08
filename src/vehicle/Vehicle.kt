// Vehicle domain model.
package com.vehiclerent.vehicle

import java.math.BigDecimal

/** Kind of vehicle, stored as text in the `type` column. */
enum class VehicleType { CAR, BIKE, MOTOR, OTHER }

/** Availability. Only [AVAILABLE] vehicles can be requested for rental. */
enum class VehicleStatus { AVAILABLE, RESERVED, UNAVAILABLE }

/** Fuel of a car. ICE = PETROL, DIESEL, LPG; BEV = ELECTRIC; FCEV = HYDROGEN (casus). */
enum class FuelType { PETROL, DIESEL, LPG, ELECTRIC, HYDROGEN }

/** Gearbox of a car. */
enum class Transmission { MANUAL, AUTOMATIC }

/**
 * Minimum age of the renter, chosen by the owner: none, 21 or 25 and older.
 * @property years the minimum age in years (0 for none).
 */
enum class MinimumAge(val years: Int) {
    NONE(0),
    TWENTY_ONE(21),
    TWENTY_FIVE(25),
}

/**
 * Base class for every vehicle.
 *
 * Polymorphism: code that handles a `Vehicle` calls [describe] and reads [type] without knowing the subclass.
 * `open val` lets a subclass provide the value; the subclasses below do so through the constructor.
 *
 * @property id database id, `null` until saved.
 * @property name the name the owner gives it, for example "Mijn Golf".
 * @property pickupAddress where the vehicle stands. Shown to the renter only 2 hours before pickup.
 * @property deductible the own risk in euro for damage.
 */
abstract class Vehicle(
    open val id: Long?,
    open val ownerId: Long,
    open val name: String,
    open val brand: String,
    open val model: String,
    open val pricePerDay: BigDecimal,
    open val pickupAddress: String,
    open val pickupLatitude: Double,
    open val pickupLongitude: Double,
    open val minimumRenterAge: MinimumAge,
    open val deductible: BigDecimal,
    open val status: VehicleStatus = VehicleStatus.AVAILABLE,
) {
    /** Abstract: every subclass declares its type. */
    abstract val type: VehicleType

    /** Abstract: every subclass describes itself (polymorphism). */
    abstract fun describe(): String

    /** Shared rule, written once. */
    fun isRentable(): Boolean = status == VehicleStatus.AVAILABLE
}

/** A car. Adds the car-specific properties. */
class Car(
    id: Long?, ownerId: Long, name: String, brand: String, model: String, pricePerDay: BigDecimal,
    pickupAddress: String, pickupLatitude: Double, pickupLongitude: Double,
    minimumRenterAge: MinimumAge, deductible: BigDecimal, status: VehicleStatus = VehicleStatus.AVAILABLE,
    /** Seats, including the driver. */
    val seats: Int,
    val doors: Int,
    val fuelType: FuelType,
    val transmission: Transmission,
    /** `true` when the car has a tow hitch. */
    val hasTowHitch: Boolean,
    /** Registration plate, used to recognise the car at pickup. */
    val licensePlate: String,
    /** Odometer reading at registration. */
    val odometerKm: Int,
) : Vehicle(id, ownerId, name, brand, model, pricePerDay, pickupAddress, pickupLatitude, pickupLongitude, minimumRenterAge, deductible, status) {
    override val type = VehicleType.CAR
    override fun describe() = "$name: $brand $model, $seats seats, $doors doors"
}

/** A bicycle, possibly an e-bike. */
class Bike(
    id: Long?, ownerId: Long, name: String, brand: String, model: String, pricePerDay: BigDecimal,
    pickupAddress: String, pickupLatitude: Double, pickupLongitude: Double,
    minimumRenterAge: MinimumAge, deductible: BigDecimal, status: VehicleStatus = VehicleStatus.AVAILABLE,
    val hasElectricAssist: Boolean,
) : Vehicle(id, ownerId, name, brand, model, pricePerDay, pickupAddress, pickupLatitude, pickupLongitude, minimumRenterAge, deductible, status) {
    override val type = VehicleType.BIKE
    override fun describe() = "$name: $brand $model" + if (hasElectricAssist) " (e-bike)" else ""
}

/** A motorcycle or scooter. */
class Motor(
    id: Long?, ownerId: Long, name: String, brand: String, model: String, pricePerDay: BigDecimal,
    pickupAddress: String, pickupLatitude: Double, pickupLongitude: Double,
    minimumRenterAge: MinimumAge, deductible: BigDecimal, status: VehicleStatus = VehicleStatus.AVAILABLE,
    /** Engine size in cubic centimetres. */
    val engineCc: Int,
) : Vehicle(id, ownerId, name, brand, model, pricePerDay, pickupAddress, pickupLatitude, pickupLongitude, minimumRenterAge, deductible, status) {
    override val type = VehicleType.MOTOR
    override fun describe() = "$name: $brand $model, $engineCc cc"
}

/** Any other vehicle. */
class OtherVehicle(
    id: Long?, ownerId: Long, name: String, brand: String, model: String, pricePerDay: BigDecimal,
    pickupAddress: String, pickupLatitude: Double, pickupLongitude: Double,
    minimumRenterAge: MinimumAge, deductible: BigDecimal, status: VehicleStatus = VehicleStatus.AVAILABLE,
    val description: String,
) : Vehicle(id, ownerId, name, brand, model, pricePerDay, pickupAddress, pickupLatitude, pickupLongitude, minimumRenterAge, deductible, status) {
    override val type = VehicleType.OTHER
    override fun describe() = description
}
