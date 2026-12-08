package com.vehiclerent

import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.server.config.ApplicationConfig
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals

class ServerTest {

    @Test
    fun `root endpoint returns 200 OK`() = testApplication {
        environment {
            config = ApplicationConfig("application.yaml")
        }
        assertEquals(HttpStatusCode.OK, client.get("/").status)
    }
}