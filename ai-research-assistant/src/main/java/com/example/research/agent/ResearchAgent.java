package com.example.research.agent;

import com.example.research.config.ResearchConfig;
import com.example.research.model.ResearchQuery;
import com.example.research.model.ResearchResult;
import dev.adeengineer.adentic.tool.websearch.model.SearchRequest;
import dev.adeengineer.adentic.tool.websearch.model.SearchResult;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/** Agent that performs intelligent research by combining web search with analysis. */
@Slf4j
public class ResearchAgent {

  private final ResearchConfig config;

  public ResearchAgent(ResearchConfig config) {
    this.config = config;
    log.info("ResearchAgent initialized");
  }

  /**
   * Performs research on the given query.
   *
   * @param query the research query
   * @return a Mono containing the research result
   */
  public Mono<ResearchResult> research(ResearchQuery query) {
    log.info("Starting research on topic: {}", query.getTopic());
    long startTime = System.currentTimeMillis();

    if (!query.isIncludeWebSearch()) {
      return Mono.just(createEmptyResult(query.getTopic(), startTime));
    }

    // Build search request
    SearchRequest searchRequest =
        SearchRequest.builder()
            .query(query.getTopic())
            .maxResults(query.getMaxResults())
            .safeSearch(SearchRequest.SafeSearch.MODERATE)
            .build();

    // Perform web search
    return config
        .getWebSearchTool()
        .search(searchRequest)
        .map(searchResult -> processSearchResults(query.getTopic(), searchResult, startTime))
        .doOnSuccess(result -> log.info("Research completed in {}ms", result.getProcessingTimeMs()))
        .doOnError(error -> log.error("Research failed: {}", error.getMessage(), error))
        .onErrorReturn(createErrorResult(query.getTopic(), startTime));
  }

  private ResearchResult processSearchResults(
      String topic, SearchResult searchResult, long startTime) {
    // Extract key information from search results
    List<String> sources = new ArrayList<>();
    List<String> keyFindings = new ArrayList<>();

    if (searchResult.getItems() != null) {
      sources =
          searchResult.getItems().stream()
              .map(item -> item.getTitle() + " - " + item.getUrl())
              .collect(Collectors.toList());

      keyFindings =
          searchResult.getItems().stream()
              .map(item -> item.getSnippet())
              .filter(snippet -> snippet != null && !snippet.isEmpty())
              .limit(5)
              .collect(Collectors.toList());
    }

    // Generate summary
    String summary =
        generateSummary(topic, keyFindings, searchResult.getMetadata().getTotalResults());

    return ResearchResult.builder()
        .summary(summary)
        .keyFindings(keyFindings)
        .sources(sources)
        .timestamp(Instant.now())
        .processingTimeMs(System.currentTimeMillis() - startTime)
        .build();
  }

  private String generateSummary(String topic, List<String> findings, Long totalResults) {
    if (findings.isEmpty()) {
      return String.format("No significant findings for topic: %s", topic);
    }

    String totalStr = (totalResults != null) ? String.valueOf(totalResults) : "multiple";
    return String.format(
        "Research on '%s': Found %s results. "
            + "Analysis shows %d key findings from top sources. "
            + "Results include information from authoritative sources covering various aspects of the topic.",
        topic, totalStr, findings.size());
  }

  private ResearchResult createEmptyResult(String topic, long startTime) {
    return ResearchResult.builder()
        .summary("Web search disabled for topic: " + topic)
        .keyFindings(new ArrayList<>())
        .sources(new ArrayList<>())
        .timestamp(Instant.now())
        .processingTimeMs(System.currentTimeMillis() - startTime)
        .build();
  }

  private ResearchResult createErrorResult(String topic, long startTime) {
    return ResearchResult.builder()
        .summary("Error occurred during research on topic: " + topic)
        .keyFindings(new ArrayList<>())
        .sources(new ArrayList<>())
        .timestamp(Instant.now())
        .processingTimeMs(System.currentTimeMillis() - startTime)
        .build();
  }
}
