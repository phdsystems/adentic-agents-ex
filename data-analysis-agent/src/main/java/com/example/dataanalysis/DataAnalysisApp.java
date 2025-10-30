package com.example.dataanalysis;

import com.example.dataanalysis.agent.DataAnalysisAgent;
import com.example.dataanalysis.model.DataInsights;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;

/**
 * Main application demonstrating the Data Analysis Agent.
 *
 * <p>This example shows how to use the Adentic Framework to build an intelligent data analysis
 * agent that processes CSV files and generates insights.
 */
@Slf4j
public class DataAnalysisApp {

  public static void main(String[] args) {
    log.info("Starting Data Analysis Agent...");

    // Create sample CSV for demonstration
    Path csvPath = createSampleCSV();

    // Create agent
    DataAnalysisAgent agent = new DataAnalysisAgent();

    // Analyze data
    DataInsights insights = agent.analyze(csvPath).block(Duration.ofSeconds(10));

    // Display results
    if (insights != null) {
      displayInsights(insights);
    } else {
      log.error("Data analysis failed to produce results");
    }

    log.info("Data Analysis Agent completed");
  }

  private static Path createSampleCSV() {
    Path csvPath = Paths.get("sample-data.csv");
    try (FileWriter writer = new FileWriter(csvPath.toFile())) {
      writer.write("Name,Age,Salary,Department\n");
      writer.write("Alice,30,75000,Engineering\n");
      writer.write("Bob,25,65000,Marketing\n");
      writer.write("Charlie,35,85000,Engineering\n");
      writer.write("Diana,28,70000,Sales\n");
      writer.write("Eve,32,80000,Engineering\n");
      log.info("Created sample CSV: {}", csvPath.toAbsolutePath());
    } catch (IOException e) {
      log.error("Failed to create sample CSV", e);
    }
    return csvPath;
  }

  private static void displayInsights(DataInsights insights) {
    System.out.println("\n" + "=".repeat(80));
    System.out.println("DATA ANALYSIS RESULTS");
    System.out.println("=".repeat(80));
    System.out.printf("Data Source:      %s%n", insights.getDataSource());
    System.out.printf("Records Analyzed: %d%n", insights.getRecordsAnalyzed());
    System.out.printf("Summary:          %s%n", insights.getSummary());
    System.out.printf("Timestamp:        %s%n", insights.getTimestamp());

    System.out.println("\n" + "-".repeat(80));
    System.out.println("STATISTICS:");
    System.out.println("-".repeat(80));
    insights
        .getStatistics()
        .forEach(
            (key, value) -> {
              System.out.printf("%s: %s%n", key, value);
            });
    System.out.println("=".repeat(80) + "\n");
  }
}
