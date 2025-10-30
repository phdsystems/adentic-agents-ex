# AgenticBoot Simple Agent Example

A basic agent implementation demonstrating the core Agent interface with simulated LLM responses.

## What This Example Demonstrates

- **Agent Interface Implementation**: Complete implementation of the `Agent` interface
- **Task Execution**: Processing tasks with simulated LLM responses
- **Metadata Tracking**: Token usage, model information, and timing metrics
- **REST API**: HTTP endpoints for agent interaction
- **Statistics**: Task counting and token usage tracking
- **AgenticBoot**: Ultra-fast startup (16x faster than Spring Boot, 68% less memory)

## Quick Start

### Build and Run

```bash
# Build the example
mvn clean package

# Run the application
java -jar target/agenticboot-simple-agent-example-1.0.0-SNAPSHOT.jar
```

The application starts on `http://localhost:8080`

### Try It Out

```bash
# Get agent information
curl http://localhost:8080/info

# Execute a task
curl -X POST http://localhost:8080/task \
  -H "Content-Type: application/json" \
  -d '{"agentName":"SimpleAgent","task":"What can you do?"}'

# Get statistics
curl http://localhost:8080/stats
```

## API Endpoints

### GET /info

Get agent information (name, description, capabilities).

**Response:**

```json
{
  "name": "SimpleAgent",
  "description": "A simple agent that processes tasks with simulated LLM responses",
  "capabilities": [
    "text-generation",
    "question-answering",
    "summarization",
    "task-completion"
  ],
  "outputFormat": null
}
```

### POST /task

Execute a task with the agent.

**Request:**

```json
{
  "agentName": "SimpleAgent",
  "task": "What can you do?",
  "context": {
    "key": "value"
  }
}
```

**Response:**

```json
{
  "agentName": "SimpleAgent",
  "task": "What can you do?",
  "output": "I'm a simple agent that can process text, answer questions, summarize content, and complete various tasks.",
  "metadata": {
    "model": "simulated-llm-1.0",
    "inputTokens": 4,
    "outputTokens": 23,
    "totalTokens": 27,
    "taskNumber": 1
  },
  "timestamp": "2025-10-24T10:30:45.123Z",
  "durationMs": 87,
  "success": true,
  "errorMessage": null,
  "exception": null
}
```

### GET /stats

Get agent statistics (tasks processed, tokens used).

**Response:**

```json
{
  "taskCount": 5,
  "totalTokensUsed": 342,
  "avgTokensPerTask": 68.4
}
```

## How It Works

### SimpleAgent Class

Implements the `Agent` interface with five key methods:

```java
public interface Agent {
  String getName();
  String getDescription();
  List<String> getCapabilities();
  TaskResult executeTask(TaskRequest request);
  AgentInfo getAgentInfo();
}
```

### Task Execution Flow

1. **Receive Request**: TaskRequest with agent name, task description, and optional context
2. **Process Task**: Simulates LLM processing (50-150ms delay)
3. **Generate Response**: Keyword-based responses for demonstration
4. **Track Metadata**: Records tokens, model info, timing
5. **Return Result**: TaskResult with output, metadata, and status

### Token Estimation

Simulates token usage with rough approximation (1 token ≈ 4 characters):
- Input tokens: Estimated from task description
- Output tokens: Estimated from generated response
- Total tokens: Input + output

### Response Generation

The agent provides keyword-based responses:
- **"hello"** → Greeting response
- **"what you do"** → Capability description
- **"summarize"** → Summary response
- **"help"** → Help information
- **Default** → Generic processed task response

## Architecture

```
SimpleAgentApplication
    ↓
AgenticBoot.run()
    ↓
SimpleAgentController
    ↓
SimpleAgent (implements Agent)
    ↓
TaskResult (with metadata)
```

## Configuration

The example uses default AgenticBoot configuration:
- **Port**: 8080
- **Host**: localhost
- **Thread Pool**: Optimized for fast startup
- **Memory**: 68% less than Spring Boot equivalent

## Testing

Run the comprehensive test suite:

```bash
mvn test
```

Tests verify:
- Agent metadata (name, description, capabilities)
- Task execution and response generation
- Metadata tracking (tokens, model info)
- Statistics accumulation
- Concurrent task handling

## Real-World Usage

This example uses **simulated** LLM responses. In production, replace the `generateResponse()` method with actual LLM API calls:

```java
// Example: Replace with OpenAI API
private String generateResponse(String task, Map<String, Object> context) {
  return openAIClient.chat()
    .completions()
    .create(ChatCompletionRequest.builder()
      .model("gpt-4")
      .messages(List.of(new ChatMessage("user", task)))
      .build())
    .choices()
    .get(0)
    .message()
    .content();
}
```

## Performance

AgenticBoot provides significant performance benefits:
- **Startup Time**: ~50ms (vs ~800ms Spring Boot)
- **Memory Usage**: ~32MB (vs ~100MB Spring Boot)
- **Request Latency**: <1ms overhead (vs ~5ms Spring Boot)

## Next Steps

1. **Agent with Tools**: See `agenticboot-agent-with-tools-example` for tool-calling agents
2. **Multi-Agent**: See `agenticboot-multi-agent-example` for agent collaboration
3. **Real LLM**: Integrate with OpenAI, Anthropic, or other LLM providers
4. **Rate Limiting**: Add `agenticboot-rate-limiting-example` patterns
5. **Retry Logic**: Add `agenticboot-retry-example` patterns for resilience

## License

Apache License 2.0

## See Also

- [Step-by-Step Guide](step-by-step-guide.md) - Detailed implementation walkthrough
- [AgenticBoot Documentation](../../README.md) - Framework overview
- [Agent Interface](../../../../adentic-core/src/main/java/adeengineer/dev/agent/Agent.java) - Core interface
