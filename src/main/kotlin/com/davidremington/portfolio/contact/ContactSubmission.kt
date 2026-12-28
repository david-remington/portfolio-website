package com.davidremington.portfolio.contact

import io.micronaut.data.annotation.DateCreated
import io.micronaut.data.annotation.GeneratedValue
import io.micronaut.data.annotation.Id
import io.micronaut.data.annotation.MappedEntity
import java.time.Instant

@MappedEntity("contact_submission")
data class ContactSubmission(
    @field:Id
    @field:GeneratedValue
    val id: Long? = null,
    val name: String,
    val email: String,
    val company: String? = null,
    val message: String,
    @field:DateCreated
    val createdAt: Instant? = null,
)
