package com.example.agent.llm;

import static org.junit.jupiter.api.Assertions.*;

import adeengineer.dev.agent.AgentInfo;
import adeengineer.dev.agent.TaskRequest;
import adeengineer.dev.agent.TaskResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Comprehensive tests for LLMAgent. */
class LLMAgentTest {

  private LLMAgent agent;

  @BeforeEach
  void setUp() {
    agent = new LLMAgent();
  }

  // Agent Metadata Tests

  @Test
  void testAgentName() {
    assertEquals("LLMAgent", agent.getName());
  }

  @Test
  void testAgentDescription() {
    assertNotNull(agent.getDescription());
    assertTrue(agent.getDescription().contains("natural language processing"));
  }

  @Test
  void testAgentCapabilities() {
    final var capabilities = agent.getCapabilities();
    assertEquals(7, capabilities.size());
    assertTrue(capabilities.contains("text-generation"));
    assertTrue(capabilities.contains("sentiment-analysis"));
    assertTrue(capabilities.contains("text-summarization"));
    assertTrue(capabilities.contains("language-translation"));
    assertTrue(capabilities.contains("information-extraction"));
    assertTrue(capabilities.contains("question-answering"));
    assertTrue(capabilities.contains("code-explanation"));
  }

  @Test
  void testAgentInfo() {
    final AgentInfo info = agent.getAgentInfo();
    assertEquals("LLMAgent", info.name());
    assertEquals(agent.getDescription(), info.description());
    assertEquals(7, info.capabilities().size());
  }

  // Generate Text Tests

  @Test
  void testGeneratePoem() {
    final TaskRequest request = TaskRequest.of("LLMAgent", "generate a poem about programming");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
    assertTrue(result.output().length() > 0);
  }

