package org.schabi.newpipe.util.potoken

import org.schabi.newpipe.extractor.exceptions.ExtractionException

class PoTokenException(message: String) : Exception(message)

// to be thrown if the WebView provided by the system is broken
class BadWebViewException(message: String) : Exception(message)

/**
 * Thrown when the PO token / attestation protocol cannot be completed: a required field is
 * missing from YouTube's attestation bootstrap, the mint session is closed or times out, or the
 * request could not be posted.
 *
 * Extends [ExtractionException] so it is reported as an extraction problem rather than as a
 * network one.
 */
class PoTokenProtocolException(message: String, cause: Throwable? = null) :
    ExtractionException(message, cause)

fun buildExceptionForJsError(error: String): Exception {
    return if (error.contains("SyntaxError")) {
        BadWebViewException(error)
    } else {
        PoTokenException(error)
    }
}
