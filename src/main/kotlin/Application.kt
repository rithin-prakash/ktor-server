package com.example

import com.example.plugins.JWTConfig
import com.example.plugins.configureAutoHeadResponse
import com.example.plugins.configureBasicAuthentication
import com.example.plugins.configureBearerAuthentication
import com.example.plugins.configureCallLogging
import com.example.plugins.configureCustomHeader
import com.example.plugins.configureDigestAuthentication
import com.example.plugins.configureJWTAuthentication
import com.example.plugins.configurePartialContent
import com.example.plugins.configureRateLimit
import com.example.plugins.configureRequestValidation
import com.example.plugins.configureResources
import com.example.plugins.configureRouting
import com.example.plugins.configureSSE
import com.example.plugins.configureSerialization
import com.example.plugins.configureSessionAuthentication
import com.example.plugins.configureSessions
import com.example.plugins.configureShutdown
import com.example.plugins.configureStatusPages
import com.example.plugins.configureWebSockets
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.*
import kotlinx.serialization.json.Json

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {

    val jwt = environment.config.config("ktor.jwt")
    val realm = jwt.property("realm").getString()
    val issuer = jwt.property("issuer").getString()
    val audience = jwt.property("audience").getString()
    val secret = jwt.property("secret").getString()
    val expiry = jwt.property("expiry").getString().toLong()

    val config = JWTConfig(
        expiry = expiry,
        secret = secret,
        audience = audience,
        issuer = issuer,
        realm = realm
    )

    val httpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
            })
        }
    }

    configureCallLogging()
    configureResources()
    configureRateLimit()
//    configureBasicAuthentication()
//    configureDigestAuthentication()
//    configureBearerAuthentication()
//    configureSessions()
//    configureSessionAuthentication()
    configureJWTAuthentication(config, httpClient)
    configureSSE()
    configureWebSockets()
    configureRouting(config, httpClient)
    configureSerialization()
    configureStatusPages()
    configureRequestValidation()
    configurePartialContent()
    configureAutoHeadResponse()
    configureShutdown()
    configureCustomHeader()
}