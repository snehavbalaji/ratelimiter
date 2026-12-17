package com.example.ratelimiter.limiter.tokenbucket;
import com.example.ratelimiter.limiter.RateLimiter;
import lombok.RequiredArgsConstructor;

import java.util.function.LongSupplier;

/**
 * Simplest token bucket: ONE bucket shared by everyone (the "single punch card").
 * The clientId passed to allowRequest is ignored for now. Per-client buckets
 * (a Map<String, Bucket>) can be added later once this works.
 */
@RequiredArgsConstructor
public class TokenBucketRateLimiter implements RateLimiter {
	private final int capacity;
	private final double refillPerSecond;
	private final LongSupplier clock;
	private double tokens;
	private long lastRefill;

	@Override
	public synchronized boolean allowRequest(String clientId) {
		refill();
		if (tokens >= 1) {
			tokens -= 1;
			return true;
		} else {
			return false;
		}
	}

	private void refill() {
		long now = clock.getAsLong();
		double elapsedSeconds = (now - lastRefill) / 1_000_000_000.0;
		double earned = elapsedSeconds * refillPerSecond;
		tokens = Math.min(capacity, tokens + earned);
		lastRefill = now;
	}
}
