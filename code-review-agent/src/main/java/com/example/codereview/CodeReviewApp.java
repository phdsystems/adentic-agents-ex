package com.example.codereview;

import com.example.codereview.agent.CodeReviewAgent;
import com.example.codereview.model.CodeReviewResult;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;

/**
 * Main application demonstrating the Code Review Agent.
 *
 * <p>This example shows how to use the Adentic Framework to build an automated code review agent
 * that analyzes Java code for common issues and best practices.
 */
@Slf4j
public class CodeReviewApp {

  public static void main(String[] args) {
    log.info("Starting Code Review Agent...");

    // Create agent
    CodeReviewAgent agent = new CodeReviewAgent();

    // Project to review (use current project as example)
    Path projectPath = Paths.get(".");

    // Perform review
    CodeReviewResult result = agent.review(projectPath).block(Duration.ofSeconds(30));

    // Display results
    if (result != null) {
      displayResults(result);
    } else {
      log.error("Code review failed to produce results");
    }

    log.info("Code Review Agent completed");
  }

  private static void displayResults(CodeReviewResult result) {
    System.out.println("\n" + "=".repeat(80));
    System.out.println("CODE REVIEW RESULTS: " + result.getProjectName());
    System.out.println("=".repeat(80));
    System.out.printf("Files Reviewed:  %d%n", result.getFilesReviewed());
    System.out.printf("Findings:        %d%n", result.getFindings().size());
    System.out.printf("Quality Score:   %.1f%%%n", result.getQualityScore());
    System.out.printf("Timestamp:       %s%n", result.getTimestamp());

    if (!result.getFindings().isEmpty()) {
      System.out.println("\n" + "-".repeat(80));
      System.out.println("FINDINGS:");
      System.out.println("-".repeat(80));

      int displayed = 0;
      for (CodeReviewResult.Finding finding : result.getFindings()) {
        if (displayed >= 10) {
          System.out.printf("... and %d more findings%n", result.getFindings().size() - 10);
          break;
        }

        System.out.printf(
            "[%s] %s:%d - %s%n",
            finding.getSeverity(), finding.getFile(), finding.getLine(), finding.getMessage());
        System.out.printf("    Suggestion: %s%n", finding.getSuggestion());
        System.out.println();
        displayed++;
      }
    }

    System.out.println("=".repeat(80) + "\n");
  }
}
