/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.model

/**
 * A streaming service and the ids of its kiosks, as the extractor reports them
 */
data class StreamingServiceInfo(
    val serviceId: Int,
    val name: String,
    val kioskIds: List<String>
)