  @Test
  void testGenerateCode() {
    final TaskRequest request = TaskRequest.of("LLMAgent", "generate code for Hello World");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.output().contains("java") || result.output().contains("Hello"));
  }

  @Test
  void testGenerateStory() {
    final TaskRequest request = TaskRequest.of("LLMAgent", "generate a story about AI");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
  }

  // Analyze Text Tests

  @Test
  void testAnalyzeSentiment() {
    final TaskRequest request =
        TaskRequest.of("LLMAgent", "analyze sentiment of: I love this framework!");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(
        result.output().contains("Sentiment")
            || result.output().contains("sentiment")
            || result.output().contains("Analysis"));
  }

  @Test
  void testAnalyzeComplexity() {
    final TaskRequest request = TaskRequest.of("LLMAgent", "analyze complexity of: test text");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
  }

  // Summarize Text Tests

  @Test
  void testSummarize() {
    final TaskRequest request =
        TaskRequest.of("LLMAgent", "summarize this text: Long document with many details...");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.output().contains("Summary") || result.output().contains("summary"));
  }

  // Translate Text Tests

  @Test
  void testTranslateToSpanish() {
    final TaskRequest request = TaskRequest.of("LLMAgent", "translate to Spanish: Hello world");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(
        result.output().contains("Traducción") || result.output().contains("Translation"));
  }

  @Test
  void testTranslateToFrench() {
    final TaskRequest request = TaskRequest.of("LLMAgent", "translate to French: Hello world");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
  }

  // Extract Information Tests

  @Test
  void testExtractInformation() {
    final TaskRequest request =
        TaskRequest.of("LLMAgent", "extract entities from: John lives in San Francisco");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.output().contains("Extracted") || result.output().contains("Entity"));
  }

  // Question Answering Tests

  @Test
  void testAnswerQuestionMark() {
    final TaskRequest request = TaskRequest.of("LLMAgent", "What is Java?");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
  }

  @Test
  void testAnswerQuestionWhat() {
    final TaskRequest request = TaskRequest.of("LLMAgent", "what is a framework");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
  }

  @Test
  void testAnswerQuestionHow() {
    final TaskRequest request = TaskRequest.of("LLMAgent", "how does this work");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
  }

  // Explain Concept Tests

  @Test
  void testExplainCode() {
    final TaskRequest request = TaskRequest.of("LLMAgent", "explain code: int x = 5");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.output().contains("Explanation") || result.output().contains("explain"));
  }

  // Metadata Tests

  @Test
  void testMetadataPresent() {
    final TaskRequest request = TaskRequest.of("LLMAgent", "generate a test response");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.metadata());
    assertTrue(result.metadata().containsKey("provider"));
    assertTrue(result.metadata().containsKey("model"));
    assertTrue(result.metadata().containsKey("totalTokens"));
    assertTrue(result.metadata().containsKey("taskNumber"));
  }

  @Test
  void testMetadataValues() {
    final TaskRequest request = TaskRequest.of("LLMAgent", "test task");
    final TaskResult result = agent.executeTask(request);

    assertEquals("mock", result.metadata().get("provider"));
    assertEquals("mock-gpt-4", result.metadata().get("model"));
    assertEquals(1, result.metadata().get("taskNumber"));
    assertTrue((Integer) result.metadata().get("totalTokens") > 0);
  }

  // Statistics Tests

  @Test
  void testTaskCountIncrement() {
    assertEquals(0, agent.getTaskCount());

    agent.executeTask(TaskRequest.of("LLMAgent", "task 1"));
    assertEquals(1, agent.getTaskCount());

    agent.executeTask(TaskRequest.of("LLMAgent", "task 2"));
    assertEquals(2, agent.getTaskCount());

    agent.executeTask(TaskRequest.of("LLMAgent", "task 3"));
    assertEquals(3, agent.getTaskCount());
  }

  @Test
  void testTokenUsageTracking() {
    assertEquals(0, agent.getTotalTokensUsed());

    agent.executeTask(TaskRequest.of("LLMAgent", "test task"));

    assertTrue(agent.getTotalTokensUsed() > 0);
  }

  @Test
  void testAverageTokensPerTask() {
    assertEquals(0.0, agent.getAverageTokensPerTask());

    agent.executeTask(TaskRequest.of("LLMAgent", "task 1"));
    final double avgAfterFirst = agent.getAverageTokensPerTask();
    assertTrue(avgAfterFirst > 0);

    agent.executeTask(TaskRequest.of("LLMAgent", "task 2"));
    final double avgAfterSecond = agent.getAverageTokensPerTask();
    assertTrue(avgAfterSecond > 0);
  }

  // Provider Tests

  @Test
  void testProviderName() {
    assertEquals("mock", agent.getProvider().getProviderName());
  }

  @Test
  void testProviderModel() {
    assertEquals("mock-gpt-4", agent.getProvider().getModel());
  }

  @Test
  void testProviderHealthy() {
    assertTrue(agent.getProvider().isHealthy());
  }

  // Generic Completion Test

  @Test
  void testGenericCompletion() {
    final TaskRequest request = TaskRequest.of("LLMAgent", "random task without keywords");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
  }

  // Error Handling Tests

  @Test
  void testNullTaskHandling() {
    // TaskRequest validates at construction and throws IllegalArgumentException
    assertThrows(IllegalArgumentException.class, () -> {
      new TaskRequest("LLMAgent", null, null);
    });
  }

  // Task Isolation Tests

  @Test
  void testTasksAreIndependent() {
    final TaskRequest request1 = TaskRequest.of("LLMAgent", "generate a poem");
    final TaskRequest request2 = TaskRequest.of("LLMAgent", "analyze sentiment");

    final TaskResult result1 = agent.executeTask(request1);
    final TaskResult result2 = agent.executeTask(request2);

    assertTrue(result1.success());
    assertTrue(result2.success());
    assertNotEquals(result1.output(), result2.output());
    assertEquals(1, result1.metadata().get("taskNumber"));
    assertEquals(2, result2.metadata().get("taskNumber"));
  }
}
