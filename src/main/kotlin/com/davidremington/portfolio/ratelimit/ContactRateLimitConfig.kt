package com.davidremington.portfolio.ratelimit

import io.micronaut.context.annotation.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties("portfolio.contact.rate-limit")
class ContactRateLimitConfig {
    var enabled: Boolean = true

    /** Maximum burst of submissions per client. */
    var capacity: Long = 5

    /** Time for an empty bucket to refill completely. */
    var refillPeriod: Duration = Duration.ofHours(1)

    /** Upper bound on tracked clients, so the limiter's memory use stays bounded. */
    var maxTrackedClients: Long = 10_000

    /**
     * Header holding the real client address when running behind a trusted proxy.
     * When unset, the TCP peer address is used and forwarding headers are ignored.
     */
    var clientIpHeader: String? = null
}
