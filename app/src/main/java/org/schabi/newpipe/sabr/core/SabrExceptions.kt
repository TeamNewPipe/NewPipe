// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.core

import java.io.IOException

open class SabrException(message: String, cause: Throwable? = null) : IOException(message, cause)

/**
 * The session is blocked and cannot recover.
 */
open class SabrBlockedException(message: String) : SabrException(message)

/** A block caused by a real HTTP response (e.g. an actual HTTP 403 from YouTube). */
class SabrHttpBlockedException(message: String) : SabrBlockedException(message)

class SabrCaptchaException(message: String) : SabrException(message)

open class SabrProtocolException(message: String, cause: Throwable? = null) :
    SabrException(message, cause)

class SabrTransportException(message: String, cause: Throwable? = null) :
    SabrException(message, cause)

class SabrServerErrorException(val type: String, val code: Int) :
    SabrException("SABR error $code $type")

class SabrDescriptorException(message: String, cause: Throwable? = null) :
    SabrException(message, cause)

class SabrClosedException(message: String = "SABR session is closed") : SabrException(message)
