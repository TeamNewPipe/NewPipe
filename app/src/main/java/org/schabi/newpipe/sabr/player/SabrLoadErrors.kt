// SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
// SPDX-License-Identifier: GPL-3.0-or-later

package org.schabi.newpipe.sabr.player

import com.google.android.exoplayer2.upstream.DataSpec
import com.google.android.exoplayer2.upstream.HttpDataSource
import java.io.IOException
import org.schabi.newpipe.sabr.core.SabrHttpBlockedException

private const val HTTP_FORBIDDEN = 403

/**
 * Maps a SABR failure to the exception model ExoPlayer's loading machinery understands.
 *
 * Only a block caused by a real HTTP 403 from the server ([SabrHttpBlockedException]) is
 * reported as [HttpDataSource.InvalidResponseCodeException] 403. Protocol-level blocks
 * (such as unresolved attestation or empty-response limits) keep their real identity and
 * message so error reports never disguise them as an HTTP 403.
 */
internal fun sabrLoadException(error: Throwable?, dataSpec: DataSpec?): IOException {
    if (error is SabrHttpBlockedException) {
        if (dataSpec == null) return error
        return HttpDataSource.InvalidResponseCodeException(
            HTTP_FORBIDDEN,
            "Forbidden",
            error,
            emptyMap(),
            dataSpec,
            ByteArray(0)
        )
    }
    return error as? IOException ?: IOException(error)
}
