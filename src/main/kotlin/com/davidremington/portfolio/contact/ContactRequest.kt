package com.davidremington.portfolio.contact

import io.micronaut.serde.annotation.Serdeable
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

/**
 * Body of `POST /api/contact`.
 *
 * Fields are nullable so that a missing field fails bean validation with a clear
 * per-field message instead of a generic deserialization error.
 */
@Serdeable
data class ContactRequest(
    @field:NotBlank
    @field:Size(max = MAX_NAME)
    val name: String?,

    @field:NotBlank
    @field:Email
    @field:Size(max = MAX_EMAIL)
    val email: String?,

    @field:Size(max = MAX_COMPANY)
    val company: String? = null,

    @field:NotBlank
    @field:Size(min = MIN_MESSAGE, max = MAX_MESSAGE)
    val message: String?,
) {
    companion object {
        const val MAX_NAME = 100
        const val MAX_EMAIL = 254
        const val MAX_COMPANY = 100
        const val MIN_MESSAGE = 10
        const val MAX_MESSAGE = 5000
    }
}
