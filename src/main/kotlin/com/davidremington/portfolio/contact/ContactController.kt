package com.davidremington.portfolio.contact

import io.micronaut.http.HttpStatus
import io.micronaut.http.MediaType
import io.micronaut.http.annotation.Body
import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Post
import io.micronaut.http.annotation.Status
import io.micronaut.scheduling.TaskExecutors
import io.micronaut.scheduling.annotation.ExecuteOn
import io.micronaut.serde.annotation.Serdeable
import jakarta.validation.Valid

// `open` because Micronaut applies @Valid through a generated subclass (AOP advice).
@Controller("/api/contact")
open class ContactController(private val contactService: ContactService) {

    /**
     * Accepts a contact form submission.
     *
     * Rate limiting is applied before this method by [com.davidremington.portfolio.ratelimit.ContactRateLimitFilter];
     * invalid bodies are rejected with a 400 problem response before this method runs.
     */
    @Post(consumes = [MediaType.APPLICATION_JSON], produces = [MediaType.APPLICATION_JSON])
    @Status(HttpStatus.ACCEPTED)
    @ExecuteOn(TaskExecutors.BLOCKING) // JDBC is blocking; keep it off the Netty event loop.
    open fun submit(@Valid @Body request: ContactRequest): ContactResponse {
        contactService.submit(request)
        return ContactResponse()
    }
}

@Serdeable
data class ContactResponse(val status: String = "received")
