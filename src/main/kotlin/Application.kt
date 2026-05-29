package com.example

import com.example.plugins.configureAutoHeadResponse
import com.example.plugins.configureBasicAuthentication
import com.example.plugins.configureBearerAuthentication
import com.example.plugins.configureDigestAuthentication
import com.example.plugins.configurePartialContent
import com.example.plugins.configureRateLimit
import com.example.plugins.configureRequestValidation
import com.example.plugins.configureResources
import com.example.plugins.configureRouting
import com.example.plugins.configureSerialization
import com.example.plugins.configureSessionAuthentication
import com.example.plugins.configureSessions
import com.example.plugins.configureStatusPages
import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    configureResources()
    configureRateLimit()
//    configureBasicAuthentication()
//    configureDigestAuthentication()
//    configureBearerAuthentication()
    configureSessions()
    configureSessionAuthentication()
    configureRouting()
    configureSerialization()
    configureStatusPages()
    configureRequestValidation()
    configurePartialContent()
    configureAutoHeadResponse()
}