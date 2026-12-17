package com.example.ratelimiter.controller;

import com.example.ratelimiter.limiter.RateLimiter;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("v1/api/requests")
@RequiredArgsConstructor
public class RateLimiterController {
	private final RateLimiter rateLimiter;

	@GetMapping("/ping")
	public ResponseEntity<String> ping(
			@RequestHeader(value = "X-Client-Id", defaultValue = "anonymous") String clientId) {
		if (!rateLimiter.allowRequest(clientId)) {
			return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body("rate limited");
		}
		return ResponseEntity.ok("pong");
	}
}
