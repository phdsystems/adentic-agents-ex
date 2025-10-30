package com.example.ratelimit;

import dev.adeengineer.adentic.boot.AgenticApplication;
import dev.adeengineer.adentic.boot.annotations.AgenticBootApplication;

/**
 * Main application demonstrating rate limiting with AgenticBoot.
 *
 * <p>This application shows how to protect APIs with rate limiting for:
 *
 * <ul>
 *   <li>Cost control (LLM API limits: 60 RPM, 100K TPM)
 *   <li>Resource protection (prevent database overload)
 *   <li>Fair usage (multi-tenant per-user limits)
 *   <li>Attack mitigation (prevent brute force)
 * </ul>
 *
 * <p>Features demonstrated:
 *
 * <ul>
 *   <li>Token bucket rate limiting (allows bursts)
 *   <li>Per-endpoint rate limits
 *   <li>Statistics tracking (acquired, rejected, success rate)
 *   <li>Dynamic permit acquisition
 *   <li>Graceful degradation with retry-after headers
 * </ul>
 *
 * <p><b>Performance:</b>
 *
 * <ul>
 *   <li>16x faster startup vs Spring Boot
 *   <li>68% less memory usage
 *   <li>Nanosecond-precision rate limiting
 * </ul>
 */
@AgenticBootApplication
public class RateLimitedApiApplication {

  public static void main(String[] args) {
    AgenticApplication.run(RateLimitedApiApplication.class, args);
  }
}
