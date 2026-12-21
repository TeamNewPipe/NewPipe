// SPDX-FileCopyrightText: 2025 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.player

import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.Format
import com.google.android.exoplayer2.SeekParameters
import com.google.android.exoplayer2.analytics.PlayerId
import com.google.android.exoplayer2.source.chunk.BundledChunkExtractor
import com.google.android.exoplayer2.source.chunk.Chunk
import com.google.android.exoplayer2.source.chunk.ChunkExtractor
import com.google.android.exoplayer2.source.chunk.ChunkHolder
import com.google.android.exoplayer2.source.chunk.ChunkSource
import com.google.android.exoplayer2.source.chunk.ContainerMediaChunk
import com.google.android.exoplayer2.source.chunk.InitializationChunk
import com.google.android.exoplayer2.source.chunk.MediaChunk
import com.google.android.exoplayer2.trackselection.ExoTrackSelection
import com.google.android.exoplayer2.upstream.LoadErrorHandlingPolicy
import org.schabi.newpipe.sabr.core.SabrFormat
import org.schabi.newpipe.sabr.core.SabrRole
import org.schabi.newpipe.sabr.core.SabrSession
import org.schabi.newpipe.sabr.core.SabrTimeline
import org.schabi.newpipe.sabr.core.SabrTimelineSegment
import org.schabi.newpipe.sabr.proto.FormatId

private data class LastLoadedChunk(val ref: SabrSegmentRef?, val chunkIndex: Long, val endUs: Long)

private fun nextSequenceNumber(formatKey: FormatId, last: LastLoadedChunk?): Int {
    if (last == null) return -1
    val ref = last.ref
    val loaded = if (ref != null && ref.formatKey == formatKey) {
        ref.sequenceNumber
    } else {
        last.chunkIndex.toInt()
    }
    return loaded + 1
}

private fun nextSegment(
    timeline: SabrTimeline,
    formatKey: FormatId,
    last: LastLoadedChunk?,
    loadPositionUs: Long
): SabrTimelineSegment? {
    if (last == null) {
        return timeline.segmentCovering(loadPositionUs)
    }
    val next = timeline.segment(nextSequenceNumber(formatKey, last))
        ?: timeline.mediaSegments.firstOrNull { it.startUs >= last.endUs }
        ?: return null
    if (next.startUs < loadPositionUs && next.endUs <= loadPositionUs) {
        return timeline.segmentCovering(loadPositionUs)
    }
    return next
}

