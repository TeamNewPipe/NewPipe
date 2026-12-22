/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.composable

import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import newpipe.shared.generated.resources.Res
import newpipe.shared.generated.resources.days
import newpipe.shared.generated.resources.hours
import newpipe.shared.generated.resources.minutes
import newpipe.shared.generated.resources.seconds

/**
 * Names a duration by its largest whole unit, e.g. "4 hours", as the old DurationListPreference did
 */
fun durationLabel(duration: Duration): OptionLabel = when {
    duration >= 1.days -> OptionLabel.Plural(Res.plurals.days, duration.inWholeDays.toInt())
    duration >= 1.hours -> OptionLabel.Plural(Res.plurals.hours, duration.inWholeHours.toInt())
    duration >= 1.minutes -> OptionLabel.Plural(Res.plurals.minutes, duration.inWholeMinutes.toInt())
    else -> OptionLabel.Plural(Res.plurals.seconds, duration.inWholeSeconds.toInt())
}
