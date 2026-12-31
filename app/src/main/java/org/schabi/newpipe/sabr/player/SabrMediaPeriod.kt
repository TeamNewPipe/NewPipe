// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.player

import android.os.Handler
import android.os.Looper
import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.analytics.PlayerId
import com.google.android.exoplayer2.drm.DrmSessionEventListener
import com.google.android.exoplayer2.drm.DrmSessionManager
import com.google.android.exoplayer2.source.DefaultCompositeSequenceableLoaderFactory
import com.google.android.exoplayer2.source.MediaPeriod
import com.google.android.exoplayer2.source.MediaSourceEventListener
import com.google.android.exoplayer2.source.SampleStream
import com.google.android.exoplayer2.source.SequenceableLoader
import com.google.android.exoplayer2.source.TrackGroup
import com.google.android.exoplayer2.source.TrackGroupArray
import com.google.android.exoplayer2.source.chunk.ChunkSampleStream
import com.google.android.exoplayer2.trackselection.ExoTrackSelection
import com.google.android.exoplayer2.upstream.Allocator
import com.google.android.exoplayer2.upstream.LoadErrorHandlingPolicy
import java.util.concurrent.atomic.AtomicBoolean
import org.schabi.newpipe.sabr.core.SabrFormat
import org.schabi.newpipe.sabr.core.SabrRole
import org.schabi.newpipe.sabr.core.SabrSession

