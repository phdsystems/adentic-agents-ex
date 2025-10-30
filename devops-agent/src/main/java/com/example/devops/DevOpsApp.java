package com.example.devops;

import com.example.devops.agent.DevOpsAgent;
import com.example.devops.model.SystemStatus;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;

/**
 * Main application demonstrating the DevOps Agent.
 *
 * <p>This example shows how to use the Adentic Framework to build an intelligent DevOps agent that
 * monitors system health and can perform auto-remediation.
 */
@Slf4j
public class DevOpsApp {

  public static void main(String[] args) {
    log.info("Starting DevOps Agent...");

    // Create agent
    DevOpsAgent agent = new DevOpsAgent();

    // Monitor system
    SystemStatus status = agent.monitor().block(Duration.ofSeconds(30));

    // Display results
    if (status != null) {
      displayStatus(status);
    } else {
      log.error("Health monitoring failed to produce results");
    }

    log.info("DevOps Agent completed");
  }

  private static void displayStatus(SystemStatus status) {
    System.out.println("\n" + "=".repeat(80));
    System.out.println("SYSTEM HEALTH STATUS");
    System.out.println("=".repeat(80));
    System.out.printf("Overall Health: %.1f%%%n", status.getOverallHealth());
    System.out.printf("Summary:        %s%n", status.getSummary());
    System.out.printf("Timestamp:      %s%n", status.getTimestamp());

    System.out.println("\n" + "-".repeat(80));
    System.out.println("COMPONENT STATUS:");
    System.out.println("-".repeat(80));

    for (SystemStatus.HealthCheck check : status.getHealthChecks()) {
      System.out.printf(
          "[%s] %s - %s (%.0fms)%n",
          check.getStatus(),
          check.getComponent(),
          check.getMessage(),
          (double) check.getResponseTimeMs());
    }

    System.out.println("=".repeat(80) + "\n");
  }
}
