package com.example.agent;

import adeengineer.dev.agent.Agent;
import adeengineer.dev.agent.AgentInfo;
import adeengineer.dev.agent.TaskRequest;
import adeengineer.dev.agent.TaskResult;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.extern.slf4j.Slf4j;

/**
 * Simple agent implementation that simulates LLM responses.
 *
 * <p>This agent demonstrates the basic Agent interface implementation with:
 *
 * <ul>
 *   <li>Task execution with simulated processing
 *   <li>Metadata tracking (token usage, model info)
 *   <li>Error handling and logging
 *   <li>Statistics collection
 * </ul>
 *
 * <p>In a real implementation, this would call an actual LLM API (OpenAI, Anthropic, etc.).
 */
@Slf4j
public class SimpleAgent implements Agent {
  private static final String AGENT_NAME = "SimpleAgent";
  private static final String AGENT_DESCRIPTION =
      "A simple agent that processes tasks with simulated LLM responses";

  private final AtomicInteger taskCounter = new AtomicInteger(0);
  private final AtomicInteger totalTokensUsed = new AtomicInteger(0);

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
        "text-generation", "question-answering", "summarization", "task-completion");
  }

  @Override
  public TaskResult executeTask(final TaskRequest request) {
    final long startTime = System.currentTimeMillis();
    log.info("Executing task: {}", request.task());

    try {
      // Simulate processing delay (50-150ms)
      final int processingTimeMs = 50 + (int) (Math.random() * 100);
      Thread.sleep(processingTimeMs);

      // Generate simulated response
      final String output = generateResponse(request.task(), request.context());

      // Simulate token usage
      final int inputTokens = estimateTokens(request.task());
      final int outputTokens = estimateTokens(output);
      final int totalTokens = inputTokens + outputTokens;

      totalTokensUsed.addAndGet(totalTokens);
      taskCounter.incrementAndGet();

      // Build metadata
      final Map<String, Object> metadata = new HashMap<>();
      metadata.put("model", "simulated-llm-1.0");
      metadata.put("inputTokens", inputTokens);
      metadata.put("outputTokens", outputTokens);
      metadata.put("totalTokens", totalTokens);
      metadata.put("taskNumber", taskCounter.get());

      final long durationMs = System.currentTimeMillis() - startTime;

      log.info("Task completed successfully in {}ms (tokens: {})", durationMs, totalTokens);

      return TaskResult.success(AGENT_NAME, request.task(), output, metadata, durationMs);

    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      log.error("Task execution interrupted", e);
      return TaskResult.failureWithException(AGENT_NAME, request.task(), e);
    } catch (Exception e) {
      log.error("Task execution failed", e);
      return TaskResult.failureWithException(AGENT_NAME, request.task(), e);
    }
  }

  @Override
  public AgentInfo getAgentInfo() {
    return AgentInfo.of(getName(), getDescription(), getCapabilities());
  }

  /**
   * Generate a simulated LLM response.
   *
   * <p>In a real implementation, this would call an actual LLM API.
   *
   * @param task The task description
   * @param context Optional context
   * @return Simulated response
   */
  private String generateResponse(final String task, final Map<String, Object> context) {
    // Simple keyword-based responses for demonstration
    final String lowerTask = task.toLowerCase();

    if (lowerTask.contains("hello") || lowerTask.contains("hi")) {
      return "Hello! I'm SimpleAgent, ready to help you with your tasks.";
    }

    if (lowerTask.contains("what") && lowerTask.contains("you do")) {
      return "I'm a simple agent that can process text, answer questions, summarize content, and complete various tasks.";
    }

    if (lowerTask.contains("summarize")) {
      return "Here's a summary: This is a simulated summary of the content. In a real implementation, I would use an LLM to generate an actual summary.";
    }

    if (lowerTask.contains("help")) {
      return "I can help with text generation, question answering, summarization, and task completion. Try asking me a question or giving me a task!";
    }

    // Default response
    return String.format(
        "I've processed your task: '%s'. In a real implementation, this would be an actual LLM-generated response. Context provided: %s",
        task, context != null ? context.size() + " items" : "none");
  }

  /**
   * Estimate token count from text.
   *
   * <p>Rough approximation: 1 token ≈ 4 characters
   *
   * @param text Input text
   * @return Estimated token count
   */
  private int estimateTokens(final String text) {
    if (text == null || text.isEmpty()) {
      return 0;
    }
    return (int) Math.ceil(text.length() / 4.0);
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
   * Get total tokens used across all tasks.
   *
   * @return Total token count
   */
  public int getTotalTokensUsed() {
    return totalTokensUsed.get();
  }
}
