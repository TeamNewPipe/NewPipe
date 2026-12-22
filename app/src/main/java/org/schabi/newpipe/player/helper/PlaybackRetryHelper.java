package org.schabi.newpipe.player.helper;

/**
 * Tracks consecutive recoverable playback error retries with exponential backoff and a retry cap.
 */
public class PlaybackRetryHelper {
    public static final int DEFAULT_MAX_RETRIES = 5;
    public static final long DEFAULT_INITIAL_DELAY_MS = 3_000L;
    public static final long DEFAULT_MAX_DELAY_MS = 60_000L;

    private final int maxRetries;
    private final long initialDelayMs;
    private final long maxDelayMs;

    private int retryCount = 0;

    public PlaybackRetryHelper() {
        this(DEFAULT_MAX_RETRIES, DEFAULT_INITIAL_DELAY_MS, DEFAULT_MAX_DELAY_MS);
    }

    public PlaybackRetryHelper(final int maxRetries,
                               final long initialDelayMs,
                               final long maxDelayMs) {
        if (maxRetries < 0) {
            throw new IllegalArgumentException("maxRetries must be non-negative");
        }
        if (initialDelayMs <= 0 || maxDelayMs < initialDelayMs) {
            throw new IllegalArgumentException("Invalid retry delay bounds");
        }
        this.maxRetries = maxRetries;
        this.initialDelayMs = initialDelayMs;
        this.maxDelayMs = maxDelayMs;
    }

    /**
     * Records a retryable error and returns the delay in milliseconds before the next retry,
     * or {@code -1L} if the maximum number of retries has been reached.
     *
     * @return retry delay in milliseconds, or {@code -1L} when no more retries are allowed
     */
    public long nextRetryDelayMs() {
        if (retryCount >= maxRetries) {
            return -1L;
        }
        final int shift = Math.min(retryCount, 30);
        final long delay = initialDelayMs * (1L << shift);
        retryCount++;
        return Math.min(delay, maxDelayMs);
    }

    public boolean isFirstAttempt() {
        return retryCount == 0;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void reset() {
        retryCount = 0;
    }
}
