package org.schabi.newpipe.player;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.concurrent.TimeUnit;

import io.reactivex.rxjava3.schedulers.TestScheduler;

public class SleepTimerTest {
    private TestScheduler scheduler;
    private long clockMillis;
    private int expiredCount;
    private int changedCount;
    private SleepTimer timer;

    @Before
    public void setUp() {
        scheduler = new TestScheduler();
        clockMillis = 1_000_000;
        expiredCount = 0;
        changedCount = 0;
        timer = new SleepTimer(scheduler, () -> clockMillis,
                () -> expiredCount++, () -> changedCount++);
    }

    // time passes normally, both for the clock and for scheduled actions
    private void advanceMinutes(final long minutes) {
        clockMillis += TimeUnit.MINUTES.toMillis(minutes);
        scheduler.advanceTimeBy(minutes, TimeUnit.MINUTES);
    }

    @Test
    public void isOffByDefault() {
        assertFalse(timer.isActive());
        assertFalse(timer.isEndOfVideo());
        assertEquals(0, timer.getSelectedMinutes());
        assertEquals(0, timer.getRemainingMillis());
    }

    @Test
    public void expiresOnceAfterTheChosenTime() {
        timer.startMinutes(10);
        advanceMinutes(9);
        assertEquals(0, expiredCount);
        assertTrue(timer.isActive());
        assertEquals(10, timer.getSelectedMinutes());
        assertEquals(TimeUnit.MINUTES.toMillis(1), timer.getRemainingMillis());

        advanceMinutes(1);
        assertEquals(1, expiredCount);
        assertFalse(timer.isActive());

        advanceMinutes(60);
        assertEquals(1, expiredCount);
    }

    @Test
    public void isAlreadyOffWhenExpiryIsReported() {
        final boolean[] activeOnExpiry = {true};
        final SleepTimer[] holder = new SleepTimer[1];
        holder[0] = new SleepTimer(scheduler, () -> clockMillis,
                () -> activeOnExpiry[0] = holder[0].isActive(), () -> { });
        holder[0].startMinutes(1);
        advanceMinutes(1);
        assertFalse(activeOnExpiry[0]);
    }

    @Test
    public void cancelPreventsExpiry() {
        timer.startMinutes(10);
        timer.cancel();
        assertFalse(timer.isActive());
        advanceMinutes(20);
        assertEquals(0, expiredCount);
    }

    @Test
    public void startingAgainReplacesThePreviousTimer() {
        timer.startMinutes(10);
        advanceMinutes(5);
        timer.startMinutes(30);
        advanceMinutes(29);
        assertEquals(0, expiredCount);
        advanceMinutes(1);
        assertEquals(1, expiredCount);
    }

    @Test
    public void endOfVideoWaitsForTheVideoAndNotForTime() {
        timer.startMinutes(10);
        timer.startEndOfVideo();
        assertTrue(timer.isActive());
        assertTrue(timer.isEndOfVideo());
        assertEquals(0, timer.getSelectedMinutes());
        advanceMinutes(120);
        assertEquals(0, expiredCount);
        assertTrue(timer.isEndOfVideo());

        timer.onVideoEnded();
        assertFalse(timer.isActive());
    }

    @Test
    public void timedTimerKeepsRunningAcrossVideos() {
        timer.startMinutes(10);
        timer.onVideoEnded();
        assertTrue(timer.isActive());
        advanceMinutes(10);
        assertEquals(1, expiredCount);
    }

    @Test
    public void resumingBeforeTheDeadlineKeepsTheTimer() {
        timer.startMinutes(10);
        advanceMinutes(5);
        timer.onPlaybackStarted();
        assertTrue(timer.isActive());
        advanceMinutes(5);
        assertEquals(1, expiredCount);
    }

    @Test
    public void deadlinePassedDuringDeepSleepDoesNotPauseResumedPlayback() {
        timer.startMinutes(10);
        // the clock advances, but scheduled actions are suspended while the device sleeps
        clockMillis += TimeUnit.MINUTES.toMillis(60);
        assertEquals(0, timer.getRemainingMillis());
        timer.onPlaybackStarted();
        assertFalse(timer.isActive());
        scheduler.advanceTimeBy(10, TimeUnit.MINUTES);
        assertEquals(0, expiredCount);
    }

    @Test
    public void reportsChangesOnlyWhenSomethingChanged() {
        timer.cancel();
        timer.onVideoEnded();
        timer.onPlaybackStarted();
        assertEquals(0, changedCount);
        timer.startMinutes(10);
        assertEquals(1, changedCount);
        timer.cancel();
        assertEquals(2, changedCount);
        timer.startMinutes(10);
        advanceMinutes(10);
        assertEquals(4, changedCount);
    }
}
