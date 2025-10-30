package com.example.agent.tools;

import static org.junit.jupiter.api.Assertions.*;

import adeengineer.dev.agent.TaskRequest;
import adeengineer.dev.agent.TaskResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for ToolAgent.
 *
 * <p>Tests tool selection, execution, and integration with the Agent interface.
 */
class ToolAgentTest {

  private ToolAgent agent;

  @BeforeEach
  void setUp() {
    agent = new ToolAgent();
  }

  // Agent Metadata Tests

  @Test
  void testGetName() {
    assertEquals("ToolAgent", agent.getName());
  }

  @Test
  void testGetDescription() {
    final String description = agent.getDescription();
    assertNotNull(description);
    assertTrue(description.toLowerCase().contains("tool"));
  }

  @Test
  void testGetCapabilities() {
    final var capabilities = agent.getCapabilities();
    assertNotNull(capabilities);
    assertTrue(capabilities.size() >= 4);
    assertTrue(capabilities.contains("tool-calling"));
  }

  @Test
  void testGetAgentInfo() {
    final var info = agent.getAgentInfo();
    assertNotNull(info);
    assertEquals("ToolAgent", info.name());
    assertEquals(agent.getDescription(), info.description());
  }

  @Test
  void testGetAvailableTools() {
    final var tools = agent.getAvailableTools();
    assertNotNull(tools);
    assertEquals(4, tools.size());
    // Verify we have all expected tools
    final var toolNames = tools.stream().map(ToolInfo::name).toList();
    assertTrue(toolNames.contains("calculator"));
    assertTrue(toolNames.contains("date"));
    assertTrue(toolNames.contains("weather"));
    assertTrue(toolNames.contains("search"));
  }

  // Calculator Tool Selection Tests

