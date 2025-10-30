# Step-by-Step Guide: Building a Simple Agent

This guide walks through creating a basic agent implementation from scratch using the Adentic Agent interface and AgenticBoot.

## Overview

We'll build an agent that:
1. Implements the core `Agent` interface
2. Processes tasks with simulated LLM responses
3. Tracks metadata (tokens, timing, model info)
4. Exposes REST API endpoints
5. Collects usage statistics

## Prerequisites

- Java 21+
- Maven 3.8+
- Understanding of agent concepts
- Basic REST API knowledge

## Step 1: Create Project Structure

```bash
mkdir -p agenticboot-simple-agent-example/src/main/java/com/example/agent
mkdir -p agenticboot-simple-agent-example/src/test/java/com/example/agent
cd agenticboot-simple-agent-example
```

## Step 2: Configure pom.xml

Create `pom.xml` with required dependencies:

```xml
<dependencies>
  <!-- AgenticBoot for ultra-fast startup -->
  <dependency>
    <groupId>dev.adeengineer</groupId>
    <artifactId>agent-boot</artifactId>
    <version>1.0.0-SNAPSHOT</version>
  </dependency>

  <!-- Adentic Core for Agent interface -->
  <dependency>
    <groupId>dev.adeengineer</groupId>
    <artifactId>adentic-core</artifactId>
    <version>1.0.0-SNAPSHOT</version>
  </dependency>

  <!-- Lombok for boilerplate reduction -->
  <dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <version>1.18.34</version>
    <scope>provided</scope>
  </dependency>

  <!-- JUnit 5 for testing -->
  <dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>5.10.2</version>
    <scope>test</scope>
  </dependency>
</dependencies>
```

## Step 3: Understand the Agent Interface

The `Agent` interface defines the contract for all agents:

```java
public interface Agent {
  String getName();                      // Agent identifier
  String getDescription();               // What the agent does
  List<String> getCapabilities();        // What it can do
  TaskResult executeTask(TaskRequest request);  // Main execution method
  AgentInfo getAgentInfo();             // Metadata for discovery
}
```

Key supporting classes:
- **TaskRequest**: Input (agent name, task description, context)
- **TaskResult**: Output (success/failure, output text, metadata, timing)
- **AgentInfo**: Metadata (name, description, capabilities)

## Step 4: Implement SimpleAgent

Create `src/main/java/com/example/agent/SimpleAgent.java`:

### 4.1 Class Setup

```java
@Slf4j
public class SimpleAgent implements Agent {
  private static final String AGENT_NAME = "SimpleAgent";
  private static final String AGENT_DESCRIPTION =
      "A simple agent that processes tasks with simulated LLM responses";

  private final AtomicInteger taskCounter = new AtomicInteger(0);
  private final AtomicInteger totalTokensUsed = new AtomicInteger(0);
```

**Why:**
- `@Slf4j`: Lombok annotation for logging
- `AtomicInteger`: Thread-safe counters for statistics
- Constants: Immutable agent metadata

### 4.2 Implement Metadata Methods

```java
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
      "question-answering",
      "summarization",
      "task-completion"
  );
}

@Override
public AgentInfo getAgentInfo() {
  return AgentInfo.of(getName(), getDescription(), getCapabilities());
}
```

**Why:**
- Simple, declarative metadata
- Capabilities list enables agent selection
- AgentInfo factory method for convenience

### 4.3 Implement Task Execution

```java
@Override
public TaskResult executeTask(final TaskRequest request) {
  final long startTime = System.currentTimeMillis();
  log.info("Executing task: {}", request.task());

  try {
    // 1. Simulate processing delay (50-150ms)
    final int processingTimeMs = 50 + (int) (Math.random() * 100);
    Thread.sleep(processingTimeMs);

    // 2. Generate response
    final String output = generateResponse(request.task(), request.context());

    // 3. Estimate token usage
    final int inputTokens = estimateTokens(request.task());
    final int outputTokens = estimateTokens(output);
    final int totalTokens = inputTokens + outputTokens;

    totalTokensUsed.addAndGet(totalTokens);
    taskCounter.incrementAndGet();

    // 4. Build metadata
    final Map<String, Object> metadata = new HashMap<>();
    metadata.put("model", "simulated-llm-1.0");
    metadata.put("inputTokens", inputTokens);
    metadata.put("outputTokens", outputTokens);
    metadata.put("totalTokens", totalTokens);
    metadata.put("taskNumber", taskCounter.get());

    final long durationMs = System.currentTimeMillis() - startTime;

    log.info("Task completed successfully in {}ms (tokens: {})", durationMs, totalTokens);

    // 5. Return success result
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
```

