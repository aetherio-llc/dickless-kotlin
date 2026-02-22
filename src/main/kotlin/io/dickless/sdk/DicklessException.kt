package io.dickless.sdk

/**
 * Thrown when the dickless.io API responds with `success = false`.
 *
 * [code] contains the machine-readable error code (e.g. `"RATE_LIMITED"`)
 * and [message] contains the human-readable description.
 */
class DicklessException(message: String, val code: String) : RuntimeException(message)
