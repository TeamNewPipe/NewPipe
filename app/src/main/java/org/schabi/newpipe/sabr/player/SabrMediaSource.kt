// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.sabr.player

import android.util.Log
import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Timeline
import com.google.android.exoplayer2.source.BaseMediaSource
import com.google.android.exoplayer2.source.MediaPeriod
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.SinglePeriodTimeline
import com.google.android.exoplayer2.upstream.Allocator
import com.google.android.exoplayer2.upstream.DefaultLoadErrorHandlingPolicy
import com.google.android.exoplayer2.upstream.LoadErrorHandlingPolicy
import com.google.android.exoplayer2.upstream.TransferListener
import org.schabi.newpipe.sabr.core.SabrClosedException
import org.schabi.newpipe.sabr.core.SabrFormat
import org.schabi.newpipe.sabr.core.SabrSession
import org.schabi.newpipe.sabr.core.SabrStreamSpec

internal class SabrMediaSource(
    private val mediaItem: MediaItem,
    private val spec: SabrStreamSpec,
    private val loadErrorHandlingPolicy: LoadErrorHandlingPolicy = DefaultLoadErrorHandlingPolicy()
) : BaseMediaSource() {

    private val videoFormats: List<SabrFormat> get() = spec.videoFormats

    private val audioFormats: List<SabrFormat> get() = spec.audioFormats

    /**
     * The session the source plays.
     *
     * The session is created and started in [prepareSourceInternal], so a source that is
     * never prepared — a queue neighbour dropped before preparation — never starts a session
     * and leaves no pump thread or open response behind.
     */
    private var session: SabrSession? = null

    private var dataSourceFactory: SabrDataSource.Factory? = null

    override fun getMediaItem(): MediaItem = mediaItem

    override fun prepareSourceInternal(transferListener: TransferListener?) {
        val active: SabrSession = session ?: spec.createSession().also {
            session = it
        }
        dataSourceFactory = SabrDataSource.Factory(active)
            .setTransferListener(transferListener)
        refreshSourceInfo(buildTimeline(active))
    }

    override fun maybeThrowSourceInfoRefreshError() {
        val active = session
            ?: throw SabrClosedException("SabrMediaSource has no session to play")
        val factory = dataSourceFactory
            ?: throw SabrClosedException("SabrMediaSource has no data source to play")
        active.fatalError?.let {
            Log.w(TAG, "fatal session error surfaced to the player: $it")
            throw sabrLoadException(it, factory.errorDataSpec())
        }
    }

    override fun createPeriod(
        id: MediaSource.MediaPeriodId,
        allocator: Allocator,
        startPositionUs: Long
    ): MediaPeriod {
        val active = session
            ?: throw SabrClosedException("SabrMediaSource has no session to play")
        val factory = dataSourceFactory
            ?: throw SabrClosedException("SabrMediaSource has no data source to play")
        return SabrMediaPeriod(
            session = active,
            videoFormats = videoFormats,
            audioFormats = audioFormats,
            allocator = allocator,
            loadErrorHandlingPolicy = loadErrorHandlingPolicy,
            mediaSourceEventDispatcher = createEventDispatcher(id),
            drmSessionManager = com.google.android.exoplayer2.drm.DrmSessionManager.DRM_UNSUPPORTED,
            drmEventDispatcher = createDrmEventDispatcher(id),
            playerId = getPlayerId(),
            dataSourceFactory = factory
        )
    }

    override fun releasePeriod(mediaPeriod: MediaPeriod) {
        (mediaPeriod as? SabrMediaPeriod)?.release()
    }

    override fun releaseSourceInternal() {
        session?.release()
        session = null
        dataSourceFactory = null
    }

    private fun buildTimeline(session: SabrSession): Timeline {
        val durationUs = session.durationUs
        val dynamic = durationUs <= 0
        return SinglePeriodTimeline(
            if (dynamic) C.TIME_UNSET else durationUs,
            true,
            dynamic,
            false,
            null,
            mediaItem
        )
    }

    companion object {
        private const val TAG = "SabrMediaSource"
    }
}
