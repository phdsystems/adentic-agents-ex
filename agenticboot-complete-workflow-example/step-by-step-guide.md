# Step-by-Step Guide: Complete RAG Workflow Example

Get started with the AgenticBoot Complete RAG Workflow in under 5 minutes.

This example demonstrates a production-ready RAG (Retrieval-Augmented Generation) system integrating rate limiting, retry logic, and vector database operations.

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
cd adentic-core/boot-examples/agenticboot-complete-workflow-example
```

### 2. Build the Project

```bash
mvn clean package
```

This creates an executable JAR with all dependencies included.

### 3. Run the Application

```bash
java -jar target/agenticboot-complete-workflow-example-1.0.0-SNAPSHOT.jar
```

You should see:

```
INFO  AgenticApplication - Starting AgenticBoot application...
INFO  RagWorkflowService - Initialized embedding rate limiter: 60 RPM
INFO  RagWorkflowService - Initialized generation rate limiter: 10 RPM
INFO  RagWorkflowService - Initialized retry policy: 3 attempts, exponential backoff
INFO  AgenticApplication - Application started on port 8080
```

## Try It Out

### Step 1: Ingest a Document

Open a new terminal and run:

```bash
curl -X POST http://localhost:8080/api/v1/documents \
  -H "Content-Type: application/json" \
  -d '{
    "title": "AI Safety Guidelines",
    "content": "Artificial intelligence systems must be designed with safety as a primary concern. This includes robustness testing, alignment with human values, and fail-safe mechanisms.\n\nKey principles include:\n1. Transparency in decision-making\n2. Accountability for AI actions\n3. Privacy protection\n4. Fairness and non-discrimination"
  }'
```

**Expected response:**

```json
{
  "success": true,
  "documentId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "chunksCount": 3,
  "embeddingTimeMs": 1850,
  "storageTimeMs": 25,
  "error": null
}
```

**What happened:**
1. Document split into 3 chunks (500 chars each)
2. Each chunk embedded with rate-limited LLM API (60 RPM)
3. Embeddings stored in simulated vector database
4. Total time: ~1.9s (includes rate limiting + retry delays)

### Step 2: Query the RAG System

```bash
curl -X POST http://localhost:8080/api/v1/query \
  -H "Content-Type: application/json" \
  -d '{
    "query": "What are the key principles of AI safety?",
    "topK": 3
  }'
```

**Expected response:**

```json
{
  "success": true,
  "answer": "Based on the retrieved context, here's the answer to 'What are the key principles of AI safety?': [Generated answer based on 3 chunks]",
  "sources": [
    "AI Safety Guidelines (chunk 0)",
    "AI Safety Guidelines (chunk 1)",
    "AI Safety Guidelines (chunk 2)"
  ],
  "searchTimeMs": 45,
  "generationTimeMs": 850,
  "error": null
}
```

**What happened:**
1. Query embedded with rate-limited API (60 RPM, retried on failure)
2. Semantic search found top-3 similar chunks
3. Answer generated from context (rate-limited: 10 RPM, retried on failure)
4. Total time: ~900ms

### Step 3: View Statistics

```bash
curl http://localhost:8080/api/v1/workflow/stats
```

**Expected response:**

```json
{
  "documentsIngested": 1,
  "queriesProcessed": 1,
  "rateLimitHits": 0,
  "retryAttempts": 6,
  "averageIngestionTimeMs": 0.0,
  "averageQueryTimeMs": 0.0
}
```

**Understanding the stats:**
- `documentsIngested`: Total documents added to the system
- `queriesProcessed`: Total queries answered
- `rateLimitHits`: Times requests waited for rate limit permits
- `retryAttempts`: Total retry attempts (includes successful operations)

## Understanding the Workflow

### Document Ingestion Flow

```
Document → Chunking → Embedding (rate-limited + retry) → Vector Storage
```

1. **Chunking**: Splits document into semantic chunks (500 chars)
2. **Embedding**: Generates vector embeddings (rate-limited: 60 RPM)
3. **Retry Logic**: Automatically retries on API failures (10% simulated failure rate)
4. **Storage**: Stores in simulated vector database

### Query Processing Flow

```
Query → Embedding (rate-limited + retry) → Semantic Search → Generation (rate-limited + retry) → Answer
```

1. **Query Embedding**: Convert query to vector (rate-limited: 60 RPM)
2. **Semantic Search**: Find top-K similar chunks (cosine similarity)
3. **Answer Generation**: Generate answer from context (rate-limited: 10 RPM)
4. **Retry Logic**: Automatically retries on API failures

## Advanced Testing

### Test Rate Limiting

Ingest many documents quickly to trigger rate limiting:

```bash
# Ingest 20 documents rapidly
for i in {1..20}; do
  curl -X POST http://localhost:8080/api/v1/documents \
    -H "Content-Type: application/json" \
    -d "{\"title\": \"Doc $i\", \"content\": \"Content for document $i with some additional text to create multiple chunks for better testing of the rate limiting and retry mechanisms.\"}" &
