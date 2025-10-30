package com.example.workflow;

import dev.adeengineer.adentic.boot.annotations.Service;
import dev.adeengineer.ratelimit.RateLimiter;
import dev.adeengineer.retry.RetryPolicy;
import dev.adeengineer.retry.Retryable;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.extern.slf4j.Slf4j;

/**
 * Service orchestrating complete RAG workflow with rate limiting and retry logic.
 *
 * <p>Workflow Components:
 *
 * <ol>
 *   <li><b>Document Ingestion</b> - Chunking → Embedding (rate-limited) → Storage
 *   <li><b>Query Processing</b> - Search → Retrieve → Generate (rate-limited)
 *   <li><b>Rate Limiting</b> - 60 RPM for embeddings, 10 RPM for generation
 *   <li><b>Retry Logic</b> - Exponential backoff for LLM API calls
 * </ol>
 */
@Slf4j
@Service
public class RagWorkflowService {

  // Rate limiters for different LLM operations
  private final RateLimiter embeddingRateLimiter;
  private final RateLimiter generationRateLimiter;

  // Retry policies
  private final RetryPolicy llmRetryPolicy;

  // In-memory vector store (simulated)
  private final Map<String, DocumentChunk> vectorStore = new ConcurrentHashMap<>();

  // Statistics
  private final AtomicInteger documentsIngested = new AtomicInteger(0);
  private final AtomicInteger queriesProcessed = new AtomicInteger(0);
  private final AtomicInteger rateLimitHits = new AtomicInteger(0);
  private final AtomicInteger retryAttempts = new AtomicInteger(0);

  public RagWorkflowService() {
    // Rate limiter for embeddings: 60 requests per minute
    this.embeddingRateLimiter = RateLimiter.tokenBucket(60, Duration.ofMinutes(1));
    log.info("Initialized embedding rate limiter: 60 RPM");

    // Rate limiter for generation: 10 requests per minute (more expensive)
    this.generationRateLimiter = RateLimiter.tokenBucket(10, Duration.ofMinutes(1));
    log.info("Initialized generation rate limiter: 10 RPM");

    // Retry policy: 3 attempts with exponential backoff
    this.llmRetryPolicy =
        RetryPolicy.builder()
            .maxAttempts(3)
            .exponentialBackoff(Duration.ofMillis(500), 2.0)
            .maxDelay(Duration.ofSeconds(5))
            .retryOn(IOException.class, TimeoutException.class)
            .build();
    log.info("Initialized retry policy: 3 attempts, exponential backoff");
  }

  /**
   * Ingest document into RAG system.
   *
   * <p>Steps:
   *
   * <ol>
   *   <li>Split document into chunks
   *   <li>Generate embeddings for each chunk (rate-limited, with retry)
   *   <li>Store chunks in vector database
   * </ol>
   *
   * @param title document title
   * @param content document content
   * @return ingestion result
   */
  public IngestionResult ingestDocument(final String title, final String content) {
    final long startTime = System.currentTimeMillis();
    final String documentId = UUID.randomUUID().toString();

    log.info("Starting document ingestion: {} (ID: {})", title, documentId);

    // Step 1: Chunk document
    final List<String> chunks = chunkDocument(content);
    log.info("Document chunked into {} parts", chunks.size());

    // Step 2: Generate embeddings with rate limiting and retry
    final long embeddingStart = System.currentTimeMillis();
    final List<DocumentChunk> embeddedChunks = new ArrayList<>();

    for (int i = 0; i < chunks.size(); i++) {
      final String chunk = chunks.get(i);
      final int chunkIndex = i;

      // Apply rate limiting
      if (!embeddingRateLimiter.tryAcquire()) {
        log.warn("Embedding rate limit hit, waiting...");
        rateLimitHits.incrementAndGet();
        try {
          embeddingRateLimiter.acquire();
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
          throw new RuntimeException("Interrupted while waiting for rate limit", e);
        }
      }

      // Generate embedding with retry
      final double[] embedding =
          Retryable.execute(
              () -> {
                retryAttempts.incrementAndGet();
                return generateEmbedding(chunk);
              },
              llmRetryPolicy);

      final DocumentChunk documentChunk =
          new DocumentChunk(documentId, chunkIndex, title, chunk, embedding);
      embeddedChunks.add(documentChunk);
    }

    final long embeddingTime = System.currentTimeMillis() - embeddingStart;

    // Step 3: Store in vector database
    final long storageStart = System.currentTimeMillis();
    for (DocumentChunk chunk : embeddedChunks) {
      vectorStore.put(chunk.id(), chunk);
    }
    final long storageTime = System.currentTimeMillis() - storageStart;

    documentsIngested.incrementAndGet();
    log.info("Document ingestion complete: {} chunks in {}ms", chunks.size(), System.currentTimeMillis() - startTime);

    return new IngestionResult(documentId, chunks.size(), embeddingTime, storageTime);
  }

