package com.example.plugins

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.UserIdPrincipal
import io.ktor.server.auth.bearer

const val BearerRealm = "Access Protected Routes"

val usersDB: Map<String, String> = mapOf(
    "token1" to "user1",
    "token2" to "user2",
    "token3" to "user3",
    "token4" to "user4"
)

fun Application.configureBearerAuthentication() {
    install(Authentication) {
        bearer("bearer-auth") {
            realm = BearerRealm

            authenticate { tokenCredentials ->
                val user = usersDB[tokenCredentials.token]
                if (!user.isNullOrBlank()) {
                    UserIdPrincipal(user)
                } else null
            }
        }
    }
}