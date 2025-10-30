package com.example.codereview.analyzer;

import com.example.codereview.model.CodeReviewResult.Finding;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;

/** Analyzes code for common issues and best practices. */
@Slf4j
public class CodeAnalyzer {

  public List<Finding> analyzeFile(Path file) throws IOException {
    List<Finding> findings = new ArrayList<>();
    List<String> lines = Files.readAllLines(file);

    for (int i = 0; i < lines.size(); i++) {
      String line = lines.get(i);
      int lineNumber = i + 1;

      // Simple pattern matching (demonstration only)
      if (line.contains("System.out.println")) {
        findings.add(
            Finding.builder()
                .severity(Finding.Severity.WARNING)
                .file(file.getFileName().toString())
                .line(lineNumber)
                .message("Avoid System.out.println in production code")
                .suggestion("Use proper logging framework (SLF4J, Log4j)")
                .build());
      }

      if (line.contains("TODO") || line.contains("FIXME")) {
        findings.add(
            Finding.builder()
                .severity(Finding.Severity.INFO)
                .file(file.getFileName().toString())
                .line(lineNumber)
                .message("TODO/FIXME comment found")
                .suggestion("Track this item in issue tracker")
                .build());
      }

      if (line.trim().length() > 120) {
        findings.add(
            Finding.builder()
                .severity(Finding.Severity.INFO)
                .file(file.getFileName().toString())
                .line(lineNumber)
                .message("Line exceeds 120 characters")
                .suggestion("Break long lines for better readability")
                .build());
      }
    }

    return findings;
  }

  public List<Path> findJavaFiles(Path directory) throws IOException {
    try (Stream<Path> paths = Files.walk(directory)) {
      return paths
          .filter(Files::isRegularFile)
          .filter(p -> p.toString().endsWith(".java"))
          .filter(p -> !p.toString().contains("target"))
          .toList();
    }
  }
}
