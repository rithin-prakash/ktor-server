package com.example.plugins

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.requestvalidation.RequestValidation
import io.ktor.server.plugins.requestvalidation.ValidationResult

fun Application.configureRequestValidation() {
    install(RequestValidation) {
        validate<String> { body ->
            if (body.isBlank())
                ValidationResult.Invalid("Data cannot be empty")
            else if (!body.startsWith("Hello"))
                ValidationResult.Invalid("Invalid message")
            else
                ValidationResult.Valid

        }

        validate<Product> { body ->
            if (body.name.isBlank()) {
                ValidationResult.Invalid("Invalid Product name")
            } else if (body.price <= 0) {
                ValidationResult.Invalid("Invalid Price")
            } else if (body.category.isBlank()) {
                ValidationResult.Invalid("Invalid category")
            } else
                ValidationResult.Valid
        }
    }
}