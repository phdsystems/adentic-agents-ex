package com.example.agent.llm;

import adeengineer.dev.agent.Agent;
import adeengineer.dev.agent.AgentInfo;
import adeengineer.dev.agent.TaskRequest;
import adeengineer.dev.agent.TaskResult;
import dev.adeengineer.inference.text.TextGenerationProvider;
import dev.adeengineer.inference.text.model.TextGenerationRequest;
import dev.adeengineer.inference.text.model.TextGenerationResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;

/**
 * Agent that integrates with TextGenerationProvider for natural language processing tasks.
 *
 * <p>This agent demonstrates integration between the Agent interface and TextGenerationProvider,
 * enabling LLM-powered task execution through natural language commands.
 *
 * <p>Supported operations:
 *
 * <ul>
 *   <li>generate - Generate text, code, poems, stories
 *   <li>analyze - Analyze sentiment, complexity, tone
 *   <li>summarize - Summarize long text
 *   <li>translate - Translate between languages
 *   <li>extract - Extract entities and information
 *   <li>question - Answer questions
 *   <li>explain - Explain code or concepts
 * </ul>
 *
 * <p>Example tasks:
 *
 * <pre>{@code
 * agent.executeTask(TaskRequest.of("LLMAgent", "generate a poem about programming"));
 * agent.executeTask(TaskRequest.of("LLMAgent", "analyze sentiment of: I love this framework!"));
 * agent.executeTask(TaskRequest.of("LLMAgent", "summarize this text: ..."));
 * agent.executeTask(TaskRequest.of("LLMAgent", "translate to Spanish: Hello world"));
 * }</pre>
 */
@Slf4j
public class LLMAgent implements Agent {

    private static final String AGENT_NAME = "LLMAgent";
    private static final String AGENT_DESCRIPTION =
            "An agent that performs natural language processing tasks using text generation providers";

    private static final double DEFAULT_TEMPERATURE = 0.7;
    private static final int DEFAULT_MAX_TOKENS = 500;

    private final TextGenerationProvider textProvider;
    private final AtomicInteger taskCounter = new AtomicInteger(0);
    private final AtomicLong totalTokensUsed = new AtomicLong(0);

    public LLMAgent() {
        this(new MockTextGenerationProvider());
    }

    public LLMAgent(final TextGenerationProvider textProvider) {
        this.textProvider = textProvider;
        log.info("LLMAgent initialized with provider: {}", textProvider.getProviderName());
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
        "text-generation",
        "sentiment-analysis",
        "text-summarization",
        "language-translation",
        "information-extraction",
        "question-answering",
        "code-explanation");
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
      final String task = request.task().toLowerCase();

      // Generate text
      if (task.contains("generate")) {
        return generateText(request, task, startTime);
      }

      // Analyze text
      if (task.contains("analyze")) {
        return analyzeText(request, task, startTime);
      }

      // Summarize text
      if (task.contains("summarize")) {
        return summarizeText(request, task, startTime);
      }

      // Translate text
      if (task.contains("translate")) {
        return translateText(request, task, startTime);
      }

      // Extract information
      if (task.contains("extract")) {
        return extractInformation(request, task, startTime);
      }

      // Answer question
      if (task.contains("?")
          || task.contains("what")
          || task.contains("how")
          || task.contains("why")) {
        return answerQuestion(request, task, startTime);
      }

      // Explain code or concept
      if (task.contains("explain")) {
        return explainConcept(request, task, startTime);
      }

