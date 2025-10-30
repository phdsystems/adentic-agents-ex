package com.example.vectordb;

import dev.adeengineer.adentic.boot.annotations.Service;
import lombok.extern.slf4j.Slf4j;

/**
 * Service demonstrating vector database infrastructure specifications.
 *
 * <p>This service provides infrastructure specs for 5 vector databases:
 *
 * <ol>
 *   <li>Weaviate - Cloud-native, GraphQL/REST
 *   <li>ChromaDB - Embedding database, REST
 *   <li>Milvus - High-performance, gRPC
 *   <li>Qdrant - Similarity search, REST/gRPC
 *   <li>PGVector - PostgreSQL extension
 * </ol>
 *
 * <p><b>Note:</b> This demonstrates infrastructure patterns. Actual provisioning would use
 * InfrastructureProvider.provision(InfrastructureSpec).
 */
@Slf4j
@Service
public class VectorDbService {

  /**
   * Get infrastructure spec for a vector database provider.
   *
   * @param provider provider name (weaviate, chromadb, milvus, qdrant, pgvector)
   * @return infrastructure spec description
   */
  public String getInfrastructureSpec(final String provider) {
    return switch (provider.toLowerCase()) {
      case "weaviate" ->
          """
          InfrastructureSpec.weaviate()
          - Image: semitechnologies/weaviate:1.25.0
          - Port: 8080 (HTTP API)
          - Environment:
            * QUERY_DEFAULTS_LIMIT=25
            * AUTHENTICATION_ANONYMOUS_ACCESS_ENABLED=true
            * DEFAULT_VECTORIZER_MODULE=none
          - Use case: Cloud-native vector DB with GraphQL
          """;
      case "chromadb" ->
          """
          InfrastructureSpec.chromadb()
          - Image: chromadb/chroma:0.5.0
          - Port: 8000 (HTTP API)
          - Environment:
            * IS_PERSISTENT=TRUE
            * ANONYMIZED_TELEMETRY=FALSE
          - Use case: Lightweight embedding database
          """;
      case "milvus" ->
          """
          InfrastructureSpec.milvus()
          - Milvus: milvusdb/milvus:v2.4.1
            * Ports: 19530 (gRPC), 9091 (metrics)
          - etcd: quay.io/coreos/etcd:v3.5.12
            * Ports: 2379, 2380
          - Use case: High-performance, scalable vector search
          """;
      case "qdrant" ->
          """
          InfrastructureSpec.qdrant()
          - Image: qdrant/qdrant:v1.9.1
          - Ports: 6333 (HTTP), 6334 (gRPC)
          - Use case: Fast similarity search with REST/gRPC
          """;
      case "pgvector" ->
          """
          InfrastructureSpec.pgvector()
          - Image: pgvector/pgvector:pg16
          - Port: 5432 (PostgreSQL)
          - Database: vectors
          - Credentials: postgres/postgres
          - Use case: PostgreSQL extension for vector similarity
          """;
      default -> null;
    };
  }
}
