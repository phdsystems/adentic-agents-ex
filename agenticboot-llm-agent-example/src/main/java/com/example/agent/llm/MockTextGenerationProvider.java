package com.example.agent.llm;

import dev.adeengineer.inference.text.TextGenerationProvider;
import dev.adeengineer.inference.text.exception.TextGenerationException;
import dev.adeengineer.inference.text.model.TextGenerationRequest;
import dev.adeengineer.inference.text.model.TextGenerationResponse;
import dev.adeengineer.inference.text.model.TextStreamEvent;
import dev.adeengineer.inference.text.model.TextUsageInfo;
import java.util.Random;
import reactor.core.publisher.Flux;

/**
 * Mock Text Generation Provider for testing and demonstration purposes.
 *
 * <p>Simulates LLM responses without requiring actual API keys or network calls. Useful for:
 *
 * <ul>
 *   <li>Testing agent logic without LLM costs
 *   <li>Running examples locally without configuration
 *   <li>Demonstrations and tutorials
 * </ul>
 *
 * <p>In production, replace with real TextGenerationProvider implementations (Anthropic, OpenAI,
 * Ollama, etc.)
 */
public class MockTextGenerationProvider implements TextGenerationProvider {

    private static final String PROVIDER_NAME = "mock";
    private static final String MODEL_NAME = "mock-gpt-4";
    private static final Random RANDOM = new Random();

    @Override
    public TextGenerationResponse generate(final TextGenerationRequest request)
            throws TextGenerationException {

        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }

        // Simulate processing delay (50-200ms)
        try {
            Thread.sleep(50 + RANDOM.nextInt(150));
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TextGenerationException("Generation interrupted", e);
        }

        // Generate mock response based on prompt content
        final String content = generateMockResponse(request.prompt());

        // Simulate token usage (rough estimate)
        final int inputTokens = estimateTokens(request.prompt());
        final int outputTokens = estimateTokens(content);
        final int totalTokens = inputTokens + outputTokens;
        final double estimatedCost = 0.0; // Mock provider has no cost

        final TextUsageInfo usage =
                new TextUsageInfo(inputTokens, outputTokens, totalTokens, estimatedCost);

        return new TextGenerationResponse(content, usage, PROVIDER_NAME, MODEL_NAME, "stop");
    }

    @Override
    public Flux<TextStreamEvent> generateStream(final TextGenerationRequest request)
            throws TextGenerationException {
        // Mock streaming not supported for simplicity
        throw new UnsupportedOperationException(
                "Streaming not supported in mock provider. Use generate() instead.");
    }

    @Override
    public boolean supportsStreaming() {
        return false;
    }

    @Override
    public String getProviderName() {
        return PROVIDER_NAME;
    }

    @Override
    public String getModel() {
        return MODEL_NAME;
    }

    @Override
    public boolean isHealthy() {
        return true; // Mock provider is always healthy
    }

    /**
     * Generate simulated response based on prompt content.
     *
     * @param prompt Input prompt
     * @return Mock response
     */
    private String generateMockResponse(final String prompt) {
        final String lowerPrompt = prompt.toLowerCase();

        // Generate task
        if (lowerPrompt.contains("generate") && lowerPrompt.contains("poem")) {
            return "Roses are red,\nViolets are blue,\nMock LLM responses,\nAre simple but true.";
        }

        if (lowerPrompt.contains("generate") && lowerPrompt.contains("code")) {
            return "```java\npublic class HelloWorld {\n  public static void main(String[] args) {\n    System.out.println(\"Hello, World!\");\n  }\n}\n```";
        }

        if (lowerPrompt.contains("generate") && lowerPrompt.contains("story")) {
            return "Once upon a time, there was a mock LLM provider that generated helpful examples for developers. The end.";
        }

        if (lowerPrompt.contains("generate")) {
            return "This is a mock generated response. In production, this would be actual LLM-generated content from providers like Anthropic Claude or OpenAI GPT-4.";
        }

        // Analyze task
        if (lowerPrompt.contains("analyze") && lowerPrompt.contains("sentiment")) {
            return "Sentiment Analysis:\n- Tone: Neutral\n- Polarity: 0.0 (neutral)\n- Subjectivity: 0.3 (mostly objective)";
        }

        if (lowerPrompt.contains("analyze") && lowerPrompt.contains("complexity")) {
            return "Complexity Analysis:\n- Readability: Medium\n- Technical depth: Moderate\n- Sentence structure: Clear";
        }

        if (lowerPrompt.contains("analyze")) {
            return "Analysis Result:\nThe text demonstrates clear structure and professional tone. Key themes include technology, development, and practical implementation.";
        }

        // Summarize task
        if (lowerPrompt.contains("summarize")) {
            return "Summary: This is a concise summary of the input text. The main points are captured while reducing length by approximately 70%.";
        }

        // Translate task
        if (lowerPrompt.contains("translate")) {
            if (lowerPrompt.contains("spanish")) {
                return "Traducción: Este es un ejemplo de traducción al español.";
            }
            if (lowerPrompt.contains("french")) {
                return "Traduction: Ceci est un exemple de traduction en français.";
            }
            return "Translation: This is a mock translation to the requested language.";
        }

        // Extract task
        if (lowerPrompt.contains("extract")) {
            return "Extracted Information:\n- Entity 1: Example Entity\n- Entity 2: Another Entity\n- Date: 2025-10-24\n- Location: San Francisco";
        }

        // Question answering
        if (lowerPrompt.contains("?")
                || lowerPrompt.contains("what")
                || lowerPrompt.contains("how")) {
            return "Based on the context provided, the answer is: This is a mock answer generated for demonstration purposes. In production, real LLM providers would provide accurate, context-aware answers.";
        }

        // Code explanation
        if (lowerPrompt.contains("explain") && lowerPrompt.contains("code")) {
            return "Code Explanation:\nThis code demonstrates a basic implementation using object-oriented principles. It includes proper error handling and follows best practices for maintainability.";
        }

        // Default response
        return "Mock LLM Response: I understand your request. In production, this would be processed by a real LLM provider (Anthropic, OpenAI, Ollama, etc.) to generate accurate, context-aware responses.";
    }

    /**
     * Estimate token count (rough approximation).
     *
     * @param text Text to estimate
     * @return Estimated token count
     */
    private int estimateTokens(final String text) {
        // Rough estimation: ~4 characters per token
        return Math.max(1, text.length() / 4);
    }
}
