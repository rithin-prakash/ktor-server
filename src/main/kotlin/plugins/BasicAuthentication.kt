package com.example.plugins

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.UserIdPrincipal
import io.ktor.server.auth.basic

fun Application.configureBasicAuthentication() {
    install(Authentication) {
        basic("basic-auth") {
            validate { credentials ->
                val username = credentials.name
                val password = credentials.password

                if (username == "admin" && password == "password") {
                    UserIdPrincipal(username)
                } else {
                    null
                }
            }
        }
    }
}