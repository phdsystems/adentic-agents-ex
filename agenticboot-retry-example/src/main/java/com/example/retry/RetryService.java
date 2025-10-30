package com.example.retry;

import dev.adeengineer.adentic.boot.annotations.Service;
import dev.adeengineer.retry.BackoffStrategy;
import dev.adeengineer.retry.RetryPolicy;
import dev.adeengineer.retry.RetryStats;
import dev.adeengineer.retry.Retryable;
import java.io.IOException;
import java.time.Duration;
import java.util.Random;
import java.util.concurrent.TimeoutException;
import lombok.extern.slf4j.Slf4j;

/**
 * Service demonstrating retry logic with different backoff strategies.
 *
 * <p>Three retry strategies:
 *
 * <ol>
 *   <li><b>Fixed Delay</b> - Constant 1s delay (simple, predictable)
 *   <li><b>Exponential Backoff</b> - Growing delays: 100ms, 200ms, 400ms... (good for load
 *       shedding)
 *   <li><b>Exponential + Jitter</b> - Random variance (prevents thundering herd)
 * </ol>
 */
@Slf4j
@Service
public class RetryService {

  private final Random random = new Random();

  private final RetryPolicy fixedDelayPolicy;
  private final RetryPolicy exponentialBackoffPolicy;
  private final RetryPolicy jitterPolicy;

  public RetryService() {
    // Strategy 1: Fixed 1 second delay
    this.fixedDelayPolicy =
        RetryPolicy.builder()
            .maxAttempts(5)
            .fixedDelay(Duration.ofSeconds(1))
            .retryOn(IOException.class, TimeoutException.class)
            .build();
    log.info("Initialized fixed delay retry policy: 5 attempts, 1s delay");

    // Strategy 2: Exponential backoff (100ms, 200ms, 400ms, 800ms...)
    this.exponentialBackoffPolicy =
        RetryPolicy.builder()
            .maxAttempts(5)
            .exponentialBackoff(Duration.ofMillis(100), 2.0)
            .maxDelay(Duration.ofSeconds(10))
            .retryOn(IOException.class, TimeoutException.class)
            .build();
    log.info("Initialized exponential backoff retry policy: 5 attempts, 100ms base, 2x multiplier");

    // Strategy 3: Exponential backoff with 20% jitter
    this.jitterPolicy =
        RetryPolicy.builder()
            .maxAttempts(5)
            .exponentialBackoffWithJitter(Duration.ofMillis(100), 2.0, 0.2)
            .maxDelay(Duration.ofSeconds(10))
            .retryOn(IOException.class, TimeoutException.class)
            .build();
    log.info(
        "Initialized exponential backoff with jitter policy: 5 attempts, 100ms base, 20% jitter");
  }

  /**
   * Call flaky API with fixed delay retry.
   *
   * @param failureRate probability of failure (0.0 to 1.0)
   * @return API result
   */
  public String callFlakyApiWithFixedDelay(final double failureRate) {
    return Retryable.execute(() -> simulateFlakyApi(failureRate, "fixed-delay"), fixedDelayPolicy);
  }

  /**
   * Call flaky API with exponential backoff retry.
   *
   * @param failureRate probability of failure (0.0 to 1.0)
   * @return API result
   */
  public String callFlakyApiWithExponentialBackoff(final double failureRate) {
    return Retryable.execute(
        () -> simulateFlakyApi(failureRate, "exponential-backoff"), exponentialBackoffPolicy);
  }

  /**
   * Call flaky API with exponential backoff + jitter retry.
   *
   * @param failureRate probability of failure (0.0 to 1.0)
   * @return API result
   */
  public String callFlakyApiWithJitter(final double failureRate) {
    return Retryable.execute(() -> simulateFlakyApi(failureRate, "jitter"), jitterPolicy);
  }

  /**
   * Get retry statistics for fixed delay strategy.
   *
   * @return retry statistics
   */
  public RetryStats getFixedRetryStats() {
    return Retryable.getStats();
  }

  /**
   * Get retry statistics for exponential backoff strategy.
   *
   * @return retry statistics
   */
  public RetryStats getExponentialRetryStats() {
    return Retryable.getStats();
  }

  /**
   * Get retry statistics for jitter strategy.
   *
   * @return retry statistics
   */
  public RetryStats getJitterRetryStats() {
    return Retryable.getStats();
  }

  /**
   * Simulate flaky API that randomly fails.
   *
   * @param failureRate probability of failure (0.0 to 1.0)
   * @param strategy retry strategy name
   * @return API result
   * @throws IOException if simulated failure
   */
  private String simulateFlakyApi(final double failureRate, final String strategy)
      throws IOException {
    final double roll = random.nextDouble();

    if (roll < failureRate) {
      log.warn("Simulated API failure (strategy: {}, roll: {}, threshold: {})", strategy, roll, failureRate);
      throw new IOException("Simulated transient failure");
    }

    log.info("Simulated API success (strategy: {})", strategy);
    return "Success with " + strategy + " retry";
  }
}
