package com.example.devops.model;

import java.time.Instant;
import java.util.List;
import lombok.Builder;
import lombok.Data;

/** System status information. */
@Data
@Builder
public class SystemStatus {
  /** Health check result. */
  @Data
  @Builder
  public static class HealthCheck {
    public enum Status {
      HEALTHY,
      DEGRADED,
      UNHEALTHY
    }

    private String component;
    private Status status;
    private String message;
    private long responseTimeMs;
  }

  private List<HealthCheck> healthChecks;
  private double overallHealth;
  private Instant timestamp;
  private String summary;
}
