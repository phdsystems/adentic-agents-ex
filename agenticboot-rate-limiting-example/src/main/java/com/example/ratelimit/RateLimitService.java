package com.example.ratelimit;

import dev.adeengineer.adentic.boot.annotations.Service;
import dev.adeengineer.ratelimit.RateLimitStats;
import dev.adeengineer.ratelimit.RateLimiter;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;

/**
 * Service managing rate limiters for different API tiers.
 *
 * <p>Demonstrates three rate limiting strategies:
 *
 * <ol>
 *   <li><b>Standard</b> - 10 requests/minute (typical API tier)
 *   <li><b>Premium</b> - 100 requests/minute (higher tier)
 *   <li><b>Burst</b> - 5 requests/second with burst capacity (bursty workloads)
 * </ol>
 *
 * <p>All rate limiters use the token bucket algorithm which:
 *
 * <ul>
 *   <li>Allows bursts up to configured capacity
 *   <li>Refills tokens at a fixed rate
 *   <li>Provides thread-safe concurrent access
 *   <li>Tracks statistics (acquired, rejected, success rate)
 * </ul>
 */
@Slf4j
@Service
public class RateLimitService {

  private final RateLimiter standardLimiter;
  private final RateLimiter premiumLimiter;
  private final RateLimiter burstLimiter;

  public RateLimitService() {
    // Standard tier: 10 requests per minute
    this.standardLimiter = RateLimiter.tokenBucket(10, Duration.ofMinutes(1));
    log.info("Initialized standard rate limiter: 10 req/min");

    // Premium tier: 100 requests per minute
    this.premiumLimiter = RateLimiter.tokenBucket(100, Duration.ofMinutes(1));
    log.info("Initialized premium rate limiter: 100 req/min");

    // Burst tier: 5 requests per second (allows short bursts)
    this.burstLimiter = RateLimiter.tokenBucket(5, Duration.ofSeconds(1));
    log.info("Initialized burst rate limiter: 5 req/sec");
  }

  /**
   * Try to acquire permit for standard API (10 req/min).
   *
   * @return true if permit acquired, false if rate limited
   */
  public boolean tryAcquireStandard() {
    final boolean acquired = standardLimiter.tryAcquire();
    log.debug("Standard API permit: {}", acquired ? "GRANTED" : "DENIED");
    return acquired;
  }

  /**
   * Try to acquire permit for premium API (100 req/min).
   *
   * @return true if permit acquired, false if rate limited
   */
  public boolean tryAcquirePremium() {
    final boolean acquired = premiumLimiter.tryAcquire();
    log.debug("Premium API permit: {}", acquired ? "GRANTED" : "DENIED");
    return acquired;
  }

  /**
   * Try to acquire permit for burst API (5 req/sec).
   *
   * @return true if permit acquired, false if rate limited
   */
  public boolean tryAcquireBurst() {
    final boolean acquired = burstLimiter.tryAcquire();
    log.debug("Burst API permit: {}", acquired ? "GRANTED" : "DENIED");
    return acquired;
  }

  /**
   * Get time until next permit available for standard API.
   *
   * @return duration to wait before retry
   */
  public Duration getStandardRetryAfter() {
    return standardLimiter.timeUntilNextPermit().orElse(Duration.ZERO);
  }

  /**
   * Get time until next permit available for premium API.
   *
   * @return duration to wait before retry
   */
  public Duration getPremiumRetryAfter() {
    return premiumLimiter.timeUntilNextPermit().orElse(Duration.ZERO);
  }

  /**
   * Get time until next permit available for burst API.
   *
   * @return duration to wait before retry
   */
  public Duration getBurstRetryAfter() {
    return burstLimiter.timeUntilNextPermit().orElse(Duration.ZERO);
  }

  /**
   * Get rate limit statistics for standard API.
   *
   * @return statistics (acquired, rejected, success rate)
   */
  public RateLimitStats getStandardStats() {
    return standardLimiter.getStats();
  }

  /**
   * Get rate limit statistics for premium API.
   *
   * @return statistics (acquired, rejected, success rate)
   */
  public RateLimitStats getPremiumStats() {
    return premiumLimiter.getStats();
  }

  /**
   * Get rate limit statistics for burst API.
   *
   * @return statistics (acquired, rejected, success rate)
   */
  public RateLimitStats getBurstStats() {
    return burstLimiter.getStats();
  }
}
