package com.example.ratelimit;

import dev.adeengineer.adentic.boot.annotations.Inject;
import dev.adeengineer.adentic.boot.annotations.RestController;
import dev.adeengineer.adentic.boot.web.ResponseEntity;
import dev.adeengineer.adentic.boot.web.annotations.*;
import dev.adeengineer.ratelimit.RateLimitStats;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;

/**
 * REST controller demonstrating rate limiting patterns.
 *
 * <p>Shows three different rate limiting scenarios:
 *
 * <ol>
 *   <li><b>Standard API</b> - 10 requests/minute (prevents overuse)
 *   <li><b>Premium API</b> - 100 requests/minute (higher tier)
 *   <li><b>Burst API</b> - 5 requests/second with burst capacity
 * </ol>
 *
 * <p><b>Rate Limit Response Headers:</b>
 *
 * <pre>
 * HTTP/1.1 429 Too Many Requests
 * X-RateLimit-Limit: 10
 * X-RateLimit-Remaining: 0
 * X-RateLimit-Reset: 1729627800
 * Retry-After: 42
 * </pre>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
public class RateLimitedApiController {

  private final RateLimitService rateLimitService;

  @Inject
  public RateLimitedApiController(final RateLimitService rateLimitService) {
    this.rateLimitService = rateLimitService;
  }

  /**
   * Standard API endpoint with rate limiting (10 req/min).
   *
   * <p>Example:
   *
   * <pre>
   * curl -X POST http://localhost:8080/api/v1/standard \
   *   -H "Content-Type: application/json" \
   *   -d '{"data": "test"}'
   * </pre>
   *
   * @param request API request
   * @return API response or 429 if rate limited
   */
  @PostMapping("/standard")
  public ResponseEntity<ApiResponse> standardApi(@RequestBody final ApiRequest request) {
    log.info("Standard API request: {}", request.data());

    final boolean acquired = rateLimitService.tryAcquireStandard();

    if (!acquired) {
      final Duration retryAfter = rateLimitService.getStandardRetryAfter();
      log.warn("Rate limit exceeded for standard API. Retry after: {}s", retryAfter.getSeconds());

      return ResponseEntity.status(429)
          .header("Retry-After", String.valueOf(retryAfter.getSeconds()))
          .header("X-RateLimit-Limit", "10")
          .header("X-RateLimit-Remaining", "0")
          .body(
              new ApiResponse(
                  false, "Rate limit exceeded", "Retry after " + retryAfter.getSeconds() + "s"));
    }

    // Simulate API processing
    final String result = "Processed: " + request.data();

    return ResponseEntity.ok(new ApiResponse(true, result, null));
  }

  /**
   * Premium API endpoint with higher rate limit (100 req/min).
   *
   * <p>Example:
   *
   * <pre>
   * curl -X POST http://localhost:8080/api/v1/premium \
   *   -H "Content-Type: application/json" \
   *   -d '{"data": "premium request"}'
   * </pre>
   *
   * @param request API request
   * @return API response or 429 if rate limited
   */
  @PostMapping("/premium")
  public ResponseEntity<ApiResponse> premiumApi(@RequestBody final ApiRequest request) {
    log.info("Premium API request: {}", request.data());

    final boolean acquired = rateLimitService.tryAcquirePremium();

    if (!acquired) {
      final Duration retryAfter = rateLimitService.getPremiumRetryAfter();
      log.warn("Rate limit exceeded for premium API. Retry after: {}s", retryAfter.getSeconds());

      return ResponseEntity.status(429)
          .header("Retry-After", String.valueOf(retryAfter.getSeconds()))
          .header("X-RateLimit-Limit", "100")
          .header("X-RateLimit-Remaining", "0")
          .body(
              new ApiResponse(
                  false, "Rate limit exceeded", "Retry after " + retryAfter.getSeconds() + "s"));
    }

    // Simulate API processing
    final String result = "Premium processed: " + request.data();

    return ResponseEntity.ok(new ApiResponse(true, result, null));
  }

  /**
   * Burst-capable API endpoint (5 req/sec with burst capacity).
   *
   * <p>Example:
   *
   * <pre>
   * curl -X POST http://localhost:8080/api/v1/burst \
   *   -H "Content-Type: application/json" \
   *   -d '{"data": "burst request"}'
   * </pre>
   *
   * @param request API request
   * @return API response or 429 if rate limited
   */
  @PostMapping("/burst")
  public ResponseEntity<ApiResponse> burstApi(@RequestBody final ApiRequest request) {
    log.info("Burst API request: {}", request.data());

    final boolean acquired = rateLimitService.tryAcquireBurst();

    if (!acquired) {
      final Duration retryAfter = rateLimitService.getBurstRetryAfter();
      log.warn("Rate limit exceeded for burst API. Retry after: {}s", retryAfter.getSeconds());

      return ResponseEntity.status(429)
          .header("Retry-After", String.valueOf(retryAfter.getSeconds()))
          .header("X-RateLimit-Limit", "5")
          .header("X-RateLimit-Remaining", "0")
          .body(
              new ApiResponse(
                  false, "Rate limit exceeded", "Retry after " + retryAfter.getSeconds() + "s"));
    }

    // Simulate API processing
    final String result = "Burst processed: " + request.data();

    return ResponseEntity.ok(new ApiResponse(true, result, null));
  }

  /**
   * Get rate limit statistics.
   *
   * <p>Example:
   *
   * <pre>
   * curl http://localhost:8080/api/v1/stats
   * </pre>
   *
   * @return rate limit statistics
   */
  @GetMapping("/stats")
  public ResponseEntity<StatsResponse> getStats() {
    final RateLimitStats standardStats = rateLimitService.getStandardStats();
    final RateLimitStats premiumStats = rateLimitService.getPremiumStats();
    final RateLimitStats burstStats = rateLimitService.getBurstStats();

    final StatsResponse response =
        new StatsResponse(
            new TierStats(
                "Standard (10/min)",
                standardStats.permitsAcquired(),
                standardStats.permitsRejected(),
                standardStats.availablePermits(),
                String.format("%.1f%%", standardStats.successRate() * 100)),
            new TierStats(
                "Premium (100/min)",
                premiumStats.permitsAcquired(),
                premiumStats.permitsRejected(),
                premiumStats.availablePermits(),
                String.format("%.1f%%", premiumStats.successRate() * 100)),
            new TierStats(
                "Burst (5/sec)",
                burstStats.permitsAcquired(),
                burstStats.permitsRejected(),
                burstStats.availablePermits(),
                String.format("%.1f%%", burstStats.successRate() * 100)));

    return ResponseEntity.ok(response);
  }

  // DTOs
  public record ApiRequest(String data) {}

  public record ApiResponse(boolean success, String result, String error) {}

  public record TierStats(
      String tier, long acquired, long rejected, int available, String successRate) {}

  public record StatsResponse(TierStats standard, TierStats premium, TierStats burst) {}
}
