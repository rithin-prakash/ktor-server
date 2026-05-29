package com.example.plugins

import io.ktor.http.CacheControl
import io.ktor.http.ContentDisposition
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.PartData
import io.ktor.http.content.forEachPart
import io.ktor.resources.Resource
import io.ktor.server.application.*
import io.ktor.server.auth.UserIdPrincipal
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.principal
import io.ktor.server.http.content.LocalPathContent
import io.ktor.server.http.content.file
import io.ktor.server.http.content.react
import io.ktor.server.http.content.singlePageApplication
import io.ktor.server.http.content.staticFiles
import io.ktor.server.http.content.staticResources
import io.ktor.server.http.content.staticZip
import io.ktor.server.plugins.ratelimit.RateLimitName
import io.ktor.server.plugins.ratelimit.rateLimit
import io.ktor.server.plugins.requestvalidation.RequestValidation
import io.ktor.server.plugins.requestvalidation.ValidationResult
import io.ktor.server.request.receive
import io.ktor.server.request.receiveChannel
import io.ktor.server.request.receiveMultipart
import io.ktor.server.request.receiveNullable
import io.ktor.server.request.receiveParameters
import io.ktor.server.request.receiveStream
import io.ktor.server.request.receiveText
import io.ktor.server.request.requireHeader
import io.ktor.server.resources.delete
import io.ktor.server.resources.get
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.util.cio.writeChannel
import io.ktor.utils.io.copyAndClose
import io.ktor.utils.io.readRemaining
import io.ktor.utils.io.readText
import io.netty.handler.codec.http.HttpResponse
import kotlinx.serialization.Serializable
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.io.path.exists

fun Application.configureRouting() {
//commented for static routes to work
//    install(RoutingRoot) {
//        route(path = "/", HttpMethod.Get) {
//            handle {
//                call.respondText("Hello from routing")
//            }
//        }
//    }

    routing {
        basicRoutes()
        typeSafeRoutes()
        dynamicRoutes()
        accountRoutes()
        postRoutes()
        formDataRoutes()
        statusPageRoutes()
        validatedRequests()
        rateLimitedRoutes()
        responseRoutes()
        staticRoutes()
//        basicAuthRoutes()
//        digestAuthRoutes()
        bearerAuthRoutes()
    }
}

fun Route.bearerAuthRoutes() {
    authenticate("bearer-auth") {
        get("bearer-auth") {
            val name = call.principal<UserIdPrincipal>()?.name ?: ""
            call.respondText("Bearer Auth User $name")
        }
    }
}

//fun Route.digestAuthRoutes() {
//    authenticate("digest-auth") {
//        get("digest-auth") {
//            call.respondText("Digest Auth User")
//        }
//    }
//}

//fun Route.basicAuthRoutes() {
//
//    authenticate("basic-auth") {
//        get("basic-auth") {
//            call.respondText("Hi User")
//        }
//    }
//}

object Immutable : CacheControl(null) {
    override fun toString(): String {
        return "immutable"
    }
}

fun Route.staticRoutes() {
    staticResources("static", "static") {
        extensions("html")
    }

    staticFiles("uploads", File("uploads")) {
        exclude { file ->
            file.path.contains("sample")
        }

        contentType { file ->
            when (file.name) {
                "index.txt" -> ContentType.Text.Html
                else -> null
            }
        }

        cacheControl { file ->
//            listOf(CacheControl.MaxAge(1000))
            when (file.name) {
                "index.txt" -> listOf(Immutable, CacheControl.MaxAge(1000))
                else -> emptyList()
            }
        }

        modify { file, call ->
            call.response.header("FileName", file.name)
        }

        staticZip("zips", "archive", zip = Paths.get("zips/archive.zip"))

        singlePageApplication {
            react("react-app-path")
        }
    }
}

@Serializable
data class ProductResponse(
    val message: String, val products: List<Product>
)

