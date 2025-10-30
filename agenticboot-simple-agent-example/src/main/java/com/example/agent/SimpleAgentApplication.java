package com.example.agent;

import dev.adeengineer.adentic.boot.AgenticApplication;
import dev.adeengineer.adentic.boot.annotations.AgenticBootApplication;
import lombok.extern.slf4j.Slf4j;

/**
 * AgenticBoot application demonstrating a simple agent implementation.
 *
 * <p>This example shows:
 *
 * <ul>
 *   <li>Basic Agent interface implementation
 *   <li>Task execution with simulated LLM
 *   <li>Metadata tracking (tokens, model info)
 *   <li>REST API endpoints for agent interaction
 *   <li>AgenticBoot ultra-fast startup (16x faster than Spring Boot)
 * </ul>
 *
 * <p>Endpoints:
 *
 * <ul>
 *   <li>POST /task - Execute a task
 *   <li>GET /info - Get agent information
 *   <li>GET /stats - Get agent statistics
 * </ul>
 *
 * <p>Example usage:
 *
 * <pre>{@code
 * # Start the application
 * java -jar agenticboot-simple-agent-example.jar
 *
 * # Get agent info
 * curl http://localhost:8080/info
 *
 * # Execute a task
 * curl -X POST http://localhost:8080/task \
 *   -H "Content-Type: application/json" \
 *   -d '{"agentName":"SimpleAgent","task":"What can you do?"}'
 *
 * # Get statistics
 * curl http://localhost:8080/stats
 * }</pre>
 */
@Slf4j
@AgenticBootApplication
public class SimpleAgentApplication {
  /**
   * Main entry point.
   *
   * @param args Command line arguments
   */
  public static void main(final String[] args) {
    log.info("Starting SimpleAgent Application with AgenticBoot");

    // Start AgenticBoot server (16x faster than Spring Boot)
    AgenticApplication.run(SimpleAgentApplication.class, args);

    log.info("SimpleAgent Application started successfully");
    log.info("Endpoints:");
    log.info("  POST http://localhost:8080/task - Execute a task");
    log.info("  GET  http://localhost:8080/info - Get agent information");
    log.info("  GET  http://localhost:8080/stats - Get agent statistics");
  }
}
