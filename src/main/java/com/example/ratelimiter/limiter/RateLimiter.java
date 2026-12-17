package com.example.ratelimiter.limiter;

public interface RateLimiter {

	/**
	 * Attempts to use one permit for the supplied client key.
	 *
	 * @return true when the request is allowed; false when it is rate limited
	 */
	boolean allowRequest(String key);
}
