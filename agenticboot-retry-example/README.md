# AgenticBoot Retry Logic Example

Complete example demonstrating production-ready retry logic with exponential backoff for resilient API calls.

## What This Demonstrates

✅ **Three retry strategies** - Fixed delay, exponential backoff, exponential + jitter
✅ **Automatic retry handling** - Transient failures handled transparently
✅ **Statistics tracking** - Success/failure rates, average attempts
✅ **Exception filtering** - Retry only on specific exceptions
✅ **Backoff strategies** - Growing delays prevent overwhelming failures

## Features

1. **Fixed Delay Retry** - Constant 1 second delay between attempts
2. **Exponential Backoff** - Growing delays: 100ms → 200ms → 400ms → 800ms
3. **Exponential + Jitter** - Random variance (prevents thundering herd problem)
4. **Max Attempts** - Configurable limit (default: 5 attempts)
5. **Exception Filtering** - Retry only IOException and TimeoutException

## Architecture

```
RetryApplication (@AgenticBootApplication)
├── RetryService (@Service)
│   ├── fixedDelayPolicy: RetryPolicy (1s delay)
│   ├── exponentialBackoffPolicy: RetryPolicy (100ms base, 2x multiplier)
│   └── jitterPolicy: RetryPolicy (100ms base, 20% jitter)
└── RetryController (@RestController)
    ├── POST /api/v1/fixed-retry - Fixed delay strategy
    ├── POST /api/v1/exponential-retry - Exponential backoff
    ├── POST /api/v1/jitter-retry - Exponential + jitter
    └── GET /api/v1/stats - Retry statistics
```

## Build and Run

### Build

```bash
mvn clean package
```

### Run

```bash
java -jar target/agenticboot-retry-example-1.0.0-SNAPSHOT.jar
```

## API Usage

### 1. Fixed Delay Retry (1s between attempts)

```bash
curl -X POST http://localhost:8080/api/v1/fixed-retry \
  -H "Content-Type: application/json" \
  -d '{"failureRate": 0.5}'
```

**Response (success after retries):**

```json
{
  "success": true,
  "result": "Success with fixed-delay retry",
  "error": null,
  "attempts": 3
}
```

**Response (exhausted retries):**

```json
{
  "success": false,
  "result": null,
  "error": "Simulated transient failure",
  "attempts": 5
}
```

### 2. Exponential Backoff Retry

```bash
curl -X POST http://localhost:8080/api/v1/exponential-retry \
  -H "Content-Type: application/json" \
  -d '{"failureRate": 0.7}'
```

Delay sequence: 100ms → 200ms → 400ms → 800ms → 1.6s (capped at 10s)

### 3. Exponential + Jitter Retry

```bash
curl -X POST http://localhost:8080/api/v1/jitter-retry \
  -H "Content-Type: application/json" \
  -d '{"failureRate": 0.6}'
```

Delay has ±20% randomness to prevent synchronized retries.

### 4. Get Statistics

```bash
curl http://localhost:8080/api/v1/stats
```

**Response:**

```json
{
  "fixedDelay": {
    "strategy": "Fixed Delay (1s)",
    "totalOperations": 10,
    "successful": 7,
    "failed": 3,
    "successRate": "70.0%",
    "avgAttempts": "2.3"
  },
  "exponentialBackoff": {
    "strategy": "Exponential Backoff (100ms base)",
    "totalOperations": 8,
    "successful": 6,
    "failed": 2,
    "successRate": "75.0%",
    "avgAttempts": "2.1"
  },
  "jitter": {
    "strategy": "Exponential + Jitter",
    "totalOperations": 12,
    "successful": 10,
    "failed": 2,
    "successRate": "83.3%",
    "avgAttempts": "1.8"
  }
}
```

## Code Examples

### Retry Policy Configuration

```java
// Fixed delay: 1 second between attempts
RetryPolicy fixedDelay = RetryPolicy.builder()
    .maxAttempts(5)
    .fixedDelay(Duration.ofSeconds(1))
    .retryOn(IOException.class, TimeoutException.class)
    .build();

// Exponential backoff: 100ms, 200ms, 400ms...
RetryPolicy exponential = RetryPolicy.builder()
    .maxAttempts(5)
    .exponentialBackoff(Duration.ofMillis(100), 2.0)
    .maxDelay(Duration.ofSeconds(10))
    .retryOn(IOException.class, TimeoutException.class)
    .build();

// Exponential with 20% jitter
RetryPolicy jitter = RetryPolicy.builder()
    .maxAttempts(5)
    .exponentialBackoffWithJitter(Duration.ofMillis(100), 2.0, 0.2)
    .maxDelay(Duration.ofSeconds(10))
    .retryOn(IOException.class, TimeoutException.class)
    .build();
```

### Execute with Retry

```java
String result = Retryable.execute(() -> {
    return httpClient.get("https://api.example.com/data");
}, retryPolicy);
```

## Use Cases

### 1. LLM API Resilience

```java
RetryPolicy llmRetry = RetryPolicy.builder()
    .maxAttempts(3)
    .exponentialBackoff(Duration.ofSeconds(1), 2.0)
    .retryOn(TimeoutException.class, ServiceUnavailableException.class)
    .build();

String response = Retryable.execute(() -> {
    return openAiProvider.generate(prompt);
}, llmRetry);
```

### 2. Database Connection Retry

```java
RetryPolicy dbRetry = RetryPolicy.builder()
    .maxAttempts(5)
    .exponentialBackoffWithJitter(Duration.ofMillis(500), 2.0, 0.3)
    .maxDelay(Duration.ofSeconds(30))
    .retryOn(SQLException.class, ConnectionException.class)
    .build();

Connection conn = Retryable.execute(() -> {
    return dataSource.getConnection();
}, dbRetry);
```

### 3. External HTTP API Calls

```java
RetryPolicy httpRetry = RetryPolicy.builder()
    .maxAttempts(4)
    .exponentialBackoff(Duration.ofMillis(200), 2.0)
    .retryOn(SocketTimeoutException.class, ConnectException.class)
    .ignoreOn(IllegalArgumentException.class) // Don't retry client errors
    .build();

ApiResponse response = Retryable.execute(() -> {
    return httpClient.call(endpoint);
}, httpRetry);
```

## Backoff Strategy Comparison

|         Strategy         |    Delays (ms)     |      Use Case       |             Pros              |           Cons            |
|--------------------------|--------------------|---------------------|-------------------------------|---------------------------|
| **Fixed**                | 1000, 1000, 1000   | Simple, predictable | Easy to reason about          | Can overwhelm on recovery |
| **Exponential**          | 100, 200, 400, 800 | Load shedding       | Backs off gracefully          | Thundering herd problem   |
| **Exponential + Jitter** | 80, 220, 360, 840  | Production systems  | Prevents synchronized retries | Slightly more complex     |

## Files

```
agenticboot-retry-example/
├── pom.xml                      # Maven dependencies
├── README.md                    # This file
└── src/main/java/com/example/retry/
    ├── RetryApplication.java    # Main application
    ├── RetryService.java        # Retry policy management
    └── RetryController.java     # REST API demonstrating retries
```

## References

- [Retry Logic Design](../../../doc/cross-cutting-concerns-implementation.md#2-retry-logic---complete)
- [RetryPolicy Interface](../../../adentic-core/src/main/java/dev/adeengineer/retry/RetryPolicy.java)
- [Retryable Utility](../../../adentic-core/src/main/java/dev/adeengineer/retry/Retryable.java)
- [BackoffStrategy](../../../adentic-core/src/main/java/dev/adeengineer/retry/BackoffStrategy.java)
