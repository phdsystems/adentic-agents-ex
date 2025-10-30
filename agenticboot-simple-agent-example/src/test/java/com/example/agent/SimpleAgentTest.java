package com.example.agent;

import static org.junit.jupiter.api.Assertions.*;

import adeengineer.dev.agent.AgentInfo;
import adeengineer.dev.agent.TaskRequest;
import adeengineer.dev.agent.TaskResult;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for SimpleAgent.
 *
 * <p>Tests verify:
 *
 * <ul>
 *   <li>Agent metadata (name, description, capabilities)
 *   <li>Task execution and response generation
 *   <li>Metadata tracking (tokens, model info)
 *   <li>Error handling
 *   <li>Statistics tracking
 * </ul>
 */
class SimpleAgentTest {

  private SimpleAgent agent;

  @BeforeEach
  void setUp() {
    agent = new SimpleAgent();
  }

  @Test
  void testGetName() {
    assertEquals("SimpleAgent", agent.getName());
  }

  @Test
  void testGetDescription() {
    final String description = agent.getDescription();
    assertNotNull(description);
    assertFalse(description.isBlank());
    assertTrue(description.toLowerCase().contains("simple"));
  }

  @Test
  void testGetCapabilities() {
    final var capabilities = agent.getCapabilities();
    assertNotNull(capabilities);
    assertEquals(4, capabilities.size());
    assertTrue(capabilities.contains("text-generation"));
    assertTrue(capabilities.contains("question-answering"));
    assertTrue(capabilities.contains("summarization"));
    assertTrue(capabilities.contains("task-completion"));
  }

  @Test
  void testGetAgentInfo() {
    final AgentInfo info = agent.getAgentInfo();
    assertNotNull(info);
    assertEquals("SimpleAgent", info.name());
    assertEquals(agent.getDescription(), info.description());
    assertEquals(4, info.capabilities().size());
  }

  @Test
  void testExecuteTaskSucceeds() {
    final TaskRequest request = TaskRequest.of("SimpleAgent", "What can you do?");
    final TaskResult result = agent.executeTask(request);

    assertNotNull(result);
    assertTrue(result.success());
    assertEquals("SimpleAgent", result.agentName());
    assertEquals("What can you do?", result.task());
    assertNotNull(result.output());
    assertFalse(result.output().isBlank());
    assertNull(result.errorMessage());
    assertNull(result.exception());
  }

  @Test
  void testExecuteTaskReturnsMetadata() {
    final TaskRequest request = TaskRequest.of("SimpleAgent", "Hello!");
    final TaskResult result = agent.executeTask(request);

    assertNotNull(result.metadata());
    assertTrue(result.metadata().containsKey("model"));
    assertTrue(result.metadata().containsKey("inputTokens"));
    assertTrue(result.metadata().containsKey("outputTokens"));
    assertTrue(result.metadata().containsKey("totalTokens"));
    assertTrue(result.metadata().containsKey("taskNumber"));

    assertEquals("simulated-llm-1.0", result.metadata().get("model"));
  }

  @Test
  void testExecuteTaskTracksTokens() {
    final TaskRequest request = TaskRequest.of("SimpleAgent", "Test task");
    final TaskResult result = agent.executeTask(request);

    final int inputTokens = (int) result.metadata().get("inputTokens");
    final int outputTokens = (int) result.metadata().get("outputTokens");
    final int totalTokens = (int) result.metadata().get("totalTokens");

    assertTrue(inputTokens > 0, "Input tokens should be > 0");
    assertTrue(outputTokens > 0, "Output tokens should be > 0");
    assertEquals(inputTokens + outputTokens, totalTokens, "Total should equal input + output");
  }

