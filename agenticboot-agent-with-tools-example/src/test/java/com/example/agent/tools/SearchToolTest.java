package com.example.agent.tools;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Unit tests for SearchTool. */
class SearchToolTest {

  private SearchTool tool;

  @BeforeEach
  void setUp() {
    tool = new SearchTool();
  }

  @Test
  void testGetName() {
    assertEquals("search", tool.getName());
  }

  @Test
  void testGetDescription() {
    assertNotNull(tool.getDescription());
    assertTrue(tool.getDescription().toLowerCase().contains("search"));
  }

  @Test
  void testGetParameters() {
    final var params = tool.getParameters();
    assertNotNull(params);
    assertEquals(2, params.size());
  }

  @Test
  void testSearchJava() {
    final ToolResult result = tool.execute(Map.of("query", "Java programming"));

    assertTrue(result.success());
    assertNotNull(result.output());
    assertTrue(result.output().toLowerCase().contains("java"));
  }

  @Test
  void testSearchPython() {
    final ToolResult result = tool.execute(Map.of("query", "Python tutorial"));

    assertTrue(result.success());
    assertNotNull(result.output());
    assertTrue(result.output().toLowerCase().contains("python"));
  }

  @Test
  void testSearchAgenticBoot() {
    final ToolResult result = tool.execute(Map.of("query", "AgenticBoot framework"));

    assertTrue(result.success());
    assertNotNull(result.output());
    assertTrue(result.output().toLowerCase().contains("agenticboot"));
  }

  @Test
  void testSearchWeather() {
    final ToolResult result = tool.execute(Map.of("query", "weather forecast"));

    assertTrue(result.success());
    assertNotNull(result.output());
    assertTrue(result.output().toLowerCase().contains("weather"));
  }

  @Test
  void testSearchCalculator() {
    final ToolResult result = tool.execute(Map.of("query", "calculator app"));

    assertTrue(result.success());
    assertNotNull(result.output());
    assertTrue(result.output().toLowerCase().contains("calculator"));
  }

  @Test
  void testSearchUnknownTerm() {
    final ToolResult result = tool.execute(Map.of("query", "completely unknown term xyz"));

    assertTrue(result.success());
    assertNotNull(result.output());
    // Should return generic result
    assertTrue(result.output().contains("results"));
  }

  @Test
  void testSearchWithMaxResults() {
    final ToolResult result =
        tool.execute(Map.of("query", "Java", "max_results", 10));

    assertTrue(result.success());
    assertTrue(result.metadata().containsKey("maxResults"));
    assertEquals(10, result.metadata().get("maxResults"));
  }

  @Test
  void testMissingQuery() {
    final ToolResult result = tool.execute(Map.of());

    assertFalse(result.success());
    assertTrue(result.errorMessage().contains("query"));
  }

  @Test
  void testMetadataIncludesQuery() {
    final ToolResult result = tool.execute(Map.of("query", "test query"));

    assertTrue(result.success());
    assertNotNull(result.metadata());
    assertTrue(result.metadata().containsKey("query"));
    assertTrue(result.metadata().containsKey("simulated"));
    assertTrue(result.metadata().containsKey("resultsFound"));
  }

  @Test
  void testDurationIsRecorded() {
    final ToolResult result = tool.execute(Map.of("query", "test"));

    assertTrue(result.success());
    assertTrue(result.durationMs() > 0);
  }
}
