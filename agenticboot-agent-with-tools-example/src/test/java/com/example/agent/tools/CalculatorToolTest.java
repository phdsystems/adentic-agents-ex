package com.example.agent.tools;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Unit tests for CalculatorTool. */
class CalculatorToolTest {

  private CalculatorTool tool;

  @BeforeEach
  void setUp() {
    tool = new CalculatorTool();
  }

  @Test
  void testGetName() {
    assertEquals("calculator", tool.getName());
  }

  @Test
  void testGetDescription() {
    assertNotNull(tool.getDescription());
    assertTrue(tool.getDescription().toLowerCase().contains("arithmetic"));
  }

  @Test
  void testGetParameters() {
    final var params = tool.getParameters();
    assertNotNull(params);
    assertEquals(3, params.size());
  }

  @Test
  void testAddition() {
    final ToolResult result =
        tool.execute(Map.of("operation", "add", "a", 5.0, "b", 3.0));

    assertTrue(result.success());
    assertEquals("8.0", result.output());
  }

  @Test
  void testSubtraction() {
    final ToolResult result =
        tool.execute(Map.of("operation", "subtract", "a", 10.0, "b", 3.0));

    assertTrue(result.success());
    assertEquals("7.0", result.output());
  }

  @Test
  void testMultiplication() {
    final ToolResult result =
        tool.execute(Map.of("operation", "multiply", "a", 4.0, "b", 5.0));

    assertTrue(result.success());
    assertEquals("20.0", result.output());
  }

  @Test
  void testDivision() {
    final ToolResult result =
        tool.execute(Map.of("operation", "divide", "a", 10.0, "b", 2.0));

    assertTrue(result.success());
    assertEquals("5.0", result.output());
  }

  @Test
  void testDivisionByZero() {
    final ToolResult result =
        tool.execute(Map.of("operation", "divide", "a", 10.0, "b", 0.0));

    assertFalse(result.success());
    assertTrue(result.errorMessage().toLowerCase().contains("division by zero"));
  }

  @Test
  void testPower() {
    final ToolResult result =
        tool.execute(Map.of("operation", "power", "a", 2.0, "b", 3.0));

    assertTrue(result.success());
    assertEquals("8.0", result.output());
  }

  @Test
  void testSquareRoot() {
    final ToolResult result =
        tool.execute(Map.of("operation", "sqrt", "a", 16.0));

    assertTrue(result.success());
    assertEquals("4.0", result.output());
  }

  @Test
  void testSquareRootOfNegative() {
    final ToolResult result =
        tool.execute(Map.of("operation", "sqrt", "a", -4.0));

    assertFalse(result.success());
    assertTrue(result.errorMessage().toLowerCase().contains("negative"));
  }

  @Test
  void testMissingOperation() {
    final ToolResult result = tool.execute(Map.of("a", 5.0, "b", 3.0));

    assertFalse(result.success());
    assertTrue(result.errorMessage().contains("operation"));
  }

  @Test
  void testMissingOperandA() {
    final ToolResult result = tool.execute(Map.of("operation", "add", "b", 3.0));

    assertFalse(result.success());
    assertTrue(result.errorMessage().contains("a"));
  }

  @Test
  void testMissingOperandBForBinaryOp() {
    final ToolResult result = tool.execute(Map.of("operation", "add", "a", 5.0));

    assertFalse(result.success());
    assertTrue(result.errorMessage().contains("b"));
  }

  @Test
  void testUnknownOperation() {
    final ToolResult result =
        tool.execute(Map.of("operation", "modulo", "a", 10.0, "b", 3.0));

    assertFalse(result.success());
    assertTrue(result.errorMessage().toLowerCase().contains("unknown"));
  }

  @Test
  void testIntegerInputs() {
    final ToolResult result = tool.execute(Map.of("operation", "add", "a", 5, "b", 3));

    assertTrue(result.success());
    assertEquals("8.0", result.output());
  }

  @Test
  void testDecimalInputs() {
    final ToolResult result =
        tool.execute(Map.of("operation", "add", "a", 5.5, "b", 3.2));

    assertTrue(result.success());
    assertTrue(result.output().startsWith("8.7"));
  }
}
