/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package org.schabi.newpipe.player.sponsorblock

import android.util.Log
import com.grack.nanojson.JsonObject
import com.grack.nanojson.JsonParser
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import okhttp3.Call
import okhttp3.Request
import org.schabi.newpipe.DownloaderImpl

/**
 * Client for the SponsorBlock API (https://wiki.sponsor.ajay.app/w/API_Docs).
 *
 * Uses the hash-prefix endpoint (`GET /api/skipSegments/{prefix}`) for privacy:
 * the server only ever sees the first 5 hex characters of the SHA-256 hash of
 * the video ID. Responses contain segments for several videos sharing the
 * prefix, so they are filtered by `videoID` locally.
 *
 * All failures (404, network errors, timeouts, malformed JSON) degrade to an
 * empty segment list; callers must not crash on them.
 */
class SponsorBlockApiClient(private val fetcher: Fetcher) {

    /** Performs a GET request and returns the HTTP code and body. */
    fun interface Fetcher {
        @Throws(Exception::class)
        fun get(url: String): FetchResult
    }

    data class FetchResult(val code: Int, val body: String?)

    /**
     * Fetches skip segments for [videoId] restricted to [categories] (API names).
     * Must be called from a background thread.
     */
    fun fetchSegments(
        videoId: String,
        categories: Set<String>,
        serverAddress: String
    ): List<SponsorSegment> {
        val url = buildHashPrefixUrl(serverAddress, videoId, categories)
        val result = try {
            fetcher.get(url)
        } catch (e: Exception) {
            logWarn("Failed to fetch SponsorBlock segments for $videoId", e)
            return emptyList()
        }
        if (result.code == HTTP_NOT_FOUND) {
            return emptyList()
        }
        if (result.code != HTTP_OK || result.body.isNullOrEmpty()) {
            logWarn("SponsorBlock request failed with HTTP ${result.code}")
            return emptyList()
        }
        return parseResponse(result.body, videoId)
    }

    /** Cancels the in-flight request, if any. */
    fun cancel() {
        (fetcher as? CancellableFetcher)?.cancel()
    }

    interface CancellableFetcher : Fetcher {
        fun cancel()
    }

