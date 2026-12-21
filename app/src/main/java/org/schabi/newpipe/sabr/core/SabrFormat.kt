// SPDX-FileCopyrightText: 2025 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.core

import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.Format
import com.google.android.exoplayer2.util.MimeTypes
import java.io.Serializable
import org.schabi.newpipe.sabr.proto.FormatId

enum class SabrRole {
    VIDEO,
    AUDIO;

    fun toPlayerTrackType(): Int = when (this) {
        VIDEO -> C.TRACK_TYPE_VIDEO
        AUDIO -> C.TRACK_TYPE_AUDIO
    }
}

data class SabrAudioTrackKey(
    val language: String? = null,
    val trackType: String? = null,
    val xtags: String = ""
) : Serializable

data class SabrFormat(
    val role: SabrRole,
    val itag: Int,
    val lastModified: Long = 0,
    val xtags: String = "",
    val mimeType: String,
    val codecs: String? = null,
    val bitrate: Int = 0,
    val width: Int = 0,
    val height: Int = 0,
    val fps: Int = 0,
    val audioChannels: Int = 0,
    val audioSampleRate: Int = 0,
    val language: String? = null,
    val isOriginalAudio: Boolean = false,
    val isDrc: Boolean = false,
    val durationMs: Long = 0,
    val audioTrackKey: SabrAudioTrackKey? = null
) : Serializable {
    val key: FormatId =
        FormatId.newBuilder().setItag(itag).setLastModified(lastModified).setXtags(xtags).build()

    private val isVideo: Boolean get() = role == SabrRole.VIDEO

    private val containerMimeType: String get() = mimeType.substringBefore(';').trim()

    private val sampleMimeType: String? get() = SabrCodecs.sampleMimeType(codecs)

    fun toPlayerFormat(): Format {
        val sampleMimeType = this.sampleMimeType
            ?: throw IllegalArgumentException(
                "SABR format ${key.itag} has no playable sample MIME type"
            )
        val builder = Format.Builder()
            .setId(key.itag.toString())
            .setContainerMimeType(containerMimeType)
            .setSampleMimeType(sampleMimeType)
            .setAverageBitrate(bitrate)
            .setPeakBitrate(bitrate)
        language?.let { builder.setLanguage(it) }
        if (isVideo) {
            builder.setWidth(width)
            builder.setHeight(height)
            if (fps > 0) builder.setFrameRate(fps.toFloat())
        } else {
            builder.setChannelCount(audioChannels)
            builder.setSampleRate(audioSampleRate)
        }
        return builder.build()
    }

    override fun equals(other: Any?): Boolean = other is SabrFormat && other.key == key

    override fun hashCode(): Int = key.hashCode()
}

object SabrCodecs {
    fun sampleMimeType(codecs: String?): String? = codecs?.let { MimeTypes.getMediaMimeType(it) }
}
