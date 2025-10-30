package com.example.agent.tools;

import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * Calculator tool for basic arithmetic operations.
 *
 * <p>Supports: add, subtract, multiply, divide, power, sqrt
 *
 * <p>Example usage:
 *
 * <pre>{@code
 * Tool calculator = new CalculatorTool();
 * ToolResult result = calculator.execute(Map.of(
 *     "operation", "add",
 *     "a", 5.0,
 *     "b", 3.0
 * ));
 * System.out.println(result.output()); // "8.0"
 * }</pre>
 */
@Slf4j
public class CalculatorTool implements Tool {

  private static final String TOOL_NAME = "calculator";
  private static final String TOOL_DESCRIPTION =
      "Performs basic arithmetic operations: add, subtract, multiply, divide, power, sqrt";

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
        ToolParameter.required("operation", "string", "Operation: add, subtract, multiply, divide, power, sqrt"),
        ToolParameter.required("a", "number", "First operand"),
        ToolParameter.optional("b", "number", "Second operand (not needed for sqrt)"));
  }

  @Override
  public ToolResult execute(final Map<String, Object> parameters) {
    final long startTime = System.currentTimeMillis();

    try {
      // Validate required parameters
      if (!parameters.containsKey("operation")) {
        return ToolResult.failure(TOOL_NAME, parameters, "Missing required parameter: operation");
      }
      if (!parameters.containsKey("a")) {
        return ToolResult.failure(TOOL_NAME, parameters, "Missing required parameter: a");
      }

      final String operation = parameters.get("operation").toString().toLowerCase();
      final double a = parseNumber(parameters.get("a"));

      // Handle sqrt (single operand)
      if ("sqrt".equals(operation)) {
        if (a < 0) {
          return ToolResult.failure(
              TOOL_NAME, parameters, "Cannot compute square root of negative number");
        }
        final double result = Math.sqrt(a);
        final long durationMs = System.currentTimeMillis() - startTime;
        log.info("Calculator: sqrt({}) = {}", a, result);
        return ToolResult.success(TOOL_NAME, String.valueOf(result), parameters, durationMs);
      }

      // All other operations require two operands
      if (!parameters.containsKey("b")) {
        return ToolResult.failure(
            TOOL_NAME, parameters, "Missing required parameter: b for operation " + operation);
      }

      final double b = parseNumber(parameters.get("b"));

      // Check for division by zero
      if ("divide".equals(operation) && b == 0) {
        return ToolResult.failure(TOOL_NAME, parameters, "Division by zero");
      }

      final double result =
          switch (operation) {
            case "add" -> a + b;
            case "subtract" -> a - b;
            case "multiply" -> a * b;
            case "divide" -> a / b;
            case "power" -> Math.pow(a, b);
            default -> throw new IllegalArgumentException("Unknown operation: " + operation);
          };

      final long durationMs = System.currentTimeMillis() - startTime;
      log.info("Calculator: {} {} {} = {}", a, operation, b, result);

      return ToolResult.success(TOOL_NAME, String.valueOf(result), parameters, durationMs);

    } catch (final NumberFormatException e) {
      log.error("Calculator: Invalid number format", e);
      return ToolResult.failureWithException(TOOL_NAME, parameters, e);
    } catch (final IllegalArgumentException e) {
      log.error("Calculator: Invalid operation", e);
      return ToolResult.failure(TOOL_NAME, parameters, e.getMessage());
    } catch (final Exception e) {
      log.error("Calculator: Execution failed", e);
      return ToolResult.failureWithException(TOOL_NAME, parameters, e);
    }
  }

  private double parseNumber(final Object value) {
    if (value instanceof Number number) {
      return number.doubleValue();
    }
    return Double.parseDouble(value.toString());
  }
}
