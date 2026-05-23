package com.example

import io.ktor.http.HttpMethod
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {

    install(RoutingRoot){
        route(path = "/", HttpMethod.Get){
            handle {
                call.respondText("Hello from routing")
            }
        }
    }

    routing {
        get("/") {
            call.respondText("Hello, World!")
        }

        get("blogs/{id}") {
            val id = call.pathParameters["id"]
            val q1 = call.queryParameters["q1"]
            val q2 = call.queryParameters["q2"]

            call.respondText("Blogs with id: $id, q1: $q1, q1: $q2")
        }

        get(Regex(".+/test")){
            call.respondText("Test response")
        }

//        api/v1/users
//        api/v2/users
//        api/v3/users

        get(Regex("api/(?<apiVersion>v[1-3])/users")){
            val version = call.pathParameters["apiVersion"]
            call.respondText("Version is $version")
        }
    }
}