internal class SabrMediaPeriod(
    private val session: SabrSession,
    videoFormats: List<SabrFormat>,
    audioFormats: List<SabrFormat>,
    private val allocator: Allocator,
    private val loadErrorHandlingPolicy: LoadErrorHandlingPolicy,
    private val mediaSourceEventDispatcher: MediaSourceEventListener.EventDispatcher,
    private val drmSessionManager: DrmSessionManager,
    private val drmEventDispatcher: DrmSessionEventListener.EventDispatcher,
    private val playerId: PlayerId,
    private val dataSourceFactory: SabrDataSource.Factory
) : MediaPeriod,
    SequenceableLoader.Callback<ChunkSampleStream<SabrChunkSource>> {

    private class Group(
        val role: SabrRole,
        val formats: List<SabrFormat>,
        val trackGroup: TrackGroup
    )

    private val compositeSequenceableLoaderFactory = DefaultCompositeSequenceableLoaderFactory()

    private val groups: List<Group> = buildGroups(videoFormats, audioFormats)

    private val trackGroups = TrackGroupArray(*groups.map { it.trackGroup }.toTypedArray())

    private val notificationPending = AtomicBoolean(false)

    private var callback: MediaPeriod.Callback? = null
    private var handler: Handler? = null
    private var sampleStreams: Array<ChunkSampleStream<SabrChunkSource>> = emptyArray()
    private var compositeLoader: SequenceableLoader = compositeSequenceableLoaderFactory
        .createCompositeSequenceableLoader()

    override fun prepare(callback: MediaPeriod.Callback, positionUs: Long) {
        this.callback = callback
        handler = Handler(Looper.myLooper() ?: Looper.getMainLooper())
        session.setSegmentsChangedListener { onMediaChanged() }
        session.seekTo(positionUs)
        callback.onPrepared(this)
    }

    override fun maybeThrowPrepareError() {
        session.fatalError?.let { throw sabrLoadException(it, dataSourceFactory.errorDataSpec()) }
    }

    override fun getTrackGroups(): TrackGroupArray = trackGroups

    override fun selectTracks(
        selections: Array<ExoTrackSelection>,
        mayRetainStreamFlags: BooleanArray,
        streams: Array<SampleStream>,
        streamResetFlags: BooleanArray,
        positionUs: Long
    ): Long {
        val streamList = ArrayList<ChunkSampleStream<SabrChunkSource>>()

        @Suppress("UNCHECKED_CAST")
        val mutableStreams = streams as Array<SampleStream?>

        for (index in selections.indices) {
            @Suppress("SENSELESS_COMPARISON")
            val selection: ExoTrackSelection? = selections[index]

            @Suppress("UNCHECKED_CAST")
            val existing = mutableStreams[index] as? ChunkSampleStream<SabrChunkSource>
            if (existing != null && (selection == null || !mayRetainStreamFlags[index])) {
                existing.release()
                mutableStreams[index] = null
            }
            if (mutableStreams[index] == null && selection != null) {
                val stream = buildSampleStream(selection, positionUs)
                streamList.add(stream)
                mutableStreams[index] = stream
                streamResetFlags[index] = true
            } else if (mutableStreams[index] != null) {
                @Suppress("UNCHECKED_CAST")
                streamList.add(mutableStreams[index] as ChunkSampleStream<SabrChunkSource>)
            }
        }

        val selectedRoles = streamList.map { it.chunkSource.role }.toSet()
        for (role in listOf(SabrRole.VIDEO, SabrRole.AUDIO)) {
            if (role !in selectedRoles) session.clearDemand(role, owner = null)
        }

        sampleStreams = streamList.toTypedArray()
        compositeLoader = compositeSequenceableLoaderFactory.createCompositeSequenceableLoader(
            *sampleStreams
        )
        return positionUs
    }

    override fun discardBuffer(positionUs: Long, toKeyframe: Boolean) {
        sampleStreams.forEach { it.discardBuffer(positionUs, toKeyframe) }
    }

    override fun readDiscontinuity(): Long = C.TIME_UNSET

    override fun seekToUs(positionUs: Long): Long {
        session.seekTo(positionUs)
        sampleStreams.forEach { it.seekToUs(positionUs) }
        return positionUs
    }

    override fun getAdjustedSeekPositionUs(
        positionUs: Long,
        seekParameters: com.google.android.exoplayer2.SeekParameters
    ): Long {
        sampleStreams.firstOrNull { it.primaryTrackType == C.TRACK_TYPE_VIDEO }?.let { stream ->
            return stream.getAdjustedSeekPositionUs(positionUs, seekParameters)
        }
        return positionUs
    }

    override fun getBufferedPositionUs(): Long = compositeLoader.bufferedPositionUs

    override fun getNextLoadPositionUs(): Long = compositeLoader.nextLoadPositionUs

    override fun continueLoading(positionUs: Long): Boolean {
        session.setPlaybackPosition(positionUs)
        return compositeLoader.continueLoading(positionUs)
    }

    override fun isLoading(): Boolean = compositeLoader.isLoading

    override fun reevaluateBuffer(positionUs: Long) {
        session.setPlaybackPosition(positionUs)
        compositeLoader.reevaluateBuffer(positionUs)
    }

    override fun onContinueLoadingRequested(source: ChunkSampleStream<SabrChunkSource>) {
        callback?.onContinueLoadingRequested(this)
    }

    fun release() {
        session.setSegmentsChangedListener(null)
        sampleStreams.forEach { it.release() }
        sampleStreams = emptyArray()
        callback = null
        handler = null
    }

    private fun onMediaChanged() {
        val handler = this.handler ?: return
        if (!notificationPending.compareAndSet(false, true)) return
        val posted = handler.post {
            notificationPending.set(false)
            callback?.onContinueLoadingRequested(this)
        }
        if (!posted) notificationPending.set(false)
    }

    private fun buildSampleStream(
        selection: ExoTrackSelection,
        positionUs: Long
    ): ChunkSampleStream<SabrChunkSource> {
        val group = groups.getOrNull(trackGroups.indexOf(selection.trackGroup))
            ?: throw IllegalStateException("The track selection does not belong to this period")
        val chunkSource = SabrChunkSource(
            session = session,
            role = group.role,
            formats = group.formats,
            trackSelection = selection,
            dataSourceFactory = dataSourceFactory,
            playerId = playerId
        )
        return ChunkSampleStream(
            group.role.toPlayerTrackType(),
            null,
            null,
            chunkSource,
            this,
            allocator,
            positionUs,
            drmSessionManager,
            drmEventDispatcher,
            loadErrorHandlingPolicy,
            mediaSourceEventDispatcher
        )
    }

    private fun buildGroups(
        videoFormats: List<SabrFormat>,
        audioFormats: List<SabrFormat>
    ): List<Group> {
        val groups = ArrayList<Group>()

        if (videoFormats.isNotEmpty()) {
            val sorted = videoFormats.sortedWith(
                compareByDescending<SabrFormat> { it.height }.thenByDescending { it.bitrate }
            )
            groups.add(
                Group(
                    role = SabrRole.VIDEO,
                    formats = sorted,
                    trackGroup = TrackGroup(
                        VIDEO_GROUP_ID,
                        *sorted.map { it.toPlayerFormat() }.toTypedArray()
                    )
                )
            )
        }

        audioFormats
            .groupBy { Triple(it.language.orEmpty(), it.isDrc, it.isOriginalAudio) }
            .entries
            .sortedBy { "${it.key.first}-${it.key.second}-${it.key.third}" }
            .forEachIndexed { index, entry ->
                val sorted = entry.value.sortedByDescending { it.bitrate }
                groups.add(
                    Group(
                        role = SabrRole.AUDIO,
                        formats = sorted,
                        trackGroup = TrackGroup(
                            "$AUDIO_GROUP_ID_PREFIX$index",
                            *sorted.map { it.toPlayerFormat() }.toTypedArray()
                        )
                    )
                )
            }

        return groups
    }

    companion object {
        private const val VIDEO_GROUP_ID = "sabr-video"
        private const val AUDIO_GROUP_ID_PREFIX = "sabr-audio-"
    }
}
