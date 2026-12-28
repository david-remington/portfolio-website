package com.davidremington.portfolio.web

import io.micronaut.context.annotation.Replaces
import io.micronaut.http.HttpRequest
import io.micronaut.http.HttpResponse
import io.micronaut.http.annotation.Produces
import io.micronaut.http.server.exceptions.response.ErrorResponseProcessor
import io.micronaut.problem.violations.ProblemConstraintViolationExceptionHandler
import jakarta.inject.Singleton
import jakarta.validation.ConstraintViolationException
import org.slf4j.LoggerFactory

/**
 * Keeps the standard `application/problem+json` 400 response for validation failures
 * and adds a log line naming the failed fields. Rejected values are deliberately not
 * logged, since they may contain personal data.
 */
@Singleton
@Produces
@Replaces(ProblemConstraintViolationExceptionHandler::class)
class LoggingConstraintViolationHandler(
    errorResponseProcessor: ErrorResponseProcessor<*>,
) : ProblemConstraintViolationExceptionHandler(errorResponseProcessor) {

    override fun handle(request: HttpRequest<*>, exception: ConstraintViolationException): HttpResponse<*> {
        val fields = exception.constraintViolations
            .map { violation -> violation.propertyPath.lastOrNull()?.name ?: violation.propertyPath.toString() }
            .distinct()
            .sorted()
        LOG.info("Validation failed method={} path={} fields={}", request.methodName, request.path, fields)
        return super.handle(request, exception)
    }

    private companion object {
        val LOG = LoggerFactory.getLogger(LoggingConstraintViolationHandler::class.java)
    }
}
