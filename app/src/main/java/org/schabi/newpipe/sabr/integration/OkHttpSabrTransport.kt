// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.integration

import android.util.Log
import java.io.IOException
import java.io.InputStream
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.schabi.newpipe.DownloaderImpl
import org.schabi.newpipe.sabr.core.SabrCaptchaException
import org.schabi.newpipe.sabr.core.SabrException
import org.schabi.newpipe.sabr.core.SabrHttpBlockedException
import org.schabi.newpipe.sabr.core.SabrHttpRequest
import org.schabi.newpipe.sabr.core.SabrProtocolException
import org.schabi.newpipe.sabr.core.SabrResponse
import org.schabi.newpipe.sabr.core.SabrTransport
import org.schabi.newpipe.sabr.core.SabrTransportException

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
        request.urls.forEachIndexed { index, url ->
            try {
                return executeOn(url, request)
            } catch (e: SabrException) {
                throw e
            } catch (e: IOException) {
                val cause = (e as? RetryableHttpFailure)?.error ?: e
                Log.w(TAG, "endpoint ${index + 1}/${request.urls.size} failed: $cause")
                lastFailure = cause
            }
        }

        throw lastFailure as? SabrTransportException
            ?: SabrTransportException(
                "SABR request failed on all ${request.urls.size} endpoints",
                lastFailure
            )
    }

    override fun cancel() {
        synchronized(callLock) {
            cancelled = true
            activeCall?.cancel()
        }
    }

    private fun executeOn(url: String, request: SabrHttpRequest): SabrResponse {
        val call = client.newCall(buildRequest(url, request))
        register(call)

        var response: Response? = null
        var handedOff = false
        try {
            val received = call.execute()
            response = received
            validate(received)
            val result = OkHttpSabrResponse(received) { unregister(call) }
            handedOff = true
            return result
        } finally {
            if (!handedOff) {
                response?.close()
                unregister(call)
            }
        }
    }

    private fun register(call: Call) {
        synchronized(callLock) {
            if (cancelled) throw SabrTransportException("SABR session released")
            activeCall = call
        }
    }

    private fun unregister(call: Call) {
        synchronized(callLock) {
            if (activeCall === call) activeCall = null
        }
    }

    private fun buildRequest(url: String, request: SabrHttpRequest): Request {
        val builder = Request.Builder()
            .url(url)
            .header("User-Agent", DownloaderImpl.USER_AGENT)
            .header("Content-Type", PROTOCOL_CONTENT_TYPE_VALUE)
            .header("Accept", UMP_CONTENT_TYPE_VALUE)
            .header("Accept-Encoding", "identity")
        request.headers.forEach { (name, value) -> builder.header(name, value) }

        val requestCookies = request.headers.entries
            .firstOrNull { it.key.equals("Cookie", ignoreCase = true) }
            ?.value
        val cookies = listOfNotNull(requestCookies, cookieProvider(url))
            .filter { it.isNotEmpty() }
            .joinToString("; ")
        if (cookies.isNotEmpty()) builder.header("Cookie", cookies)

        return builder.post(request.body.toRequestBody(PROTOCOL_CONTENT_TYPE)).build()
    }

    /** Throws unless [response] is a successful UMP stream. */
    private fun validate(response: Response) {
        if (!response.isSuccessful) {
            Log.w(TAG, "HTTP ${response.code} from ${response.request.url}")
            throw exceptionFor(response.code)
        }

        val contentType = response.header("Content-Type")
        if (!isUmpContentType(contentType)) {
            Log.w(TAG, "HTTP ${response.code} but content type '$contentType' is not UMP")
            throw SabrProtocolException(
                "SABR response is not a UMP stream: content type '$contentType'"
            )
        }
    }

    private fun exceptionFor(code: Int): Exception = when (code) {
        HTTP_FORBIDDEN ->
            SabrHttpBlockedException("SABR session blocked by YouTube (HTTP $code)")

        HTTP_TOO_MANY_REQUESTS ->
            SabrCaptchaException("SABR request needs a captcha (HTTP $code)")

        else -> {
            val failure = SabrTransportException("SABR request failed with HTTP $code")
            if (code in 500..599) RetryableHttpFailure(failure) else failure
        }
    }

    companion object {
        private const val TAG = "SabrTransport"

        private const val HTTP_FORBIDDEN = 403
        private const val HTTP_TOO_MANY_REQUESTS = 429

        private const val PROTOCOL_CONTENT_TYPE_VALUE = "application/x-protobuf"
        private const val UMP_CONTENT_TYPE_VALUE = "application/vnd.yt-ump"
        private val PROTOCOL_CONTENT_TYPE = PROTOCOL_CONTENT_TYPE_VALUE.toMediaType()

        @JvmStatic
        fun isUmpContentType(contentType: String?): Boolean = contentType?.substringBefore(';')?.trim()
            .equals(UMP_CONTENT_TYPE_VALUE, ignoreCase = true)

        @JvmStatic
        fun usingSharedClient(): OkHttpSabrTransport = OkHttpSabrTransport(DownloaderImpl.getInstance().client)
    }
}

private class RetryableHttpFailure(val error: SabrTransportException) :
    IOException(error.message, error)

private fun appCookies(url: String): String = DownloaderImpl.getInstance()?.getCookies(url).orEmpty()

private class OkHttpSabrResponse(
    private val response: Response,
    private val onClose: () -> Unit
) : SabrResponse {
    override val body: InputStream = response.body.byteStream()

    override fun close() {
        response.close()
        onClose()
    }
}
