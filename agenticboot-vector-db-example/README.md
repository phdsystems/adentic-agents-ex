# AgenticBoot Vector Database Example

Example demonstrating vector database infrastructure auto-provisioning for semantic search and RAG systems.

## What This Demonstrates

✅ **5 vector database providers** - Weaviate, ChromaDB, Milvus, Qdrant, PGVector
✅ **Infrastructure auto-provisioning** - Docker containers managed automatically
✅ **Multi-container setups** - Milvus with etcd dependency
✅ **Production-ready specs** - Container images, ports, environment variables

## Features

1. **Vector Database Infrastructure Specs**
   - Weaviate (GraphQL/REST API)
   - ChromaDB (REST API)
   - Milvus (gRPC with etcd)
   - Qdrant (REST/gRPC)
   - PGVector (PostgreSQL extension)
2. **Infrastructure Pattern**
   - Auto-provisioning for development/testing
   - Manual connection for production
   - Health checking and connection management

**Note:** This example demonstrates infrastructure specifications. Actual vector database providers (MemoryProvider implementations) are planned for future implementation.

## Build and Run

### Build

```bash
mvn clean package
```

### Run

```bash
java -jar target/agenticboot-vector-db-example-1.0.0-SNAPSHOT.jar
```

## API Usage

### 1. List Available Databases

```bash
curl http://localhost:8080/api/v1/databases
```

**Response:**

```json
{
  "databases": [
    {
      "id": "weaviate",
      "name": "Weaviate",
      "version": "1.25.0",
      "port": 8080,
      "apiType": "GraphQL/REST API"
    },
    {
      "id": "chromadb",
      "name": "ChromaDB",
      "version": "0.5.0",
      "port": 8000,
      "apiType": "REST API"
    },
    {
      "id": "milvus",
      "name": "Milvus",
      "version": "2.4.1",
      "port": 19530,
      "apiType": "gRPC API"
    },
    {
      "id": "qdrant",
      "name": "Qdrant",
      "version": "1.9.1",
      "port": 6333,
      "apiType": "REST/gRPC API"
    },
    {
      "id": "pgvector",
      "name": "PGVector",
      "version": "pg16",
      "port": 5432,
      "apiType": "PostgreSQL extension"
    }
  ]
}
```

### 2. Get Infrastructure Spec

```bash
curl http://localhost:8080/api/v1/spec/weaviate
```

**Response:**

```json
{
  "provider": "weaviate",
  "spec": "InfrastructureSpec.weaviate()..."
}
```

## Infrastructure Usage (Future)

When vector database providers are implemented, usage will be:

### Auto-Provisioning Mode (Development/Testing)

```java
// Provision Weaviate automatically
InfrastructureProvider infra = DockerInfrastructureProvider.create();
ConnectionInfo weaviateConn = infra.provision(InfrastructureSpec.weaviate()).block();

// Create memory provider with auto-provisioned connection
WeaviateMemoryProvider memory = new WeaviateMemoryProvider(
    weaviateConn.getUrl(),
    embeddingsProvider
);

// Use for semantic search
MemoryEntry entry = new MemoryEntry("id-1", "Document content", Map.of("type", "doc"));
memory.store(entry).block();

List<MemoryEntry> results = memory.search("query", 5).collectList().block();
```

### Manual Connection Mode (Production)

```java
// Use existing production deployment
WeaviateMemoryProvider memory = new WeaviateMemoryProvider(
    "https://weaviate-prod.example.com",
    embeddingsProvider
);

memory.store(entry).block();
```

## Vector Database Comparison

|   Database   |      Best For      |     API      |         Strengths          |
|--------------|--------------------|--------------|----------------------------|
| **Weaviate** | Production RAG     | GraphQL/REST | Feature-rich, cloud-native |
| **ChromaDB** | Quick prototypes   | REST         | Lightweight, easy setup    |
| **Milvus**   | Large-scale search | gRPC         | High performance, scalable |
| **Qdrant**   | Fast similarity    | REST/gRPC    | Speed, filtering           |
| **PGVector** | Existing Postgres  | SQL          | Familiar, integrated       |

## Files

```
agenticboot-vector-db-example/
├── pom.xml                         # Maven dependencies
├── README.md                       # This file
└── src/main/java/com/example/vectordb/
    ├── VectorDbApplication.java    # Main application
    ├── VectorDbService.java        # Infrastructure specs
    └── VectorDbController.java     # REST API
```

## References

- [Vector Database Design](../../../adentic-core-impl/doc/3-design/vector-database-providers-design.md)
- [Implementation Guide](../../../adentic-core-impl/doc/3-design/vector-database-implementation-guide.md)
- [InfrastructureSpec](../../../adentic-core/src/main/java/dev/adeengineer/infrastructure/model/InfrastructureSpec.java)
