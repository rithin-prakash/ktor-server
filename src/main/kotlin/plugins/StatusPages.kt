package com.example.plugins

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.plugins.statuspages.statusFile
import io.ktor.server.response.respondText

fun Application.configureStatusPages() {
    install(StatusPages) {

        exception<Throwable> { call, cause ->
            call.respondText("500: ${cause.message}", status = HttpStatusCode.InternalServerError)
        }

        status(HttpStatusCode.Unauthorized) { call, code ->
            call.respondText("401: Your are not authorized to access this")
        }

        status(HttpStatusCode.BadRequest) { call, code ->
            call.respondText("400: Check your request")
        }

        statusFile(
            HttpStatusCode.BadRequest, HttpStatusCode.NotFound, HttpStatusCode.Unauthorized, filePattern = "errors/error#.html"
        )
    }
}