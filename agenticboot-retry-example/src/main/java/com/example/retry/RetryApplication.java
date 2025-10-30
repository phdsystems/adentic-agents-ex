package com.example.retry;

import dev.adeengineer.adentic.boot.AgenticApplication;
import dev.adeengineer.adentic.boot.annotations.AgenticBootApplication;

/**
 * Main application demonstrating retry logic with AgenticBoot.
 *
 * <p>This application shows how to handle transient failures with:
 *
 * <ul>
 *   <li>Exponential backoff (delays grow: 100ms, 200ms, 400ms...)
 *   <li>Jitter (randomness to prevent thundering herd)
 *   <li>Exception filtering (retry only on specific exceptions)
 *   <li>Statistics tracking (success, failure, retry rates)
 * </ul>
 *
 * <p>Features demonstrated:
 *
 * <ul>
 *   <li>Fixed delay retry
 *   <li>Exponential backoff
 *   <li>Exponential backoff with jitter
 *   <li>Max delay capping
 *   <li>Exception type filtering
 * </ul>
 */
@AgenticBootApplication
public class RetryApplication {

  public static void main(String[] args) {
    AgenticApplication.run(RetryApplication.class, args);
  }
}
