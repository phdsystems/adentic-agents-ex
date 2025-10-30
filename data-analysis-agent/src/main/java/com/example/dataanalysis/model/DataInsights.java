package com.example.dataanalysis.model;

import java.time.Instant;
import java.util.Map;
import lombok.Builder;
import lombok.Data;

/** Insights generated from data analysis. */
@Data
@Builder
public class DataInsights {
  private String dataSource;
  private int recordsAnalyzed;
  private Map<String, Object> statistics;
  private String summary;
  private Instant timestamp;
}
