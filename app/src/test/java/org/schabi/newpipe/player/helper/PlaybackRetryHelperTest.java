package org.schabi.newpipe.player.helper;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PlaybackRetryHelperTest {

    @Test
    public void exponentialBackoffAndRetryCap() {
        final PlaybackRetryHelper helper = new PlaybackRetryHelper();

        assertTrue(helper.isFirstAttempt());
        assertEquals(0, helper.getRetryCount());

        assertEquals(3_000L, helper.nextRetryDelayMs());
        assertFalse(helper.isFirstAttempt());
        assertEquals(1, helper.getRetryCount());

        assertEquals(6_000L, helper.nextRetryDelayMs());
        assertEquals(12_000L, helper.nextRetryDelayMs());
        assertEquals(24_000L, helper.nextRetryDelayMs());
        assertEquals(48_000L, helper.nextRetryDelayMs());
        assertEquals(5, helper.getRetryCount());

        // Further attempts should be capped
        assertEquals(-1L, helper.nextRetryDelayMs());
        assertEquals(-1L, helper.nextRetryDelayMs());
        assertEquals(5, helper.getRetryCount());
    }

    @Test
    public void delayIsClampedToMaxDelay() {
        final PlaybackRetryHelper helper = new PlaybackRetryHelper(5, 10_000L, 25_000L);

        assertEquals(10_000L, helper.nextRetryDelayMs());
        assertEquals(20_000L, helper.nextRetryDelayMs());
        assertEquals(25_000L, helper.nextRetryDelayMs());
        assertEquals(25_000L, helper.nextRetryDelayMs());
        assertEquals(25_000L, helper.nextRetryDelayMs());
        assertEquals(-1L, helper.nextRetryDelayMs());
    }

    @Test
    public void resetRestoresInitialState() {
        final PlaybackRetryHelper helper = new PlaybackRetryHelper();

        assertEquals(3_000L, helper.nextRetryDelayMs());
        assertEquals(6_000L, helper.nextRetryDelayMs());
        assertFalse(helper.isFirstAttempt());

        helper.reset();

        assertTrue(helper.isFirstAttempt());
        assertEquals(0, helper.getRetryCount());
        assertEquals(3_000L, helper.nextRetryDelayMs());
    }
}
