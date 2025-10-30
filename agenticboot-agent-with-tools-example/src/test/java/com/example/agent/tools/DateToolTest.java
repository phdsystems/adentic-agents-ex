package com.example.agent.tools;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Unit tests for DateTool. */
class DateToolTest {

  private DateTool tool;

  @BeforeEach
  void setUp() {
    tool = new DateTool();
  }

  @Test
  void testGetName() {
    assertEquals("date", tool.getName());
  }

  @Test
  void testGetDescription() {
    assertNotNull(tool.getDescription());
    assertTrue(tool.getDescription().toLowerCase().contains("date"));
  }

  @Test
  void testGetParameters() {
    final var params = tool.getParameters();
    assertNotNull(params);
    assertTrue(params.size() > 0);
  }

  @Test
  void testCurrentDate() {
    final ToolResult result = tool.execute(Map.of("operation", "current_date"));

    assertTrue(result.success());
    assertNotNull(result.output());
    // Should match ISO date format
    assertTrue(result.output().matches("\\d{4}-\\d{2}-\\d{2}"));
  }

  @Test
  void testCurrentTime() {
    final ToolResult result = tool.execute(Map.of("operation", "current_time"));

    assertTrue(result.success());
    assertNotNull(result.output());
    // Should contain timestamp
    assertTrue(result.output().contains("T"));
  }

  @Test
  void testFormatDate() {
    final ToolResult result =
        tool.execute(
            Map.of(
                "operation", "format_date",
                "date", "2025-10-24",
                "format", "MM/dd/yyyy"));

    assertTrue(result.success());
    assertEquals("10/24/2025", result.output());
  }

  @Test
  void testFormatDateDefaultFormat() {
    final ToolResult result =
        tool.execute(
            Map.of(
                "operation", "format_date",
                "date", "2025-10-24"));

    assertTrue(result.success());
    assertEquals("2025-10-24", result.output());
  }

  @Test
  void testAddDays() {
    final ToolResult result =
        tool.execute(
            Map.of(
                "operation", "add_days",
                "date", "2025-10-24",
                "days", 7));

    assertTrue(result.success());
    assertEquals("2025-10-31", result.output());
  }

  @Test
  void testSubtractDays() {
    final ToolResult result =
        tool.execute(
            Map.of(
                "operation", "add_days",
                "date", "2025-10-24",
                "days", -7));

    assertTrue(result.success());
    assertEquals("2025-10-17", result.output());
  }

  @Test
  void testDaysBetween() {
    final ToolResult result =
        tool.execute(
            Map.of(
                "operation", "days_between",
                "date1", "2025-10-24",
                "date2", "2025-10-31"));

    assertTrue(result.success());
    assertEquals("7", result.output());
  }

  @Test
  void testDaysBetweenNegative() {
    final ToolResult result =
        tool.execute(
            Map.of(
                "operation", "days_between",
                "date1", "2025-10-31",
                "date2", "2025-10-24"));

    assertTrue(result.success());
    assertEquals("-7", result.output());
  }

  @Test
  void testMissingOperation() {
    final ToolResult result = tool.execute(Map.of("date", "2025-10-24"));

    assertFalse(result.success());
    assertTrue(result.errorMessage().contains("operation"));
  }

  @Test
  void testUnknownOperation() {
    final ToolResult result = tool.execute(Map.of("operation", "unknown_op"));

    assertFalse(result.success());
    assertTrue(result.errorMessage().toLowerCase().contains("unknown"));
  }

  @Test
  void testFormatDateMissingDate() {
    final ToolResult result = tool.execute(Map.of("operation", "format_date"));

    assertFalse(result.success());
  }

  @Test
  void testAddDaysMissingDays() {
    final ToolResult result =
        tool.execute(Map.of("operation", "add_days", "date", "2025-10-24"));

    assertFalse(result.success());
  }

  @Test
  void testDaysBetweenMissingDate2() {
    final ToolResult result =
        tool.execute(Map.of("operation", "days_between", "date1", "2025-10-24"));

    assertFalse(result.success());
  }
}
