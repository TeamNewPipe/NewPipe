// SPDX-FileCopyrightText: 2025 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.sabr.integration

import android.util.Log
import java.io.IOException
import java.io.InputStream
import java.util.concurrent.atomic.AtomicInteger
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody
import org.schabi.newpipe.DownloaderImpl
import org.schabi.newpipe.sabr.core.SabrCaptchaException
import org.schabi.newpipe.sabr.core.SabrException
import org.schabi.newpipe.sabr.core.SabrHttpBlockedException
import org.schabi.newpipe.sabr.core.SabrHttpRequest
import org.schabi.newpipe.sabr.core.SabrProtocolException
import org.schabi.newpipe.sabr.core.SabrResponse
import org.schabi.newpipe.sabr.core.SabrTransport
import org.schabi.newpipe.sabr.core.SabrTransportException

/**
 * The app's HTTP POST of a SABR request.
 *
 * <p>
 * This is the only place where the protocol core touches the network, and it lives outside the
 * core. The app's OkHttp client and cookie lookup are injected here: [client] is the process-wide
 * client built by [DownloaderImpl] (timeouts, compression interceptors and connection pool), and
 * [cookieProvider] supplies the app's YouTube restricted-mode and reCAPTCHA cookies. The request
 * itself is SABR-specific: an HTTP POST carrying protobuf bytes, UMP headers/content type
 * validation, endpoint failover for 5xx responses and SABR status mapping.
 *
 * SABR keeps its own retry policy: this transport fails over 5xx responses to the next endpoint,
 * while [org.schabi.newpipe.sabr.core.SabrSession] owns session retry/backoff. ExoPlayer keeps
 * the app's default load-error policy for failures that still reach its chunk loader.
 */
