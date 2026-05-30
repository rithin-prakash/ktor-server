package com.example.plugins

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.client.HttpClient
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import kotlinx.serialization.Serializable
import java.util.*

fun Application.configureJWTAuthentication(config: JWTConfig, httpClient: HttpClient) {
    install(Authentication) {
        jwt("jwt-auth") {
            realm = config.realm

            val jwtVerifier =
                JWT.require(Algorithm.HMAC256(config.secret)).withAudience(config.audience).withIssuer(config.issuer)
                    .build()

            verifier(jwtVerifier)
            validate { jwtCredentials ->
                val userName = jwtCredentials.payload.getClaim("username").asString()
                if (!userName.isNullOrBlank()) {
                    JWTPrincipal(jwtCredentials.payload)
                } else {
                    null
                }
            }

            challenge { _, _ ->
                call.respondText("Token is not valid or expired", status = HttpStatusCode.Unauthorized)
            }
        }

        configureGoogleOAuth(httpClient)
    }
}

fun generateJwtToken(config: JWTConfig, userName: String): String {
    return JWT.create().withIssuer(config.issuer).withAudience(config.audience).withClaim("username", userName)
        .withExpiresAt(Date(System.currentTimeMillis() + config.expiry)).sign(Algorithm.HMAC256(config.secret))
}

@Serializable
data class JWTConfig(
    val realm: String, val issuer: String, val secret: String, val audience: String, val expiry: Long
)