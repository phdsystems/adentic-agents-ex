package com.example.vectordb;

import dev.adeengineer.adentic.boot.AgenticApplication;
import dev.adeengineer.adentic.boot.annotations.AgenticBootApplication;

/**
 * Main application demonstrating vector database infrastructure with AgenticBoot.
 *
 * <p>This application shows infrastructure auto-provisioning for vector databases:
 *
 * <ul>
 *   <li>Weaviate - Cloud-native vector database (GraphQL/REST)
 *   <li>ChromaDB - Embedding database (REST API)
 *   <li>Milvus - High-performance vector search (gRPC)
 *   <li>Qdrant - Vector similarity search (REST/gRPC)
 *   <li>PGVector - PostgreSQL extension
 * </ul>
 *
 * <p>Features demonstrated:
 *
 * <ul>
 *   <li>Infrastructure auto-provisioning with Docker
 *   <li>Multi-database provider support
 *   <li>Connection info management
 *   <li>Health checking
 * </ul>
 *
 * <p><b>Note:</b> This example demonstrates infrastructure provisioning. Actual vector database
 * providers (MemoryProvider implementations) are planned for future implementation.
 */
@AgenticBootApplication
public class VectorDbApplication {

  public static void main(String[] args) {
    AgenticApplication.run(VectorDbApplication.class, args);
  }
}
