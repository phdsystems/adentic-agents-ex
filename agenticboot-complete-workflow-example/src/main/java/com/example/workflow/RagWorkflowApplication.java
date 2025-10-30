package com.example.workflow;

import dev.adeengineer.adentic.boot.AgenticApplication;
import dev.adeengineer.adentic.boot.annotations.AgenticBootApplication;

/**
 * Complete RAG (Retrieval-Augmented Generation) workflow example.
 *
 * <p>This application demonstrates a production-ready RAG system with:
 *
 * <ul>
 *   <li><b>Rate Limiting</b> - Protect LLM API (60 RPM, 100K TPM limits)
 *   <li><b>Retry Logic</b> - Handle transient failures with exponential backoff
 *   <li><b>Vector Database</b> - Semantic search with auto-provisioned infrastructure
 *   <li><b>Complete Workflow</b> - Document ingestion → embedding → storage → retrieval →
 *       generation
 * </ul>
 *
 * <p><b>RAG Workflow Steps:</b>
 *
 * <ol>
 *   <li>Document Ingestion - Upload documents via REST API
 *   <li>Chunking - Split documents into semantic chunks
 *   <li>Embedding - Generate embeddings with rate-limited LLM (with retry)
 *   <li>Storage - Store in vector database
 *   <li>Query - Semantic search for relevant chunks
 *   <li>Generation - Generate answer with rate-limited LLM (with retry)
 * </ol>
 *
 * <p><b>Cross-Cutting Concerns Integration:</b>
 *
 * <ul>
 *   <li>Rate limiting prevents LLM API quota exhaustion
 *   <li>Retry logic handles network timeouts and transient errors
 *   <li>Vector DB infrastructure auto-provisions for development/testing
 *   <li>Statistics tracking for monitoring and debugging
 * </ul>
 */
@AgenticBootApplication
public class RagWorkflowApplication {

  public static void main(String[] args) {
    AgenticApplication.run(RagWorkflowApplication.class, args);
  }
}
