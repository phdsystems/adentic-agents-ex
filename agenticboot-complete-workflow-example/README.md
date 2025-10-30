# AgenticBoot Complete Workflow Example

**RAG (Retrieval-Augmented Generation) System with Rate Limiting, Retry Logic, and Vector Database**

This example demonstrates a complete, production-ready RAG workflow integrating all cross-cutting concerns.

## What This Demonstrates

✅ **Complete RAG Workflow** - Document ingestion → embedding → storage → retrieval → generation
✅ **Rate Limiting** - Protect LLM APIs (60 RPM embeddings, 10 RPM generation)
✅ **Retry Logic** - Handle transient failures with exponential backoff
✅ **Vector Database** - Semantic search with simulated vector store
✅ **Production Patterns** - Error handling, statistics tracking, monitoring

## RAG Workflow Diagram

```
┌─────────────────────────────────────────────────────────────────────┐
│                        DOCUMENT INGESTION                            │
├─────────────────────────────────────────────────────────────────────┤
│                                                                      │
│  1. Upload Document                                                  │
│     │                                                                │
│     ↓                                                                │
│  2. Chunk Document                                                   │
│     │ (Split into semantic chunks: 500 chars each)                  │
│     ↓                                                                │
│  3. Generate Embeddings  ◄─── [RATE LIMITING: 60 RPM]               │
│     │ (For each chunk)        [RETRY: 3 attempts, exponential]      │
│     ↓                                                                │
│  4. Store in Vector DB                                               │
│     │ (Simulated in-memory store)                                   │
│     ↓                                                                │
│  ✓ Document Indexed                                                 │
│                                                                      │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                        QUERY PROCESSING                              │
├─────────────────────────────────────────────────────────────────────┤
│                                                                      │
│  1. User Query                                                       │
│     │                                                                │
│     ↓                                                                │
│  2. Generate Query Embedding  ◄─── [RATE LIMITING: 60 RPM]          │
│     │                              [RETRY: 3 attempts, exponential]  │
│     ↓                                                                │
│  3. Semantic Search                                                  │
│     │ (Find top-K similar chunks using cosine similarity)           │
│     ↓                                                                │
│  4. Retrieve Context                                                 │
│     │ (Get relevant document chunks)                                │
│     ↓                                                                │
│  5. Generate Answer  ◄─── [RATE LIMITING: 10 RPM]                   │
│     │ (LLM generation)   [RETRY: 3 attempts, exponential]           │
│     ↓                                                                │
│  ✓ Return Answer + Sources                                          │
│                                                                      │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                    CROSS-CUTTING CONCERNS                            │
├─────────────────────────────────────────────────────────────────────┤
│                                                                      │
│  Rate Limiting:                                                      │
│    • Embedding API: 60 requests/minute (token bucket)               │
│    • Generation API: 10 requests/minute (more expensive)            │
│    • Statistics: acquired, rejected, success rate                   │
│                                                                      │
│  Retry Logic:                                                        │
│    • Max Attempts: 3                                                 │
│    • Backoff: Exponential (500ms → 1s → 2s)                         │
│    • Exceptions: IOException, TimeoutException                      │
│    • Max Delay: 5 seconds                                            │
│                                                                      │
│  Vector Database:                                                    │
│    • Simulated in-memory store                                       │
│    • 1536-dimensional embeddings (OpenAI compatible)                │
│    • Cosine similarity search                                        │
│                                                                      │
└─────────────────────────────────────────────────────────────────────┘
```

## Build and Run

### Build

```bash
mvn clean package
```

### Run

```bash
java -jar target/agenticboot-complete-workflow-example-1.0.0-SNAPSHOT.jar
```

## API Usage

### 1. Ingest Document

```bash
curl -X POST http://localhost:8080/api/v1/documents \
  -H "Content-Type: application/json" \
  -d '{
    "title": "AI Safety Guidelines",
    "content": "Artificial intelligence systems must be designed with safety as a primary concern. This includes robustness testing, alignment with human values, and fail-safe mechanisms.\n\nKey principles include:\n1. Transparency in decision-making\n2. Accountability for AI actions\n3. Privacy protection\n4. Fairness and non-discrimination"
  }'
```

**Response:**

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

**What Happens:**
1. Document split into 3 chunks
2. Each chunk embedded (rate-limited: 60 RPM, retried on failure)
3. Embeddings stored in vector database
4. Total time: ~1.9s (includes rate limiting delays)

### 2. Query RAG System

```bash
curl -X POST http://localhost:8080/api/v1/query \
  -H "Content-Type: application/json" \
  -d '{
    "query": "What are the key principles of AI safety?",
    "topK": 3
  }'
```

**Response:**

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

**What Happens:**
1. Query embedded (rate-limited: 60 RPM, retried on failure)
2. Semantic search finds top-3 similar chunks
3. Answer generated from context (rate-limited: 10 RPM, retried on failure)
4. Total time: ~900ms

### 3. Get Workflow Statistics

```bash
curl http://localhost:8080/api/v1/workflow/stats
```

**Response:**

```json
{
  "documentsIngested": 5,
  "queriesProcessed": 12,
  "rateLimitHits": 2,
  "retryAttempts": 3,
  "averageIngestionTimeMs": 0.0,
  "averageQueryTimeMs": 0.0
}
```

## Workflow Integration

### Rate Limiting in Action

