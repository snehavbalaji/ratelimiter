package com.example.ratelimiter.limiter.tokenbucket;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TokenBucketRateLimiterTest {

	private static final long ONE_SECOND = 1_000_000_000L; // nanoseconds

	@Test
	void burstThenRejectThenRefill() {
		// Fake clock: we control time by changing now[0]. No sleeping needed.
		long[] now = {0};

		// Punch card: 5 slots max, 1 slot back per second, starts full.
		TokenBucketRateLimiter limiter = new TokenBucketRateLimiter(5, 1.0, () -> now[0]);

		// 1. Burst: the first 5 requests at time 0 spend the 5 full slots.
		for (int i = 0; i < 5; i++) {
			assertTrue(limiter.allowRequest("alice"), "request " + (i + 1) + " should be allowed");
		}

		// 2. The card is empty, so the 6th request is rejected.
		assertFalse(limiter.allowRequest("alice"));

		// 3. Half a second passes: only 0.5 tokens earned, not enough for 1 request.
		now[0] += ONE_SECOND / 2;
		assertFalse(limiter.allowRequest("alice"));

		// 4. Another half second passes: 0.5 saved + 0.5 earned = 1.0, enough for 1 request.
		now[0] += ONE_SECOND / 2;
		assertTrue(limiter.allowRequest("alice"));

		// 5. That used the token, so we're empty again.
		assertFalse(limiter.allowRequest("alice"));
	}

	@Test
	void waitingALongTimeOnlyFillsTheCardToCapacity() {
		long[] now = {0};
		TokenBucketRateLimiter limiter = new TokenBucketRateLimiter(5, 1.0, () -> now[0]);

		// Empty the card.
		for (int i = 0; i < 5; i++) {
			limiter.allowRequest("alice");
		}

		// Wait 100 seconds. Earned 100 tokens, but the card holds only 5.
		now[0] += 100 * ONE_SECOND;

		for (int i = 0; i < 5; i++) {
			assertTrue(limiter.allowRequest("alice"), "request " + (i + 1) + " should be allowed");
		}
		// If the cap were missing we'd have 100 tokens and this would pass. It must fail.
		assertFalse(limiter.allowRequest("alice"));
	}
}
