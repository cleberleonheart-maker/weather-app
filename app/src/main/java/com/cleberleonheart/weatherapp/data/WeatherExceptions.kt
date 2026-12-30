package com.cleberleonheart.weatherapp.data

/**
 * Base for all data-layer failures raised while talking to or parsing weather services.
 * Extending [Exception] (not [java.io.IOException]) keeps the hierarchy semantically clean;
 * every caller already catches [Exception] broadly.
 */
sealed class WeatherDataException(message: String, cause: Throwable? = null) :
    Exception(message, cause)

/**
 * The remote service could not be reached or returned a non-success status.
 *
 * @param retryable whether repeating the same request has a chance of succeeding.
 *   Server errors (5xx) and rate limiting (429) are retryable; client errors (4xx) are not.
 */
class NetworkException(
    message: String,
    cause: Throwable? = null,
    val retryable: Boolean = true
) : WeatherDataException(message, cause)

/**
 * The response was received but could not be interpreted (missing fields, malformed JSON,
 * or inconsistent parallel arrays).
 */
class ParseException(
    message: String,
    cause: Throwable? = null
) : WeatherDataException(message, cause)
