// SPDX-FileCopyrightText: 2027 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later
//
// Derived from PipePipe's LocalDomPoTokenProvider, modified for NewPipe.

package org.schabi.newpipe.util.potoken

import android.content.Context
import android.util.Log
import com.grack.nanojson.JsonObject
import com.grack.nanojson.JsonParser
import com.grack.nanojson.JsonWriter
import java.io.Closeable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import okio.ByteString.Companion.decodeBase64
import okio.ByteString.Companion.toByteString
import org.schabi.newpipe.DownloaderImpl
import org.schabi.newpipe.SharedWebViewRuntime
import org.schabi.newpipe.extractor.services.youtube.PoTokenProvider
import org.schabi.newpipe.extractor.services.youtube.PoTokenResult
import org.schabi.newpipe.ktx.isNetworkRelated
import org.schabi.newpipe.util.DeviceUtils

object LocalDomPoTokenProvider : PoTokenProvider {
    private lateinit var appContext: Context
    private val initializationExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "YoutubePoTokenWarmup").apply { isDaemon = true }
    }
    private val initializationLock = Any()

    @Volatile
    private var initializationTask: FutureTask<MintState>? = null

    override fun getWebClientPoToken(videoId: String): PoTokenResult? {
        if (!DeviceUtils.supportsWebView()) {
            return null
        }
        val state = getState()
        val (bootstrap, rawToken) = try {
            state.bootstrap to mint(state, videoId)
        } catch (first: Exception) {
            // A minter can be broken without being expired, for example when the WebView that
            // ran it lost its JavaScript state. Rebuilding it once and minting again is what the
            // previous provider did; without it one bad mint fails every later request until the
            // process restarts.
            Log.w(TAG, "Minting a PO token failed, rebuilding the minter once", first)
            invalidate()
            val rebuilt = getState()
            rebuilt.bootstrap to mint(rebuilt, videoId)
        }
        val token = encodeToken(rawToken)
        return PoTokenResult(
            bootstrap.visitorData,
            token,
            token,
            bootstrap.clientVersion
        )
    }

    private fun mint(state: MintState, videoId: String): ByteArray = when (state.bootstrap.binding) {
        YoutubePoTokenBinding.CONTENT -> state.session.mint(videoId)

        YoutubePoTokenBinding.SESSION -> requireNotNull(state.sessionPoToken).clone()

        YoutubePoTokenBinding.NONE -> throw PoTokenProtocolException(
            "YouTube home does not enable a supported PO token binding"
        )
    }

    private fun encodeToken(token: ByteArray): String = token.toByteString().base64Url().trimEnd('=')

    /**
     * Drops the cached minter so that the next request builds a fresh one.
     *
     * Nothing is warmed up eagerly: this is called because the current minter is known to be
     * broken, and rebuilding has to wait for the next request anyway.
     *
     * Known gap: a SABR session that reports `ATTESTATION_REQUIRED` still sends the token it
     * was started with until it gives up, so a token YouTube rejects is not replaced
     * mid-playback. Wiring that status to this method needs a mutable PO token in
     * `SabrSession` and a remint budget, and is deliberately left out here.
     */
    fun invalidate() {
        val sessionToClose: PersistentMintSession
        synchronized(initializationLock) {
            val task = initializationTask ?: return
            if (!task.isDone || task.isCancelled) return
            val state = try {
                task.get()
            } catch (_: Exception) {
                initializationTask = null
                return
            }
            initializationTask = null
            sessionToClose = state.session
        }
        sessionToClose.close()
        Log.i(TAG, "Discarded the PO token minter, the next request will rebuild it")
    }

    private fun getState(): MintState {
        var retriedStaleFailure = false
        var discardedExpiredSessions = 0
        while (true) {
            val task = ensureInitializationTask()
            // A task that already finished belongs to an earlier request, so its failure must
            // not fail this one without a fresh attempt.
            val finishedBeforeRequest = task.isDone
            val state = try {
                task.get()
            } catch (error: InterruptedException) {
                Thread.currentThread().interrupt()
                throw PoTokenProtocolException("Global PO token initialization interrupted", error)
            } catch (error: ExecutionException) {
                synchronized(initializationLock) {
                    if (initializationTask === task) {
                        initializationTask = null
                    }
                }
                if (finishedBeforeRequest && !retriedStaleFailure) {
                    retriedStaleFailure = true
                    continue
                }
                throw initializationError(
                    error.cause ?: error,
                    "Global PO token initialization failed"
                )
            }
            if (!state.session.isExpired()) {
                return state
            }
            synchronized(initializationLock) {
                if (initializationTask === task) {
                    initializationTask = null
                    state.session.close()
                }
            }
            // A session that is already dead when it is handed out means the server answered
            // with a token lifetime we cannot use. Rebuilding once separates that from a session
            // that simply expired while this request was waiting for it; without this bound the
            // extraction thread would sit here forever, fetching the YouTube home page, running
            // BotGuard and calling jnn-pa again and again.
            if (++discardedExpiredSessions > MAX_EXPIRED_SESSION_REBUILDS) {
                throw PoTokenProtocolException(
                    "Global PO token session expired again right after it was rebuilt"
                )
            }
        }
    }

    private fun ensureInitializationTask(): FutureTask<MintState> {
        initializationTask?.let { return it }
        synchronized(initializationLock) {
            initializationTask?.let { return it }
            val task = FutureTask {
                val bootstrap = fetchHomeBootstrap()
                if (bootstrap.binding == YoutubePoTokenBinding.NONE) {
                    throw PoTokenProtocolException(
                        "YouTube home does not enable a supported PO token binding"
                    )
                }
                val session = PersistentMintSession.create(
                    appContext,
                    bootstrap
                )
                try {
                    val sessionPoToken = if (bootstrap.binding == YoutubePoTokenBinding.SESSION) {
                        session.mint(bootstrap.visitorData)
                    } else {
                        null
                    }
                    Log.i(
                        TAG,
                        "Global PO minter ready client=${bootstrap.clientName} " +
                            "version=${bootstrap.clientVersion} " +
                            "binding=${bootstrap.binding}"
                    )
                    MintState(
                        bootstrap,
                        session,
                        sessionPoToken
                    )
                } catch (error: Throwable) {
                    session.close()
                    throw error
                }
            }
            initializationTask = task
            initializationExecutor.execute(task)
            return task
        }
    }

    private fun fetchHomeBootstrap(): YoutubePageAttestationBootstrap {
        val downloader = DownloaderImpl.getInstance()
            ?: throw PoTokenProtocolException("DownloaderImpl is not initialized")
        val response = downloader.get(
            YOUTUBE_HOME,
            mapOf(
                "Accept-Language" to listOf("en-US"),
                "Cookie" to listOf(ANONYMOUS_COOKIE),
                "User-Agent" to listOf(SharedWebViewRuntime.getUserAgent(appContext))
            )
        )
        if (response.responseCode() != 200) {
            throw PoTokenProtocolException(
                "YouTube home initialization failed: ${response.responseCode()}"
            )
        }
        return parseYoutubePageAttestationBootstrap(response.responseBody())
    }

    private data class MintState(
        val bootstrap: YoutubePageAttestationBootstrap,
        val session: PersistentMintSession,
        val sessionPoToken: ByteArray?
    )

    /**
     * Binds the provider to the application context and tells it what to do when the WebView
     * that runs the minter dies.
     *
     * Deliberately warms nothing up: starting the app must not fetch the YouTube home page, run
     * Google's BotGuard and hold a WebView for someone who only ever opens PeerTube or
     * SoundCloud. The first YouTube request builds everything it needs.
     */
    @JvmStatic
    fun initialize(context: Context) {
        synchronized(initializationLock) {
            if (!::appContext.isInitialized) {
                appContext = context.applicationContext
            }
        }
        SharedWebViewRuntime.get(appContext).setWebViewDeathListener { invalidate() }
    }

    private const val TAG = "YoutubeGlobalPoToken"

    /** How often one request may discard an already expired session before giving up. */
    private const val MAX_EXPIRED_SESSION_REBUILDS = 1

    // The WebView user agent is mobile; app=desktop keeps the WEB home and its WEB attestation.
    private const val YOUTUBE_HOME = "https://www.youtube.com/?app=desktop&persist_app=1"
    private const val ANONYMOUS_COOKIE = "PREF=hl=en&gl=US&app=desktop"
}

