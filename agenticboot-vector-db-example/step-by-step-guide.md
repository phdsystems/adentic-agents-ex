# Step-by-Step Guide: Vector Database Example

Get started with the AgenticBoot Vector Database Infrastructure example in under 5 minutes.

## Prerequisites

- **Java 21** or higher
- **Maven 3.8+**
- **Docker** (for auto-provisioning vector databases)

Verify your setup:

```bash
java -version    # Should show Java 21+
mvn -version     # Should show Maven 3.8+
docker --version # Should show Docker 20.10+
```

## Quick Start

### 1. Navigate to the Example

```bash
cd adentic-core/boot-examples/agenticboot-vector-db-example
```

### 2. Build the Project

```bash
mvn clean package
```

This creates an executable JAR with all dependencies included.

### 3. Run the Application

```bash
java -jar target/agenticboot-vector-db-example-1.0.0-SNAPSHOT.jar
```

You should see:

```
INFO  AgenticApplication - Starting AgenticBoot application...
INFO  VectorDbService - Initialized vector database infrastructure service
INFO  AgenticApplication - Application started on port 8080
```

## Try It Out

### List Available Vector Databases

Open a new terminal and run:

```bash
curl http://localhost:8080/api/v1/vector-db/providers
```

**Expected response:**

```json
{
  "providers": [
    "weaviate",
    "chromadb",
    "milvus",
    "qdrant",
    "pgvector"
  ],
  "count": 5
}
```

### Get Infrastructure Spec for Weaviate

```bash
curl http://localhost:8080/api/v1/vector-db/spec/weaviate
```

**Expected response:**

```json
{
  "provider": "weaviate",
  "description": "Weaviate - Cloud-native vector database with GraphQL/REST APIs\n\nImage: semitechnologies/weaviate:1.25.0\nPort: 8080 (HTTP API)\nEnvironment:\n  - AUTHENTICATION_ANONYMOUS_ACCESS_ENABLED=true\n  - PERSISTENCE_DATA_PATH=/var/lib/weaviate\n  - QUERY_DEFAULTS_LIMIT=25\n  - DEFAULT_VECTORIZER_MODULE=none\n\nUse Case: Production-ready vector database with rich GraphQL query API"
}
```

### Get All Infrastructure Specs

```bash
curl http://localhost:8080/api/v1/vector-db/specs
```

**Expected response:**

```json
{
  "specs": {
    "weaviate": "Weaviate - Cloud-native vector database...",
    "chromadb": "ChromaDB - Open-source embedding database...",
    "milvus": "Milvus - High-performance vector database...",
    "qdrant": "Qdrant - Vector similarity search engine...",
    "pgvector": "PGVector - PostgreSQL extension..."
  },
  "count": 5
}
```

## Understanding Vector Database Providers

### Weaviate

- **Best for**: Production workloads with GraphQL API
- **Port**: 8080
- **Features**: Rich query API, schema management, GraphQL/REST

### ChromaDB

- **Best for**: Development and prototyping
- **Port**: 8000
- **Features**: Simple REST API, easy to use, Python-friendly

### Milvus

- **Best for**: Large-scale production deployments
- **Ports**: 19530 (gRPC), 9091 (metrics)
- **Features**: High performance, distributed architecture, multi-tenancy

### Qdrant

- **Best for**: Real-time similarity search
- **Ports**: 6333 (HTTP), 6334 (gRPC)
- **Features**: Fast similarity search, REST/gRPC APIs, built-in filtering

### PGVector

- **Best for**: Existing PostgreSQL infrastructure
- **Port**: 5432
- **Features**: SQL interface, ACID transactions, existing PostgreSQL expertise

## What's Next?

### Auto-Provision a Vector Database (Advanced)

The infrastructure specs are designed to work with `InfrastructureProvider` for auto-provisioning:

```java
// In your code
InfrastructureProvider infra = DockerInfrastructureProvider.create();
ConnectionInfo weaviate = infra.provision(InfrastructureSpec.weaviate()).block();

// Use connection info
String endpoint = weaviate.host() + ":" + weaviate.port();
```

**Note**: This example demonstrates the specs. Full auto-provisioning requires `InfrastructureProvider` implementation (see complete workflow example).

### Integrate with Your Application

1. Choose a vector database based on your use case
2. Use the infrastructure spec to understand configuration
3. Auto-provision for development/testing with `InfrastructureProvider`
4. Manually provision for production deployments

### Explore Other Examples

- **Rate Limiting**: Protect vector database APIs from overload
- **Retry Logic**: Handle transient connection failures
- **Complete Workflow**: See vector databases in a full RAG system

## Need More Details?

See the full [README.md](README.md) for:
- Detailed provider comparisons
- Use case recommendations
- Production deployment guidance
- Integration patterns
- Auto-provisioning examples

## Troubleshooting

**Port 8080 already in use?**

```bash
# Find and kill the process using port 8080
lsof -ti:8080 | xargs kill -9
```

**Build failures?**

```bash
# Clean Maven cache and rebuild
mvn clean install -U
```

**Docker not available?**

This example doesn't require Docker to run. It only provides infrastructure specs. Docker is needed when you want to auto-provision vector databases using `InfrastructureProvider`.

## Understanding the Example

This example demonstrates:
1. **Infrastructure Specs**: Declarative descriptions of vector database configurations
2. **Provider Selection**: Comparing different vector database options
3. **Integration Ready**: Specs designed for auto-provisioning and manual setup

**Key Difference from Other Examples:**
- This example shows *infrastructure specifications*, not a running vector database
- Actual provisioning happens via `InfrastructureProvider` (see complete workflow example)
- This is a catalog/reference for choosing and configuring vector databases