done
wait

# Check stats - you'll see rate limit hits
curl http://localhost:8080/api/v1/workflow/stats
```

**Expected**: `rateLimitHits` will increase as requests wait for permits.

### Test Retry Logic

The service simulates a 10% API failure rate, so retries happen automatically:

```bash
# Make multiple queries to trigger retries
for i in {1..10}; do
  curl -X POST http://localhost:8080/api/v1/query \
    -H "Content-Type: application/json" \
    -d '{"query": "Test query", "topK": 3}'
  echo ""
done

# Check stats - you'll see retry attempts
curl http://localhost:8080/api/v1/workflow/stats
```

**Expected**: `retryAttempts` increases, but all operations eventually succeed.

## What's Next?

### Explore Individual Features

- **Rate Limiting Only**: See `agenticboot-rate-limiting-example`
- **Retry Logic Only**: See `agenticboot-retry-example`
- **Vector Database**: See `agenticboot-vector-db-example`

### Production Deployment

1. **Replace simulated components** with real implementations:
   - Real LLM API (OpenAI, Anthropic, etc.)
   - Real vector database (Weaviate, Qdrant, etc.)
   - Persistent storage
2. **Adjust rate limits** based on your API tier:

   ```java
   // Example: OpenAI free tier
   RateLimiter.tokenBucket(60, Duration.ofMinutes(1))  // embeddings
   RateLimiter.tokenBucket(10, Duration.ofMinutes(1))  // generation
   ```
3. **Configure retry policies** for your use case:

   ```java
   RetryPolicy.builder()
       .maxAttempts(3)
       .exponentialBackoff(Duration.ofMillis(500), 2.0)
       .retryOn(IOException.class, TimeoutException.class)
       .build()
   ```

## Need More Details?

See the full [README.md](README.md) for:
- Complete workflow diagrams
- Detailed API documentation
- Production considerations
- Code examples
- Integration patterns
- Test scenarios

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

**All operations timing out?**

This is expected - the service simulates a 10% API failure rate to demonstrate retry logic. The retry mechanism will automatically handle these failures, and operations should succeed within 3 attempts.

## Key Learnings

1. **Rate Limiting Prevents Quota Exhaustion**
   - Different limits for different operations (embeddings vs generation)
   - Token bucket allows bursts while enforcing average rate
   - Statistics help monitor usage
2. **Retry Logic Handles Transient Failures**
   - Exponential backoff prevents overwhelming failing services
   - Selective retry (only transient errors)
   - Max attempts cap prevents infinite loops
3. **Integration is Seamless**
   - Rate limiting and retry work together naturally
   - Minimal code changes to add resilience
   - Statistics provide observability
4. **Production-Ready Patterns**
   - Thread-safe concurrent operations
   - Comprehensive error handling
   - Monitoring and debugging support
