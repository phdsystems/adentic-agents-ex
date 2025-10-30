package com.example.codereview.model;

import java.time.Instant;
import java.util.List;
import lombok.Builder;
import lombok.Data;

/** Results of a code review. */
@Data
@Builder
public class CodeReviewResult {
  /** Review findings. */
  @Data
  @Builder
  public static class Finding {
    public enum Severity {
      CRITICAL,
      WARNING,
      INFO
    }

    private Severity severity;
    private String file;
    private int line;
    private String message;
    private String suggestion;
  }

  private String projectName;
  private List<Finding> findings;
  private int filesReviewed;
  private double qualityScore;
  private Instant timestamp;
}
