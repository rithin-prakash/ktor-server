package com.example.plugins

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.requestvalidation.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*

fun Application.configureStatusPages() {
    install(StatusPages) {

        exception<Throwable> { call, cause ->
            call.respondText("500: ${cause.message}", status = HttpStatusCode.InternalServerError)
        }

        exception<RequestValidationException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, mapOf("errors" to cause.reasons))
        }

        status(HttpStatusCode.Unauthorized) { call, code ->
            call.respondText("401: Your are not authorized to access this")
        }

        status(HttpStatusCode.BadRequest) { call, code ->
            call.respondText("400: Check your request")
        }

        statusFile(
            HttpStatusCode.BadRequest,
            HttpStatusCode.NotFound,
            HttpStatusCode.Unauthorized,
            filePattern = "errors/error#.html"
        )

        status(HttpStatusCode.TooManyRequests) { call, code ->
            val retryAfter = call.response.headers["Retry-After"]
            call.respondText(
                "429: Too many requests. Try after $retryAfter seconds",
                status = HttpStatusCode.TooManyRequests
            )
        }
    }
}