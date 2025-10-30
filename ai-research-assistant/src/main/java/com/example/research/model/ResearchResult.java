package com.example.research.model;

import java.time.Instant;
import java.util.List;
import lombok.Builder;
import lombok.Data;

/** Contains the results of a research query. */
@Data
@Builder
public class ResearchResult {
  private String summary;
  private List<String> keyFindings;
  private List<String> sources;
  private Instant timestamp;
  private long processingTimeMs;
}
