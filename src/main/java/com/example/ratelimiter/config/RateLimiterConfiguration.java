package com.example.ratelimiter.config;

import com.example.ratelimiter.limiter.RateLimiter;
import com.example.ratelimiter.limiter.tokenbucket.TokenBucketRateLimiter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RateLimiterConfiguration {

	@Bean
	RateLimiter rateLimiter() {
		return new TokenBucketRateLimiter(2, 1, System::nanoTime);
	}
}
