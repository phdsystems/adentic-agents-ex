package com.example.devops.monitor;

import com.example.devops.model.SystemStatus.HealthCheck;
import com.example.devops.model.SystemStatus.HealthCheck.Status;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import lombok.extern.slf4j.Slf4j;

/** Monitors system health. */
@Slf4j
public class HealthMonitor {

  public HealthCheck checkEndpoint(String name, String url) {
    long startTime = System.currentTimeMillis();

    try {
      HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
      connection.setRequestMethod("GET");
      connection.setConnectTimeout(5000);
      connection.setReadTimeout(5000);

      int responseCode = connection.getResponseCode();
      long responseTime = System.currentTimeMillis() - startTime;

      if (responseCode >= 200 && responseCode < 300) {
        return HealthCheck.builder()
            .component(name)
            .status(Status.HEALTHY)
            .message("Endpoint responding normally")
            .responseTimeMs(responseTime)
            .build();
      } else {
        return HealthCheck.builder()
            .component(name)
            .status(Status.DEGRADED)
            .message("Unexpected response code: " + responseCode)
            .responseTimeMs(responseTime)
            .build();
      }
    } catch (IOException e) {
      long responseTime = System.currentTimeMillis() - startTime;
      return HealthCheck.builder()
          .component(name)
          .status(Status.UNHEALTHY)
          .message("Connection failed: " + e.getMessage())
          .responseTimeMs(responseTime)
          .build();
    }
  }

  public HealthCheck checkMemory() {
    Runtime runtime = Runtime.getRuntime();
    long maxMemory = runtime.maxMemory();
    long totalMemory = runtime.totalMemory();
    long freeMemory = runtime.freeMemory();
    long usedMemory = totalMemory - freeMemory;

    double usagePercent = (double) usedMemory / maxMemory * 100;

    Status status;
    String message;

    if (usagePercent < 70) {
      status = Status.HEALTHY;
      message = String.format("Memory usage: %.1f%% (healthy)", usagePercent);
    } else if (usagePercent < 90) {
      status = Status.DEGRADED;
      message = String.format("Memory usage: %.1f%% (elevated)", usagePercent);
    } else {
      status = Status.UNHEALTHY;
      message = String.format("Memory usage: %.1f%% (critical)", usagePercent);
    }

    return HealthCheck.builder()
        .component("Memory")
        .status(status)
        .message(message)
        .responseTimeMs(0)
        .build();
  }
}
