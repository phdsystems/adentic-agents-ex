package com.example.retry;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for RetryService.
 *
 * <p>Tests verify:
 *
 * <ul>
 *   <li>Retry policy initialization
 *   <li>Fixed delay retry strategy
 *   <li>Exponential backoff strategy
 *   <li>Exponential backoff with jitter strategy
 *   <li>Statistics tracking across retries
 * </ul>
 */
class RetryServiceTest {

  private RetryService service;

  @BeforeEach
  void setUp() {
    service = new RetryService();
  }

  @Test
  void testFixedDelayEventuallySucceeds() {
    // Multiple attempts may be needed due to 50% failure rate
    int maxAttempts = 10;
    int successCount = 0;

    for (int i = 0; i < maxAttempts; i++) {
      final RetryService.RetryResult result = service.executeWithFixedDelay();
      if (result.success()) {
        successCount++;
        break; // Success on first attempt
      }
    }

    assertTrue(successCount > 0, "Fixed delay retry should eventually succeed");
  }

  @Test
  void testFixedDelayResultStructure() {
    final RetryService.RetryResult result = service.executeWithFixedDelay();

    assertNotNull(result);
    assertEquals("FIXED_DELAY", result.strategy());

    if (result.success()) {
      assertEquals("Operation succeeded after retries", result.message());
      assertTrue(result.attempts() >= 1);
      assertTrue(result.totalTimeMs() >= 0);
      assertNotNull(result.retryDelays());
    }
  }

  @Test
  void testExponentialBackoffEventuallySucceeds() {
    // Multiple attempts may be needed due to 50% failure rate
    int maxAttempts = 10;
    int successCount = 0;

    for (int i = 0; i < maxAttempts; i++) {
      final RetryService.RetryResult result = service.executeWithExponentialBackoff();
      if (result.success()) {
        successCount++;
        break;
      }
    }

    assertTrue(successCount > 0, "Exponential backoff should eventually succeed");
  }

  @Test
  void testExponentialBackoffResultStructure() {
    final RetryService.RetryResult result = service.executeWithExponentialBackoff();

    assertNotNull(result);
    assertEquals("EXPONENTIAL_BACKOFF", result.strategy());

    if (result.success()) {
      assertTrue(result.attempts() >= 1);
      assertTrue(result.totalTimeMs() >= 0);
      assertNotNull(result.retryDelays());
    }
  }

  @Test
  void testExponentialBackoffDelaysIncrease() {
    // Run multiple times to get a successful attempt with retries
    for (int i = 0; i < 20; i++) {
      final RetryService.RetryResult result = service.executeWithExponentialBackoff();

      if (result.success() && result.retryDelays().size() > 1) {
        // Verify delays increase exponentially
        final var delays = result.retryDelays();
        for (int j = 1; j < delays.size(); j++) {
          // Each delay should be roughly double the previous (with some tolerance)
          assertTrue(
              delays.get(j) >= delays.get(j - 1),
              "Exponential backoff delays should increase");
        }
        break;
      }
    }
  }

  @Test
  void testJitterEventuallySucceeds() {
    // Multiple attempts may be needed due to 50% failure rate
    int maxAttempts = 10;
    int successCount = 0;

    for (int i = 0; i < maxAttempts; i++) {
      final RetryService.RetryResult result = service.executeWithJitter();
      if (result.success()) {
        successCount++;
        break;
      }
    }

    assertTrue(successCount > 0, "Jitter retry should eventually succeed");
  }

  @Test
  void testJitterResultStructure() {
    final RetryService.RetryResult result = service.executeWithJitter();

    assertNotNull(result);
    assertEquals("EXPONENTIAL_WITH_JITTER", result.strategy());

    if (result.success()) {
      assertTrue(result.attempts() >= 1);
      assertTrue(result.totalTimeMs() >= 0);
      assertNotNull(result.retryDelays());
    }
  }

  @Test
  void testGetStatsReturnsAllStrategies() {
    // Execute all strategies to generate statistics
    service.executeWithFixedDelay();
    service.executeWithExponentialBackoff();
    service.executeWithJitter();

    final RetryService.RetryStatsResponse stats = service.getStats();

    assertNotNull(stats.fixedDelay());
    assertNotNull(stats.exponentialBackoff());
    assertNotNull(stats.exponentialWithJitter());
  }

  @Test
  void testStatisticsTrackAttempts() {
    // Execute fixed delay multiple times
    for (int i = 0; i < 5; i++) {
      service.executeWithFixedDelay();
    }

    final RetryService.RetryStatsResponse stats = service.getStats();
    final RetryService.RetryStats fixedDelayStats = stats.fixedDelay();

    assertTrue(fixedDelayStats.totalAttempts() > 0, "Should track total attempts");
    assertTrue(
        fixedDelayStats.successfulOperations() > 0, "Should track successful operations");
  }

  @Test
  void testStatisticsTrackAverages() {
    // Execute exponential backoff multiple times
    for (int i = 0; i < 3; i++) {
      service.executeWithExponentialBackoff();
    }

    final RetryService.RetryStatsResponse stats = service.getStats();
    final RetryService.RetryStats expBackoffStats = stats.exponentialBackoff();

    if (expBackoffStats.successfulOperations() > 0) {
      assertTrue(expBackoffStats.averageAttempts() >= 1.0, "Average attempts should be >= 1");
      assertTrue(expBackoffStats.averageTimeMs() >= 0.0, "Average time should be >= 0");
    }
  }

  @Test
  void testDifferentStrategiesAreIndependent() {
    // Execute each strategy
    service.executeWithFixedDelay();
    service.executeWithExponentialBackoff();
    service.executeWithJitter();

    final RetryService.RetryStatsResponse stats = service.getStats();

    // Each strategy should have independent statistics
    assertTrue(stats.fixedDelay().totalAttempts() > 0);
    assertTrue(stats.exponentialBackoff().totalAttempts() > 0);
    assertTrue(stats.exponentialWithJitter().totalAttempts() > 0);

    // Verify independence - fixed delay stats should not affect others
    final int fixedAttempts = stats.fixedDelay().totalAttempts();
    final int expAttempts = stats.exponentialBackoff().totalAttempts();

    // These should be independent counters
    assertNotEquals(
        fixedAttempts,
        expAttempts,
        "Different strategies should track attempts independently");
  }

  @Test
  void testRetryResultIncludesTimingInformation() {
    final RetryService.RetryResult result = service.executeWithFixedDelay();

    if (result.success()) {
      assertTrue(result.totalTimeMs() > 0, "Total time should be > 0 for successful operations");

      // If there were retries, delays should be recorded
      if (result.attempts() > 1) {
        assertFalse(result.retryDelays().isEmpty(), "Retry delays should be recorded");
        assertEquals(
            result.attempts() - 1,
            result.retryDelays().size(),
            "Should have n-1 delays for n attempts");
      }
    }
  }

  @Test
  void testMultipleExecutionsIncreaseStatistics() {
    // Get initial stats
    final RetryService.RetryStatsResponse initialStats = service.getStats();
    final int initialAttempts = initialStats.fixedDelay().totalAttempts();

    // Execute more operations
    service.executeWithFixedDelay();
    service.executeWithFixedDelay();

    // Get updated stats
    final RetryService.RetryStatsResponse updatedStats = service.getStats();
    final int updatedAttempts = updatedStats.fixedDelay().totalAttempts();

    assertTrue(
        updatedAttempts > initialAttempts,
        "Statistics should increase with more executions");
  }
}
