package com.example.codereview.agent;

import com.example.codereview.analyzer.CodeAnalyzer;
import com.example.codereview.model.CodeReviewResult;
import com.example.codereview.model.CodeReviewResult.Finding;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/** Agent that performs automated code reviews. */
@Slf4j
public class CodeReviewAgent {

  private final CodeAnalyzer analyzer;

  public CodeReviewAgent() {
    this.analyzer = new CodeAnalyzer();
    log.info("CodeReviewAgent initialized");
  }

  /**
   * Reviews code in the specified directory.
   *
   * @param projectPath path to the project directory
   * @return a Mono containing the review results
   */
  public Mono<CodeReviewResult> review(Path projectPath) {
    log.info("Starting code review of: {}", projectPath);

    return Mono.fromCallable(
            () -> {
              List<Path> javaFiles = analyzer.findJavaFiles(projectPath);
              List<Finding> allFindings = new ArrayList<>();

              for (Path file : javaFiles) {
                try {
                  List<Finding> findings = analyzer.analyzeFile(file);
                  allFindings.addAll(findings);
                } catch (IOException e) {
                  log.warn("Failed to analyze file: {}", file, e);
                }
              }

              double qualityScore = calculateQualityScore(allFindings, javaFiles.size());

              return CodeReviewResult.builder()
                  .projectName(projectPath.getFileName().toString())
                  .findings(allFindings)
                  .filesReviewed(javaFiles.size())
                  .qualityScore(qualityScore)
                  .timestamp(Instant.now())
                  .build();
            })
        .doOnSuccess(
            result ->
                log.info(
                    "Review complete: {} files, {} findings, quality score: {:.1f}%",
                    result.getFilesReviewed(),
                    result.getFindings().size(),
                    result.getQualityScore()))
        .doOnError(error -> log.error("Review failed: {}", error.getMessage(), error));
  }

  private double calculateQualityScore(List<Finding> findings, int fileCount) {
    if (fileCount == 0) {
      return 100.0;
    }

    long criticalCount =
        findings.stream().filter(f -> f.getSeverity() == Finding.Severity.CRITICAL).count();
    long warningCount =
        findings.stream().filter(f -> f.getSeverity() == Finding.Severity.WARNING).count();

    // Simple scoring: deduct points for issues
    double score = 100.0;
    score -= criticalCount * 10.0;
    score -= warningCount * 2.0;

    return Math.max(0.0, Math.min(100.0, score));
  }
}
