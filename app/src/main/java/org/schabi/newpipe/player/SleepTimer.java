package org.schabi.newpipe.player;

import androidx.annotation.NonNull;

import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.SerialDisposable;

/**
 * Keeps track of when playback should be paused because the user is going to sleep: either after
 * some minutes, or at the end of the current video. All methods must be called on the thread of the
 * scheduler passed to the constructor.
 */
public final class SleepTimer {
    private enum Mode { OFF, MINUTES, END_OF_VIDEO }

    @NonNull private final Scheduler scheduler;
    @NonNull private final LongSupplier clock;
    @NonNull private final Runnable onExpired;
    @NonNull private final Runnable onChanged;

    @NonNull private final SerialDisposable countdown = new SerialDisposable();
    @NonNull private Mode mode = Mode.OFF;
    private int selectedMinutes = 0;
    private long deadlineMillis = 0;

    /**
     * @param scheduler where to run the countdown and the callbacks
     * @param clock     returns the current time in milliseconds, and must keep counting while the
     *                  device is sleeping
     * @param onExpired called when the chosen minutes have passed, after the timer turned off; not
     *                  called in end of video mode, since there the player pauses by itself
     * @param onChanged called whenever the timer is started or turned off
     */
    SleepTimer(@NonNull final Scheduler scheduler,
               @NonNull final LongSupplier clock,
               @NonNull final Runnable onExpired,
               @NonNull final Runnable onChanged) {
        this.scheduler = scheduler;
        this.clock = clock;
        this.onExpired = onExpired;
        this.onChanged = onChanged;
    }

    public void startMinutes(final int minutes) {
        final long durationMillis = TimeUnit.MINUTES.toMillis(minutes);
        mode = Mode.MINUTES;
        selectedMinutes = minutes;
        deadlineMillis = clock.getAsLong() + durationMillis;
        countdown.set(Completable.timer(durationMillis, TimeUnit.MILLISECONDS, scheduler)
                .subscribe(() -> {
                    cancel();
                    onExpired.run();
                }));
        onChanged.run();
    }

    public void startEndOfVideo() {
        reset(Mode.END_OF_VIDEO);
    }

    public void cancel() {
        if (isActive()) {
            reset(Mode.OFF);
        }
    }

    private void reset(@NonNull final Mode newMode) {
        countdown.set(null);
        mode = newMode;
        selectedMinutes = 0;
        deadlineMillis = 0;
        onChanged.run();
    }

    /**
     * To be called when the current video has been played until its end.
     */
    void onVideoEnded() {
        if (isEndOfVideo()) {
            cancel();
        }
    }

    /**
     * To be called when playback starts or resumes. The countdown is suspended if the device goes
     * to deep sleep while playback is paused, so it could be late. If the chosen time has already
     * passed, turn the timer off, instead of pausing what the user has just resumed.
     */
    void onPlaybackStarted() {
        if (mode == Mode.MINUTES && getRemainingMillis() == 0) {
            cancel();
        }
    }

    public boolean isActive() {
        return mode != Mode.OFF;
    }

    public boolean isEndOfVideo() {
        return mode == Mode.END_OF_VIDEO;
    }

    /**
     * @return the minutes the timer was started with, or 0 if it is not counting down
     */
    public int getSelectedMinutes() {
        return selectedMinutes;
    }

    /**
     * @return the milliseconds left, or 0 if the timer is not counting down
     */
    public long getRemainingMillis() {
        return mode == Mode.MINUTES ? Math.max(0, deadlineMillis - clock.getAsLong()) : 0;
    }
}
