package com.example.research.config;

import dev.adeengineer.adentic.tool.websearch.WebSearchTool;
import dev.adeengineer.adentic.tool.websearch.config.WebSearchConfig;
import dev.adeengineer.adentic.tool.websearch.model.SearchProvider;
import lombok.extern.slf4j.Slf4j;

/** Configuration for the AI Research Assistant. */
@Slf4j
public class ResearchConfig {

  private final WebSearchTool webSearchTool;

  public ResearchConfig() {
    // Configure web search
    WebSearchConfig searchConfig =
        WebSearchConfig.builder()
            .defaultProvider(SearchProvider.DUCKDUCKGO)
            .maxResults(10)
            .httpTimeoutMs(30000)
            .build();

    this.webSearchTool = new WebSearchTool(searchConfig);
    log.info("Research configuration initialized");
  }

  public WebSearchTool getWebSearchTool() {
    return webSearchTool;
  }
}
