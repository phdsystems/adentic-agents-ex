package com.example.workflow;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for RagWorkflowService.
 *
 * <p>Tests verify:
 *
 * <ul>
 *   <li>Service initialization
 *   <li>Document ingestion workflow
 *   <li>Query processing workflow
 *   <li>Rate limiting integration
 *   <li>Retry logic integration
 *   <li>Statistics tracking
 * </ul>
 */
class RagWorkflowServiceTest {

  private RagWorkflowService service;

  @BeforeEach
  void setUp() {
    service = new RagWorkflowService();
  }

  @Test
  void testIngestDocumentSucceeds() {
    final IngestionResult result =
        service.ingestDocument(
            "Test Document", "This is a test document with some content for testing.");

    assertNotNull(result);
    assertNotNull(result.documentId());
    assertFalse(result.documentId().isBlank());
    assertTrue(result.chunksCount() > 0);
    assertTrue(result.embeddingTimeMs() >= 0);
    assertTrue(result.storageTimeMs() >= 0);
  }

  @Test
  void testIngestDocumentCreatesMultipleChunks() {
    // Create a long document that will be split into multiple chunks
    final String longContent =
        "Lorem ipsum dolor sit amet, consectetur adipiscing elit. "
            .repeat(50); // > 500 chars

    final IngestionResult result = service.ingestDocument("Long Document", longContent);

    assertTrue(result.chunksCount() > 1, "Long document should create multiple chunks");
  }

  @Test
  void testIngestDocumentCreatesOneChunkForShortContent() {
    final IngestionResult result = service.ingestDocument("Short Doc", "Short content");

    assertEquals(1, result.chunksCount(), "Short document should create 1 chunk");
  }

  @Test
  void testIngestDocumentHandlesMultipleParagraphs() {
    final String multiParagraph = "First paragraph.\n\nSecond paragraph.\n\nThird paragraph.";

    final IngestionResult result = service.ingestDocument("Multi-Paragraph Doc", multiParagraph);

    assertTrue(result.chunksCount() >= 3, "Should create at least 3 chunks for 3 paragraphs");
  }

  @Test
  void testQuerySucceeds() {
    // First ingest a document
    service.ingestDocument("AI Safety", "AI must be designed with safety as a priority.");

    // Then query
    final QueryResult result = service.query("What about AI safety?", 3);

    assertNotNull(result);
    assertNotNull(result.answer());
    assertFalse(result.answer().isBlank());
    assertNotNull(result.sources());
    assertTrue(result.searchTimeMs() >= 0);
    assertTrue(result.generationTimeMs() >= 0);
  }

  @Test
  void testQueryReturnsRequestedNumberOfSources() {
    // Ingest a long document that creates multiple chunks
    final String content = "AI safety principles. ".repeat(100);
    service.ingestDocument("AI Guide", content);

    // Query with topK=3
    final QueryResult result = service.query("AI safety", 3);

    assertTrue(result.sources().size() <= 3, "Should return at most 3 sources");
  }

  @Test
  void testQueryIncludesRelevantSources() {
    service.ingestDocument("Test Title", "Test content for verification.");

    final QueryResult result = service.query("Test query", 1);

    assertFalse(result.sources().isEmpty(), "Query should return sources");
    assertTrue(
        result.sources().get(0).contains("Test Title"), "Source should include document title");
  }

  @Test
  void testGetStatsInitiallyShowsZero() {
    final WorkflowStats stats = service.getStats();

    assertNotNull(stats);
    assertEquals(0, stats.documentsIngested());
    assertEquals(0, stats.queriesProcessed());
  }

  @Test
  void testGetStatsTracksDocumentIngestion() {
    // Ingest 3 documents
    service.ingestDocument("Doc 1", "Content 1");
    service.ingestDocument("Doc 2", "Content 2");
    service.ingestDocument("Doc 3", "Content 3");

    final WorkflowStats stats = service.getStats();

    assertEquals(3, stats.documentsIngested());
  }

  @Test
  void testGetStatsTracksQueryProcessing() {
    // Ingest document first
    service.ingestDocument("Doc", "Content");

    // Process 2 queries
    service.query("Query 1", 1);
    service.query("Query 2", 1);

    final WorkflowStats stats = service.getStats();

    assertEquals(2, stats.queriesProcessed());
  }

  @Test
  void testGetStatsTracksRetryAttempts() {
    // Ingest document (will trigger retries due to simulated failures)
    service.ingestDocument("Test", "Content");

    final WorkflowStats stats = service.getStats();

    // Due to 10% failure rate and retry logic, retry attempts should be > 0
    assertTrue(stats.retryAttempts() > 0, "Should track retry attempts");
  }

  @Test
  void testStatisticsAreIndependent() {
    // Ingest 2 documents
    service.ingestDocument("Doc 1", "Content 1");
    service.ingestDocument("Doc 2", "Content 2");

    // Process 3 queries
    service.query("Query 1", 1);
    service.query("Query 2", 1);
    service.query("Query 3", 1);

    final WorkflowStats stats = service.getStats();

    assertEquals(2, stats.documentsIngested());
    assertEquals(3, stats.queriesProcessed());
  }

  @Test
  void testMultipleIngestionsCreateSeparateDocuments() {
    final IngestionResult result1 = service.ingestDocument("Doc 1", "Content 1");
    final IngestionResult result2 = service.ingestDocument("Doc 2", "Content 2");

    assertNotEquals(result1.documentId(), result2.documentId(), "Should create unique document IDs");
  }

  @Test
  void testQueryAnswerContainsExpectedFormat() {
    service.ingestDocument("Test", "Content");

    final QueryResult result = service.query("Test query", 2);

    // Answer should contain the query text
    assertTrue(result.answer().contains("Test query"));
  }

  @Test
  void testWorkflowWithEmptyContent() {
    // Ingest document with only whitespace
    final IngestionResult result = service.ingestDocument("Empty", "   \n\n   ");

    // Should handle gracefully
    assertNotNull(result);
    assertTrue(result.chunksCount() >= 0);
  }

  @Test
  void testWorkflowHandlesLongDocuments() {
    // Create a very long document (> 5000 chars)
    final String longContent = "This is a test sentence. ".repeat(300);

    final IngestionResult result = service.ingestDocument("Long Document", longContent);

    assertNotNull(result);
    assertTrue(result.chunksCount() > 5, "Long document should create many chunks");
    assertTrue(result.embeddingTimeMs() > 0, "Should take time to embed all chunks");
  }

  @Test
  void testQueryWithNoIngestedDocuments() {
    // Query without ingesting anything
    final QueryResult result = service.query("Test query", 3);

    assertNotNull(result);
    assertNotNull(result.answer());
    // No sources available, so sources list should be empty or have limited results
    assertTrue(result.sources().size() <= 3);
  }

  @Test
  void testRetryAttemptsIncreaseWithMoreOperations() {
    final WorkflowStats initialStats = service.getStats();
    final int initialRetries = initialStats.retryAttempts();

    // Perform more operations
    service.ingestDocument("Doc", "Content");
    service.query("Query", 1);

    final WorkflowStats updatedStats = service.getStats();

    assertTrue(
        updatedStats.retryAttempts() > initialRetries,
        "Retry attempts should increase with more operations");
  }

  @Test
  void testDocumentIdIsValidUUID() {
    final IngestionResult result = service.ingestDocument("Test", "Content");

    // UUID format: xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
    final String documentId = result.documentId();
    assertNotNull(documentId);
    assertTrue(documentId.contains("-"), "Document ID should be in UUID format");
    assertEquals(36, documentId.length(), "UUID should be 36 characters");
  }
}
