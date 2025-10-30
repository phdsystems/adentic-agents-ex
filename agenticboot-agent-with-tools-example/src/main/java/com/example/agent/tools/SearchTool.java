package com.example.agent.tools;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * Search tool for simulated web search.
 *
 * <p>This is a simulated tool for demonstration. In production, this would call a real search API
 * (Google, Bing, etc.).
 *
 * <p>Example usage:
 *
 * <pre>{@code
 * Tool search = new SearchTool();
 * ToolResult result = search.execute(Map.of("query", "Java programming"));
 * System.out.println(result.output()); // "Found 5 results for 'Java programming'"
 * }</pre>
 */
@Slf4j
public class SearchTool implements Tool {

  private static final String TOOL_NAME = "search";
  private static final String TOOL_DESCRIPTION =
      "Searches the web for information (simulated)";

  // Simulated search results
  private static final Map<String, String> SEARCH_DATABASE =
      Map.of(
          "java",
          "Java is a high-level, class-based, object-oriented programming language.",
          "python",
          "Python is a high-level, interpreted programming language with dynamic typing.",
          "agenticboot",
          "AgenticBoot is a lightweight framework for building AI agents with ultra-fast startup.",
          "weather",
          "Weather refers to the state of the atmosphere at a specific time and place.",
          "calculator",
          "A calculator is a device or software for performing mathematical calculations.");

  @Override
  public String getName() {
    return TOOL_NAME;
  }

  @Override
  public String getDescription() {
    return TOOL_DESCRIPTION;
  }

  @Override
  public List<ToolParameter> getParameters() {
    return List.of(
        ToolParameter.required("query", "string", "Search query"),
        ToolParameter.optional("max_results", "number", "Maximum number of results (default: 5)"));
  }

  @Override
  public ToolResult execute(final Map<String, Object> parameters) {
    final long startTime = System.currentTimeMillis();

    try {
      if (!parameters.containsKey("query")) {
        return ToolResult.failure(TOOL_NAME, parameters, "Missing required parameter: query");
      }

      final String query = parameters.get("query").toString().toLowerCase();
      final int maxResults =
          parameters.containsKey("max_results")
              ? Integer.parseInt(parameters.get("max_results").toString())
              : 5;

      // Simulate search delay (50-150ms)
      Thread.sleep(50 + (int) (Math.random() * 100));

      // Find matching results
      String searchResult = null;
      for (final Map.Entry<String, String> entry : SEARCH_DATABASE.entrySet()) {
        if (query.contains(entry.getKey())) {
          searchResult = entry.getValue();
          break;
        }
      }

      final String output;
      final Map<String, Object> metadata = new HashMap<>();
      metadata.put("query", parameters.get("query"));
      metadata.put("simulated", true);
      metadata.put("maxResults", maxResults);

      if (searchResult != null) {
        output =
            String.format(
                "Found %d results for '%s':\n\n1. %s",
                maxResults, parameters.get("query"), searchResult);
        metadata.put("resultsFound", maxResults);
      } else {
        output =
            String.format(
                "Found %d results for '%s':\n\n1. General information about '%s' (simulated result)",
                maxResults, parameters.get("query"), parameters.get("query"));
        metadata.put("resultsFound", maxResults);
      }

      final long durationMs = System.currentTimeMillis() - startTime;
      log.info("Search: {} = {} chars", query, output.length());

      return ToolResult.success(TOOL_NAME, output, parameters, metadata, durationMs);

    } catch (final InterruptedException e) {
      Thread.currentThread().interrupt();
      log.error("Search: Interrupted", e);
      return ToolResult.failureWithException(TOOL_NAME, parameters, e);
    } catch (final Exception e) {
      log.error("Search: Execution failed", e);
      return ToolResult.failureWithException(TOOL_NAME, parameters, e);
    }
  }
}
