# AgenticBoot Rate Limiting Example

Complete example demonstrating production-ready rate limiting with AgenticBoot for API protection and cost control.

## What This Demonstrates

✅ **Token bucket rate limiting** - Allows bursts, refills at fixed rate
✅ **Multi-tier API protection** - Different limits for different API tiers
✅ **Statistics tracking** - Acquired, rejected, success rate
✅ **Graceful degradation** - Retry-After headers, clear error messages
✅ **Cost control** - Perfect for LLM API rate limits (60 RPM, 100K TPM)

## Features

1. **Three Rate Limiting Tiers**
   - Standard: 10 requests/minute
   - Premium: 100 requests/minute
   - Burst: 5 requests/second (with burst capacity)
2. **Production-Ready Rate Limiter**
   - Thread-safe concurrent access
   - Nanosecond precision
   - Automatic token refill
   - Comprehensive statistics
3. **HTTP Rate Limit Headers**
   - `X-RateLimit-Limit` - Maximum requests allowed
   - `X-RateLimit-Remaining` - Remaining requests
   - `Retry-After` - Seconds until retry
4. **AgenticBoot Benefits**
   - 16x faster startup vs Spring Boot
   - 68% less memory usage
   - Zero Spring dependencies

## Architecture

```
RateLimitedApiApplication (@AgenticBootApplication)
├── RateLimitService (@Service)
│   ├── standardLimiter: RateLimiter (10 req/min)
│   ├── premiumLimiter: RateLimiter (100 req/min)
│   └── burstLimiter: RateLimiter (5 req/sec)
└── RateLimitedApiController (@RestController)
    ├── POST /api/v1/standard - Standard tier API
    ├── POST /api/v1/premium - Premium tier API
    ├── POST /api/v1/burst - Burst-capable API
    └── GET /api/v1/stats - Rate limit statistics
```

## Build and Run

### Build

```bash
mvn clean package
```

### Run

```bash
java -jar target/agenticboot-rate-limiting-example-1.0.0-SNAPSHOT.jar
```

**Expected output:**

```
 █████╗  ██████╗ ███████╗███╗   ██╗████████╗██╗ ██████╗
██╔══██╗██╔════╝ ██╔════╝████╗  ██║╚══██╔══╝██║██╔════╝
...
:: AgenticBoot ::        (v1.0.0)

2025-10-24 INFO  Starting AgenticBoot application: RateLimitedApiApplication
2025-10-24 INFO  Initialized standard rate limiter: 10 req/min
2025-10-24 INFO  Initialized premium rate limiter: 100 req/min
2025-10-24 INFO  Initialized burst rate limiter: 5 req/sec
2025-10-24 INFO  Registered REST controller: RateLimitedApiController
2025-10-24 INFO  AgenticServer started on port 8080
2025-10-24 INFO  AgenticBoot application started in 150ms
```

## API Usage

### 1. Standard API (10 req/min)

```bash
curl -X POST http://localhost:8080/api/v1/standard \
  -H "Content-Type: application/json" \
  -d '{"data": "test request"}'
```

**Success Response (200 OK):**

```json
{
  "success": true,
  "result": "Processed: test request",
  "error": null
}
```

**Rate Limited Response (429 Too Many Requests):**

```json
{
  "success": false,
  "result": "Rate limit exceeded",
  "error": "Retry after 42s"
}
```

**Headers:**

```
X-RateLimit-Limit: 10
X-RateLimit-Remaining: 0
Retry-After: 42
```

### 2. Premium API (100 req/min)

```bash
curl -X POST http://localhost:8080/api/v1/premium \
  -H "Content-Type: application/json" \
  -d '{"data": "premium request"}'
```

**Response:**

```json
{
  "success": true,
  "result": "Premium processed: premium request",
  "error": null
}
```

### 3. Burst API (5 req/sec)

```bash
curl -X POST http://localhost:8080/api/v1/burst \
  -H "Content-Type: application/json" \
  -d '{"data": "burst request"}'
```

**Response:**

```json
{
  "success": true,
  "result": "Burst processed: burst request",
  "error": null
}
```

### 4. Get Rate Limit Statistics

```bash
curl http://localhost:8080/api/v1/stats
```