      // Default: general completion
      return performGenericCompletion(request, task, startTime);

    } catch (final Exception e) {
      log.error("Task execution failed", e);
      return TaskResult.failureWithException(AGENT_NAME, request.task(), e);
    }
  }

    private TaskResult generateText(
            final TaskRequest request, final String task, final long startTime) {
        try {
            // Use higher temperature for creative generation
            final TextGenerationRequest genRequest =
                    TextGenerationRequest.builder()
                            .prompt(request.task())
                            .temperature(0.8)
                            .maxTokens(300)
                            .build();

            final TextGenerationResponse response = textProvider.generate(genRequest);

            final long durationMs = System.currentTimeMillis() - startTime;
            final Map<String, Object> metadata = buildMetadata(response, durationMs);

            log.info(
                    "Generated text with {} tokens in {}ms",
                    response.usage().totalTokens(),
                    durationMs);
            return TaskResult.success(
                    AGENT_NAME, request.task(), response.content(), metadata, durationMs);

        } catch (final Exception e) {
            log.error("Text generation failed", e);
            return TaskResult.failure(
                    AGENT_NAME, request.task(), "Error generating text: " + e.getMessage());
        }
    }

    private TaskResult analyzeText(
            final TaskRequest request, final String task, final long startTime) {
        try {
            // Use lower temperature for analytical tasks
            final TextGenerationRequest genRequest =
                    TextGenerationRequest.builder()
                            .prompt(request.task())
                            .temperature(0.3)
                            .maxTokens(400)
                            .build();

            final TextGenerationResponse response = textProvider.generate(genRequest);

            final long durationMs = System.currentTimeMillis() - startTime;
            final Map<String, Object> metadata = buildMetadata(response, durationMs);

            log.info(
                    "Analyzed text with {} tokens in {}ms",
                    response.usage().totalTokens(),
                    durationMs);
            return TaskResult.success(
                    AGENT_NAME, request.task(), response.content(), metadata, durationMs);

        } catch (final Exception e) {
            log.error("Text analysis failed", e);
            return TaskResult.failure(
                    AGENT_NAME, request.task(), "Error analyzing text: " + e.getMessage());
        }
    }

    private TaskResult summarizeText(
            final TaskRequest request, final String task, final long startTime) {
        try {
            // Use moderate temperature for summaries
            final TextGenerationRequest genRequest =
                    TextGenerationRequest.builder()
                            .prompt(request.task())
                            .temperature(0.5)
                            .maxTokens(300)
                            .build();

            final TextGenerationResponse response = textProvider.generate(genRequest);

            final long durationMs = System.currentTimeMillis() - startTime;
            final Map<String, Object> metadata = buildMetadata(response, durationMs);

            log.info(
                    "Summarized text with {} tokens in {}ms",
                    response.usage().totalTokens(),
                    durationMs);
            return TaskResult.success(
                    AGENT_NAME, request.task(), response.content(), metadata, durationMs);

        } catch (final Exception e) {
            log.error("Text summarization failed", e);
            return TaskResult.failure(
                    AGENT_NAME, request.task(), "Error summarizing text: " + e.getMessage());
        }
    }

    private TaskResult translateText(
            final TaskRequest request, final String task, final long startTime) {
        try {
            // Use low temperature for accurate translation
            final TextGenerationRequest genRequest =
                    TextGenerationRequest.builder()
                            .prompt(request.task())
                            .temperature(0.2)
                            .maxTokens(500)
                            .build();

            final TextGenerationResponse response = textProvider.generate(genRequest);

            final long durationMs = System.currentTimeMillis() - startTime;
            final Map<String, Object> metadata = buildMetadata(response, durationMs);

            log.info(
                    "Translated text with {} tokens in {}ms",
                    response.usage().totalTokens(),
                    durationMs);
            return TaskResult.success(
                    AGENT_NAME, request.task(), response.content(), metadata, durationMs);

        } catch (final Exception e) {
            log.error("Text translation failed", e);
            return TaskResult.failure(
                    AGENT_NAME, request.task(), "Error translating text: " + e.getMessage());
        }
    }

    private TaskResult extractInformation(
            final TaskRequest request, final String task, final long startTime) {
        try {
            // Use low temperature for factual extraction
            final TextGenerationRequest genRequest =
                    TextGenerationRequest.builder()
                            .prompt(request.task())
                            .temperature(0.2)
                            .maxTokens(400)
                            .build();

            final TextGenerationResponse response = textProvider.generate(genRequest);

            final long durationMs = System.currentTimeMillis() - startTime;
            final Map<String, Object> metadata = buildMetadata(response, durationMs);

            log.info(
                    "Extracted information with {} tokens in {}ms",
                    response.usage().totalTokens(),
                    durationMs);
            return TaskResult.success(
                    AGENT_NAME, request.task(), response.content(), metadata, durationMs);

        } catch (final Exception e) {
            log.error("Information extraction failed", e);
            return TaskResult.failure(
                    AGENT_NAME,
                    request.task(),
                    "Error extracting information: " + e.getMessage());
        }
    }

    private TaskResult answerQuestion(
            final TaskRequest request, final String task, final long startTime) {
        try {
            // Use moderate temperature for balanced answers
            final TextGenerationRequest genRequest =
                    TextGenerationRequest.builder()
                            .prompt(request.task())
                            .temperature(0.4)
                            .maxTokens(500)
                            .build();

            final TextGenerationResponse response = textProvider.generate(genRequest);

            final long durationMs = System.currentTimeMillis() - startTime;
            final Map<String, Object> metadata = buildMetadata(response, durationMs);

            log.info(
                    "Answered question with {} tokens in {}ms",
                    response.usage().totalTokens(),
                    durationMs);
            return TaskResult.success(
                    AGENT_NAME, request.task(), response.content(), metadata, durationMs);

        } catch (final Exception e) {
            log.error("Question answering failed", e);
            return TaskResult.failure(
                    AGENT_NAME, request.task(), "Error answering question: " + e.getMessage());
        }
    }

    private TaskResult explainConcept(
            final TaskRequest request, final String task, final long startTime) {
        try {
            // Use moderate temperature for explanations
            final TextGenerationRequest genRequest =
                    TextGenerationRequest.builder()
                            .prompt(request.task())
                            .temperature(0.6)
                            .maxTokens(600)
                            .build();

            final TextGenerationResponse response = textProvider.generate(genRequest);

            final long durationMs = System.currentTimeMillis() - startTime;
            final Map<String, Object> metadata = buildMetadata(response, durationMs);

            log.info(
                    "Explained concept with {} tokens in {}ms",
                    response.usage().totalTokens(),
                    durationMs);
            return TaskResult.success(
                    AGENT_NAME, request.task(), response.content(), metadata, durationMs);

        } catch (final Exception e) {
            log.error("Concept explanation failed", e);
            return TaskResult.failure(
                    AGENT_NAME, request.task(), "Error explaining concept: " + e.getMessage());
        }
    }

    private TaskResult performGenericCompletion(
            final TaskRequest request, final String task, final long startTime) {
        try {
            final TextGenerationRequest genRequest =
                    TextGenerationRequest.builder()
                            .prompt(request.task())
                            .temperature(DEFAULT_TEMPERATURE)
                            .maxTokens(DEFAULT_MAX_TOKENS)
                            .build();

            final TextGenerationResponse response = textProvider.generate(genRequest);

            final long durationMs = System.currentTimeMillis() - startTime;
            final Map<String, Object> metadata = buildMetadata(response, durationMs);

            log.info(
                    "Completed generic task with {} tokens in {}ms",
                    response.usage().totalTokens(),
                    durationMs);
            return TaskResult.success(
                    AGENT_NAME, request.task(), response.content(), metadata, durationMs);

        } catch (final Exception e) {
            log.error("Generic completion failed", e);
            return TaskResult.failure(
                    AGENT_NAME, request.task(), "Error completing task: " + e.getMessage());
        }
    }

    private Map<String, Object> buildMetadata(
            final TextGenerationResponse response, final long durationMs) {
        final int tokensUsed = response.usage().totalTokens();
        totalTokensUsed.addAndGet(tokensUsed);

        final Map<String, Object> metadata = new HashMap<>();
        metadata.put("provider", response.provider());
        metadata.put("model", response.model());
        metadata.put("inputTokens", response.usage().inputTokens());
        metadata.put("outputTokens", response.usage().outputTokens());
        metadata.put("totalTokens", tokensUsed);
        metadata.put("taskNumber", taskCounter.incrementAndGet());
        metadata.put("durationMs", durationMs);
        metadata.put("finishReason", response.finishReason());

        return metadata;
    }

  /**
   * Get the total number of tasks processed.
   *
   * @return task count
   */
  public int getTaskCount() {
    return taskCounter.get();
  }

  /**
   * Get the total number of tokens used across all tasks.
   *
   * @return total tokens used
   */
  public long getTotalTokensUsed() {
    return totalTokensUsed.get();
  }

  /**
   * Get the average tokens used per task.
   *
   * @return average tokens per task
   */
  public double getAverageTokensPerTask() {
    final int tasks = taskCounter.get();
    if (tasks == 0) {
      return 0.0;
    }
    return (double) totalTokensUsed.get() / tasks;
  }

    /**
     * Get the text generation provider being used.
     *
     * @return text generation provider
     */
    public TextGenerationProvider getProvider() {
        return textProvider;
    }
}
