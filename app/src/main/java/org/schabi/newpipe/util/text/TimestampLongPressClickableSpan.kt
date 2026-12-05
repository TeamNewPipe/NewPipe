/*
 * SPDX-FileCopyrightText: 2023-2025 NewPipe contributors <https://newpipe.net>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package org.schabi.newpipe.util.text

import android.content.Context
import android.view.View
import io.reactivex.rxjava3.disposables.CompositeDisposable
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.StreamingService
import org.schabi.newpipe.util.external_communication.ShareUtils
import org.schabi.newpipe.util.text.TimestampExtractor.TimestampMatchDTO

/**
 * A [LongPressClickableSpan] that seeks the player to a timestamp on click and copies the
 * timestamp URL to the clipboard on long-click.
 *
 * @param onAfterClick optional callback invoked after the seek intent is dispatched, e.g. to
 *   scroll the UI back to the player so the user can see the updated position.
 */
class TimestampLongPressClickableSpan(
    private val context: Context,
    private val descriptionText: String,
    private val disposables: CompositeDisposable,
    private val relatedInfoService: StreamingService,
    private val relatedStreamUrl: String,
    private val timestampMatchDTO: TimestampMatchDTO,
    private val onAfterClick: Runnable? = null
) : LongPressClickableSpan() {
    override fun onClick(view: View) {
        InternalUrlsHandler.playAtTimestamp(
            context,
            relatedStreamUrl,
            relatedInfoService,
            timestampMatchDTO.seconds()
        )
        onAfterClick?.run()
    }

    override fun onLongClick(view: View) {
        ShareUtils.copyToClipboard(
            context,
            getTimestampTextToCopy(
                relatedInfoService,
                relatedStreamUrl,
                descriptionText,
                timestampMatchDTO
            )
        )
    }

    companion object {
        private fun getTimestampTextToCopy(
            relatedInfoService: StreamingService,
            relatedStreamUrl: String,
            descriptionText: String,
            timestampMatchDTO: TimestampMatchDTO
        ): String {
            // TODO: use extractor methods to get timestamps when this feature will be implemented in it
            when (relatedInfoService) {
                ServiceList.YouTube ->
                    return relatedStreamUrl + "&t=" + timestampMatchDTO.seconds()

                ServiceList.SoundCloud, ServiceList.MediaCCC ->
                    return relatedStreamUrl + "#t=" + timestampMatchDTO.seconds()

                ServiceList.PeerTube ->
                    return relatedStreamUrl + "?start=" + timestampMatchDTO.seconds()
            }

            // Return timestamp text for other services
            return descriptionText.substring(
                timestampMatchDTO.timestampStart(),
                timestampMatchDTO.timestampEnd()
            )
        }
    }
}