**Why:**
- **Timing**: Tracks execution duration
- **Logging**: Records task execution for debugging
- **Metadata**: Provides rich context (tokens, model, task number)
- **Error Handling**: Gracefully handles failures
- **Statistics**: Updates counters for tracking

### 4.4 Implement Response Generation

```java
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
```

**Why:**
- **Demonstration**: Shows agent behavior without real LLM
- **Extensible**: Easy to replace with actual LLM calls
- **Predictable**: Deterministic responses for testing

### 4.5 Implement Token Estimation

```java
private int estimateTokens(final String text) {
  if (text == null || text.isEmpty()) {
    return 0;
  }
  // Rough approximation: 1 token ≈ 4 characters
  return (int) Math.ceil(text.length() / 4.0);
}
```

**Why:**
- **Cost Tracking**: Estimate LLM costs
- **Simple**: Character-based approximation
- **Replaceable**: Can use actual tokenizer library

## Step 5: Create REST Controller

Create `src/main/java/com/example/agent/SimpleAgentController.java`:

```java
@RestController
public class SimpleAgentController {
  private final SimpleAgent agent;

  public SimpleAgentController() {
    this.agent = new SimpleAgent();
  }

  @Post("/task")
  public TaskResult executeTask(final TaskRequest request) {
    return agent.executeTask(request);
  }

  @Get("/info")
  public AgentInfo getInfo() {
    return agent.getAgentInfo();
  }

  @Get("/stats")
  public Map<String, Object> getStats() {
    return Map.of(
        "taskCount", agent.getTaskCount(),
        "totalTokensUsed", agent.getTotalTokensUsed(),
        "avgTokensPerTask",
            agent.getTaskCount() > 0
                ? (double) agent.getTotalTokensUsed() / agent.getTaskCount()
                : 0.0);
  }
}
```

**Why:**
- **@RestController**: AgenticBoot auto-discovers REST endpoints
- **@Post/@Get**: HTTP method annotations
- **Simple**: Direct delegation to agent
- **Statistics**: Exposes usage metrics

## Step 6: Create Application Entry Point

Create `src/main/java/com/example/agent/SimpleAgentApplication.java`:

```java
@Slf4j
public class SimpleAgentApplication {
  public static void main(final String[] args) {
    log.info("Starting SimpleAgent Application with AgenticBoot");

    AgentBoot.run(SimpleAgentApplication.class, args);

    log.info("SimpleAgent Application started successfully");
    log.info("Endpoints:");
    log.info("  POST http://localhost:8080/task - Execute a task");
    log.info("  GET  http://localhost:8080/info - Get agent information");
    log.info("  GET  http://localhost:8080/stats - Get agent statistics");
  }
}
```

**Why:**
- **AgentBoot.run()**: Ultra-fast startup (16x faster than Spring Boot)
- **Logging**: Shows startup progress
- **Helpful**: Lists available endpoints

## Step 7: Write Unit Tests

Create `src/test/java/com/example/agent/SimpleAgentTest.java`:

```java
class SimpleAgentTest {
  private SimpleAgent agent;

  @BeforeEach
  void setUp() {
    agent = new SimpleAgent();
  }

  @Test
  void testExecuteTaskSucceeds() {
    final TaskRequest request = TaskRequest.of("SimpleAgent", "What can you do?");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertEquals("SimpleAgent", result.agentName());
    assertNotNull(result.output());
  }

  @Test
  void testExecuteTaskReturnsMetadata() {
    final TaskRequest request = TaskRequest.of("SimpleAgent", "Hello!");
    final TaskResult result = agent.executeTask(request);

    assertNotNull(result.metadata());
    assertTrue(result.metadata().containsKey("model"));
    assertTrue(result.metadata().containsKey("totalTokens"));
    assertEquals("simulated-llm-1.0", result.metadata().get("model"));
  }

  @Test
  void testTaskCounterIncrements() {
    final int initialCount = agent.getTaskCount();
    agent.executeTask(TaskRequest.of("SimpleAgent", "Task 1"));
    assertEquals(initialCount + 1, agent.getTaskCount());
  }

  // ... more tests
}
```