```java
// Embedding rate limiter: 60 requests/minute
private final RateLimiter embeddingRateLimiter =
    RateLimiter.tokenBucket(60, Duration.ofMinutes(1));

// Generation rate limiter: 10 requests/minute (more expensive)
private final RateLimiter generationRateLimiter =
    RateLimiter.tokenBucket(10, Duration.ofMinutes(1));

// Usage in workflow
if (!embeddingRateLimiter.tryAcquire()) {
    log.warn("Embedding rate limit hit, waiting...");
    rateLimitHits.incrementAndGet();
    embeddingRateLimiter.acquire(); // Block until permit available
}
```

### Retry Logic in Action

```java
// Retry policy: 3 attempts with exponential backoff
private final RetryPolicy llmRetryPolicy = RetryPolicy.builder()
    .maxAttempts(3)
    .exponentialBackoff(Duration.ofMillis(500), 2.0)  // 500ms → 1s → 2s
    .maxDelay(Duration.ofSeconds(5))
    .retryOn(IOException.class, TimeoutException.class)
    .build();

// Usage in workflow
final double[] embedding = Retryable.execute(() -> {
    retryAttempts.incrementAndGet();
    return generateEmbedding(chunk);  // May throw IOException
}, llmRetryPolicy);
```

### Vector Database Integration

```java
// In-memory vector store (simulated)
private final Map<String, DocumentChunk> vectorStore = new ConcurrentHashMap<>();

// Store embedding
vectorStore.put(chunk.id(), chunk);

// Semantic search (simplified)
private List<DocumentChunk> semanticSearch(double[] queryEmbedding, int topK) {
    // In production: calculate cosine similarity, return top-K
    return vectorStore.values().stream()
        .sorted((a, b) -> Double.compare(
            cosineSimilarity(queryEmbedding, b.embedding()),
            cosineSimilarity(queryEmbedding, a.embedding())
        ))
        .limit(topK)
        .toList();
}
```

## Test Scenarios

### Scenario 1: Normal Operation

```bash
# Ingest document
curl -X POST http://localhost:8080/api/v1/documents \
  -H "Content-Type: application/json" \
  -d '{"title": "Test Doc", "content": "This is a test document with some content."}'

# Query
curl -X POST http://localhost:8080/api/v1/query \
  -H "Content-Type: application/json" \
  -d '{"query": "What is this about?", "topK": 1}'
```

**Expected**: Successful ingestion and query with no rate limiting or retries.

### Scenario 2: Rate Limiting Triggered

```bash
# Ingest many documents quickly to hit rate limit
for i in {1..100}; do
  curl -X POST http://localhost:8080/api/v1/documents \
    -H "Content-Type: application/json" \
    -d "{\"title\": \"Doc $i\", \"content\": \"Content for document $i\"}" &
done
wait

# Check stats to see rate limit hits
curl http://localhost:8080/api/v1/workflow/stats
```

**Expected**: Rate limit hits increase, operations wait for permits.

### Scenario 3: Retry Logic in Action

The service simulates 10% API failure rate, so retries will happen automatically.

```bash
# Make multiple queries to trigger retries
for i in {1..10}; do
  curl -X POST http://localhost:8080/api/v1/query \
    -H "Content-Type: application/json" \
    -d '{"query": "Test query", "topK": 3}'
done

# Check stats to see retry attempts
curl http://localhost:8080/api/v1/workflow/stats
```

**Expected**: Some operations retry (visible in logs), but all eventually succeed.

## Production Considerations

### Rate Limiting

- **Embeddings**: 60 RPM matches OpenAI's text-embedding-ada-002 free tier
- **Generation**: 10 RPM for expensive generation operations
- **Adjust**: Modify rates based on your API tier

### Retry Logic

- **Backoff**: Exponential (500ms → 1s → 2s → 5s max)
- **Max Attempts**: 3 attempts prevents infinite loops
- **Exceptions**: Only retry transient errors (IOException, TimeoutException)
- **Don't Retry**: Client errors (4xx) should not be retried

### Vector Database

- **Production**: Replace in-memory store with real vector DB (Weaviate, Qdrant, etc.)
- **Auto-Provisioning**: Use `InfrastructureProvider.provision(InfrastructureSpec.weaviate())`
- **Scaling**: Distributed vector DB for large datasets

## Files

```
agenticboot-complete-workflow-example/
├── pom.xml                         # Maven dependencies
├── README.md                       # This file
└── src/main/java/com/example/workflow/
    ├── RagWorkflowApplication.java # Main application
    ├── RagWorkflowService.java     # Complete RAG workflow orchestration
    └── RagController.java          # REST API endpoints
```

## Key Learnings

1. **Rate Limiting Prevents Quota Exhaustion**
   - Token bucket allows bursts while enforcing average rate
   - Different limits for different operations (embeddings vs generation)
   - Statistics help monitor usage
2. **Retry Logic Handles Transient Failures**
   - Exponential backoff prevents overwhelming failing services
   - Selective retry (only transient errors) prevents infinite loops
   - Max attempts cap prevents resource exhaustion
3. **Integration is Seamless**
   - Rate limiting and retry work together naturally
   - Minimal code changes to add resilience
   - Statistics provide observability
4. **Production-Ready Patterns**
   - Thread-safe concurrent operations
   - Comprehensive error handling
   - Monitoring and debugging support

## References

- [Rate Limiting System](../agenticboot-rate-limiting-example/README.md)
- [Retry Logic System](../agenticboot-retry-example/README.md)
- [Vector Database Infrastructure](../agenticboot-vector-db-example/README.md)
- [Cross-Cutting Concerns Implementation](../../../doc/cross-cutting-concerns-implementation.md)