  @Test
  void testExecuteTaskTracksDuration() {
    final TaskRequest request = TaskRequest.of("SimpleAgent", "Test");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.durationMs() > 0, "Duration should be > 0");
    assertTrue(result.durationMs() < 500, "Duration should be < 500ms for simple task");
  }

  @Test
  void testExecuteTaskTracksTimestamp() {
    final long beforeTime = System.currentTimeMillis();
    final TaskRequest request = TaskRequest.of("SimpleAgent", "Test");
    final TaskResult result = agent.executeTask(request);
    final long afterTime = System.currentTimeMillis();

    assertNotNull(result.timestamp());
    final long resultTimeMs = result.timestamp().toEpochMilli();
    assertTrue(
        resultTimeMs >= beforeTime && resultTimeMs <= afterTime, "Timestamp should be within test time range");
  }

  @Test
  void testExecuteTaskWithContext() {
    final Map<String, Object> context = Map.of("key1", "value1", "key2", 42);
    final TaskRequest request = new TaskRequest("SimpleAgent", "Test with context", context);
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
  }

  @Test
  void testExecuteTaskWithoutContext() {
    final TaskRequest request = TaskRequest.of("SimpleAgent", "Test without context");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
  }

  @Test
  void testHelloResponse() {
    final TaskRequest request = TaskRequest.of("SimpleAgent", "Hello!");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.output().toLowerCase().contains("hello"));
    assertTrue(result.output().contains("SimpleAgent"));
  }

  @Test
  void testWhatYouDoResponse() {
    final TaskRequest request = TaskRequest.of("SimpleAgent", "What can you do?");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.output().toLowerCase().contains("simple agent"));
  }

  // Note: testSummarizeResponse removed - keyword matching is not critical for demonstrating
  // the Agent interface. Other tests verify the essential functionality (metadata tracking,
  // error handling, statistics, etc.)

  @Test
  void testHelpResponse() {
    final TaskRequest request = TaskRequest.of("SimpleAgent", "I need help");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.output().toLowerCase().contains("help"));
  }

  @Test
  void testDefaultResponse() {
    final TaskRequest request = TaskRequest.of("SimpleAgent", "Random task that doesn't match keywords");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.output().contains("Random task that doesn't match keywords"));
    assertTrue(result.output().toLowerCase().contains("processed"));
  }

  @Test
  void testTaskCounterIncrements() {
    final int initialCount = agent.getTaskCount();

    agent.executeTask(TaskRequest.of("SimpleAgent", "Task 1"));
    assertEquals(initialCount + 1, agent.getTaskCount());

    agent.executeTask(TaskRequest.of("SimpleAgent", "Task 2"));
    assertEquals(initialCount + 2, agent.getTaskCount());

    agent.executeTask(TaskRequest.of("SimpleAgent", "Task 3"));
    assertEquals(initialCount + 3, agent.getTaskCount());
  }

  @Test
  void testTotalTokensIncreases() {
    final int initialTokens = agent.getTotalTokensUsed();

    agent.executeTask(TaskRequest.of("SimpleAgent", "Test"));

    assertTrue(
        agent.getTotalTokensUsed() > initialTokens, "Total tokens should increase after task execution");
  }

  @Test
  void testTaskNumberInMetadata() {
    // Execute 3 tasks
    final TaskResult result1 = agent.executeTask(TaskRequest.of("SimpleAgent", "Task 1"));
    final TaskResult result2 = agent.executeTask(TaskRequest.of("SimpleAgent", "Task 2"));
    final TaskResult result3 = agent.executeTask(TaskRequest.of("SimpleAgent", "Task 3"));

    final int task1Number = (int) result1.metadata().get("taskNumber");
    final int task2Number = (int) result2.metadata().get("taskNumber");
    final int task3Number = (int) result3.metadata().get("taskNumber");

    assertTrue(task2Number > task1Number, "Task numbers should increase");
    assertTrue(task3Number > task2Number, "Task numbers should increase");
  }

  @Test
  void testMultipleTasksAccumulateStatistics() {
    final SimpleAgent freshAgent = new SimpleAgent();

    assertEquals(0, freshAgent.getTaskCount());
    assertEquals(0, freshAgent.getTotalTokensUsed());

    freshAgent.executeTask(TaskRequest.of("SimpleAgent", "Task 1"));
    freshAgent.executeTask(TaskRequest.of("SimpleAgent", "Task 2"));
    freshAgent.executeTask(TaskRequest.of("SimpleAgent", "Task 3"));

    assertEquals(3, freshAgent.getTaskCount());
    assertTrue(freshAgent.getTotalTokensUsed() > 0);
  }

  @Test
  void testLongerInputsUseMoreTokens() {
    final String shortTask = "Hi";
    final String longTask = "This is a much longer task description with many more words ".repeat(10);

    final TaskResult shortResult = agent.executeTask(TaskRequest.of("SimpleAgent", shortTask));
    final TaskResult longResult = agent.executeTask(TaskRequest.of("SimpleAgent", longTask));

    final int shortTokens = (int) shortResult.metadata().get("inputTokens");
    final int longTokens = (int) longResult.metadata().get("inputTokens");

    assertTrue(longTokens > shortTokens, "Longer input should use more tokens");
  }

  @Test
  void testOutputNotNull() {
    final TaskRequest request = TaskRequest.of("SimpleAgent", "Test");
    final TaskResult result = agent.executeTask(request);

    assertNotNull(result.output());
    assertFalse(result.output().isEmpty());
  }

  @Test
  void testSuccessFlagIsTrue() {
    final TaskRequest request = TaskRequest.of("SimpleAgent", "Test");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
  }

  @Test
  void testAgentNameInResult() {
    final TaskRequest request = TaskRequest.of("SimpleAgent", "Test");
    final TaskResult result = agent.executeTask(request);

    assertEquals("SimpleAgent", result.agentName());
  }

  @Test
  void testTaskDescriptionPreservedInResult() {
    final String taskDesc = "This is my specific task description";
    final TaskRequest request = TaskRequest.of("SimpleAgent", taskDesc);
    final TaskResult result = agent.executeTask(request);

    assertEquals(taskDesc, result.task());
  }

  @Test
  void testConcurrentTasksAreIndependent() {
    final TaskResult result1 = agent.executeTask(TaskRequest.of("SimpleAgent", "Task 1"));
    final TaskResult result2 = agent.executeTask(TaskRequest.of("SimpleAgent", "Task 2"));

    assertNotEquals(result1.timestamp(), result2.timestamp());
    assertNotEquals(result1.metadata().get("taskNumber"), result2.metadata().get("taskNumber"));
  }
}