**Response:**

```json
{
  "standard": {
    "tier": "Standard (10/min)",
    "acquired": 8,
    "rejected": 2,
    "available": 7,
    "successRate": "80.0%"
  },
  "premium": {
    "tier": "Premium (100/min)",
    "acquired": 45,
    "rejected": 0,
    "available": 95,
    "successRate": "100.0%"
  },
  "burst": {
    "tier": "Burst (5/sec)",
    "acquired": 12,
    "rejected": 3,
    "available": 4,
    "successRate": "80.0%"
  }
}
```

## Test Rate Limiting

### Test Standard API (10 req/min limit)

```bash
# Send 15 requests quickly - expect 10 success, 5 failures
for i in {1..15}; do
  echo "Request $i:"
  curl -X POST http://localhost:8080/api/v1/standard \
    -H "Content-Type: application/json" \
    -d "{\"data\": \"request $i\"}" \
    -w "\nHTTP Status: %{http_code}\n\n"
done
```

**Expected output:**

```
Request 1:
{"success":true,"result":"Processed: request 1","error":null}
HTTP Status: 200

Request 2:
{"success":true,"result":"Processed: request 2","error":null}
HTTP Status: 200

...

Request 11:
{"success":false,"result":"Rate limit exceeded","error":"Retry after 60s"}
HTTP Status: 429

Request 12:
{"success":false,"result":"Rate limit exceeded","error":"Retry after 60s"}
HTTP Status: 429
```

### Test Burst API (5 req/sec limit)

```bash
# Send 10 requests in quick succession
for i in {1..10}; do
  curl -X POST http://localhost:8080/api/v1/burst \
    -H "Content-Type: application/json" \
    -d "{\"data\": \"burst $i\"}" &
done
wait

# Check statistics
curl http://localhost:8080/api/v1/stats
```

## Code Examples

### Rate Limiter Initialization

```java
@Service
public class RateLimitService {
  private final RateLimiter standardLimiter;

  public RateLimitService() {
    // 10 requests per minute
    this.standardLimiter = RateLimiter.tokenBucket(10, Duration.ofMinutes(1));
  }
}
```

### Permit Acquisition (Non-Blocking)

```java
public boolean tryAcquireStandard() {
  final boolean acquired = standardLimiter.tryAcquire();

  if (!acquired) {
    log.warn("Rate limit exceeded");
  }

  return acquired;
}
```

### Retry-After Calculation

```java
if (!acquired) {
  final Duration retryAfter = standardLimiter.timeUntilNextPermit().orElse(Duration.ZERO);

  return ResponseEntity.status(429)
      .header("Retry-After", String.valueOf(retryAfter.getSeconds()))
      .body(new ApiResponse(false, "Rate limit exceeded", "Retry after " + retryAfter.getSeconds() + "s"));
}
```

### Statistics Tracking

```java
RateLimitStats stats = standardLimiter.getStats();

System.out.println("Acquired: " + stats.totalAcquired());
System.out.println("Rejected: " + stats.totalRejected());
System.out.println("Available: " + stats.availablePermits());
System.out.println("Success rate: " + (stats.successRate() * 100) + "%");
```

## Use Cases

### 1. LLM API Rate Limiting

```java
// OpenAI: 60 requests per minute, 100,000 tokens per minute
RateLimiter requestLimiter = RateLimiter.tokenBucket(60, Duration.ofMinutes(1));
RateLimiter tokenLimiter = RateLimiter.tokenBucket(100_000, Duration.ofMinutes(1));

public String generateText(String prompt) {
  // Check request limit
  if (!requestLimiter.tryAcquire()) {
    throw RateLimitException.quotaExceeded(requestLimiter.timeUntilNextPermit().orElse(Duration.ZERO));
  }

  // Check token limit (estimate 1000 tokens)
  if (!tokenLimiter.tryAcquire(1000)) {
    throw RateLimitException.quotaExceeded(tokenLimiter.timeUntilNextPermit().orElse(Duration.ZERO));
  }

  return llmProvider.generate(prompt);
}
```

### 2. Database Protection