  /**
   * Query RAG system.
   *
   * <p>Steps:
   *
   * <ol>
   *   <li>Generate query embedding (rate-limited, with retry)
   *   <li>Semantic search for top-K similar chunks
   *   <li>Generate answer from retrieved context (rate-limited, with retry)
   * </ol>
   *
   * @param query user query
   * @param topK number of chunks to retrieve
   * @return query result
   */
  public QueryResult query(final String query, final int topK) {
    final long startTime = System.currentTimeMillis();

    log.info("Processing query: {} (top-{})", query, topK);

    // Step 1: Generate query embedding with rate limiting and retry
    if (!embeddingRateLimiter.tryAcquire()) {
      log.warn("Embedding rate limit hit for query");
      rateLimitHits.incrementAndGet();
      try {
        embeddingRateLimiter.acquire();
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new RuntimeException("Interrupted while waiting for rate limit", e);
      }
    }

    final double[] queryEmbedding =
        Retryable.execute(
            () -> {
              retryAttempts.incrementAndGet();
              return generateEmbedding(query);
            },
            llmRetryPolicy);

    // Step 2: Semantic search
    final long searchStart = System.currentTimeMillis();
    final List<DocumentChunk> relevantChunks = semanticSearch(queryEmbedding, topK);
    final long searchTime = System.currentTimeMillis() - searchStart;

    // Step 3: Generate answer with rate limiting and retry
    if (!generationRateLimiter.tryAcquire()) {
      log.warn("Generation rate limit hit");
      rateLimitHits.incrementAndGet();
      try {
        generationRateLimiter.acquire();
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new RuntimeException("Interrupted while waiting for rate limit", e);
      }
    }

    final long generationStart = System.currentTimeMillis();
    final String answer =
        Retryable.execute(
            () -> {
              retryAttempts.incrementAndGet();
              return generateAnswer(query, relevantChunks);
            },
            llmRetryPolicy);
    final long generationTime = System.currentTimeMillis() - generationStart;

    queriesProcessed.incrementAndGet();

    final List<String> sources =
        relevantChunks.stream().map(chunk -> chunk.title() + " (chunk " + chunk.chunkIndex() + ")").toList();

    log.info("Query processed in {}ms", System.currentTimeMillis() - startTime);

    return new QueryResult(answer, sources, searchTime, generationTime);
  }

  /**
   * Get workflow statistics.
   *
   * @return workflow stats
   */
  public WorkflowStats getStats() {
    return new WorkflowStats(
        documentsIngested.get(),
        queriesProcessed.get(),
        rateLimitHits.get(),
        retryAttempts.get(),
        0.0, // Simplified - would need time tracking
        0.0);
  }

  // Helper methods (simulated LLM/Vector DB operations)

  private List<String> chunkDocument(final String content) {
    // Simple chunking: split by paragraphs or max 500 chars
    final List<String> chunks = new ArrayList<>();
    final String[] paragraphs = content.split("\n\n");

    for (String para : paragraphs) {
      if (para.length() > 500) {
        // Split long paragraphs
        for (int i = 0; i < para.length(); i += 500) {
          chunks.add(para.substring(i, Math.min(i + 500, para.length())));
        }
      } else if (!para.isBlank()) {
        chunks.add(para);
      }
    }

    return chunks;
  }

  private double[] generateEmbedding(final String text) throws IOException {
    // Simulate LLM embedding API call with potential failure
    simulateLlmApiCall();

    // Return simulated embedding (1536 dimensions for OpenAI text-embedding-ada-002)
    final double[] embedding = new double[1536];
    for (int i = 0; i < embedding.length; i++) {
      embedding[i] = Math.random();
    }
    return embedding;
  }

  private List<DocumentChunk> semanticSearch(final double[] queryEmbedding, final int topK) {
    // Simulate vector similarity search
    // In reality: calculate cosine similarity, return top-K
    return vectorStore.values().stream().limit(topK).toList();
  }

  private String generateAnswer(final String query, final List<DocumentChunk> context) throws IOException {
    // Simulate LLM generation API call with potential failure
    simulateLlmApiCall();

    // Return simulated answer
    final String contextStr =
        context.stream().map(DocumentChunk::content).reduce("", (a, b) -> a + "\n" + b);

    return String.format(
        "Based on the retrieved context, here's the answer to '%s': [Generated answer based on %d chunks]",
        query, context.size());
  }

  private void simulateLlmApiCall() throws IOException {
    // Simulate occasional API failures (10% chance)
    if (Math.random() < 0.1) {
      throw new IOException("Simulated LLM API timeout");
    }

    // Simulate API latency
    try {
      Thread.sleep((long) (Math.random() * 200 + 50)); // 50-250ms
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IOException("Interrupted during API call", e);
    }
  }
}

// Domain models
record DocumentChunk(String id, int chunkIndex, String title, String content, double[] embedding) {}

record IngestionResult(String documentId, int chunksCount, long embeddingTimeMs, long storageTimeMs) {}

record QueryResult(String answer, List<String> sources, long searchTimeMs, long generationTimeMs) {}

record WorkflowStats(
    int documentsIngested,
    int queriesProcessed,
    int rateLimitHits,
    int retryAttempts,
    double averageIngestionTimeMs,
    double averageQueryTimeMs) {}
