package com.example.agent.tools;

import java.util.List;
import java.util.Map;

/**
 * Tool interface for agent tool-calling.
 *
 * <p>Tools are functions that agents can call to perform specific operations like calculations,
 * web searches, API calls, etc.
 *
 * <p>Each tool has:
 *
 * <ul>
 *   <li>Name - Unique identifier for the tool
 *   <li>Description - What the tool does (for agent selection)
 *   <li>Parameters - List of parameter specifications
 *   <li>Execute method - Performs the tool's operation
 * </ul>
 *
 * <p>Example usage:
 *
 * <pre>{@code
 * Tool calculator = new CalculatorTool();
 * Map<String, Object> params = Map.of(
 *     "operation", "add",
 *     "a", 5,
 *     "b", 3
 * );
 * ToolResult result = calculator.execute(params);
 * System.out.println(result.output()); // "8"
 * }</pre>
 */
public interface Tool {

  /**
   * Get the tool name.
   *
   * <p>This is a unique identifier used by the agent to select the tool.
   *
   * @return Tool name (e.g., "calculator", "search", "weather")
   */
  String getName();

  /**
   * Get the tool description.
   *
   * <p>This describes what the tool does and when to use it. The agent uses this to decide which
   * tool to call.
   *
   * @return Human-readable description
   */
  String getDescription();

  /**
   * Get the tool parameters.
   *
   * <p>Each parameter specifies its name, type, description, and whether it's required.
   *
   * @return List of parameter specifications
   */
  List<ToolParameter> getParameters();

  /**
   * Execute the tool with the given parameters.
   *
   * <p>This method performs the actual tool operation and returns the result.
   *
   * @param parameters Tool input parameters
   * @return Tool execution result
   */
  ToolResult execute(Map<String, Object> parameters);

  /**
   * Get tool information for agent discovery.
   *
   * <p>Returns a complete description of the tool including its name, description, and parameters.
   *
   * @return Tool information
   */
  default ToolInfo getToolInfo() {
    return new ToolInfo(getName(), getDescription(), getParameters());
  }
}
