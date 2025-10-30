package com.example.agent.tools;

import dev.adeengineer.adentic.boot.AgenticApplication;
import dev.adeengineer.adentic.boot.annotations.AgenticBootApplication;
import lombok.extern.slf4j.Slf4j;

/**
 * Main application class for ToolAgent example.
 *
 * <p>Demonstrates an agent with tool-calling capabilities using AgenticBoot.
 *
 * <p>Features:
 *
 * <ul>
 *   <li>Tool selection and execution
 *   <li>Multiple tools (calculator, date, weather, search)
 *   <li>Parameter extraction from natural language
 *   <li>REST API endpoints
 *   <li>Statistics tracking
 * </ul>
 *
 * <p>Usage:
 *
 * <pre>{@code
 * java -jar target/agenticboot-agent-with-tools-example-1.0.0-SNAPSHOT.jar
 * }</pre>
 */
@Slf4j
@AgenticBootApplication
public class ToolAgentApplication {

  public static void main(final String[] args) {
    log.info("Starting ToolAgent Application with AgenticBoot");

    AgenticApplication.run(ToolAgentApplication.class, args);

    log.info("ToolAgent Application started successfully");
    log.info("Endpoints:");
    log.info("  POST http://localhost:8080/task - Execute a task (may use tools)");
    log.info("  GET  http://localhost:8080/info - Get agent information");
    log.info("  GET  http://localhost:8080/tools - Get available tools");
    log.info("  GET  http://localhost:8080/stats - Get agent statistics");
    log.info("");
    log.info("Available tools:");
    log.info("  - calculator: Arithmetic operations (add, subtract, multiply, divide, power, sqrt)");
    log.info("  - date: Date/time operations (current_date, current_time, format_date, add_days, days_between)");
    log.info("  - weather: Weather information (simulated)");
    log.info("  - search: Web search (simulated)");
  }
}
