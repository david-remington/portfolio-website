package com.davidremington.portfolio.contact

import jakarta.inject.Singleton
import org.slf4j.LoggerFactory

@Singleton
class ContactService(private val repository: ContactSubmissionRepository) {

    /** Stores a request that has already passed bean validation. */
    fun submit(request: ContactRequest): ContactSubmission {
        val saved = repository.save(request.toSubmission())
        // Log enough to trace a submission without writing the visitor's personal data to logs.
        LOG.info(
            "Contact submission stored id={} emailDomain={} hasCompany={} messageLength={}",
            saved.id,
            saved.email.substringAfterLast('@').lowercase(),
            saved.company != null,
            saved.message.length,
        )
        return saved
    }

    private fun ContactRequest.toSubmission() = ContactSubmission(
        name = checkNotNull(name).trim(),
        email = checkNotNull(email).trim(),
        company = company?.trim()?.takeIf { it.isNotEmpty() },
        message = checkNotNull(message).trim(),
    )

    private companion object {
        val LOG = LoggerFactory.getLogger(ContactService::class.java)
    }
}
