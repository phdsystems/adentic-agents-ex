# Step-by-Step Guide: Retry Logic Example

Get started with the AgenticBoot Retry Logic example in under 5 minutes.

## Prerequisites

- **Java 21** or higher
- **Maven 3.8+**

Verify your setup:

```bash
java -version   # Should show Java 21+
mvn -version    # Should show Maven 3.8+
```

## Quick Start

### 1. Navigate to the Example

```bash
cd adentic-core/boot-examples/agenticboot-retry-example
```

### 2. Build the Project

```bash
mvn clean package
```

This creates an executable JAR with all dependencies included.

### 3. Run the Application

```bash
java -jar target/agenticboot-retry-example-1.0.0-SNAPSHOT.jar
```

You should see:

```
INFO  AgenticApplication - Starting AgenticBoot application...
INFO  RetryService - Initialized retry policies
INFO  RetryService - Fixed Delay: 5 attempts, 1s delay
INFO  RetryService - Exponential Backoff: 5 attempts, 100ms → 1.6s
INFO  RetryService - Exponential with Jitter: 5 attempts, 100ms → 1.6s (20% jitter)
INFO  AgenticApplication - Application started on port 8080
```

## Try It Out

### Test Fixed Delay Strategy

Open a new terminal and run:

```bash
curl http://localhost:8080/api/v1/retry/fixed
```

**Expected response (after several retries):**

```json
{
  "success": true,
  "strategy": "FIXED_DELAY",
  "message": "Operation succeeded after retries",
  "attempts": 3,
  "totalTimeMs": 2150,
  "retryDelays": [1000, 1000]
}
```

**What happened:**
- The service simulates a 50% failure rate
- Fixed delay retries every 1 second
- Typically succeeds after 2-3 attempts

### Test Exponential Backoff

```bash
curl http://localhost:8080/api/v1/retry/exponential
```

**Expected response:**

```json
{
  "success": true,
  "strategy": "EXPONENTIAL_BACKOFF",
  "message": "Operation succeeded after retries",
  "attempts": 4,
  "totalTimeMs": 750,
  "retryDelays": [100, 200, 400]
}
```

**What happened:**
- Delays increase exponentially: 100ms → 200ms → 400ms → 800ms
- Faster initial retries for transient errors
- Slower retries to avoid overwhelming failing services

### Test Exponential with Jitter

```bash
curl http://localhost:8080/api/v1/retry/jitter
```

**Expected response:**

```json
{
  "success": true,
  "strategy": "EXPONENTIAL_WITH_JITTER",
  "message": "Operation succeeded after retries",
  "attempts": 2,
  "totalTimeMs": 95,
  "retryDelays": [85]
}
```

**What happened:**
- Similar to exponential backoff, but adds randomness (jitter)
- Prevents thundering herd problem (many clients retrying simultaneously)
- Delays vary: 80-120ms, 160-240ms, 320-480ms, etc.

### View Statistics

```bash
curl http://localhost:8080/api/v1/retry/stats
```

**Response:**

```json
{
  "fixedDelay": {
    "totalAttempts": 12,
    "successfulOperations": 4,
    "failedOperations": 0,
    "averageAttempts": 3.0,
    "averageTimeMs": 2125.5
  },
  "exponentialBackoff": {
    "totalAttempts": 15,
    "successfulOperations": 5,
    "failedOperations": 0,
    "averageAttempts": 3.0,
    "averageTimeMs": 525.2
  },
  "exponentialWithJitter": {
    "totalAttempts": 8,
    "successfulOperations": 4,
    "failedOperations": 0,
    "averageAttempts": 2.0,
    "averageTimeMs": 112.8
  }
}
```

## Compare Strategies

Run each strategy multiple times to see the differences:

```bash
# Fixed delay (slower but predictable)
for i in {1..5}; do curl http://localhost:8080/api/v1/retry/fixed; echo ""; done

# Exponential backoff (faster recovery)
for i in {1..5}; do curl http://localhost:8080/api/v1/retry/exponential; echo ""; done

# Exponential with jitter (best for distributed systems)
for i in {1..5}; do curl http://localhost:8080/api/v1/retry/jitter; echo ""; done
```

**Observations:**
- **Fixed Delay**: Consistent timing, but slower overall
- **Exponential Backoff**: Faster for transient errors, but can synchronized retries
- **Exponential with Jitter**: Best balance - fast recovery + avoids thundering herd

## What's Next?

- **Test failure scenarios**: See `README.md` for testing max attempts exceeded
- **Understand the code**: Check out `RetryService.java` to see retry policies in action
- **Production usage**: Review retry policy configuration in `README.md`
- **Integration patterns**: See how to combine retry with rate limiting

## Need More Details?

See the full [README.md](README.md) for:
- Complete API documentation
- Advanced retry scenarios
- Code examples with different configurations
- Best practices for production
- Comparison of retry strategies

## Troubleshooting

**Port 8080 already in use?**

```bash
# Find and kill the process using port 8080
lsof -ti:8080 | xargs kill -9
```

**Build failures?**

```bash
# Clean Maven cache and rebuild
mvn clean install -U
```

**All operations failing immediately?**

This is expected behavior - the service has a 50% simulated failure rate. Just retry the request, and it should succeed after 2-3 attempts (handled automatically by the retry logic).
