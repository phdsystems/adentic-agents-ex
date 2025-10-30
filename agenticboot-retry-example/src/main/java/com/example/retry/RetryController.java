package com.example.retry;

import dev.adeengineer.adentic.boot.annotations.Inject;
import dev.adeengineer.adentic.boot.annotations.RestController;
import dev.adeengineer.adentic.boot.web.ResponseEntity;
import dev.adeengineer.adentic.boot.web.annotations.*;
import dev.adeengineer.retry.RetryStats;
import lombok.extern.slf4j.Slf4j;

/**
 * REST controller demonstrating retry patterns.
 *
 * <p>Shows three different retry strategies:
 *
 * <ol>
 *   <li><b>Fixed Delay</b> - Constant 1 second delay between retries
 *   <li><b>Exponential Backoff</b> - Delays grow: 100ms, 200ms, 400ms, 800ms...
 *   <li><b>Exponential with Jitter</b> - Randomness added to prevent thundering herd
 * </ol>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
public class RetryController {

  private final RetryService retryService;

  @Inject
  public RetryController(final RetryService retryService) {
    this.retryService = retryService;
  }

  /**
   * Simulate flaky API with fixed delay retry (1s between attempts).
   *
   * <p>Example:
   *
   * <pre>
   * curl -X POST http://localhost:8080/api/v1/fixed-retry \
   *   -H "Content-Type: application/json" \
   *   -d '{"failureRate": 0.5}'
   * </pre>
   *
   * @param request retry request
   * @return API response
   */
  @PostMapping("/fixed-retry")
  public ResponseEntity<RetryResponse> fixedRetry(@RequestBody final RetryRequest request) {
    log.info("Fixed retry request with failure rate: {}", request.failureRate());

    try {
      final String result = retryService.callFlakyApiWithFixedDelay(request.failureRate());
      return ResponseEntity.ok(new RetryResponse(true, result, null, 0));
    } catch (Exception e) {
      log.error("Fixed retry failed after all attempts", e);
      return ResponseEntity.status(503)
          .body(new RetryResponse(false, null, e.getMessage(), 0));
    }
  }

  /**
   * Simulate flaky API with exponential backoff (100ms, 200ms, 400ms...).
   *
   * <p>Example:
   *
   * <pre>
   * curl -X POST http://localhost:8080/api/v1/exponential-retry \
   *   -H "Content-Type: application/json" \
   *   -d '{"failureRate": 0.7}'
   * </pre>
   *
   * @param request retry request
   * @return API response
   */
  @PostMapping("/exponential-retry")
  public ResponseEntity<RetryResponse> exponentialRetry(@RequestBody final RetryRequest request) {
    log.info("Exponential backoff retry request with failure rate: {}", request.failureRate());

    try {
      final String result =
          retryService.callFlakyApiWithExponentialBackoff(request.failureRate());
      return ResponseEntity.ok(new RetryResponse(true, result, null, 0));
    } catch (Exception e) {
      log.error("Exponential backoff retry failed after all attempts", e);
      return ResponseEntity.status(503)
          .body(new RetryResponse(false, null, e.getMessage(), 0));
    }
  }

  /**
   * Simulate flaky API with exponential backoff + jitter.
   *
   * <p>Example:
   *
   * <pre>
   * curl -X POST http://localhost:8080/api/v1/jitter-retry \
   *   -H "Content-Type: application/json" \
   *   -d '{"failureRate": 0.6}'
   * </pre>
   *
   * @param request retry request
   * @return API response
   */
  @PostMapping("/jitter-retry")
  public ResponseEntity<RetryResponse> jitterRetry(@RequestBody final RetryRequest request) {
    log.info("Exponential backoff with jitter retry request with failure rate: {}", request.failureRate());

    try {
      final String result = retryService.callFlakyApiWithJitter(request.failureRate());
      return ResponseEntity.ok(new RetryResponse(true, result, null, 0));
    } catch (Exception e) {
      log.error("Jitter retry failed after all attempts", e);
      return ResponseEntity.status(503)
          .body(new RetryResponse(false, null, e.getMessage(), 0));
    }
  }

  /**
   * Get retry statistics.
   *
   * <p>Example:
   *
   * <pre>
   * curl http://localhost:8080/api/v1/stats
   * </pre>
   *
   * @return retry statistics
   */
  @GetMapping("/stats")
  public ResponseEntity<StatsResponse> getStats() {
    final RetryStats fixedStats = retryService.getFixedRetryStats();
    final RetryStats exponentialStats = retryService.getExponentialRetryStats();
    final RetryStats jitterStats = retryService.getJitterRetryStats();

    final StatsResponse response =
        new StatsResponse(
            new StrategyStats(
                "Fixed Delay (1s)",
                fixedStats.totalOperations(),
                fixedStats.successfulOperations(),
                fixedStats.failedOperations(),
                String.format("%.1f%%", fixedStats.successRate() * 100),
                String.format("%.1f", fixedStats.averageAttempts())),
            new StrategyStats(
                "Exponential Backoff (100ms base)",
                exponentialStats.totalOperations(),
                exponentialStats.successfulOperations(),
                exponentialStats.failedOperations(),
                String.format("%.1f%%", exponentialStats.successRate() * 100),
                String.format("%.1f", exponentialStats.averageAttempts())),
            new StrategyStats(
                "Exponential + Jitter",
                jitterStats.totalOperations(),
                jitterStats.successfulOperations(),
                jitterStats.failedOperations(),
                String.format("%.1f%%", jitterStats.successRate() * 100),
                String.format("%.1f", jitterStats.averageAttempts())));

    return ResponseEntity.ok(response);
  }

  // DTOs
  public record RetryRequest(double failureRate) {}

  public record RetryResponse(boolean success, String result, String error, int attempts) {}

  public record StrategyStats(
      String strategy,
      long totalOperations,
      long successful,
      long failed,
      String successRate,
      String avgAttempts) {}

  public record StatsResponse(
      StrategyStats fixedDelay, StrategyStats exponentialBackoff, StrategyStats jitter) {}
}
