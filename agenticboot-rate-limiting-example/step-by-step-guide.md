# Step-by-Step Guide: Rate Limiting Example

Get started with the AgenticBoot Rate Limiting example in under 5 minutes.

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
cd adentic-core/boot-examples/agenticboot-rate-limiting-example
```

### 2. Build the Project

```bash
mvn clean package
```

This creates an executable JAR with all dependencies included.

### 3. Run the Application

```bash
java -jar target/agenticboot-rate-limiting-example-1.0.0-SNAPSHOT.jar
```

You should see:

```
INFO  AgenticApplication - Starting AgenticBoot application...
INFO  RateLimitService - Initialized standard rate limiter: 10 RPM
INFO  RateLimitService - Initialized premium rate limiter: 100 RPM
INFO  RateLimitService - Initialized burst rate limiter: 5 RPS
INFO  AgenticApplication - Application started on port 8080
```

## Try It Out

### Test Standard Tier (10 requests/minute)

Open a new terminal and run:

```bash
curl http://localhost:8080/api/v1/standard/process
```

**Expected response:**

```json
{
  "success": true,
  "tier": "STANDARD",
  "message": "Request processed successfully",
  "rateLimitInfo": {
    "permitsAcquired": 1,
    "permitsRejected": 0,
    "successRate": 100.0
  }
}
```

### Trigger Rate Limiting

Run 15 requests quickly to exceed the 10 RPM limit:

```bash
for i in {1..15}; do
  curl http://localhost:8080/api/v1/standard/process
  echo ""
done
```

**You'll see rate limit responses** after the 10th request:

```json
{
  "success": false,
  "tier": "STANDARD",
  "message": "Rate limit exceeded",
  "rateLimitInfo": {
    "permitsAcquired": 10,
    "permitsRejected": 5,
    "successRate": 66.67
  }
}
```

### View Statistics

```bash
curl http://localhost:8080/api/v1/stats
```

**Response:**

```json
{
  "standardTier": {
    "permitsAcquired": 10,
    "permitsRejected": 5,
    "permitsAvailable": 0,
    "lastRefillTime": "2025-10-24T...",
    "successRate": 66.67,
    "rejectionRate": 33.33
  },
  "premiumTier": { ... },
  "burstTier": { ... }
}
```

## What's Next?

- **Try other tiers**: Premium (`/api/v1/premium/process`) and Burst (`/api/v1/burst/process`)
- **Test scenarios**: See `README.md` for burst handling, gradual recovery, and tier comparisons
- **Understand the code**: Check out `RateLimitService.java` to see how rate limiting is implemented
- **Production usage**: Review the configuration examples in `README.md`

## Need More Details?

See the full [README.md](README.md) for:
- Complete API documentation
- Advanced test scenarios
- Code examples
- Production deployment guidance
- Performance benchmarks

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

**Application won't start?**

```bash
# Check Java version
java -version  # Must be 21+
```
