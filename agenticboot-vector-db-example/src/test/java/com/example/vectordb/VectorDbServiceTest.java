package com.example.vectordb;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for VectorDbService.
 *
 * <p>Tests verify:
 *
 * <ul>
 *   <li>Service initialization
 *   <li>Available vector database providers
 *   <li>Infrastructure spec retrieval
 *   <li>Spec validity and content
 * </ul>
 */
class VectorDbServiceTest {

  private VectorDbService service;

  @BeforeEach
  void setUp() {
    service = new VectorDbService();
  }

  @Test
  void testGetProvidersReturnsAllFiveProviders() {
    final VectorDbService.ProvidersResponse response = service.getProviders();

    assertNotNull(response);
    assertNotNull(response.providers());
    assertEquals(5, response.count());
    assertEquals(5, response.providers().size());
  }

  @Test
  void testGetProvidersIncludesExpectedProviders() {
    final VectorDbService.ProvidersResponse response = service.getProviders();

    assertTrue(response.providers().contains("weaviate"));
    assertTrue(response.providers().contains("chromadb"));
    assertTrue(response.providers().contains("milvus"));
    assertTrue(response.providers().contains("qdrant"));
    assertTrue(response.providers().contains("pgvector"));
  }

  @Test
  void testGetSpecWeaviate() {
    final VectorDbService.SpecResponse response = service.getSpec("weaviate");

    assertNotNull(response);
    assertEquals("weaviate", response.provider());
    assertNotNull(response.description());
    assertTrue(response.description().contains("Weaviate"));
    assertTrue(response.description().contains("semitechnologies/weaviate"));
    assertTrue(response.description().contains("8080"));
  }

  @Test
  void testGetSpecChromaDB() {
    final VectorDbService.SpecResponse response = service.getSpec("chromadb");

    assertNotNull(response);
    assertEquals("chromadb", response.provider());
    assertNotNull(response.description());
    assertTrue(response.description().contains("ChromaDB"));
    assertTrue(response.description().contains("chromadb/chroma"));
    assertTrue(response.description().contains("8000"));
  }

  @Test
  void testGetSpecMilvus() {
    final VectorDbService.SpecResponse response = service.getSpec("milvus");

    assertNotNull(response);
    assertEquals("milvus", response.provider());
    assertNotNull(response.description());
    assertTrue(response.description().contains("Milvus"));
    assertTrue(response.description().contains("milvusdb/milvus"));
    assertTrue(response.description().contains("19530"));
  }

  @Test
  void testGetSpecQdrant() {
    final VectorDbService.SpecResponse response = service.getSpec("qdrant");

    assertNotNull(response);
    assertEquals("qdrant", response.provider());
    assertNotNull(response.description());
    assertTrue(response.description().contains("Qdrant"));
    assertTrue(response.description().contains("qdrant/qdrant"));
    assertTrue(response.description().contains("6333"));
  }

  @Test
  void testGetSpecPGVector() {
    final VectorDbService.SpecResponse response = service.getSpec("pgvector");

    assertNotNull(response);
    assertEquals("pgvector", response.provider());
    assertNotNull(response.description());
    assertTrue(response.description().contains("PGVector"));
    assertTrue(response.description().contains("pgvector/pgvector"));
    assertTrue(response.description().contains("5432"));
  }

  @Test
  void testGetAllSpecsReturnsAllProviders() {
    final VectorDbService.AllSpecsResponse response = service.getAllSpecs();

    assertNotNull(response);
    assertNotNull(response.specs());
    assertEquals(5, response.count());
    assertEquals(5, response.specs().size());
  }

  @Test
  void testGetAllSpecsContainsAllProviders() {
    final VectorDbService.AllSpecsResponse response = service.getAllSpecs();

    assertTrue(response.specs().containsKey("weaviate"));
    assertTrue(response.specs().containsKey("chromadb"));
    assertTrue(response.specs().containsKey("milvus"));
    assertTrue(response.specs().containsKey("qdrant"));
    assertTrue(response.specs().containsKey("pgvector"));
  }

  @Test
  void testAllSpecsHaveDescriptions() {
    final VectorDbService.AllSpecsResponse response = service.getAllSpecs();

    response
        .specs()
        .forEach(
            (provider, description) -> {
              assertNotNull(description);
              assertFalse(description.isBlank());
            });
  }

  @Test
  void testSpecDescriptionsContainUsefulInformation() {
    final VectorDbService.AllSpecsResponse response = service.getAllSpecs();

    // Verify each spec contains image and port information
    response
        .specs()
        .forEach(
            (provider, description) -> {
              assertTrue(
                  description.contains("Image:") || description.contains("Milvus:"),
                  provider + " should have image information");
              assertTrue(
                  description.contains("Port:") || description.contains("ports:"),
                  provider + " should have port information");
            });
  }

  @Test
  void testWeaviateSpecContainsGraphQLInfo() {
    final VectorDbService.SpecResponse response = service.getSpec("weaviate");

    assertTrue(response.description().contains("GraphQL"));
  }

  @Test
  void testMilvusSpecContainsMultiContainerInfo() {
    final VectorDbService.SpecResponse response = service.getSpec("milvus");

    // Milvus requires etcd, so should mention multiple containers
    assertTrue(response.description().contains("etcd"));
  }

  @Test
  void testChromaDBSpecContainsRESTInfo() {
    final VectorDbService.SpecResponse response = service.getSpec("chromadb");

    assertTrue(response.description().contains("REST"));
  }

  @Test
  void testQdrantSpecContainsGRPCInfo() {
    final VectorDbService.SpecResponse response = service.getSpec("qdrant");

    assertTrue(response.description().contains("gRPC"));
  }

  @Test
  void testPGVectorSpecContainsPostgreSQLInfo() {
    final VectorDbService.SpecResponse response = service.getSpec("pgvector");

    assertTrue(response.description().contains("PostgreSQL"));
  }
}
