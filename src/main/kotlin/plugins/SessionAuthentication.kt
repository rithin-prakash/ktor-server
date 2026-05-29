package com.example.plugins

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.session
import io.ktor.server.response.respondText

fun Application.configureSessionAuthentication() {
    install(Authentication) {
        session<UserSession>("session-auth") {
            validate { session ->
                session
            }

            challenge {
                call.respondText("Session expired. Login again", status = HttpStatusCode.Unauthorized)
            }
        }
    }
}
