// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.core

import java.io.Closeable
import java.io.InputStream

data class SabrEndpoint(
    val url: String,
    val alternateUrls: List<String> = emptyList(),
    val headers: Map<String, String> = emptyMap()
)

data class SabrHttpRequest(
    val urls: List<String>,
    val headers: Map<String, String>,
    val body: ByteArray
)

interface SabrResponse : Closeable {
    val body: InputStream
}

interface SabrTransport {
    fun execute(request: SabrHttpRequest): SabrResponse

    fun cancel()
}
