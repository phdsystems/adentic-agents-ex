package com.example.agent.tools;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Unit tests for WeatherTool. */
class WeatherToolTest {

  private WeatherTool tool;

  @BeforeEach
  void setUp() {
    tool = new WeatherTool();
  }

  @Test
  void testGetName() {
    assertEquals("weather", tool.getName());
  }

  @Test
  void testGetDescription() {
    assertNotNull(tool.getDescription());
    assertTrue(tool.getDescription().toLowerCase().contains("weather"));
  }

  @Test
  void testGetParameters() {
    final var params = tool.getParameters();
    assertNotNull(params);
    assertEquals(1, params.size());
  }

  @Test
  void testGetWeatherSanFrancisco() {
    final ToolResult result = tool.execute(Map.of("city", "San Francisco"));

    assertTrue(result.success());
    assertNotNull(result.output());
    assertTrue(result.output().contains("°F"));
    assertTrue(result.output().contains("°C"));
    assertTrue(result.output().contains("Humidity"));
  }

  @Test
  void testGetWeatherNewYork() {
    final ToolResult result = tool.execute(Map.of("city", "New York"));

    assertTrue(result.success());
    assertNotNull(result.output());
  }

  @Test
  void testGetWeatherLondon() {
    final ToolResult result = tool.execute(Map.of("city", "London"));

    assertTrue(result.success());
    assertNotNull(result.output());
  }

  @Test
  void testGetWeatherTokyo() {
    final ToolResult result = tool.execute(Map.of("city", "Tokyo"));

    assertTrue(result.success());
    assertNotNull(result.output());
  }

  @Test
  void testGetWeatherSydney() {
    final ToolResult result = tool.execute(Map.of("city", "Sydney"));

    assertTrue(result.success());
    assertNotNull(result.output());
  }

  @Test
  void testGetWeatherUnknownCity() {
    final ToolResult result = tool.execute(Map.of("city", "UnknownCity"));

    assertTrue(result.success());
    assertNotNull(result.output());
    // Should return default weather
    assertTrue(result.output().contains("°F"));
  }

  @Test
  void testMissingCity() {
    final ToolResult result = tool.execute(Map.of());

    assertFalse(result.success());
    assertTrue(result.errorMessage().contains("city"));
  }

  @Test
  void testMetadataIncludesCity() {
    final ToolResult result = tool.execute(Map.of("city", "San Francisco"));

    assertTrue(result.success());
    assertNotNull(result.metadata());
    assertTrue(result.metadata().containsKey("city"));
    assertTrue(result.metadata().containsKey("simulated"));
  }

  @Test
  void testCaseInsensitiveCity() {
    final ToolResult result1 = tool.execute(Map.of("city", "san francisco"));
    final ToolResult result2 = tool.execute(Map.of("city", "SAN FRANCISCO"));

    assertTrue(result1.success());
    assertTrue(result2.success());
  }
}