internal class SabrChunkSource(
    private val session: SabrSession,
    val role: SabrRole,
    private val formats: List<SabrFormat>,
    private val trackSelection: ExoTrackSelection,
    private val dataSourceFactory: SabrDataSource.Factory,
    private val playerId: PlayerId = PlayerId.UNSET
) : ChunkSource {
    private val extractors = LinkedHashMap<FormatId, ChunkExtractor>()
    private val dataSource = dataSourceFactory.createDataSource()

    private val trackType = role.toPlayerTrackType()

    override fun getAdjustedSeekPositionUs(positionUs: Long, seekParameters: SeekParameters) = positionUs

    override fun maybeThrowError() {
        session.fatalError?.let { throw sabrLoadException(it, dataSourceFactory.errorDataSpec()) }
    }

    override fun getPreferredQueueSize(playbackPositionUs: Long, queue: List<MediaChunk>) = queue.size

    override fun shouldCancelLoad(
        playbackPositionUs: Long,
        loadingChunk: Chunk,
        queue: List<MediaChunk>
    ): Boolean = false

    override fun getNextChunk(
        playbackPositionUs: Long,
        loadPositionUs: Long,
        queue: List<MediaChunk>,
        out: ChunkHolder
    ) {
        session.fatalError?.let { throw sabrLoadException(it, dataSourceFactory.errorDataSpec()) }

        val acceptable = acceptableFormats()
        if (acceptable.isEmpty()) {
            return
        }

        session.setPlaybackPosition(playbackPositionUs)

        val selectedFormat =
            acceptable.getOrNull(trackSelection.selectedIndex) ?: acceptable.first()
        session.setDemandForRole(role, listOf(selectedFormat.key), loadPositionUs, owner = this)
        session.start()

        val extractor = extractors.getOrPut(selectedFormat.key) {
            createExtractor(selectedFormat)
        }
        val trackFormat = trackFormatFor(selectedFormat)

        val timeline = session.timelineFor(selectedFormat.key)
        if (timeline == null) {
            session.wakePump()
            return
        }

        if (extractor.sampleFormats == null && session.hasSeparateInit(selectedFormat)) {
            val init = timeline.initSegment
            if (init == null || !init.isComplete) {
                session.wakePump()
                return
            }
            out.chunk = InitializationChunk(
                dataSource,
                dataSourceFactory.dataSpecFor(
                    SabrSegmentRef(selectedFormat.key, INIT_SEQUENCE_NUMBER, true),
                    init.size.toLong()
                ),
                trackFormat,
                trackSelection.selectionReason,
                trackSelection.selectionData,
                extractor
            )
            return
        }

        val last = queue.lastOrNull()?.let {
            LastLoadedChunk(it.dataSpec.customData as? SabrSegmentRef, it.chunkIndex, it.endTimeUs)
        }
        val segment = nextSegment(timeline, selectedFormat.key, last, loadPositionUs)
        if (segment == null) {
            if (isEndOfStream(selectedFormat, last, loadPositionUs)) {
                out.endOfStream = true
                return
            }
            session.wakePump()
            return
        }

        out.chunk = ContainerMediaChunk(
            dataSource,
            dataSourceFactory.dataSpecFor(
                SabrSegmentRef(selectedFormat.key, segment.sequenceNumber, false),
                C.LENGTH_UNSET.toLong()
            ),
            trackFormat,
            trackSelection.selectionReason,
            trackSelection.selectionData,
            segment.startUs,
            segment.endUs,
            segment.startUs,
            segment.endUs,
            segment.sequenceNumber.toLong(),
            CHUNKS_PER_SEGMENT,
            0L,
            extractor
        )
    }

    override fun onChunkLoadCompleted(chunk: Chunk) {
    }

    override fun onChunkLoadError(
        chunk: Chunk,
        cancelable: Boolean,
        loadErrorInfo: LoadErrorHandlingPolicy.LoadErrorInfo,
        loadErrorHandlingPolicy: LoadErrorHandlingPolicy
    ): Boolean = false

    override fun release() {
        extractors.values.forEach { extractor -> extractor.release() }
        extractors.clear()
        dataSource.close()
        session.clearDemand(role, owner = this)
    }

    private fun acceptableFormats(): List<SabrFormat> {
        val result = ArrayList<SabrFormat>()
        for (index in 0 until trackSelection.length()) {
            formats.getOrNull(trackSelection.getIndexInTrackGroup(index))?.let { result.add(it) }
        }
        return result
    }

    private fun isEndOfStream(
        format: SabrFormat,
        last: LastLoadedChunk?,
        loadPositionUs: Long
    ): Boolean {
        val endUs = session.endUsOf(format.key)
        if (endUs > 0 && loadPositionUs >= endUs) return true
        val endSegmentNumber = session.bufferFor(format)?.endSegmentNumber ?: -1
        if (endSegmentNumber > 0) {
            val nextSequence = nextSequenceNumber(format.key, last)
            if (nextSequence > endSegmentNumber) return true
        }
        if (!session.isComplete(format)) return false
        if (session.isEvictedPosition(format.key, loadPositionUs)) return false
        if (session.isFetchablePosition(format.key, loadPositionUs)) return false
        return true
    }

    private fun trackFormatFor(format: SabrFormat): Format {
        val index = formats.indexOfFirst { it.key == format.key }
        if (index >= 0) return trackSelection.trackGroup.getFormat(index)
        return format.toPlayerFormat()
    }

    private fun createExtractor(format: SabrFormat): ChunkExtractor = BundledChunkExtractor.FACTORY.createProgressiveMediaExtractor(
        trackType,
        format.toPlayerFormat(),
        false,
        emptyList(),
        null,
        playerId
    ) ?: throw IllegalStateException("No extractor for ${format.mimeType}")

    companion object {
        private const val INIT_SEQUENCE_NUMBER = 0

        private const val CHUNKS_PER_SEGMENT = 1
    }
}
