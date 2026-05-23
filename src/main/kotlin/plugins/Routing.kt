package com.example.plugins

import io.ktor.http.HttpMethod
import io.ktor.resources.Resource
import io.ktor.server.application.*
import io.ktor.server.resources.delete
import io.ktor.server.resources.get
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {

    install(RoutingRoot) {
        route(path = "/", HttpMethod.Get) {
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

        typeSafeRoutes()
        dynamicRoutes()
        accountRoutes()
    }
}

fun Route.typeSafeRoutes() {
    get<Blogs> { blogs ->
        val sort = blogs.sort

        call.respondText("Sort order $sort")
    }

    delete<Blogs.Blog> { blog ->
        val sort = blog.parent.sort
        val id = blog.id
        call.respondText("Delete id $id with sort $sort")

    }
}

fun Route.dynamicRoutes() {
    get(Regex(".+/test")) {
        call.respondText("Test response")
    }

//        api/v1/users
//        api/v2/users
//        api/v3/users

    get(Regex("api/(?<apiVersion>v[1-3])/users")) {
        val version = call.pathParameters["apiVersion"]
        call.respondText("Version is $version")
    }
}

fun Route.accountRoutes() {
    // account/user/{id} creating
    // account/user/{id} deleting

    // account/auth/login
    //account/auth/signup

    route("accounts") {
        route("users") {

            get("") {}

            get("{id}") {}

            post("") { }

            delete("") { }

            patch("") { }
        }

        route("auth") {
            post("login") { }
            post("signup") { }
        }
    }
}


// /blogs/{id}?sort=new
@Resource("blogs")
class Blogs(val sort: String? = "new") {

    @Resource("{id}")
    data class Blog(val parent: Blogs = Blogs(), val id: String)
}