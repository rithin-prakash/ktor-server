package com.example.plugins

import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.resources.Resource
import io.ktor.server.application.*
import io.ktor.server.request.receive
import io.ktor.server.request.receiveChannel
import io.ktor.server.request.receiveNullable
import io.ktor.server.request.receiveParameters
import io.ktor.server.request.receiveStream
import io.ktor.server.request.receiveText
import io.ktor.server.resources.delete
import io.ktor.server.resources.get
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.util.cio.writeChannel
import io.ktor.utils.io.copyAndClose
import io.ktor.utils.io.readRemaining
import io.ktor.utils.io.readText
import kotlinx.serialization.Serializable
import java.io.File
import java.io.FileOutputStream

fun Application.configureRouting() {

    install(RoutingRoot) {
        route(path = "/", HttpMethod.Get) {
            handle {
                call.respondText("Hello from routing")
            }
        }
    }

    routing {
        basicRoutes()
        typeSafeRoutes()
        dynamicRoutes()
        accountRoutes()
        postRoutes()
        formDataRoutes()

    }
}

fun Route.formDataRoutes() {
    post("checkout") {
        val formData = call.receiveParameters()

        val productId = formData["productId"]
        val quantity = formData["quantity"]

        call.respondText("Product Id: $productId, Quantity: $quantity")

    }
}

fun Route.postRoutes() {
    post("greet") {
        val text = call.receiveText()
        call.respondText("Respond $text")
    }

    post("channel") {
        val channel = call.receiveChannel()
        val text = channel.readRemaining().readText()
        call.respondText("Channel: $text")
    }

    post("uploads") {
        val file = File("uploads/sample.jpg").apply {
            parentFile?.mkdirs()
        }

        val byteArray = call.receive<ByteArray>()
        file.writeBytes(byteArray)

        call.respondText("Upload success")
    }

    post("uploadsEff") {
        val file = File("uploads/sample1.jpg").apply {
            parentFile?.mkdirs()
        }

        val stream = call.receiveStream()
        FileOutputStream(file).use { os ->
            stream.copyTo(os, bufferSize = 16 * 1024)
        }

        call.respondText("Upload success")
    }

    post("uploadsMoreEff") {
        val file = File("uploads/sample3.jpg").apply {
            parentFile?.mkdirs()
        }

        val channel = call.receiveChannel()
        channel.copyAndClose(file.writeChannel())

        call.respondText("Upload success")
    }

    post("product") {
        val product = call.receiveNullable<Product>() ?: return@post call.respond(HttpStatusCode.BadRequest)
        call.respond(product)
    }
}

@Serializable
data class Product(val name: String, val category: String, val price: Int)


fun Route.basicRoutes() {
    get("/") {
        call.respondText("Hello, World!")
    }

    get("blogs/{id}") {
        val id = call.pathParameters["id"]
        val q1 = call.queryParameters["q1"]
        val q2 = call.queryParameters["q2"]

        call.respondText("Blogs with id: $id, q1: $q1, q1: $q2")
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