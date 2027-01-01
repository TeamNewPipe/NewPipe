// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.core

import com.google.protobuf.ByteString
import org.schabi.newpipe.sabr.proto.BufferedRange
import org.schabi.newpipe.sabr.proto.ClientAbrState
import org.schabi.newpipe.sabr.proto.ClientInfo
import org.schabi.newpipe.sabr.proto.EnabledTrackTypes
import org.schabi.newpipe.sabr.proto.FormatId
import org.schabi.newpipe.sabr.proto.SabrContext as ProtoSabrContext
import org.schabi.newpipe.sabr.proto.StreamerContext
import org.schabi.newpipe.sabr.proto.VideoPlaybackAbrRequest

data class SabrClientInfo(
    val clientId: Int,
    val clientVersion: String,
    val deviceMake: String = "Apple",
    val deviceModel: String = "RealityDevice17,1",
    val osName: String = "visionOS",
    val osVersion: String = "26.6.0.23O770"
)

data class SabrContext(val type: Int, val value: ByteArray)

data class SabrRequestInput(
    val ustreamerConfig: ByteArray,
    val clientInfo: SabrClientInfo,
    val heldFormats: List<FormatId>,
    val selectedAudioFormat: FormatId?,
    val selectedVideoFormat: FormatId?,
    val playerTimeMs: Long,
    val bandwidthEstimate: Long,
    val bufferedRanges: List<SabrBufferedRange> = emptyList(),
    val playbackCookie: ByteArray? = null,
    val sabrContexts: List<SabrContext> = emptyList(),
    val unsentSabrContextTypes: List<Int> = emptyList(),
    val poToken: ByteArray? = null,
    val playbackRate: Float? = 1.0f
)

object SabrRequestBuilder {
    fun build(input: SabrRequestInput): ByteArray {
        val request = VideoPlaybackAbrRequest.newBuilder()

        val abrState = ClientAbrState.newBuilder()
            .setPlayerTimeMs(input.playerTimeMs)
            .setBandwidthEstimate(input.bandwidthEstimate)
        abrState.setVisibility(PLAYER_VISIBLE)
        input.playbackRate?.let { abrState.setPlaybackRate(it) }
        val trackTypes = trackTypesOf(input)
        if (trackTypes != 0) abrState.setEnabledTrackTypesBitfield(trackTypes)
        request.setClientAbrState(abrState)

        // Top-level field 2: an acknowledgment of held formats, not an init request
        input.heldFormats.forEach { key ->
            request.addInitializationFormatIds(formatId(key))
        }

        input.bufferedRanges.forEach { range ->
            request.addBufferedRanges(
                BufferedRange.newBuilder()
                    .setFormatId(formatId(range.formatKey))
                    .setStartTimeMs(range.startTimeMs)
                    .setDurationMs(range.durationMs)
                    .setStartSegmentIndex(range.startSegmentIndex.toLong())
                    .setEndSegmentIndex(range.endSegmentIndex.toLong())
            )
        }

        request.setVideoPlaybackUstreamerConfig(ByteString.copyFrom(input.ustreamerConfig))

        input.selectedAudioFormat?.let { request.addSelectedAudioFormatIds(formatId(it)) }
        input.selectedVideoFormat?.let { request.addSelectedVideoFormatIds(formatId(it)) }

        val clientInfo = ClientInfo.newBuilder()
            .setClientName(input.clientInfo.clientId)
            .setClientVersion(input.clientInfo.clientVersion)
        // WEB must not claim to be the visionOS device described by the defaults
        if (input.clientInfo.clientId == WEB_CLIENT_ID) {
            clientInfo.setOsName("Windows").setOsVersion("10.0")
        } else {
            clientInfo.setDeviceMake(input.clientInfo.deviceMake)
                .setDeviceModel(input.clientInfo.deviceModel)
                .setOsName(input.clientInfo.osName)
                .setOsVersion(input.clientInfo.osVersion)
        }
        val streamerContext = StreamerContext.newBuilder().setClientInfo(clientInfo)
        input.poToken?.takeIf { it.isNotEmpty() }
            ?.let { streamerContext.setPoToken(ByteString.copyFrom(it)) }
        input.playbackCookie?.takeIf { it.isNotEmpty() }
            ?.let { streamerContext.setPlaybackCookie(ByteString.copyFrom(it)) }
        input.sabrContexts.forEach { context ->
            streamerContext.addSabrContexts(
                ProtoSabrContext.newBuilder()
                    .setType(context.type)
                    .setValue(ByteString.copyFrom(context.value))
            )
        }
        streamerContext.addAllUnsentSabrContexts(input.unsentSabrContextTypes)
        request.setStreamerContext(streamerContext)

        return request.build().toByteArray()
    }

    private fun formatId(key: FormatId): FormatId {
        val builder = FormatId.newBuilder().setItag(key.itag)
        if (key.lastModified > 0) {
            builder.setLastModified(key.lastModified)
        }
        if (key.xtags.isNotEmpty()) {
            builder.setXtags(key.xtags)
        }
        return builder.build()
    }

    private fun trackTypesOf(input: SabrRequestInput): Int {
        val audio = input.selectedAudioFormat != null
        val video = input.selectedVideoFormat != null
        return when {
            audio && !video -> EnabledTrackTypes.ENABLED_TRACK_TYPES_AUDIO.number
            video && !audio -> EnabledTrackTypes.ENABLED_TRACK_TYPES_VIDEO.number
            else -> 0
        }
    }

    private const val PLAYER_VISIBLE = 2
    private const val WEB_CLIENT_ID = 1
}
