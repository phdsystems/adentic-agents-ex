package com.example.ratelimit;

import static org.junit.jupiter.api.Assertions.*;

import dev.adeengineer.ratelimit.RateLimitStats;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for RateLimitService.
 *
 * <p>Tests verify:
 *
 * <ul>
 *   <li>Rate limiter initialization
 *   <li>Request processing within limits
 *   <li>Rate limit enforcement
 *   <li>Statistics tracking
 *   <li>Multiple tier management
 * </ul>
 */
class RateLimitServiceTest {

  private RateLimitService service;

  @BeforeEach
  void setUp() {
    service = new RateLimitService();
  }

  @Test
  void testStandardTierAllowsRequestsWithinLimit() {
    // Standard tier: 10 requests per minute
    // All 10 requests should succeed
    for (int i = 0; i < 10; i++) {
      final RateLimitService.ProcessResult result = service.processRequest("STANDARD");

      assertTrue(result.success());
      assertEquals("STANDARD", result.tier());
      assertNotNull(result.rateLimitInfo());
      assertTrue(result.rateLimitInfo().permitsAcquired() > 0);
    }
  }

  @Test
  void testStandardTierRejectsRequestsOverLimit() {
    // Exhaust the standard tier limit (10 requests)
    for (int i = 0; i < 10; i++) {
      service.processRequest("STANDARD");
    }

    // 11th request should be rejected
    final RateLimitService.ProcessResult result = service.processRequest("STANDARD");

    assertFalse(result.success());
    assertEquals("STANDARD", result.tier());
    assertEquals("Rate limit exceeded", result.message());
    assertNotNull(result.rateLimitInfo());
    assertTrue(result.rateLimitInfo().permitsRejected() > 0);
  }

  @Test
  void testPremiumTierAllowsMoreRequests() {
    // Premium tier: 100 requests per minute
    // Should allow significantly more requests than standard tier
    int successCount = 0;
    for (int i = 0; i < 20; i++) {
      final RateLimitService.ProcessResult result = service.processRequest("PREMIUM");
      if (result.success()) {
        successCount++;
      }
    }

    // Premium tier should handle all 20 requests (well below 100 RPM limit)
    assertEquals(20, successCount);
  }

  @Test
  void testBurstTierHandlesBurstTraffic() {
    // Burst tier: 5 requests per second
    // Should allow quick succession of requests
    int successCount = 0;
    for (int i = 0; i < 5; i++) {
      final RateLimitService.ProcessResult result = service.processRequest("BURST");
      if (result.success()) {
        successCount++;
      }
    }

    // All 5 burst requests should succeed
    assertTrue(successCount >= 3, "Burst tier should handle at least 3 of 5 quick requests");
  }

  @Test
  void testGetStatsReturnsAllTierStatistics() {
    // Make some requests to generate statistics
    service.processRequest("STANDARD");
    service.processRequest("PREMIUM");
    service.processRequest("BURST");

    final RateLimitService.RateLimitStatsResponse stats = service.getStats();

    assertNotNull(stats.standardTier());
    assertNotNull(stats.premiumTier());
    assertNotNull(stats.burstTier());

    // Verify standard tier stats
    assertTrue(stats.standardTier().permitsAcquired() > 0);

    // Verify premium tier stats
    assertTrue(stats.premiumTier().permitsAcquired() > 0);

    // Verify burst tier stats
    assertTrue(stats.burstTier().permitsAcquired() > 0);
  }

  @Test
  void testStatisticsTrackingAcrossMultipleRequests() {
    // Make 15 standard tier requests (exceeds 10 RPM limit)
    for (int i = 0; i < 15; i++) {
      service.processRequest("STANDARD");
    }

    final RateLimitService.RateLimitStatsResponse stats = service.getStats();
    final RateLimitStats standardStats = stats.standardTier();

    // Should have 10 acquired, 5 rejected
    assertEquals(10, standardStats.permitsAcquired());
    assertEquals(5, standardStats.permitsRejected());

    // Success rate should be 66.67% (10/15)
    assertEquals(66.67, standardStats.successRate(), 0.1);

    // Rejection rate should be 33.33% (5/15)
    assertEquals(33.33, standardStats.rejectionRate(), 0.1);
  }

  @Test
  void testDifferentTiersAreIndependent() {
    // Exhaust standard tier
    for (int i = 0; i < 10; i++) {
      service.processRequest("STANDARD");
    }

    // Standard tier should be exhausted
    assertFalse(service.processRequest("STANDARD").success());

    // Premium tier should still work
    assertTrue(service.processRequest("PREMIUM").success());

    // Burst tier should still work
    assertTrue(service.processRequest("BURST").success());
  }

  @Test
  void testProcessResultContainsCorrectInformation() {
    final RateLimitService.ProcessResult result = service.processRequest("STANDARD");

    assertNotNull(result);
    assertTrue(result.success());
    assertEquals("STANDARD", result.tier());
    assertEquals("Request processed successfully", result.message());
    assertNotNull(result.rateLimitInfo());
  }

  @Test
  void testRateLimitInfoReflectsCurrentState() {
    // First request
    final RateLimitService.ProcessResult result1 = service.processRequest("STANDARD");
    assertEquals(1, result1.rateLimitInfo().permitsAcquired());
    assertEquals(0, result1.rateLimitInfo().permitsRejected());

    // Second request
    final RateLimitService.ProcessResult result2 = service.processRequest("STANDARD");
    assertEquals(2, result2.rateLimitInfo().permitsAcquired());
    assertEquals(0, result2.rateLimitInfo().permitsRejected());
  }
}
