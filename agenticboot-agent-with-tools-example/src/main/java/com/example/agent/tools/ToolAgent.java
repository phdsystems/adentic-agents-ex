package com.example.agent.tools;

import adeengineer.dev.agent.Agent;
import adeengineer.dev.agent.AgentInfo;
import adeengineer.dev.agent.TaskRequest;
import adeengineer.dev.agent.TaskResult;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;

/**
 * Agent with tool-calling capabilities.
 *
 * <p>This agent can analyze tasks, select appropriate tools, extract parameters, and execute tools
 * to complete tasks.
 *
 * <p>Available tools:
 *
 * <ul>
 *   <li>calculator - Arithmetic operations
 *   <li>date - Date and time operations
 *   <li>weather - Weather information (simulated)
 *   <li>search - Web search (simulated)
 * </ul>
 *
 * <p>Example usage:
 *
 * <pre>{@code
 * Agent agent = new ToolAgent();
 * TaskRequest request = TaskRequest.of("ToolAgent", "What is 5 + 3?");
 * TaskResult result = agent.executeTask(request);
 * System.out.println(result.output()); // "I calculated 5 + 3 = 8"
 * }</pre>
 */
@Slf4j
public class ToolAgent implements Agent {

  private static final String AGENT_NAME = "ToolAgent";
  private static final String AGENT_DESCRIPTION =
      "An agent that can use tools (calculator, date, weather, search) to complete tasks";

  private final Map<String, Tool> tools;
  private final AtomicInteger taskCounter = new AtomicInteger(0);
  private final AtomicInteger toolCallCounter = new AtomicInteger(0);

  public ToolAgent() {
    this.tools = new HashMap<>();
    registerTool(new CalculatorTool());
    registerTool(new DateTool());
    registerTool(new WeatherTool());
    registerTool(new SearchTool());
  }

  private void registerTool(final Tool tool) {
    tools.put(tool.getName(), tool);
    log.info("Registered tool: {} - {}", tool.getName(), tool.getDescription());
  }

  @Override
  public String getName() {
    return AGENT_NAME;
  }

  @Override
  public String getDescription() {
    return AGENT_DESCRIPTION;
  }

  @Override
  public List<String> getCapabilities() {
    return List.of(
        "tool-calling",
        "arithmetic-operations",
        "date-time-operations",
        "weather-information",
        "web-search");
  }

  @Override
  public AgentInfo getAgentInfo() {
    return AgentInfo.of(getName(), getDescription(), getCapabilities());
  }

  @Override
  public TaskResult executeTask(final TaskRequest request) {
    final long startTime = System.currentTimeMillis();
    log.info("Executing task: {}", request.task());

    try {
      // Analyze task and select appropriate tool
      final ToolSelection selection = selectTool(request.task(), request.context());

      if (selection == null) {
        // No tool needed - direct response
        final String output = generateDirectResponse(request.task());
        final long durationMs = System.currentTimeMillis() - startTime;

        final Map<String, Object> metadata = new HashMap<>();
        metadata.put("model", "tool-agent-1.0");
        metadata.put("toolUsed", "none");
        metadata.put("taskNumber", taskCounter.incrementAndGet());

        log.info("Task completed without tools in {}ms", durationMs);
        return TaskResult.success(AGENT_NAME, request.task(), output, metadata, durationMs);
      }

      // Execute the selected tool
      final Tool tool = tools.get(selection.toolName);
      log.info(
          "Executing tool: {} with parameters: {}", selection.toolName, selection.parameters);

      final ToolResult toolResult = tool.execute(selection.parameters);
      toolCallCounter.incrementAndGet();

      if (!toolResult.success()) {
        log.error("Tool execution failed: {}", toolResult.errorMessage());
        return TaskResult.failure(
            AGENT_NAME,
            request.task(),
            "Tool execution failed: " + toolResult.errorMessage());
      }

      // Format response using tool output
      final String output = formatResponse(request.task(), selection.toolName, toolResult);
      final long durationMs = System.currentTimeMillis() - startTime;

      final Map<String, Object> metadata = new HashMap<>();
      metadata.put("model", "tool-agent-1.0");
      metadata.put("toolUsed", selection.toolName);
      metadata.put("toolOutput", toolResult.output());
      metadata.put("toolDurationMs", toolResult.durationMs());
      metadata.put("taskNumber", taskCounter.incrementAndGet());
      metadata.put("totalToolCalls", toolCallCounter.get());

      log.info("Task completed with tool '{}' in {}ms", selection.toolName, durationMs);
      return TaskResult.success(AGENT_NAME, request.task(), output, metadata, durationMs);

    } catch (final Exception e) {
      log.error("Task execution failed", e);
      return TaskResult.failureWithException(AGENT_NAME, request.task(), e);
    }
  }

