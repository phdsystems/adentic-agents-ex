package com.example.agent.tools;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * Date and time tool for date operations.
 *
 * <p>Supports: current_date, current_time, format_date, add_days, days_between
 *
 * <p>Example usage:
 *
 * <pre>{@code
 * Tool dateTool = new DateTool();
 * ToolResult result = dateTool.execute(Map.of("operation", "current_date"));
 * System.out.println(result.output()); // "2025-10-24"
 * }</pre>
 */
@Slf4j
public class DateTool implements Tool {

  private static final String TOOL_NAME = "date";
  private static final String TOOL_DESCRIPTION =
      "Performs date and time operations: current_date, current_time, format_date, add_days, days_between";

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
        ToolParameter.required(
            "operation",
            "string",
            "Operation: current_date, current_time, format_date, add_days, days_between"),
        ToolParameter.optional("date", "string", "Date in ISO format (YYYY-MM-DD)"),
        ToolParameter.optional("days", "number", "Number of days to add/subtract"),
        ToolParameter.optional("date1", "string", "First date for days_between"),
        ToolParameter.optional("date2", "string", "Second date for days_between"),
        ToolParameter.optional("format", "string", "Date format pattern (default: yyyy-MM-dd)"));
  }

  @Override
  public ToolResult execute(final Map<String, Object> parameters) {
    final long startTime = System.currentTimeMillis();

    try {
      if (!parameters.containsKey("operation")) {
        return ToolResult.failure(TOOL_NAME, parameters, "Missing required parameter: operation");
      }

      final String operation = parameters.get("operation").toString().toLowerCase();

      final String result =
          switch (operation) {
            case "current_date" -> getCurrentDate();
            case "current_time" -> getCurrentTime();
            case "format_date" -> formatDate(parameters);
            case "add_days" -> addDays(parameters);
            case "days_between" -> daysBetween(parameters);
            default -> throw new IllegalArgumentException("Unknown operation: " + operation);
          };

      final long durationMs = System.currentTimeMillis() - startTime;
      log.info("Date: {} = {}", operation, result);

      return ToolResult.success(TOOL_NAME, result, parameters, durationMs);

    } catch (final IllegalArgumentException e) {
      log.error("Date: Invalid operation or parameters", e);
      return ToolResult.failure(TOOL_NAME, parameters, e.getMessage());

    } catch (final Exception e) {
      log.error("Date: Execution failed", e);
      return ToolResult.failureWithException(TOOL_NAME, parameters, e);
    }
  }

  private String getCurrentDate() {
    return LocalDate.now().toString();
  }

  private String getCurrentTime() {
    return Instant.now().toString();
  }

  private String formatDate(final Map<String, Object> parameters) {
    if (!parameters.containsKey("date")) {
      throw new IllegalArgumentException("Missing required parameter: date");
    }

    final LocalDate date = LocalDate.parse(parameters.get("date").toString());
    final String formatPattern =
        parameters.containsKey("format")
            ? parameters.get("format").toString()
            : "yyyy-MM-dd";

    final DateTimeFormatter formatter = DateTimeFormatter.ofPattern(formatPattern);
    return date.format(formatter);
  }

  private String addDays(final Map<String, Object> parameters) {
    if (!parameters.containsKey("date")) {
      throw new IllegalArgumentException("Missing required parameter: date");
    }
    if (!parameters.containsKey("days")) {
      throw new IllegalArgumentException("Missing required parameter: days");
    }

    final LocalDate date = LocalDate.parse(parameters.get("date").toString());
    final int days = Integer.parseInt(parameters.get("days").toString());

    return date.plusDays(days).toString();
  }

  private String daysBetween(final Map<String, Object> parameters) {
    if (!parameters.containsKey("date1")) {
      throw new IllegalArgumentException("Missing required parameter: date1");
    }
    if (!parameters.containsKey("date2")) {
      throw new IllegalArgumentException("Missing required parameter: date2");
    }

    final LocalDate date1 = LocalDate.parse(parameters.get("date1").toString());
    final LocalDate date2 = LocalDate.parse(parameters.get("date2").toString());

    final long days = ChronoUnit.DAYS.between(date1, date2);
    return String.valueOf(days);
  }
}