    companion object {
        private const val TAG = "SponsorBlockApiClient"
        private const val HTTP_OK = 200
        private const val HTTP_NOT_FOUND = 404

        // android.util.Log is stubbed in unit tests; never let logging break parsing.
        private fun logWarn(message: String, throwable: Throwable? = null) {
            try {
                if (throwable != null) {
                    Log.w(TAG, message, throwable)
                } else {
                    Log.w(TAG, message)
                }
            } catch (ignored: RuntimeException) {
                // Not on Android (e.g. unit tests): silently skip logging.
            }
        }

        /** First 5 hex characters of the SHA-256 hash of [videoId] (UTF-8). */
        @JvmStatic
        fun sha256HashPrefix(videoId: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
                .digest(videoId.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }.substring(0, 5)
        }

        @JvmStatic
        fun buildHashPrefixUrl(
            serverAddress: String,
            videoId: String,
            categories: Set<String>
        ): String {
            val server = serverAddress.trimEnd('/')
            val prefix = sha256HashPrefix(videoId)
            val categoriesJson = categories.joinToString(separator = ",", prefix = "[", postfix = "]") {
                "\"$it\""
            }
            val actionTypesJson = "[\"${SponsorActionType.SKIP.apiName}\"]"
            val encodedCategories = URLEncoder.encode(categoriesJson, Charsets.UTF_8.name())
            val encodedActionTypes = URLEncoder.encode(actionTypesJson, Charsets.UTF_8.name())
            return "$server/api/skipSegments/$prefix" +
                "?categories=$encodedCategories" +
                "&actionTypes=$encodedActionTypes&service=YouTube"
        }

        /**
         * Parses a hash-prefix endpoint response and returns the `skip` segments
         * belonging to [videoId], sorted by start time. Malformed entries are
         * skipped instead of failing the whole response.
         */
        @JvmStatic
        fun parseResponse(body: String, videoId: String): List<SponsorSegment> {
            val root = try {
                JsonParser.array().from(body)
            } catch (e: Exception) {
                logWarn("Failed to parse SponsorBlock response", e)
                return emptyList()
            }
            val segments = mutableListOf<SponsorSegment>()
            for (entry in root) {
                val videoObject = entry as? JsonObject ?: continue
                if (!videoId.equals(videoObject.getString("videoID", null), ignoreCase = true)) {
                    continue
                }
                val segmentArray = videoObject.getArray("segments") ?: continue
                for (item in segmentArray) {
                    parseSegment(item as? JsonObject ?: continue)?.let { segments.add(it) }
                }
            }
            return segments.sortedBy { it.startMs }
        }

        private fun parseSegment(obj: JsonObject): SponsorSegment? {
            val actionType = SponsorActionType.fromApiName(obj.getString("actionType", null))
            if (actionType != SponsorActionType.SKIP) {
                return null
            }
            val range = obj.getArray("segment") ?: return null
            if (range.size < 2) return null
            val startSec = (range[0] as? Number)?.toDouble() ?: return null
            val endSec = (range[1] as? Number)?.toDouble() ?: return null
            val startMs = (startSec * 1000).toLong()
            val endMs = (endSec * 1000).toLong()
            if (endMs <= startMs) return null
            return SponsorSegment(
                uuid = obj.getString("UUID", "") ?: "",
                category = SponsorCategory.fromApiName(obj.getString("category", null)),
                startMs = startMs,
                endMs = endMs,
                actionType = actionType,
                votes = obj.getInt("votes", 0),
                locked = parseLocked(obj),
                videoDurationSec = obj.getDouble("videoDuration", 0.0).toFloat(),
                description = obj.getString("description", "") ?: ""
            )
        }

        private fun parseLocked(obj: JsonObject): Boolean {
            // The API reports `locked` as 0/1 (number) or, in some versions, boolean.
            return when (val value = obj.get("locked")) {
                is Boolean -> value
                is Number -> value.toInt() != 0
                else -> false
            }
        }

        /**
         * Extracts the YouTube video ID from common YouTube URLs
         * (`watch?v=`, `youtu.be/`, `/shorts/`, `/live/`, `/embed/`).
         * Returns null if no ID can be found.
         */
        @JvmStatic
        fun extractYouTubeVideoId(url: String?): String? {
            if (url.isNullOrEmpty()) return null
            val hashIndex = url.indexOf('#')
            val withoutFragment = if (hashIndex >= 0) url.substring(0, hashIndex) else url
            val queryIndex = withoutFragment.indexOf('?')
            val pathPart = if (queryIndex >= 0) {
                withoutFragment.substring(0, queryIndex)
            } else {
                withoutFragment
            }
            if (queryIndex >= 0) {
                val query = withoutFragment.substring(queryIndex + 1)
                for (param in query.split('&')) {
                    val eq = param.indexOf('=')
                    if (eq > 0 && param.substring(0, eq) == "v") {
                        val value = param.substring(eq + 1)
                        if (value.isNotEmpty()) return value
                    }
                }
            }
            val withoutScheme = pathPart.substringAfter("://", pathPart)
            val segments = withoutScheme.split('/').filter { it.isNotEmpty() }
            for ((index, segment) in segments.withIndex()) {
                if ((segment == "shorts" || segment == "live" || segment == "embed") &&
                    index + 1 < segments.size
                ) {
                    return segments[index + 1]
                }
            }
            val knownHosts = setOf("youtu.be")
            val host = segments.firstOrNull()
            if (host != null && knownHosts.contains(host.lowercase()) && segments.size > 1) {
                return segments[1]
            }
            return null
        }
    }
}

/**
 * [SponsorBlockApiClient.Fetcher] backed by the app's existing OkHttp downloader
 * client ([DownloaderImpl]) with a 5 second timeout. The in-flight [Call] can
 * be cancelled via [cancel] when the video changes or the player is released.
 */
class OkHttpSponsorBlockFetcher : SponsorBlockApiClient.CancellableFetcher {

    @Volatile
    private var currentCall: Call? = null

    override fun cancel() {
        currentCall?.cancel()
        currentCall = null
    }

    override fun get(url: String): SponsorBlockApiClient.FetchResult {
        val client = DownloaderImpl.getInstance().client.newBuilder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .callTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
        val call = client.newCall(
            Request.Builder()
                .url(url)
                .header("User-Agent", DownloaderImpl.USER_AGENT)
                .get()
                .build()
        )
        currentCall = call
        return call.execute().use { response ->
            SponsorBlockApiClient.FetchResult(
                response.code,
                response.body?.string()
            )
        }
    }

    companion object {
        private const val TIMEOUT_SECONDS = 5L
    }
}
