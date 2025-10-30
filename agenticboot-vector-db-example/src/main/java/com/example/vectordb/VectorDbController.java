package com.example.vectordb;

import dev.adeengineer.adentic.boot.annotations.Inject;
import dev.adeengineer.adentic.boot.annotations.RestController;
import dev.adeengineer.adentic.boot.web.ResponseEntity;
import dev.adeengineer.adentic.boot.web.annotations.*;
import lombok.extern.slf4j.Slf4j;

/**
 * REST controller demonstrating vector database infrastructure management.
 *
 * <p>Endpoints:
 *
 * <ol>
 *   <li>GET /api/v1/databases - List available vector database providers
 *   <li>POST /api/v1/provision/{provider} - Provision vector database infrastructure
 *   <li>GET /api/v1/connections - List provisioned connections
 * </ol>
 *
 * <p><b>Note:</b> This demonstrates infrastructure specs. Actual provisioning requires
 * DockerInfrastructureProvider integration.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
public class VectorDbController {

  private final VectorDbService vectorDbService;

  @Inject
  public VectorDbController(final VectorDbService vectorDbService) {
    this.vectorDbService = vectorDbService;
  }

  /**
   * List available vector database providers.
   *
   * <p>Example:
   *
   * <pre>
   * curl http://localhost:8080/api/v1/databases
   * </pre>
   *
   * @return list of available providers
   */
  @GetMapping("/databases")
  public ResponseEntity<DatabaseListResponse> listDatabases() {
    log.info("Listing available vector databases");

    final DatabaseListResponse response =
        new DatabaseListResponse(
            java.util.List.of(
                new DatabaseInfo("weaviate", "Weaviate", "1.25.0", 8080, "GraphQL/REST API"),
                new DatabaseInfo("chromadb", "ChromaDB", "0.5.0", 8000, "REST API"),
                new DatabaseInfo("milvus", "Milvus", "2.4.1", 19530, "gRPC API"),
                new DatabaseInfo("qdrant", "Qdrant", "1.9.1", 6333, "REST/gRPC API"),
                new DatabaseInfo("pgvector", "PGVector", "pg16", 5432, "PostgreSQL extension")));

    return ResponseEntity.ok(response);
  }

  /**
   * Get infrastructure spec for a provider.
   *
   * <p>Example:
   *
   * <pre>
   * curl http://localhost:8080/api/v1/spec/weaviate
   * </pre>
   *
   * @param provider provider name
   * @return infrastructure spec
   */
  @GetMapping("/spec/{provider}")
  public ResponseEntity<SpecResponse> getSpec(@PathVariable final String provider) {
    log.info("Getting infrastructure spec for provider: {}", provider);

    final String spec = vectorDbService.getInfrastructureSpec(provider);

    if (spec == null) {
      return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok(new SpecResponse(provider, spec));
  }

  // DTOs
  public record DatabaseInfo(
      String id, String name, String version, int port, String apiType) {}

  public record DatabaseListResponse(java.util.List<DatabaseInfo> databases) {}

  public record SpecResponse(String provider, String spec) {}
}
