package com.example.workflow;

import dev.adeengineer.adentic.boot.annotations.Inject;
import dev.adeengineer.adentic.boot.annotations.RestController;
import dev.adeengineer.adentic.boot.web.ResponseEntity;
import dev.adeengineer.adentic.boot.web.annotations.*;
import lombok.extern.slf4j.Slf4j;

/**
 * REST controller for RAG workflow operations.
 *
 * <p>Endpoints:
 *
 * <ol>
 *   <li>POST /api/v1/documents - Ingest document (chunking + embedding + storage)
 *   <li>POST /api/v1/query - Query with semantic search + LLM generation
 *   <li>GET /api/v1/workflow/stats - Get workflow statistics
 * </ol>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
public class RagController {

  private final RagWorkflowService ragService;

  @Inject
  public RagController(final RagWorkflowService ragService) {
    this.ragService = ragService;
  }

  /**
   * Ingest document into RAG system.
   *
   * <p>Workflow: Document → Chunking → Embedding (rate-limited, with retry) → Vector DB storage
   *
   * <p>Example:
   *
   * <pre>
   * curl -X POST http://localhost:8080/api/v1/documents \
   *   -H "Content-Type: application/json" \
   *   -d '{
   *     "title": "AI Safety Guidelines",
   *     "content": "AI systems must be designed with safety as a primary concern..."
   *   }'
   * </pre>
   *
   * @param request document to ingest
   * @return ingestion result
   */
  @PostMapping("/documents")
  public ResponseEntity<IngestionResponse> ingestDocument(@RequestBody final DocumentRequest request) {
    log.info("Ingesting document: {}", request.title());

    try {
      final IngestionResult result = ragService.ingestDocument(request.title(), request.content());

      return ResponseEntity.ok(
          new IngestionResponse(
              true,
              result.documentId(),
              result.chunksCount(),
              result.embeddingTimeMs(),
              result.storageTimeMs(),
              null));
    } catch (Exception e) {
      log.error("Document ingestion failed", e);
      return ResponseEntity.status(500)
          .body(new IngestionResponse(false, null, 0, 0L, 0L, e.getMessage()));
    }
  }

  /**
   * Query RAG system with semantic search and LLM generation.
   *
   * <p>Workflow: Query → Semantic Search → Retrieve Top-K → Generate Answer (rate-limited, with
   * retry)
   *
   * <p>Example:
   *
   * <pre>
   * curl -X POST http://localhost:8080/api/v1/query \
   *   -H "Content-Type: application/json" \
   *   -d '{
   *     "query": "What are the key principles of AI safety?",
   *     "topK": 3
   *   }'
   * </pre>
   *
   * @param request query request
   * @return generated answer with sources
   */
  @PostMapping("/query")
  public ResponseEntity<QueryResponse> query(@RequestBody final QueryRequest request) {
    log.info("Processing query: {}", request.query());

    try {
      final QueryResult result = ragService.query(request.query(), request.topK());

      return ResponseEntity.ok(
          new QueryResponse(
              true,
              result.answer(),
              result.sources(),
              result.searchTimeMs(),
              result.generationTimeMs(),
              null));
    } catch (Exception e) {
      log.error("Query processing failed", e);
      return ResponseEntity.status(500)
          .body(new QueryResponse(false, null, java.util.List.of(), 0L, 0L, e.getMessage()));
    }
  }

  /**
   * Get workflow statistics.
   *
   * <p>Example:
   *
   * <pre>
   * curl http://localhost:8080/api/v1/workflow/stats
   * </pre>
   *
   * @return workflow statistics
   */
  @GetMapping("/workflow/stats")
  public ResponseEntity<WorkflowStatsResponse> getStats() {
    final WorkflowStats stats = ragService.getStats();

    final WorkflowStatsResponse response =
        new WorkflowStatsResponse(
            stats.documentsIngested(),
            stats.queriesProcessed(),
            stats.rateLimitHits(),
            stats.retryAttempts(),
            stats.averageIngestionTimeMs(),
            stats.averageQueryTimeMs());

    return ResponseEntity.ok(response);
  }

  // DTOs
  public record DocumentRequest(String title, String content) {}

  public record IngestionResponse(
      boolean success,
      String documentId,
      int chunksCount,
      long embeddingTimeMs,
      long storageTimeMs,
      String error) {}

  public record QueryRequest(String query, int topK) {}

  public record QueryResponse(
      boolean success,
      String answer,
      java.util.List<String> sources,
      long searchTimeMs,
      long generationTimeMs,
      String error) {}

  public record WorkflowStatsResponse(
      int documentsIngested,
      int queriesProcessed,
      int rateLimitHits,
      int retryAttempts,
      double averageIngestionTimeMs,
      double averageQueryTimeMs) {}
}
