package com.example.agent.container;

import dev.adeengineer.adentic.boot.AgenticApplication;
import dev.adeengineer.adentic.boot.annotations.AgenticBootApplication;

/**
 * Main application for ContainerAgent example.
 *
 * <p>Demonstrates agent-based container management with AgenticBoot.
 *
 * <p>Start the application and use these endpoints:
 *
 * <ul>
 *   <li>POST /task - Execute container management tasks
 *   <li>GET /info - Get agent information
 *   <li>GET /stats - Get statistics
 *   <li>GET /containers - List provisioned containers
 * </ul>
 */
@AgenticBootApplication
public class ContainerAgentApplication {

  public static void main(final String[] args) {
    AgenticApplication.run(ContainerAgentApplication.class, args);
  }
}