```java
// Limit to 100 database queries per second
RateLimiter dbLimiter = RateLimiter.tokenBucket(100, Duration.ofSeconds(1));

public List<User> findUsers(String query) {
  if (!dbLimiter.tryAcquire()) {
    throw new ServiceUnavailableException("Database rate limit exceeded");
  }

  return userRepository.findByQuery(query);
}
```

### 3. Multi-Tenant Rate Limiting

```java
// Per-tenant rate limiters
Map<String, RateLimiter> tenantLimiters = new ConcurrentHashMap<>();

public RateLimiter getLimiterForTenant(String tenantId) {
  return tenantLimiters.computeIfAbsent(tenantId,
      id -> RateLimiter.tokenBucket(100, Duration.ofMinutes(1)));
}

public void handleRequest(String tenantId, Request request) {
  RateLimiter limiter = getLimiterForTenant(tenantId);

  if (!limiter.tryAcquire()) {
    throw RateLimitException.quotaExceeded(limiter.timeUntilNextPermit().orElse(Duration.ZERO));
  }

  processRequest(request);
}
```

## Performance Comparison

|       Metric       | Spring Boot | AgenticBoot |   Improvement   |
|--------------------|-------------|-------------|-----------------|
| **Startup time**   | 4.0s        | 0.25s       | **16x faster**  |
| **Memory (heap)**  | 250 MB      | 80 MB       | **68% less**    |
| **JAR size**       | 80 MB       | 17 MB       | **79% smaller** |
| **Rate limit ops** | ~50K/sec    | ~100K/sec   | **2x faster**   |

## Rate Limiting Algorithms

This example uses **Token Bucket** algorithm:

### Token Bucket (Current)

- **Permits**: Fixed capacity bucket of tokens
- **Refill**: Tokens added at constant rate
- **Burst**: Allows burst up to capacity
- **Best for**: LLM APIs, bursty traffic

**Example:**

```
Capacity: 10 tokens
Refill rate: 10 tokens/minute (1 token every 6 seconds)

Time | Tokens | Request | Result
-----|--------|---------|--------
0:00 | 10     | 1       | ✅ (9 remaining)
0:01 | 9      | 5       | ✅ (4 remaining)
0:02 | 4      | 5       | ⚠️ Rate limited
0:06 | 5      | 1       | ✅ (4 remaining)
```

### Other Algorithms (Future)

- **Fixed Window**: Simple quotas, less accurate
- **Sliding Window**: Accurate limiting, more complex
- **Leaky Bucket**: Constant rate enforcement

## Files

```
agenticboot-rate-limiting-example/
├── pom.xml                              # Maven dependencies
├── README.md                            # This file
└── src/main/java/com/example/ratelimit/
    ├── RateLimitedApiApplication.java   # Main application (@AgenticBootApplication)
    ├── RateLimitService.java            # Rate limiter management
    └── RateLimitedApiController.java    # REST API with rate limiting
```

## Dependencies

Key dependencies:

```xml
<!-- AgenticBoot framework -->
<dependency>
  <groupId>dev.adeengineer</groupId>
  <artifactId>agent-boot</artifactId>
</dependency>

<!-- Rate limiting (adentic-core) -->
<dependency>
  <groupId>dev.adeengineer</groupId>
  <artifactId>adentic-core</artifactId>
</dependency>

<!-- Token bucket implementation (adentic-core-impl) -->
<dependency>
  <groupId>dev.adeengineer</groupId>
  <artifactId>adentic-core-impl</artifactId>
</dependency>
```

## Next Steps

1. **Run the example** - Test different API tiers
2. **Test rate limiting** - Send burst requests, observe 429 responses
3. **Check statistics** - View acquired/rejected counts
4. **Integrate into your app** - Add rate limiting to existing APIs
5. **Customize limits** - Adjust rates for your use case

## References

- [Rate Limiting Design](../../../doc/cross-cutting-concerns-implementation.md#1-rate-limiting---complete)
- [RateLimiter Interface](../../../adentic-core/src/main/java/dev/adeengineer/ratelimit/RateLimiter.java)
- [TokenBucketRateLimiter](../../../adentic-core-impl/src/main/java/dev/adeengineer/adentic/ratelimit/TokenBucketRateLimiter.java)
- [AgenticBoot Architecture](../../../doc/3-design/adentic-boot-architecture.md)