**Why:**
- **Comprehensive**: Tests all agent functionality
- **Fast**: No external dependencies
- **Reliable**: Deterministic simulated responses

## Step 8: Build and Run

```bash
# Build the application
mvn clean package

# Run the application
java -jar target/agenticboot-simple-agent-example-1.0.0-SNAPSHOT.jar
```

**Expected output:**

```
[INFO] Starting SimpleAgent Application with AgenticBoot
[INFO] AgenticBoot server started on port 8080
[INFO] SimpleAgent Application started successfully
[INFO] Endpoints:
[INFO]   POST http://localhost:8080/task - Execute a task
[INFO]   GET  http://localhost:8080/info - Get agent information
[INFO]   GET  http://localhost:8080/stats - Get agent statistics
```

## Step 9: Test the Agent

```bash
# Get agent info
curl http://localhost:8080/info

# Execute a task
curl -X POST http://localhost:8080/task \
  -H "Content-Type: application/json" \
  -d '{"agentName":"SimpleAgent","task":"What can you do?"}'

# Get statistics
curl http://localhost:8080/stats
```

## Step 10: Understand the Results

### Agent Info Response

```json
{
  "name": "SimpleAgent",
  "description": "A simple agent that processes tasks with simulated LLM responses",
  "capabilities": [
    "text-generation",
    "question-answering",
    "summarization",
    "task-completion"
  ]
}
```

### Task Execution Response

```json
{
  "agentName": "SimpleAgent",
  "task": "What can you do?",
  "output": "I'm a simple agent that can process text, answer questions...",
  "metadata": {
    "model": "simulated-llm-1.0",
    "inputTokens": 4,
    "outputTokens": 23,
    "totalTokens": 27,
    "taskNumber": 1
  },
  "timestamp": "2025-10-24T10:30:45.123Z",
  "durationMs": 87,
  "success": true
}
```

### Statistics Response

```json
{
  "taskCount": 5,
  "totalTokensUsed": 342,
  "avgTokensPerTask": 68.4
}
```

## Key Takeaways

### Agent Pattern

- **Interface-based**: Implements standard `Agent` contract
- **Metadata-rich**: Provides capabilities, descriptions for discovery
- **Observable**: Exposes statistics and timing

### Task Execution

- **Request/Response**: Clean input/output model
- **Metadata**: Tracks tokens, model, timing
- **Error Handling**: Graceful failure with exceptions preserved

### AgenticBoot Benefits

- **Fast Startup**: ~50ms (vs ~800ms Spring Boot)
- **Low Memory**: ~32MB (vs ~100MB Spring Boot)
- **Simple**: Minimal configuration, auto-discovery

### Production Considerations

1. **Replace Simulation**: Use real LLM API (OpenAI, Anthropic, etc.)
2. **Add Rate Limiting**: Control LLM API costs
3. **Add Retry Logic**: Handle transient failures
4. **Add Monitoring**: Track success rates, latencies
5. **Add Caching**: Reduce redundant LLM calls

## Next Steps

1. **Agent with Tools**: Add tool-calling capabilities (calculator, search, etc.)
2. **Multi-Agent**: Build collaborative agent systems
3. **Real LLM Integration**: Connect to OpenAI, Anthropic, or local models
4. **Advanced Patterns**: Memory, planning, reflection

## Troubleshooting

### Build Issues

- **Lombok not working**: Ensure annotation processors configured in pom.xml
- **Tests fail**: Check Java version (requires Java 21+)

### Runtime Issues

- **Port 8080 in use**: Change port with `-Dport=8081`
- **OutOfMemory**: Increase heap size with `-Xmx512m`

### API Issues

- **404 Not Found**: Check controller annotations (`@RestController`, `@Post`, `@Get`)
- **400 Bad Request**: Verify JSON format matches TaskRequest structure

## References

- [Agent Interface](../../../../adentic-core/src/main/java/adeengineer/dev/agent/Agent.java)
- [TaskRequest](../../../../adentic-core/src/main/java/adeengineer/dev/agent/TaskRequest.java)
- [TaskResult](../../../../adentic-core/src/main/java/adeengineer/dev/agent/TaskResult.java)
- [AgenticBoot Documentation](../../README.md)
