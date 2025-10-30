package com.example.agent.tools;

import java.time.Instant;
import java.util.Map;

/**
 * Result of tool execution.
 *
 * <p>Contains the tool output, success status, error information, metadata, and timing.
 *
 * <p>Example:
 *
 * <pre>{@code
 * ToolResult result = ToolResult.success("calculator", "8", Map.of("operation", "add"), 5);
 * if (result.success()) {
 *     System.out.println(result.output());
 * } else {
 *     System.err.println(result.errorMessage());
 * }
 * }</pre>
 *
 * @param toolName Tool that was executed
 * @param output Tool output (result)
 * @param parameters Parameters that were passed
 * @param metadata Additional metadata
 * @param timestamp When the execution completed
 * @param durationMs Execution duration in milliseconds
 * @param success Whether execution succeeded
 * @param errorMessage Error message if failed
 * @param exception Exception if failed
 */
public record ToolResult(
    String toolName,
    String output,
    Map<String, Object> parameters,
    Map<String, Object> metadata,
    Instant timestamp,
    long durationMs,
    boolean success,
    String errorMessage,
    Throwable exception) {

  /**
   * Create a successful tool result.
   *
   * @param toolName Tool name
   * @param output Tool output
   * @param parameters Parameters used
   * @param durationMs Execution duration
   * @return Success result
   */
  public static ToolResult success(
      final String toolName,
      final String output,
      final Map<String, Object> parameters,
      final long durationMs) {
    return new ToolResult(
        toolName, output, parameters, Map.of(), Instant.now(), durationMs, true, null, null);
  }

  /**
   * Create a successful tool result with metadata.
   *
   * @param toolName Tool name
   * @param output Tool output
   * @param parameters Parameters used
   * @param metadata Additional metadata
   * @param durationMs Execution duration
   * @return Success result
   */
  public static ToolResult success(
      final String toolName,
      final String output,
      final Map<String, Object> parameters,
      final Map<String, Object> metadata,
      final long durationMs) {
    return new ToolResult(
        toolName, output, parameters, metadata, Instant.now(), durationMs, true, null, null);
  }

  /**
   * Create a failed tool result.
   *
   * @param toolName Tool name
   * @param parameters Parameters that were attempted
   * @param errorMessage Error message
   * @return Failure result
   */
  public static ToolResult failure(
      final String toolName, final Map<String, Object> parameters, final String errorMessage) {
    return new ToolResult(
        toolName, null, parameters, Map.of(), Instant.now(), 0, false, errorMessage, null);
  }

  /**
   * Create a failed tool result with exception.
   *
   * @param toolName Tool name
   * @param parameters Parameters that were attempted
   * @param exception Exception that occurred
   * @return Failure result
   */
  public static ToolResult failureWithException(
      final String toolName, final Map<String, Object> parameters, final Throwable exception) {
    return new ToolResult(
        toolName,
        null,
        parameters,
        Map.of(),
        Instant.now(),
        0,
        false,
        exception.getMessage(),
        exception);
  }
}
