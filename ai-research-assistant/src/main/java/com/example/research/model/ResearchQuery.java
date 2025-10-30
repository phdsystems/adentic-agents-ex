package com.example.research.model;

import java.util.List;
import lombok.Builder;
import lombok.Data;

/** Represents a research query with optional filters and parameters. */
@Data
@Builder
public class ResearchQuery {
  private String topic;
  private int maxResults;
  @Builder.Default private boolean includeWebSearch = true;
  @Builder.Default private boolean useCaching = true;
  private List<String> filters;
}
