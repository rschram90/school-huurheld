package com.vehiclerent.common

import kotlinx.serialization.Serializable

/**
 * Error body returned by the API for every failed request.
 *
 * @property code A stable, machine-readable error code (e.g. "NOT_FOUND").
 * @property message A short, human-readable description. Never contains stack traces.
 */
@Serializable
data class ApiError(
    val code: String,
    val message: String,
)