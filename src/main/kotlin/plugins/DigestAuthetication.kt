package com.example.plugins

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.UserIdPrincipal
import io.ktor.server.auth.digest
import java.security.MessageDigest

const val REALM = "Access Protected Routes"

val userTable = mapOf(
    "admin" to getMD5Digest("admin:${REALM}:password"), "user" to getMD5Digest("user:${REALM}:123")
)

fun getMD5Digest(value: String): ByteArray {
    return MessageDigest.getInstance("MD5").digest(value.toByteArray())
}

fun Application.configureDigestAuthentication() {
    install(Authentication) {
        digest("digest-auth") {
            realm = REALM

            digestProvider { userName, realm ->
                userTable[userName]
            }

            validate { credentials ->
                if (credentials.userName.isNotBlank()) {
                    UserIdPrincipal(credentials.userName)
                } else {
                    null
                }
            }
        }
    }
}