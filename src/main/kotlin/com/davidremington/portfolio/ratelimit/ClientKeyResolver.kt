package com.davidremington.portfolio.ratelimit

import io.micronaut.http.HttpRequest
import jakarta.inject.Singleton
import java.security.MessageDigest

/**
 * Works out which client a request belongs to, for rate limiting.
 *
 * Micronaut's default `HttpClientAddressResolver` trusts `Forwarded` / `X-Forwarded-For`
 * whenever no header is configured, which would let anyone bypass the limit by sending
 * a different fake address on each request. This resolver only reads a header when one
 * is explicitly configured, and then takes the rightmost entry: the one appended by the
 * trusted proxy rather than supplied by the client.
 */
@Singleton
class ClientKeyResolver(private val config: ContactRateLimitConfig) {

    fun resolve(request: HttpRequest<*>): String {
        val fromHeader = config.clientIpHeader
            ?.let { request.headers[it] }
            ?.split(',')
            ?.lastOrNull()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
        return fromHeader ?: request.remoteAddress.address?.hostAddress ?: "unknown"
    }

    /** Short, stable hash of a client key, so logs can correlate clients without storing IP addresses. */
    fun fingerprint(clientKey: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(clientKey.toByteArray())
            .take(6)
            .joinToString("") { "%02x".format(it) }
}