private class PersistentMintSession private constructor(
    context: Context,
    private val initialization: InitWaiter,
    private val bootstrap: YoutubePageAttestationBootstrap
) : Closeable {
    private val runtime = SharedWebViewRuntime.get(context.applicationContext)
    private val userAgent = SharedWebViewRuntime.getUserAgent(context)
    private val sessionId = runtime.registerSabrLocalDomCallbacks(Callbacks())
    private val tokenWaiters = mutableMapOf<String, TokenWaiter>()

    @Volatile
    private var closed = false

    @Volatile
    private var expiresAtMs = Long.MAX_VALUE

    private fun loadScriptAndInitialize() {
        try {
            runtime.ensureReady(INIT_TIMEOUT_MS, "Local DOM PO token initialization")
            runtime.evaluateJavascriptBlocking(
                runtime.loadAsset(ASSET) + "\ntrue",
                INIT_TIMEOUT_MS,
                "Local DOM BotGuard helper injection"
            )
            downloadAndRunBotguard()
        } catch (error: Throwable) {
            failInitialization(error)
        }
    }

    @Synchronized
    @Throws(PoTokenProtocolException::class)
    fun mint(identifier: String): ByteArray {
        if (closed) {
            throw PoTokenProtocolException("Local DOM PO token session is closed")
        }
        val waiter = TokenWaiter()
        synchronized(tokenWaiters) {
            tokenWaiters[identifier] = waiter
        }
        val posted = runtime.evaluateJavascript(
            "newPipeSabrObtainPoToken(" + jsonString(sessionId) + ", " +
                jsonString(identifier) + ", " + stringToSabrU8(identifier) + ");",
            null
        ) { error -> onTokenError(identifier, error) }
        if (!posted) {
            synchronized(tokenWaiters) {
                tokenWaiters.remove(identifier)
            }
            throw PoTokenProtocolException("Could not post Local DOM PO token generation")
        }
        try {
            if (!waiter.latch.await(TOKEN_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                synchronized(tokenWaiters) {
                    tokenWaiters.remove(identifier)
                }
                throw PoTokenProtocolException("Local DOM PO token generation timed out")
            }
        } catch (error: InterruptedException) {
            Thread.currentThread().interrupt()
            synchronized(tokenWaiters) {
                tokenWaiters.remove(identifier)
            }
            throw PoTokenProtocolException("Local DOM PO token generation interrupted", error)
        }
        waiter.error.get()?.let {
            throw PoTokenProtocolException("Local DOM PO token generation failed: ${it.message}", it)
        }
        val token = waiter.token.get()
        if (token == null || token.isEmpty()) {
            throw PoTokenProtocolException("Local DOM PO token generation returned no token")
        }
        return token
    }

    fun isExpired(): Boolean {
        return closed || System.currentTimeMillis() >= expiresAtMs - EXPIRY_MARGIN_MS
    }

    override fun close() {
        closed = true
        runtime.unregisterSabrLocalDomCallbacks(sessionId)
        synchronized(tokenWaiters) {
            tokenWaiters.values.forEach {
                it.error.set(PoTokenProtocolException("Local DOM PO token session closed"))
                it.latch.countDown()
            }
            tokenWaiters.clear()
        }
        runtime.evaluateJavascript(
            "newPipeSabrDeleteSession(" + jsonString(sessionId) + ");",
            null,
            null
        )
    }

    private fun makeBotguardServiceRequest(
        url: String,
        data: String,
        contentType: String = "application/json+protobuf",
        extraHeaders: Map<String, List<String>> = emptyMap(),
        onSuccess: (String) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        botguardRequestExecutor.execute {
            try {
                val downloader = DownloaderImpl.getInstance()
                    ?: throw PoTokenProtocolException("DownloaderImpl is not initialized")
                val response = downloader.post(
                    url,
                    mapOf(
                        "User-Agent" to listOf(userAgent),
                        "Accept" to listOf("application/json"),
                        "Content-Type" to listOf(contentType),
                        "x-goog-api-key" to listOf(LOCAL_DOM_GOOGLE_API_KEY),
                        "x-user-agent" to listOf("grpc-web-javascript/0.1")
                    ) + extraHeaders,
                    data.toByteArray()
                )
                if (response.responseCode() != 200) {
                    throw PoTokenProtocolException(
                        "Local DOM BotGuard request failed: ${response.responseCode()}"
                    )
                }
                onSuccess(response.responseBody())
            } catch (error: Throwable) {
                onError(error)
            }
        }
    }

    private fun makeBotguardGetRequest(
        url: String,
        onSuccess: (String) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        botguardRequestExecutor.execute {
            try {
                val downloader = DownloaderImpl.getInstance()
                    ?: throw PoTokenProtocolException("DownloaderImpl is not initialized")
                val response = downloader.get(
                    url,
                    mapOf(
                        "User-Agent" to listOf(userAgent),
                        "Accept" to listOf("*/*")
                    )
                )
                if (response.responseCode() != 200) {
                    throw PoTokenProtocolException(
                        "Local DOM BotGuard GET failed: ${response.responseCode()}"
                    )
                }
                onSuccess(response.responseBody())
            } catch (error: Throwable) {
                onError(error)
            }
        }
    }

    private fun failInitialization(error: Throwable) {
        initialization.error.compareAndSet(null, error)
        initialization.latch.countDown()
        close()
    }

    private fun completeInitialization() {
        initialization.session.compareAndSet(null, this)
        initialization.latch.countDown()
    }

    private fun onTokenResult(identifier: String, poTokenU8: String) {
        val waiter = synchronized(tokenWaiters) {
            tokenWaiters.remove(identifier)
        } ?: return
        try {
            waiter.token.set(csvU8ToByteArray(poTokenU8))
        } catch (error: Throwable) {
            waiter.error.set(error)
        } finally {
            waiter.latch.countDown()
        }
    }

    private fun onTokenError(identifier: String, error: Throwable) {
        val waiter = synchronized(tokenWaiters) {
            tokenWaiters.remove(identifier)
        } ?: return
        waiter.error.set(error)
        waiter.latch.countDown()
    }

    private fun downloadAndRunBotguard() {
        val challenge = bootstrap.challenge
        val inlineInterpreter = challenge.interpreterJavascript
        if (inlineInterpreter != null) {
            runBotguard(challenge, inlineInterpreter)
        } else {
            makeBotguardGetRequest(
                requireNotNull(challenge.interpreterUrl),
                onSuccess = { runBotguard(challenge, it) },
                onError = ::failInitialization
            )
        }
    }

    private fun runBotguard(
        challenge: SabrAttChallengeData,
        interpreterJavascript: String
    ) {
        runtime.evaluateJavascript(
            "newPipeSabrRunBotguard(" + jsonString(sessionId) + ", " +
                jsonString(bootstrap.eventId) + ", " +
                buildSabrAttChallengeData(challenge, interpreterJavascript) + ");",
            null
        ) { error -> failInitialization(error) }
    }

    private fun onRunBotguardResult(botguardResponse: String) {
        makeBotguardServiceRequest(
            "https://jnn-pa.googleapis.com/\$rpc/google.internal.waa.v1.Waa/GenerateIT",
            "[ \"$REQUEST_KEY\", \"$botguardResponse\" ]",
            onSuccess = { body ->
                try {
                    val integrityTokenData = parseSabrIntegrityTokenData(body)
                    val integrityToken = integrityTokenData.first
                    expiresAtMs = System.currentTimeMillis() +
                        TimeUnit.SECONDS.toMillis(integrityTokenData.second)
                    runtime.evaluateJavascript(
                        "newPipeSabrCreateMinter(" + jsonString(sessionId) + ", " +
                            integrityToken + ");",
                        null
                    ) { error -> failInitialization(error) }
                } catch (error: Throwable) {
                    failInitialization(error)
                }
            },
            onError = ::failInitialization
        )
    }

    private inner class Callbacks : SharedWebViewRuntime.SabrLocalDomCallbacks {
        override fun onJsInitializationError(error: String) {
            failInitialization(PoTokenProtocolException(error))
        }

        override fun onRunBotguardResult(botguardResponse: String) {
            this@PersistentMintSession.onRunBotguardResult(botguardResponse)
        }

        override fun onMinterReady() {
            completeInitialization()
        }

        override fun onObtainPoTokenResult(identifier: String, poTokenU8: String) {
            onTokenResult(identifier, poTokenU8)
        }

        override fun onObtainPoTokenError(identifier: String, error: String) {
            onTokenError(identifier, PoTokenProtocolException(error))
        }
    }

    private class TokenWaiter {
        val latch = CountDownLatch(1)
        val token = AtomicReference<ByteArray>()
        val error = AtomicReference<Throwable>()
    }

    private class InitWaiter {
        val latch = CountDownLatch(1)
        val session = AtomicReference<PersistentMintSession>()
        val error = AtomicReference<Throwable>()
    }

    companion object {
        private const val ASSET = "sabr_po_token.js"
        private const val TOKEN_TIMEOUT_MS = 30_000L
        private const val INIT_TIMEOUT_MS = 60_000L
        private const val REQUEST_KEY = "O43z0dpjhgX20SCx4KAo"

        /**
         * Runs the BotGuard HTTP requests. They must not share the single initialization thread:
         * the initialization that asks for them blocks until they are done.
         */
        private val botguardRequestExecutor = Executors.newCachedThreadPool { runnable ->
            Thread(runnable, "SabrLocalDomPoTokenJnn").apply { isDaemon = true }
        }

        @Throws(PoTokenProtocolException::class)
        fun create(
            context: Context,
            bootstrap: YoutubePageAttestationBootstrap
        ): PersistentMintSession {
            val initialization = InitWaiter()
            val session = PersistentMintSession(
                context,
                initialization,
                bootstrap
            )
            session.loadScriptAndInitialize()
            try {
                if (!initialization.latch.await(INIT_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                    session.close()
                    throw PoTokenProtocolException("Local DOM PO token initialization timed out")
                }
            } catch (error: InterruptedException) {
                Thread.currentThread().interrupt()
                session.close()
                throw PoTokenProtocolException("Local DOM PO token initialization interrupted", error)
            }
            initialization.error.get()?.let {
                throw initializationError(it, "Local DOM PO token initialization failed")
            }
            return initialization.session.get()
                ?: throw PoTokenProtocolException(
                    "Local DOM PO token initialization returned no result"
                )
        }
    }
}

private const val LOCAL_DOM_GOOGLE_API_KEY =
    "AIzaSyDyT5W0Jh49F30Pqqtyfdf7pDLFKLJoAnw"

/**
 * A mint session is treated as expired this long before its integrity token really expires, so
 * that a token is never used in the last minute of its life. It therefore has to be declared at
 * file level: [parseSabrIntegrityTokenData] validates lifetimes against it.
 */
private const val EXPIRY_MARGIN_MS = 60_000L

/**
 * Keeps anti-bot blocks and network failures unwrapped so the error panel shows the matching
 * hint/action or the network error instead of a reportable protocol error.
 */
private fun initializationError(cause: Throwable, message: String): Throwable = when {
    cause.isNetworkRelated -> cause
    else -> PoTokenProtocolException("$message: ${cause.message}", cause)
}

private fun jsonString(value: String): String {
    return buildString(value.length + 2) {
        append('"')
        value.forEach { character ->
            when (character) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(character)
            }
        }
        append('"')
    }
}

private fun buildSabrAttChallengeData(
    challengeData: SabrAttChallengeData,
    interpreterJavascript: String
): String {
    return JsonWriter.string(
        JsonObject.builder()
            .`object`("interpreterJavascript")
            .value(
                "privateDoNotAccessOrElseSafeScriptWrappedValue",
                interpreterJavascript
            )
            .end()
            .value("program", challengeData.program)
            .value("globalName", challengeData.globalName)
            .done()
    )
}

/**
 * Parses the answer of a BotGuard `GenerateIT` call.
 *
 * @return the integrity token as a JavaScript `Uint8Array` literal and its lifetime in seconds
 * @throws PoTokenProtocolException when the lifetime is missing or does not outlive
 * [EXPIRY_MARGIN_MS]. Such a token is already expired the moment it is handed out, and accepting
 * it would make [LocalDomPoTokenProvider.getState] rebuild the session without ever being able
 * to use it.
 */
private fun parseSabrIntegrityTokenData(rawIntegrityTokenData: String): Pair<String, Long> {
    val integrityTokenData = JsonParser.array().from(rawIntegrityTokenData)
    // getLong returns 0 for an element that is not there at all.
    val lifetimeSeconds = integrityTokenData.getLong(1)
    if (lifetimeSeconds <= EXPIRY_MARGIN_MS / 1000) {
        throw PoTokenProtocolException(
            "BotGuard integrity token lifetime is too short to use: ${lifetimeSeconds}s"
        )
    }
    return base64ToU8(integrityTokenData.getString(0)) to lifetimeSeconds
}

private fun stringToSabrU8(value: String): String {
    return newUint8Array(value.toByteArray())
}

private fun csvU8ToByteArray(value: String): ByteArray {
    if (value.isBlank()) {
        return ByteArray(0)
    }
    return value.split(",").map { it.toUByte().toByte() }.toByteArray()
}

private fun base64ToU8(base64: String): String {
    return newUint8Array(base64ToByteArray(base64))
}

private fun newUint8Array(contents: ByteArray): String {
    return "new Uint8Array([" + contents.joinToString(separator = ",") {
        it.toUByte().toString()
    } + "])"
}

private fun base64ToByteArray(base64: String): ByteArray {
    val normalized = base64
        .replace('-', '+')
        .replace('_', '/')
        .replace('.', '=')
    return requireNotNull(normalized.decodeBase64()) { "Invalid base64" }.toByteArray()
}
