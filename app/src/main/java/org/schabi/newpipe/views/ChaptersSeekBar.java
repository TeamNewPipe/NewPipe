/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package org.schabi.newpipe.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.schabi.newpipe.extractor.stream.StreamSegment;
import org.schabi.newpipe.player.sponsorblock.SponsorSegment;

import java.util.Collections;
import java.util.List;

/**
 * A {@link FocusAwareSeekBar} that renders narrow transparent gaps at chapter boundaries,
 * giving the seekbar a segmented "chopped" appearance.
 * Call {@link #setChapters(List, long)} whenever a new stream loads.
 */
public final class ChaptersSeekBar extends FocusAwareSeekBar {

    private static final float GAP_WIDTH_DP = 2f;

    private final Paint gapPaint = new Paint();

    @NonNull private List<StreamSegment> chapters = Collections.emptyList();
    private long durationSeconds = 0;

    @NonNull private List<SponsorSegment> sponsorSegments = Collections.emptyList();
    private long sponsorDurationMs = 0;
    private final Paint sponsorPaint = new Paint();

    public ChaptersSeekBar(@NonNull final Context context) {
        super(context);
        init();
    }

    public ChaptersSeekBar(@NonNull final Context context,
                           @Nullable final AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ChaptersSeekBar(@NonNull final Context context,
                           @Nullable final AttributeSet attrs,
                           final int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        gapPaint.setStyle(Paint.Style.FILL);
        gapPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        sponsorPaint.setStyle(Paint.Style.FILL);
    }

    /**
     * Stores chapter data for rendering segment gaps.
     *
     * @param newChapters     list of {@link StreamSegment}s; may be empty but never null
     * @param newDurationSecs total duration in seconds; used to compute fractional positions
     */
    public void setChapters(@NonNull final List<StreamSegment> newChapters,
                            final long newDurationSecs) {
        chapters = newChapters;
        durationSeconds = newDurationSecs;
        invalidate();
    }

    /**
     * Stores SponsorBlock segments for rendering colored markers on the track.
     * Call {@link #setSponsorSegments(List, long)} whenever segments are loaded
     * for a new stream, and with an empty list to clear them.
     *
     * @param newSegments       segments to render; may be empty but never null
     * @param newDurationMs     total duration in milliseconds, or 0 if unknown
     */
    public void setSponsorSegments(@NonNull final List<SponsorSegment> newSegments,
                                   final long newDurationMs) {
        sponsorSegments = newSegments;
        sponsorDurationMs = newDurationMs;
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull final Canvas canvas) {
        final boolean hasChapters = !chapters.isEmpty() && durationSeconds > 0;
        if (!hasChapters && sponsorSegments.isEmpty()) {
            super.onDraw(canvas);
            return;
        }

        if (hasChapters) {
            drawChapterGaps(canvas);
        } else {
            super.onDraw(canvas);
        }

        drawSponsorSegments(canvas);
    }

    private void drawChapterGaps(@NonNull final Canvas canvas) {
        // Draw the seekbar into an offscreen layer so CLEAR mode can punch transparent gaps
        final int sc = canvas.saveLayer(null, null);
        super.onDraw(canvas);

        final float density = getResources().getDisplayMetrics().density;
        final float gapHalfWidth = (GAP_WIDTH_DP * density) / 2f;
        final int paddingLeft = getPaddingLeft();
        final float trackWidth = getWidth() - paddingLeft - getPaddingRight();

        if (trackWidth > 0) {
            for (final StreamSegment seg : chapters) {
                final int startSec = seg.getStartTimeSeconds();
                // Skip the very first position and anything at or past the end
                if (startSec <= 0 || startSec >= durationSeconds) {
                    continue;
                }
                final float x = paddingLeft + (startSec / (float) durationSeconds) * trackWidth;
                canvas.drawRect(x - gapHalfWidth, 0, x + gapHalfWidth, getHeight(), gapPaint);
            }
        }

        canvas.restoreToCount(sc);

        // Redraw the thumb on top so it visually overlaps the gaps
        final Drawable thumb = getThumb();
        if (thumb != null) {
            final int thumbSave = canvas.save();
            canvas.translate(getPaddingLeft() - getThumbOffset(), getPaddingTop());
            thumb.draw(canvas);
            canvas.restoreToCount(thumbSave);
        }
    }

    private void drawSponsorSegments(@NonNull final Canvas canvas) {
        if (sponsorSegments.isEmpty() || sponsorDurationMs <= 0) {
            return;
        }
        final int paddingLeft = getPaddingLeft();
        final float trackWidth = getWidth() - paddingLeft - getPaddingRight();
        if (trackWidth <= 0) {
            return;
        }

        final Rect trackBounds = getProgressDrawable() == null
                ? null : getProgressDrawable().getBounds();
        final float top;
        final float bottom;
        if (trackBounds != null && trackBounds.height() > 0) {
            top = trackBounds.top;
            bottom = trackBounds.bottom;
        } else {
            top = getHeight() * 0.35f;
            bottom = getHeight() * 0.65f;
        }
        final float minWidth =
                2f * getResources().getDisplayMetrics().density;

        for (final SponsorSegment segment : sponsorSegments) {
            if (segment.getEndMs() <= 0 || segment.getStartMs() >= sponsorDurationMs) {
                continue;
            }
            final float left = paddingLeft
                    + (segment.getStartMs() / (float) sponsorDurationMs) * trackWidth;
            final float right = paddingLeft
                    + (Math.min(segment.getEndMs(), sponsorDurationMs)
                            / (float) sponsorDurationMs) * trackWidth;
            sponsorPaint.setColor(segment.getCategory().getColor());
            canvas.drawRect(left, top, Math.max(right, left + minWidth), bottom, sponsorPaint);
        }
    }
}
