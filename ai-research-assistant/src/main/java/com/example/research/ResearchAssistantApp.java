package com.example.research;

import com.example.research.agent.ResearchAgent;
import com.example.research.config.ResearchConfig;
import com.example.research.model.ResearchQuery;
import com.example.research.model.ResearchResult;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;

/**
 * Main application demonstrating the AI Research Assistant.
 *
 * <p>This example shows how to use the Adentic Framework to build an intelligent research assistant
 * that combines web search capabilities with analysis.
 */
@Slf4j
public class ResearchAssistantApp {

  public static void main(String[] args) {
    log.info("Starting AI Research Assistant...");

    // Initialize configuration
    ResearchConfig config = new ResearchConfig();

    // Create research agent
    ResearchAgent agent = new ResearchAgent(config);

    // Example research query
    ResearchQuery query =
        ResearchQuery.builder()
            .topic("quantum computing applications in cryptography")
            .maxResults(5)
            .includeWebSearch(true)
            .useCaching(true)
            .build();

    // Perform research
    ResearchResult result =
        agent.research(query).block(Duration.ofSeconds(30)); // Block for demo purposes

    // Display results
    if (result != null) {
      displayResults(result);
    } else {
      log.error("Research failed to produce results");
    }

    log.info("AI Research Assistant completed");
  }

  private static void displayResults(ResearchResult result) {
    System.out.println("\n" + "=".repeat(80));
    System.out.println("RESEARCH RESULTS");
    System.out.println("=".repeat(80));
    System.out.println("\nSummary:");
    System.out.println(result.getSummary());

    System.out.println("\n" + "-".repeat(80));
    System.out.println("Key Findings:");
    System.out.println("-".repeat(80));
    for (int i = 0; i < result.getKeyFindings().size(); i++) {
      System.out.printf("%d. %s%n", i + 1, result.getKeyFindings().get(i));
    }

    System.out.println("\n" + "-".repeat(80));
    System.out.println("Sources:");
    System.out.println("-".repeat(80));
    for (int i = 0; i < result.getSources().size(); i++) {
      System.out.printf("%d. %s%n", i + 1, result.getSources().get(i));
    }

    System.out.println("\n" + "-".repeat(80));
    System.out.printf("Processing Time: %d ms%n", result.getProcessingTimeMs());
    System.out.printf("Timestamp: %s%n", result.getTimestamp());
    System.out.println("=".repeat(80) + "\n");
  }
}
