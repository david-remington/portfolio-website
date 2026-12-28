package com.davidremington.portfolio

import io.micronaut.context.env.Environment
import io.micronaut.runtime.Micronaut

fun main(args: Array<String>) {
    Micronaut.build(*args)
        // Applies only when no environment is set explicitly: tests run as "test",
        // and deployments must set MICRONAUT_ENVIRONMENTS (for example "prod").
        .defaultEnvironments(Environment.DEVELOPMENT)
        .start()
}