class OkHttpSabrTransport(
    private val client: OkHttpClient,
    private val cookieProvider: (String) -> String = ::appCookies
) : SabrTransport {

    private val callLock = Any()
    private var activeCall: Call? = null
    private var cancelled = false

    override fun execute(request: SabrHttpRequest): SabrResponse {
        if (request.urls.isEmpty()) {
            throw SabrTransportException("SABR request has no endpoint")
        }

        var lastFailure: IOException? = null
        var attempt = 0
        for (url in request.urls) {
            attempt++
            try {
                return executeOn(url, request, attempt)
            } catch (e: RetryableHttpFailure) {
                Log.w(
                    TAG,
                    "failover attempt=$attempt/${request.urls.size} reason=${e.error.message}"
                )
                lastFailure = e.error
            } catch (e: SabrException) {
                throw e
            } catch (e: IOException) {
                Log.w(
                    TAG,
                    "retry attempt=$attempt/${request.urls.size} ioError=${e.javaClass.simpleName}: ${e.message}"
                )
                lastFailure = e
            }
        }
        val failure = lastFailure
        if (failure is SabrTransportException) throw failure
        Log.w(TAG, "request failed on all ${request.urls.size} endpoints: ${failure?.message}")
        throw SabrTransportException(
            "SABR request failed on all ${request.urls.size} endpoints",
            failure
        )
    }

    override fun cancel() {
        synchronized(callLock) {
            cancelled = true
            activeCall?.cancel()
        }
    }

    private fun executeOn(url: String, request: SabrHttpRequest, attempt: Int): SabrResponse {
        val call = client.newCall(buildRequest(url, request))
        synchronized(callLock) {
            if (cancelled) {
                call.cancel()
                throw SabrTransportException("SABR session released")
            }
            activeCall = call
        }
        try {
            val response = call.execute()
            try {
                // Wrap the response so that the Call reference is kept until close() is called.
                // This ensures cancel() can still interrupt the in-flight request during body reading.
                return handle(response, call)
            } catch (e: Throwable) {
                response.close()
                throw e
            }
        } catch (e: Throwable) {
            // If execute() or handle() throws before we create the response wrapper,
            // clear the active call and rethrow.
            synchronized(callLock) {
                if (activeCall === call) activeCall = null
            }
            throw e
        }
    }

    private fun buildRequest(url: String, request: SabrHttpRequest): Request {
        val headers = LinkedHashMap<String, String>()
        headers["User-Agent"] = DownloaderImpl.USER_AGENT
        headers["Content-Type"] = PROTOCOL_CONTENT_TYPE_VALUE
        headers["Accept"] = UMP_CONTENT_TYPE_VALUE
        headers["Accept-Encoding"] = "identity"

        request.headers.forEach { (name, value) -> headers[name] = value }

        val cookies = cookieProvider(url)
        if (cookies.isNotEmpty()) {
            val existing = headers["Cookie"]
            headers["Cookie"] = if (existing.isNullOrEmpty()) cookies else "$existing; $cookies"
        }

        val builder = Request.Builder().url(url)
        headers.forEach { (name, value) -> builder.header(name, value) }
        return builder.post(request.body.toRequestBody(PROTOCOL_CONTENT_TYPE)).build()
    }

    private fun handle(response: Response, call: Call): SabrResponse {
        when (val code = response.code) {
            HTTP_FORBIDDEN -> {
                Log.w(TAG, "HTTP $code - SABR session blocked by YouTube")
                throw SabrHttpBlockedException(
                    "SABR session blocked by YouTube (HTTP $code)"
                )
            }

            HTTP_TOO_MANY_REQUESTS -> {
                Log.w(TAG, "HTTP $code - SABR request needs a captcha")
                throw SabrCaptchaException(
                    "SABR request needs a captcha (HTTP $code)"
                )
            }

            !in 200..299 -> {
                Log.w(TAG, "HTTP $code from ${response.request.url}")
                val failure = SabrTransportException("SABR request failed with HTTP $code")
                if (code in 500..599) throw RetryableHttpFailure(failure)
                throw failure
            }
        }

        val contentType = response.header("Content-Type")
        if (!isUmpContentType(contentType)) {
            Log.w(TAG, "HTTP ${response.code} but content type '$contentType' is not UMP")
            throw SabrProtocolException(
                "SABR response is not a UMP stream: content type '$contentType'"
            )
        }

        return OkHttpSabrResponse(response, response.body, call) { c ->
            synchronized(callLock) {
                if (activeCall === c) activeCall = null
            }
        }
    }

    companion object {
        private const val TAG = "SabrTransport"
        private val TOTAL_POSTS = AtomicInteger(0)

        private const val HTTP_FORBIDDEN = 403
        private const val HTTP_TOO_MANY_REQUESTS = 429

        private const val PROTOCOL_CONTENT_TYPE_VALUE = "application/x-protobuf"
        private const val UMP_CONTENT_TYPE_VALUE = "application/vnd.yt-ump"
        private val PROTOCOL_CONTENT_TYPE = PROTOCOL_CONTENT_TYPE_VALUE.toMediaType()

        @JvmStatic
        fun isUmpContentType(contentType: String?): Boolean {
            if (contentType == null) return false
            val type = contentType.substringBefore(';').trim()
            return type.equals(UMP_CONTENT_TYPE_VALUE, ignoreCase = true)
        }

        @JvmStatic
        fun usingSharedClient(): OkHttpSabrTransport = OkHttpSabrTransport(DownloaderImpl.getInstance().client)
    }
}

private class RetryableHttpFailure(val error: SabrTransportException) :
    IOException(error.message, error)

private fun appCookies(url: String): String = DownloaderImpl.getInstance()?.getCookies(url).orEmpty()

private class OkHttpSabrResponse(
    private val response: Response,
    responseBody: ResponseBody,
    private val call: Call,
    private val onClose: (Call) -> Unit
) : SabrResponse {
    override val body: InputStream = responseBody.byteStream()

    override fun close() {
        response.close()
        onClose(call)
    }
}
