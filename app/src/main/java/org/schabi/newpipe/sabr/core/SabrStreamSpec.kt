// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.core

data class SabrStreamSpec(
    val endpoint: SabrEndpoint,
    val ustreamerConfig: ByteArray,
    val clientInfo: SabrClientInfo,
    val offeredFormats: List<SabrFormat>,
    val selectedFormats: List<SabrFormat>,
    val poToken: ByteArray? = null,
    val durationMs: Long = 0,
    val videoFormats: List<SabrFormat> = emptyList(),
    val audioFormats: List<SabrFormat> = emptyList(),
    val transportFactory: (() -> SabrTransport)
) {
    fun createSession(): SabrSession {
        val session = SabrSession(this, transportFactory())
        videoFormats.forEach { session.demandFormatInitially(it.key, 0L) }
        audioFormats.forEach { session.demandFormatInitially(it.key, 0L) }
        return session
    }
}