  /**
   * Select the appropriate tool for the task.
   *
   * @param task Task description
   * @param context Task context
   * @return Tool selection with parameters, or null if no tool needed
   */
  private ToolSelection selectTool(final String task, final Map<String, Object> context) {
    final String lowerTask = task.toLowerCase();

    // Calculator patterns
    if (containsCalculation(lowerTask)) {
      return selectCalculator(task);
    }

    // Date patterns
    if (containsDateOperation(lowerTask)) {
      return selectDate(task);
    }

    // Weather patterns
    if (containsWeatherQuery(lowerTask)) {
      return selectWeather(task);
    }

    // Search patterns
    if (containsSearchQuery(lowerTask)) {
      return selectSearch(task);
    }

    return null; // No tool needed
  }

  private boolean containsCalculation(final String task) {
    return task.matches(".*\\d+\\s*[+\\-*/]\\s*\\d+.*")
        || task.contains("calculate")
        || task.contains("compute")
        || task.contains("add")
        || task.contains("subtract")
        || task.contains("multiply")
        || task.contains("divide")
        || task.contains("power")
        || task.contains("sqrt")
        || task.contains("square root");
  }

  private boolean containsDateOperation(final String task) {
    return task.contains("date")
        || task.contains("time")
        || task.contains("today")
        || task.contains("current")
        || task.contains("day")
        || task.contains("format");
  }

  private boolean containsWeatherQuery(final String task) {
    return task.contains("weather") || task.contains("temperature") || task.contains("forecast");
  }

  private boolean containsSearchQuery(final String task) {
    return task.contains("search")
        || task.contains("find")
        || task.contains("look up")
        || task.contains("what is");
  }

  private ToolSelection selectCalculator(final String task) {
    final Map<String, Object> params = new HashMap<>();

    // Extract operation and numbers
    final Pattern mathPattern = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*([+\\-*/])\\s*(\\d+(?:\\.\\d+)?)");
    final Matcher matcher = mathPattern.matcher(task);

    if (matcher.find()) {
      final double a = Double.parseDouble(matcher.group(1));
      final String op = matcher.group(2);
      final double b = Double.parseDouble(matcher.group(3));

      params.put("a", a);
      params.put("b", b);

      final String operation =
          switch (op) {
            case "+" -> "add";
            case "-" -> "subtract";
            case "*" -> "multiply";
            case "/" -> "divide";
            default -> "add";
          };

      params.put("operation", operation);
      return new ToolSelection("calculator", params);
    }

    // Check for sqrt
    if (task.toLowerCase().contains("sqrt") || task.toLowerCase().contains("square root")) {
      final Pattern numberPattern = Pattern.compile("\\d+(?:\\.\\d+)?");
      final Matcher numberMatcher = numberPattern.matcher(task);
      if (numberMatcher.find()) {
        params.put("operation", "sqrt");
        params.put("a", Double.parseDouble(numberMatcher.group()));
        return new ToolSelection("calculator", params);
      }
    }

    // Default addition
    params.put("operation", "add");
    params.put("a", 0);
    params.put("b", 0);
    return new ToolSelection("calculator", params);
  }

