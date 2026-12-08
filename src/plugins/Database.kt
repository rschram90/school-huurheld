// src/plugins/Database.kt
package com.vehiclerent.plugins

import com.vehiclerent.rental.RentalsTable
import com.vehiclerent.user.UsersTable
import com.vehiclerent.vehicle.VehiclesTable
import com.vehiclerent.common.seedIfEmpty
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

/**
 * Connects to MariaDB through a HikariCP pool and creates the schema if it is missing.
 * The pool is closed when the application stops.
 */
fun Application.configureDatabase() {
    val db = environment.config.config("database")
    val hikari = HikariConfig().apply {
        jdbcUrl = db.property("url").getString()
        username = db.property("user").getString()
        password = db.property("password").getString()
        maximumPoolSize = 10
        isAutoCommit = false
        validate()
    }
    val dataSource = HikariDataSource(hikari)
    Database.connect(dataSource)

    transaction {
        SchemaUtils.create(UsersTable, VehiclesTable, RentalsTable)
    }

    // Importeer de seed data
    seedIfEmpty()

    monitor.subscribe(ApplicationStopped) { dataSource.close() }
}