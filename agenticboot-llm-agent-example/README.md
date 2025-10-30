# AgenticBoot LLM Agent Example

Agent that performs LLM-powered natural language processing tasks, demonstrating integration between the Agent interface and TextGenerationProvider.

## Features

- Natural language task processing with LLM integration
- 7 operation types: generate, analyze, summarize, translate, extract, question answering, code explanation
- REST API for LLM operations
- Comprehensive test coverage (29 unit tests)
- Token usage tracking and cost monitoring
- MockTextGenerationProvider for testing without API costs

## Quick Start

```bash
# Build
mvn clean package

# Run
java -jar target/agenticboot-llm-agent-example-1.0.0-SNAPSHOT.jar
```

## REST API

### Execute Task

```bash
curl -X POST http://localhost:8080/task \
  -H "Content-Type: application/json" \
  -d '{"agentName":"LLMAgent","task":"generate a poem about programming"}'
```

### Get Statistics

```bash
curl http://localhost:8080/stats
```

### Agent Info

```bash
curl http://localhost:8080/info
```

### Provider Info

```bash
curl http://localhost:8080/provider
```

## Natural Language Operations

**Generate Text:**

```
- "generate a poem about AI"
- "generate code for Hello World"
- "generate a story about robots"
```

**Analyze Text:**

```
- "analyze sentiment of: I love this framework!"
- "analyze complexity of: This is a test"
```

**Summarize Text:**

```
- "summarize this text: [long text...]"
```

**Translate Text:**

```
- "translate to Spanish: Hello world"
- "translate to French: Good morning"
```

**Extract Information:**

```
- "extract entities from: John lives in San Francisco"
```

**Answer Questions:**

```
- "What is Java?"
- "How does LLM inference work?"
```

**Explain Code:**

```
- "explain code: int x = 5"
```

## Architecture

**LLMAgent.java** - Core agent implementation
- Implements Agent interface
- Uses TextGenerationProvider for LLM inference
- Natural language task parsing
- Token usage tracking (task count, total tokens, average)
- Adaptive temperature based on task type
- Generate: 0.8 (creative)
- Analyze: 0.3 (factual)
- Translate: 0.2 (accurate)
- Default: 0.7 (balanced)

**LLMAgentController.java** - REST API layer
- POST /task - Execute LLM-powered tasks
- GET /info - Agent information
- GET /stats - Usage statistics
- GET /provider - LLM provider information

**LLMAgentApplication.java** - Main application
- @AgenticBootApplication entry point
- Ultra-fast startup (16x faster than Spring Boot)
- 68% less memory usage

**MockTextGenerationProvider.java** - Mock provider for testing
- Simulates LLM responses without API costs
- Keyword-based response generation
- Token usage estimation
- Always healthy (no network calls)

## Example Usage

### Generate a Poem

```bash
curl -X POST http://localhost:8080/task \
  -H "Content-Type: application/json" \
  -d '{"agentName":"LLMAgent","task":"generate a poem about programming"}'
```

Response:

```json
{
  "agentName": "LLMAgent",
  "task": "generate a poem about programming",
  "output": "Roses are red,\nViolets are blue,\nMock LLM responses,\nAre simple but true.",
  "success": true,
  "metadata": {
    "provider": "mock",
    "model": "mock-gpt-4",
    "promptTokens": 25,
    "completionTokens": 30,
    "totalTokens": 55,
    "taskNumber": 1,
    "durationMs": 120
  },
  "durationMs": 120
}
```

### Analyze Sentiment

```bash
curl -X POST http://localhost:8080/task \
  -H "Content-Type: application/json" \
  -d '{"agentName":"LLMAgent","task":"analyze sentiment of: I love this framework!"}'
```

### Get Statistics

```bash
curl http://localhost:8080/stats
```

Response:

```json
{
  "taskCount": 5,
  "totalTokensUsed": 275,
  "averageTokensPerTask": 55.0,
  "provider": "mock",
  "model": "mock-gpt-4",
  "providerHealthy": true
}
```

## Testing

29 comprehensive unit tests covering:
- Agent metadata verification
- Task routing (all 7 operation types)
- Token usage tracking
- Statistics tracking
- Metadata verification
- Error handling
- Task isolation

Run tests:

```bash
mvn test
```

## Production Considerations

- **Replace MockTextGenerationProvider:** Use real text generation providers (Anthropic, OpenAI, Ollama)

  ```java
  // Production example with real provider
  TextGenerationProvider provider = new AnthropicTextGenerationProvider(apiKey, "claude-3-5-sonnet-20241022", objectMapper);
  LLMAgent agent = new LLMAgent(provider);
  ```
- **Rate Limiting:** Implement rate limits to control API costs
- **Retry Logic:** Add retry logic for transient failures
- **Caching:** Cache responses for repeated queries
- **Monitoring:** Track token usage, costs, and response times
- **Error Handling:** Implement graceful degradation for API failures

## Integration with Real Text Generation Providers

The LLMAgent works with any TextGenerationProvider implementation. To use real providers:

### Anthropic Claude

```java
import dev.adeengineer.adentic.providers.inference.text.AnthropicTextGenerationProvider;
import com.fasterxml.jackson.databind.ObjectMapper;

TextGenerationProvider provider = new AnthropicTextGenerationProvider(
    System.getenv("ANTHROPIC_API_KEY"),
    "claude-3-5-sonnet-20241022",
    new ObjectMapper()
);
LLMAgent agent = new LLMAgent(provider);
```

### OpenAI GPT

```java
import dev.adeengineer.adentic.providers.inference.text.OpenAITextGenerationProvider;
import com.fasterxml.jackson.databind.ObjectMapper;

TextGenerationProvider provider = new OpenAITextGenerationProvider(
    System.getenv("OPENAI_API_KEY"),
    "gpt-4-turbo-preview",
    new ObjectMapper()
);
LLMAgent agent = new LLMAgent(provider);
```

### Ollama (Local)

```java
import dev.adeengineer.adentic.providers.inference.text.OllamaTextGenerationProvider;
import com.fasterxml.jackson.databind.ObjectMapper;

TextGenerationProvider provider = new OllamaTextGenerationProvider(
    "http://localhost:11434",
    "qwen2.5:0.5b",
    new ObjectMapper()
);
LLMAgent agent = new LLMAgent(provider);
```

## Dependencies

- **agent-boot** (1.0.0-SNAPSHOT) - AgenticBoot framework
- **adentic-core** (1.0.0-SNAPSHOT) - Core Agent and TextGenerationProvider interfaces
- **JUnit 5** (5.10.2) - Testing framework
- **Lombok** (1.18.34) - Boilerplate reduction
- **Jackson** (2.15.2) - JSON processing for provider implementations

## Related Examples

- **agenticboot-simple-agent-example** - Basic agent implementation
- **agenticboot-agent-with-tools-example** - Tool-calling agent
- **agenticboot-container-agent-example** - Container management agent

## License

Part of the Adentic Framework