  private ToolSelection selectDate(final String task) {
    final Map<String, Object> params = new HashMap<>();

    final String lowerTask = task.toLowerCase();
    if (lowerTask.contains("current date") || lowerTask.contains("today")) {
      params.put("operation", "current_date");
    } else if (lowerTask.contains("current time") || lowerTask.contains("time now")) {
      params.put("operation", "current_time");
    } else {
      params.put("operation", "current_date");
    }

    return new ToolSelection("date", params);
  }

  private ToolSelection selectWeather(final String task) {
    final Map<String, Object> params = new HashMap<>();

    // Extract city name - look for common patterns
    String city = "San Francisco"; // default

    // Pattern: "weather in/for <city>"
    final Pattern cityPattern = Pattern.compile("weather (?:in|for)\\s+(\\w+(?:\\s+\\w+)?)", Pattern.CASE_INSENSITIVE);
    final Matcher matcher = cityPattern.matcher(task);
    if (matcher.find()) {
      city = matcher.group(1);
    }

    params.put("city", city);
    return new ToolSelection("weather", params);
  }

  private ToolSelection selectSearch(final String task) {
    final Map<String, Object> params = new HashMap<>();

    // Extract query - everything after "search for/find/what is"
    String query = task;

    if (task.toLowerCase().contains("search for")) {
      query = task.substring(task.toLowerCase().indexOf("search for") + "search for".length()).trim();
    } else if (task.toLowerCase().contains("find")) {
      query = task.substring(task.toLowerCase().indexOf("find") + "find".length()).trim();
    } else if (task.toLowerCase().contains("what is")) {
      query = task.substring(task.toLowerCase().indexOf("what is") + "what is".length()).trim();
    }

    params.put("query", query);
    return new ToolSelection("search", params);
  }

  private String generateDirectResponse(final String task) {
    final String lowerTask = task.toLowerCase();

    if (lowerTask.contains("hello") || lowerTask.contains("hi")) {
      return "Hello! I'm ToolAgent. I can help you with calculations, dates, weather, and web searches. Just ask!";
    }

    if (lowerTask.contains("what can you do") || lowerTask.contains("capabilities")) {
      return "I'm a tool-calling agent with these capabilities:\n\n"
          + "- **Calculator**: Arithmetic operations (add, subtract, multiply, divide, power, sqrt)\n"
          + "- **Date**: Date and time operations (current date/time, formatting, date arithmetic)\n"
          + "- **Weather**: Weather information for cities (simulated)\n"
          + "- **Search**: Web search capabilities (simulated)\n\n"
          + "Try asking me to calculate something, check the date, get weather, or search for information!";
    }

    return "I'm a tool-calling agent. I can help with calculations, dates, weather, and searches. What would you like me to do?";
  }

  private String formatResponse(
      final String task, final String toolName, final ToolResult toolResult) {
    return switch (toolName) {
      case "calculator" -> String.format("I calculated the result: %s", toolResult.output());
      case "date" -> String.format("The date information: %s", toolResult.output());
      case "weather" ->
          String.format("Here's the weather information: %s", toolResult.output());
      case "search" -> String.format("I found this information:\n\n%s", toolResult.output());
      default -> String.format("Tool '%s' returned: %s", toolName, toolResult.output());
    };
  }

  /**
   * Get total number of tasks processed.
   *
   * @return Task count
   */
  public int getTaskCount() {
    return taskCounter.get();
  }

  /**
   * Get total number of tool calls made.
   *
   * @return Tool call count
   */
  public int getToolCallCount() {
    return toolCallCounter.get();
  }

  /**
   * Get list of available tools.
   *
   * @return List of tool info
   */
  public List<ToolInfo> getAvailableTools() {
    final List<ToolInfo> toolInfoList = new ArrayList<>();
    for (final Tool tool : tools.values()) {
      toolInfoList.add(tool.getToolInfo());
    }
    return toolInfoList;
  }

  private record ToolSelection(String toolName, Map<String, Object> parameters) {}
}