  @Test
  void testCalculatorAddition() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "What is 5 + 3?");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
    assertTrue(result.output().contains("8"));
    assertTrue(result.metadata().containsKey("toolUsed"));
    assertEquals("calculator", result.metadata().get("toolUsed"));
  }

  @Test
  void testCalculatorSubtraction() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "Calculate 10 - 3");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.output().contains("7"));
    assertEquals("calculator", result.metadata().get("toolUsed"));
  }

  @Test
  void testCalculatorMultiplication() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "What is 4 * 5?");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.output().contains("20"));
    assertEquals("calculator", result.metadata().get("toolUsed"));
  }

  @Test
  void testCalculatorDivision() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "Divide 10 / 2");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.output().contains("5"));
    assertEquals("calculator", result.metadata().get("toolUsed"));
  }

  // Date Tool Selection Tests

  @Test
  void testDateCurrentDate() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "What is the current date?");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
    assertEquals("date", result.metadata().get("toolUsed"));
    // Should match ISO date format
    assertTrue(result.output().matches(".*\\d{4}-\\d{2}-\\d{2}.*"));
  }

  @Test
  void testDateToday() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "What is today's date?");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertEquals("date", result.metadata().get("toolUsed"));
  }

  @Test
  void testDateCurrentTime() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "What is the current time?");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertEquals("date", result.metadata().get("toolUsed"));
  }

  // Weather Tool Selection Tests

  @Test
  void testWeatherQuery() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "What's the weather in San Francisco?");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
    assertEquals("weather", result.metadata().get("toolUsed"));
    assertTrue(result.output().contains("°F"));
  }

  @Test
  void testWeatherAlternatePhrase() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "Get weather for New York");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertEquals("weather", result.metadata().get("toolUsed"));
  }

  // Search Tool Selection Tests

  @Test
  void testSearch() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "Search Java programming");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
    assertEquals("search", result.metadata().get("toolUsed"));
  }

  @Test
  void testSearchWhatIs() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "What is AgenticBoot?");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertEquals("search", result.metadata().get("toolUsed"));
  }

  // Direct Response Tests (No Tool Needed)

  @Test
  void testDirectResponseHello() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "Hello!");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
    assertTrue(result.output().toLowerCase().contains("hello"));
    assertEquals("none", result.metadata().get("toolUsed"));
  }

  @Test
  void testDirectResponseCapabilities() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "What can you do?");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.output().toLowerCase().contains("calculator"));
    assertTrue(result.output().toLowerCase().contains("date"));
    assertTrue(result.output().toLowerCase().contains("weather"));
    assertTrue(result.output().toLowerCase().contains("search"));
    assertEquals("none", result.metadata().get("toolUsed"));
  }

  // Metadata Tests

  @Test
  void testMetadataIncludesToolOutput() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "What is 2 + 2?");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.metadata().containsKey("toolUsed"));
    assertTrue(result.metadata().containsKey("toolOutput"));
    assertTrue(result.metadata().containsKey("toolDurationMs"));
  }

  @Test
  void testMetadataIncludesTaskNumber() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "What is 1 + 1?");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.metadata().containsKey("taskNumber"));
    assertTrue(result.metadata().containsKey("totalToolCalls"));
  }

  @Test
  void testMetadataIncludesModel() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "Hello");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.metadata().containsKey("model"));
    assertEquals("tool-agent-1.0", result.metadata().get("model"));
  }

  // Statistics Tests

  @Test
  void testTaskCounterIncrements() {
    final int initialCount = agent.getTaskCount();

    agent.executeTask(TaskRequest.of("ToolAgent", "Hello"));
    assertEquals(initialCount + 1, agent.getTaskCount());

    agent.executeTask(TaskRequest.of("ToolAgent", "What is 1 + 1?"));
    assertEquals(initialCount + 2, agent.getTaskCount());
  }

  @Test
  void testToolCallCounterIncrements() {
    final int initialCount = agent.getToolCallCount();

    // Direct response - no tool call
    agent.executeTask(TaskRequest.of("ToolAgent", "Hello"));
    assertEquals(initialCount, agent.getToolCallCount());

    // Tool call
    agent.executeTask(TaskRequest.of("ToolAgent", "What is 1 + 1?"));
    assertEquals(initialCount + 1, agent.getToolCallCount());

    // Another tool call
    agent.executeTask(TaskRequest.of("ToolAgent", "What's the date?"));
    assertEquals(initialCount + 2, agent.getToolCallCount());
  }

  // Duration Tests

  @Test
  void testDurationIsRecorded() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "What is 5 + 5?");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.durationMs() > 0);
  }

  // Timestamp Tests

  @Test
  void testTimestampIsRecorded() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "Hello");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.timestamp());
  }

  // Edge Cases

  @Test
  void testComplexMathExpression() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "Calculate 15 * 4");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.output().contains("60"));
  }

  // Integration Tests

  @Test
  void testMultipleSequentialTasks() {
    final TaskResult result1 = agent.executeTask(TaskRequest.of("ToolAgent", "What is 2 + 2?"));
    final TaskResult result2 = agent.executeTask(TaskRequest.of("ToolAgent", "What's the date?"));
    final TaskResult result3 =
        agent.executeTask(TaskRequest.of("ToolAgent", "Weather in London"));

    assertTrue(result1.success());
    assertTrue(result2.success());
    assertTrue(result3.success());

    assertEquals("calculator", result1.metadata().get("toolUsed"));
    assertEquals("date", result2.metadata().get("toolUsed"));
    assertEquals("weather", result3.metadata().get("toolUsed"));
  }

  @Test
  void testTaskResultPreservesTaskDescription() {
    final String taskDescription = "Calculate 10 + 5";
    final TaskRequest request = TaskRequest.of("ToolAgent", taskDescription);
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertEquals(taskDescription, result.task());
  }

  @Test
  void testAgentNameInResult() {
    final TaskRequest request = TaskRequest.of("ToolAgent", "Hello");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertEquals("ToolAgent", result.agentName());
  }
}
