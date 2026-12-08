package com.vehiclerent.plugins

import com.vehiclerent.common.ApiError
import com.vehiclerent.common.NotFoundException
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class StatusPagesTest {

    /**
     * A route throws a domain exception; StatusPages must turn it into 404 + JSON.
     * Only the plugin and one route are installed, so the test stays small and fast.
     */
    @Test
    fun `missing domain entity returns 404 with NOT_FOUND code`() = testApplication {
        application {
            // JSON conversion must be installed too, otherwise ApiError cannot be serialized (406).
            configureSerialization()
            configureStatusPages()
            routing {
                get("/vehicles/{id}") { throw NotFoundException("Vehicle", 42) }
            }
        }
        val response = client.get("/vehicles/42")
        assertEquals(HttpStatusCode.NotFound, response.status)
        // Read the body as text and decode it ourselves. The test client has no JSON converter.
        assertEquals("NOT_FOUND", Json.decodeFromString<ApiError>(response.bodyAsText()).code)
    }

    /** Edge case: an unknown path gets the JSON ROUTE_NOT_FOUND body, not an empty page. */
    @Test
    fun `unknown route returns JSON with ROUTE_NOT_FOUND`() = testApplication {
        application {
            configureSerialization()
            configureStatusPages()
        }
        val response = client.get("/does-not-exist")
        assertEquals(HttpStatusCode.NotFound, response.status)
        assertEquals("ROUTE_NOT_FOUND", Json.decodeFromString<ApiError>(response.bodyAsText()).code)
    }
}