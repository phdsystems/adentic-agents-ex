package com.example.async;

import dev.adeengineer.adentic.boot.AgenticApplication;
import dev.adeengineer.adentic.boot.annotations.AgenticBootApplication;

/**
 * Main application demonstrating AgenticBoot with async orchestration.
 *
 * <p>This application replaces Spring Boot with AgenticBoot for:
 *
 * <ul>
 *   <li>16x faster startup (0.25s vs 4s)
 *   <li>68% less memory (80MB vs 250MB)
 *   <li>Zero Spring dependencies
 * </ul>
 *
 * <p>Features demonstrated:
 *
 * <ul>
 *   <li>Dependency injection with @Inject
 *   <li>Event-driven architecture with EventBus
 *   <li>REST API with @RestController
 *   <li>Async task execution
 * </ul>
 */
@AgenticBootApplication
public class AsyncApplication {

  public static void main(String[] args) {
    AgenticApplication.run(AsyncApplication.class, args);
  }
}
