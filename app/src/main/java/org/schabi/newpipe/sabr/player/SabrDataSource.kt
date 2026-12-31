// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.player

import android.net.Uri
import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.upstream.BaseDataSource
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.DataSpec
import com.google.android.exoplayer2.upstream.TransferListener
import java.io.IOException
import org.schabi.newpipe.sabr.core.AwaitResult
import org.schabi.newpipe.sabr.core.SabrSegment
import org.schabi.newpipe.sabr.core.SabrSession
import org.schabi.newpipe.sabr.core.SabrTrackBuffer
import org.schabi.newpipe.sabr.proto.FormatId

internal data class SabrSegmentRef(
    val formatKey: FormatId,
    val sequenceNumber: Int,
    val isInit: Boolean
)

internal class SabrDataSource(private val session: SabrSession) : BaseDataSource(false) {

    class Factory(private val session: SabrSession) : DataSource.Factory {
        private var transferListener: TransferListener? = null

        fun setTransferListener(transferListener: TransferListener?): Factory {
            this.transferListener = transferListener
            return this
        }

        override fun createDataSource(): DataSource = SabrDataSource(session).also { dataSource ->
            transferListener?.let { dataSource.addTransferListener(it) }
        }

        fun dataSpecFor(ref: SabrSegmentRef, length: Long): DataSpec = DataSpec.Builder()
            .setUri(uriFor(ref.formatKey.itag, ref.sequenceNumber, ref.isInit))
            .setPosition(0)
            .setLength(if (length > 0) length else C.LENGTH_UNSET.toLong())
            .setCustomData(ref)
            .build()

        fun errorDataSpec(): DataSpec = DataSpec.Builder()
            .setUri(uriFor(ERROR_ITAG, 0, true))
            .setPosition(0)
            .setLength(C.LENGTH_UNSET.toLong())
            .build()

        @Suppress("ktlint:standard:function-signature")
        private fun uriFor(itag: Int, sequenceNumber: Int, isInit: Boolean): Uri =
            Uri.parse("sabr://$itag/${if (isInit) "init" else sequenceNumber.toString()}")
    }

    private var dataSpec: DataSpec? = null
    private var ref: SabrSegmentRef? = null
    private var buffer: SabrTrackBuffer? = null
    private var segment: SabrSegment? = null
    private var position = 0

    override fun open(dataSpec: DataSpec): Long {
        val ref = dataSpec.customData as? SabrSegmentRef
            ?: throw IOException("SABR data source opened without a segment reference")

        transferInitializing(dataSpec)

        val buffer = session.bufferFor(ref.formatKey)
            ?: throw IOException("SABR session does not offer format ${ref.formatKey.itag}")

        val segment = buffer.awaitAndAcquire(ref.sequenceNumber, ref.isInit, SEGMENT_TIMEOUT_MS)
            ?: throw IOException(
                "SABR segment ${ref.sequenceNumber} of itag ${ref.formatKey.itag} did not arrive"
            )

        this.dataSpec = dataSpec
        this.ref = ref
        this.buffer = buffer
        this.segment = segment
        this.position = dataSpec.position.toInt()

        transferStarted(dataSpec)

        return if (segment.isComplete) {
            (segment.size - position).toLong()
        } else {
            C.LENGTH_UNSET.toLong()
        }
    }

    override fun read(target: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        val segment = this.segment ?: throw IOException("SABR data source read before open")
        val buffer = this.buffer ?: throw IOException("SABR data source read before open")
        val ref = this.ref ?: throw IOException("SABR data source read before open")

        val deadline = System.currentTimeMillis() + READ_TIMEOUT_MS
        while (true) {
            val read = segment.read(position, target, offset, length)
            if (read > 0) {
                position += read
                bytesTransferred(read)
                return read
            }
            if (segment.isComplete) return C.RESULT_END_OF_INPUT

            session.fatalError?.let { throw sabrLoadException(it, dataSpec) }

            val result = buffer.awaitBytes(segment, position, READ_POLL_MS)
            when (result) {
                is AwaitResult.Evicted -> throw IOException(
                    "SABR segment ${ref.sequenceNumber} of itag ${ref.formatKey.itag} was evicted during read"
                )

                is AwaitResult.Aborted -> throw IOException(
                    "SABR session aborted while waiting for segment ${ref.sequenceNumber}"
                )

                is AwaitResult.TimedOut -> {
                    if (System.currentTimeMillis() >= deadline) {
                        throw IOException(
                            "Timed out waiting for segment ${ref.sequenceNumber} of itag ${ref.formatKey.itag}"
                        )
                    }
                }

                // Bytes are now available / segment completed: loop back and read them.
                is AwaitResult.Available, is AwaitResult.Complete -> Unit
            }
            session.wakePump()
        }
    }

    override fun getUri(): Uri? = dataSpec?.uri

    override fun close() {
        if (dataSpec != null) transferEnded()
        val buffer = this.buffer
        val segment = this.segment
        this.dataSpec = null
        this.ref = null
        this.buffer = null
        this.segment = null
        this.position = 0
        if (buffer != null && segment != null) buffer.release(segment)
    }

    companion object {
        private const val ERROR_ITAG = 0

        private const val SEGMENT_TIMEOUT_MS = 30_000L

        private const val READ_TIMEOUT_MS = 30_000L

        private const val READ_POLL_MS = 250L
    }
}
