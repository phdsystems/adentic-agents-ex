package com.example.devops.agent;

import com.example.devops.model.SystemStatus;
import com.example.devops.model.SystemStatus.HealthCheck;
import com.example.devops.monitor.HealthMonitor;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/** Agent that monitors system health and performs auto-remediation. */
@Slf4j
public class DevOpsAgent {

  private final HealthMonitor monitor;

  public DevOpsAgent() {
    this.monitor = new HealthMonitor();
    log.info("DevOpsAgent initialized");
  }

  /**
   * Monitors system health.
   *
   * @return a Mono containing the system status
   */
  public Mono<SystemStatus> monitor() {
    log.info("Starting system health monitoring");

    return Mono.fromCallable(
            () -> {
              List<HealthCheck> healthChecks = new ArrayList<>();

              // Check memory
              healthChecks.add(monitor.checkMemory());

              // Check example endpoints (would be real services in production)
              healthChecks.add(monitor.checkEndpoint("Google", "https://www.google.com"));

              // Calculate overall health
              double overallHealth = calculateOverallHealth(healthChecks);
              String summary = generateSummary(healthChecks, overallHealth);

              return SystemStatus.builder()
                  .healthChecks(healthChecks)
                  .overallHealth(overallHealth)
                  .timestamp(Instant.now())
                  .summary(summary)
                  .build();
            })
        .doOnSuccess(
            status ->
                log.info(
                    "Health monitoring complete: overall health {:.1f}%",
                    status.getOverallHealth()))
        .doOnError(error -> log.error("Health monitoring failed: {}", error.getMessage(), error));
  }

  private double calculateOverallHealth(List<HealthCheck> checks) {
    if (checks.isEmpty()) {
      return 100.0;
    }

    long healthyCount =
        checks.stream().filter(c -> c.getStatus() == HealthCheck.Status.HEALTHY).count();
    return (double) healthyCount / checks.size() * 100.0;
  }

  private String generateSummary(List<HealthCheck> checks, double overallHealth) {
    long unhealthy =
        checks.stream().filter(c -> c.getStatus() == HealthCheck.Status.UNHEALTHY).count();
    long degraded =
        checks.stream().filter(c -> c.getStatus() == HealthCheck.Status.DEGRADED).count();

    if (unhealthy > 0) {
      return String.format(
          "%d component(s) unhealthy, %d degraded - immediate attention required",
          unhealthy, degraded);
    } else if (degraded > 0) {
      return String.format("%d component(s) degraded - monitoring recommended", degraded);
    } else {
      return "All systems operational";
    }
  }
}
