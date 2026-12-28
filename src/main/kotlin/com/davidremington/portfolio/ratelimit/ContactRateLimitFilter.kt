package com.davidremington.portfolio.ratelimit

import com.github.benmanes.caffeine.cache.Cache
import com.github.benmanes.caffeine.cache.Caffeine
import io.github.bucket4j.Bucket
import io.micronaut.http.HttpHeaders
import io.micronaut.http.HttpMethod
import io.micronaut.http.HttpRequest
import io.micronaut.http.HttpResponse
import io.micronaut.http.HttpStatus
import io.micronaut.http.MutableHttpResponse
import io.micronaut.http.annotation.RequestFilter
import io.micronaut.http.annotation.ResponseFilter
import io.micronaut.http.annotation.ServerFilter
import org.slf4j.LoggerFactory
import java.util.concurrent.TimeUnit

/**
 * Token-bucket rate limit on contact submissions, one bucket per client.
 *
 * Runs before routing and body validation, so rejected clients cost almost nothing.
 * Buckets live in a size-bounded Caffeine cache, so memory use stays bounded. State is
 * per instance; running several instances would need a shared store such as Redis.
 */
@ServerFilter(value = ["/api/contact"], methods = [HttpMethod.POST])
class ContactRateLimitFilter(
    private val config: ContactRateLimitConfig,
    private val clientKeyResolver: ClientKeyResolver,
) {
    private val buckets: Cache<String, Bucket> = Caffeine.newBuilder()
        .maximumSize(config.maxTrackedClients)
        .expireAfterAccess(config.refillPeriod)
        .build()

    @RequestFilter
    fun limit(request: HttpRequest<*>): HttpResponse<*>? {
        if (!config.enabled) return null

        val clientKey = clientKeyResolver.resolve(request)
        val bucket = buckets.get(clientKey) { newBucket() }
        val probe = bucket.tryConsumeAndReturnRemaining(1)

        if (probe.isConsumed) {
            request.setAttribute(REMAINING_ATTRIBUTE, probe.remainingTokens)
            return null
        }

        val retryAfterSeconds = maxOf(1, TimeUnit.NANOSECONDS.toSeconds(probe.nanosToWaitForRefill) + 1)
        LOG.warn(
            "Rate limit exceeded path={} client={} retryAfterSeconds={}",
            request.path,
            clientKeyResolver.fingerprint(clientKey),
            retryAfterSeconds,
        )
        return HttpResponse.status<Any>(HttpStatus.TOO_MANY_REQUESTS)
            .header(HttpHeaders.RETRY_AFTER, retryAfterSeconds.toString())
            .header(LIMIT_HEADER, config.capacity.toString())
            .header(REMAINING_HEADER, "0")
            .contentType(PROBLEM_JSON)
            .body(
                mapOf(
                    "type" to "about:blank",
                    "title" to "Too Many Requests",
                    "status" to HttpStatus.TOO_MANY_REQUESTS.code,
                    "detail" to "Too many contact submissions. Try again in $retryAfterSeconds seconds.",
                ),
            )
    }

    @ResponseFilter
    fun addRateLimitHeaders(request: HttpRequest<*>, response: MutableHttpResponse<*>) {
        val remaining = request.getAttribute(REMAINING_ATTRIBUTE, Long::class.javaObjectType).orElse(null) ?: return
        response.header(LIMIT_HEADER, config.capacity.toString())
        response.header(REMAINING_HEADER, remaining.toString())
    }

    private fun newBucket(): Bucket = Bucket.builder()
        .addLimit { limit -> limit.capacity(config.capacity).refillGreedy(config.capacity, config.refillPeriod) }
        .build()

    private companion object {
        val LOG = LoggerFactory.getLogger(ContactRateLimitFilter::class.java)
        const val REMAINING_ATTRIBUTE = "portfolio.rateLimit.remaining"
        const val LIMIT_HEADER = "X-RateLimit-Limit"
        const val REMAINING_HEADER = "X-RateLimit-Remaining"
        const val PROBLEM_JSON = "application/problem+json"
    }
}