fun Route.responseRoutes() {
    get("helloWorld") {
        call.respondText("Hello Hello", contentType = ContentType.Text.Plain, status = HttpStatusCode.OK)
    }

    get("products") {
        val data = ProductResponse(
            message = "All Products Loaded",
            products = List(size = 10) { Product(name = "Orange", category = "Fruits", price = 10) })
        call.respond(data)
    }

    get("stream") {
        val fileName = call.request.queryParameters["fileName"] ?: return@get call.respond(HttpStatusCode.BadRequest)
        val file = File("uploads/$fileName")
        if (!file.exists()) {
            return@get call.respond(HttpStatusCode.NotFound)
        }
        call.respondFile(file)
    }

    get("download") {
        val fileName = call.request.queryParameters["fileName"] ?: return@get call.respond(HttpStatusCode.BadRequest)
        val file = File("uploads/$fileName")
        if (!file.exists()) {
            return@get call.respond(HttpStatusCode.NotFound)
        }
        call.response.header(
            HttpHeaders.ContentDisposition, ContentDisposition.Attachment.withParameter(
                ContentDisposition.Parameters.FileName, fileName
            ).toString()
        )
        call.respondFile(file)
    }

    get("fileFromPath") {
        val fileName = call.request.queryParameters["fileName"] ?: return@get call.respond(HttpStatusCode.BadRequest)
        val filePath = Path.of("uploads/$fileName")
        if (!filePath.exists()) {
            return@get call.respond(HttpStatusCode.NotFound)
        }

        call.respond(LocalPathContent(filePath))
    }

    get("status") {
        call.response.status(HttpStatusCode.OK)
    }

    get("customStatus") {
        call.response.status(HttpStatusCode(453, description = "Custom Error Status"))
    }

    get("headers") {
        call.response.headers.append(HttpHeaders.ETag, "EEEEEEE")
        call.response.header(HttpHeaders.ETag, "FFFFFFFF ")

        call.response.etag("RRRRRR")
        call.response.header("Custom-Header", "My custom header value")
        call.respond(HttpStatusCode.OK)
    }

    get("cookie") {
        call.response.cookies.append("new-cokkie", "new cookie value")
        call.respond(HttpStatusCode.OK)
    }

    get("redirect") {
        call.respondRedirect("moved", permanent = true)
    }

    get("moved") {
        call.respondText("Redirected to new route")
    }

}

fun Route.rateLimitedRoutes() {
    post("hello") {
        val retryLimit = call.response.headers["X-RateLimit-Remaining"]
        call.respondText("hello world, Retry remaining $retryLimit")
    }

    post("hello1") {
        val retryLimit = call.response.headers["X-RateLimit-Remaining"]
        call.respondText("hello world, Retry remaining $retryLimit")
    }

    rateLimit(RateLimitName("Public")) {
        post("public") {
            val retryLimit = call.response.headers["X-RateLimit-Remaining"]
            call.respondText("hello world, Retry remaining $retryLimit")
        }
    }

    rateLimit(RateLimitName("Protected")) {
        post("protected") {
            val retryLimit = call.response.headers["X-RateLimit-Remaining"]
            call.respondText("hello world, Retry remaining $retryLimit")
        }
    }
}


fun Route.validatedRequests() {
    post("message") {
        val msg = call.receive<String>()
        call.respondText(msg)
    }

    post<Product>("newProduct") { product ->
        call.respond(product)
    }

    route("message1") {
        install(RequestValidation) {
            validate<String> { body ->
                if (body.isBlank()) ValidationResult.Invalid("Data cannot be empty")
                else if (!body.startsWith("Hello")) ValidationResult.Invalid("Invalid message")
                else ValidationResult.Valid

            }
        }

        post {
            val msg = call.receive<String>()
            call.respond(msg)
        }
    }

    route("message2") {
        install(RequestValidation) {
            validate<String> { body ->
                if (body.isBlank()) ValidationResult.Invalid("Data cannot be empty")
                else if (!body.startsWith("HI")) ValidationResult.Invalid("Invalid message")
                else ValidationResult.Valid

            }
        }

        post {
            val msg = call.receive<String>()
            call.respond(msg)
        }
    }
}


fun Route.statusPageRoutes() {
    post("noProduct") {
        throw Exception("Database error")
    }

    post("noProduct2") {
        call.respond(HttpStatusCode.Unauthorized)
    }

    post("noProduct3") {
        call.respond(HttpStatusCode.BadRequest)
    }

    post("noProduct4") {
        call.respond(HttpStatusCode.NotFound)
    }

}

fun Route.formDataRoutes() {
    post("checkout") {
        val formData = call.receiveParameters()

        val productId = formData["productId"]
        val quantity = formData["quantity"]

        call.respondText("Product Id: $productId, Quantity: $quantity")

    }

    post("multipartdata") {
        val data = call.receiveMultipart(formFieldLimit = 1024 * 1024 * 50) //size limit

        val fields = mutableMapOf<String, MutableList<String>>()

        data.forEachPart { part ->

            when (part) {
                is PartData.FormItem -> {
                    val key = part.name ?: return@forEachPart
                    fields.getOrPut(key) { mutableListOf() }.add(part.value)
                    part.release()
                }

                is PartData.FileItem -> {
                    val key = part.name ?: return@forEachPart
                    val fileName = part.originalFileName ?: return@forEachPart
                    fields.getOrPut(key) { mutableListOf() }.add(fileName)
                    val file = File("uploads/$fileName").apply {
                        parentFile?.mkdirs()
                    }
                    part.provider().copyAndClose(file.writeChannel())
                    part.release()
                }

                else -> {}
            }

        }
        call.respond(fields)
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
    //commented for static routes to work
//    get("/") {
//        call.respondText("Hello, World!")
//    }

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