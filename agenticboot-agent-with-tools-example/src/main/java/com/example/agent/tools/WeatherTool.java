package com.example.agent.tools;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * Weather tool for simulated weather information.
 *
 * <p>This is a simulated tool for demonstration. In production, this would call a real weather
 * API.
 *
 * <p>Example usage:
 *
 * <pre>{@code
 * Tool weather = new WeatherTool();
 * ToolResult result = weather.execute(Map.of("city", "San Francisco"));
 * System.out.println(result.output()); // "Sunny, 72°F (22°C)"
 * }</pre>
 */
@Slf4j
public class WeatherTool implements Tool {

  private static final String TOOL_NAME = "weather";
  private static final String TOOL_DESCRIPTION =
      "Gets current weather information for a city (simulated)";

  // Simulated weather data
  private static final Map<String, WeatherData> WEATHER_DATABASE =
      Map.of(
          "san francisco",
          new WeatherData("Sunny", 72, 22, 60),
          "new york",
          new WeatherData("Cloudy", 65, 18, 70),
          "london",
          new WeatherData("Rainy", 55, 13, 85),
          "tokyo",
          new WeatherData("Clear", 68, 20, 55),
          "sydney",
          new WeatherData("Partly Cloudy", 75, 24, 50));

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
    return List.of(ToolParameter.required("city", "string", "City name to get weather for"));
  }

  @Override
  public ToolResult execute(final Map<String, Object> parameters) {
    final long startTime = System.currentTimeMillis();

    try {
      if (!parameters.containsKey("city")) {
        return ToolResult.failure(TOOL_NAME, parameters, "Missing required parameter: city");
      }

      final String city = parameters.get("city").toString().toLowerCase();
      final WeatherData weather = WEATHER_DATABASE.get(city);

      if (weather == null) {
        // Return generic weather for unknown cities
        final WeatherData defaultWeather = new WeatherData("Partly Cloudy", 70, 21, 60);
        final String output =
            String.format(
                "%s, %d°F (%d°C), Humidity: %d%%",
                defaultWeather.condition,
                defaultWeather.tempF,
                defaultWeather.tempC,
                defaultWeather.humidity);
        final long durationMs = System.currentTimeMillis() - startTime;
        log.info("Weather: {} (default) = {}", city, output);

        final Map<String, Object> metadata = new HashMap<>();
        metadata.put("city", parameters.get("city"));
        metadata.put("simulated", true);

        return ToolResult.success(TOOL_NAME, output, parameters, metadata, durationMs);
      }

      final String output =
          String.format(
              "%s, %d°F (%d°C), Humidity: %d%%",
              weather.condition, weather.tempF, weather.tempC, weather.humidity);
      final long durationMs = System.currentTimeMillis() - startTime;
      log.info("Weather: {} = {}", city, output);

      final Map<String, Object> metadata = new HashMap<>();
      metadata.put("city", parameters.get("city"));
      metadata.put("simulated", true);

      return ToolResult.success(TOOL_NAME, output, parameters, metadata, durationMs);

    } catch (final Exception e) {
      log.error("Weather: Execution failed", e);
      return ToolResult.failureWithException(TOOL_NAME, parameters, e);
    }
  }

  private record WeatherData(String condition, int tempF, int tempC, int humidity) {}
}
