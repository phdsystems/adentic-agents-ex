# AgenticBoot Container Agent Example

Agent that manages Docker containers through natural language commands, demonstrating integration between the Agent interface and InfrastructureProvider.

## Features

- Natural language container management
- 8 supported containers: redis, kafka, rabbitmq, weaviate, chromadb, milvus, qdrant, pgvector
- REST API for container operations
- Comprehensive test coverage (28 unit tests)

## Quick Start

```bash
# Build
mvn clean package

# Run
java -jar target/agenticboot-container-agent-example-1.0.0-SNAPSHOT.jar
```

## REST API

### Execute Task

```bash
curl -X POST http://localhost:8080/task \
  -H "Content-Type: application/json" \
  -d '{"agentName":"ContainerAgent","task":"provision redis"}'
```

### List Containers

```bash
curl http://localhost:8080/containers
```

### Get Statistics

```bash
curl http://localhost:8080/stats
```

### Agent Info

```bash
curl http://localhost:8080/info
```

## Natural Language Commands

**Provision containers:**

```
- "provision redis"
- "start kafka"
- "provision postgres"
```

**List containers:**

```
- "list containers"
- "show containers"
```

**Get connection info:**

```
- "connection info for redis"
- "info for kafka"
```

**Check status:**

```
- "status"
- "health check"
```

**Stop containers:**

```
- "stop all containers"
- "cleanup"
```

## Supported Containers

| Container |      Type       | Default Port |
|-----------|-----------------|--------------|
| redis     | Cache           | 6379         |
| kafka     | Message Broker  | 9092         |
| rabbitmq  | Message Broker  | 5672         |
| weaviate  | Vector Database | 8080         |
| chromadb  | Vector Database | 8000         |
| milvus    | Vector Database | 19530        |
| qdrant    | Vector Database | 6333         |
| pgvector  | Vector Database | 5432         |

## Architecture

**ContainerAgent.java** - Core agent implementation
- Implements Agent interface
- Uses DockerInfrastructureProvider for container management
- Natural language task parsing
- Metadata tracking (task count, container info)

**ContainerAgentController.java** - REST API layer
- POST /task - Execute container management tasks
- GET /info - Agent information
- GET /stats - Usage statistics
- GET /containers - List provisioned containers

**ContainerAgentApplication.java** - Main application
- @AgenticBootApplication entry point
- Ultra-fast startup (16x faster than Spring Boot)
- 68% less memory usage

## Example Usage

### Provision Redis

```bash
curl -X POST http://localhost:8080/task \
  -H "Content-Type: application/json" \
  -d '{"agentName":"ContainerAgent","task":"provision redis"}'
```

Response:

```json
{
  "agentName": "ContainerAgent",
  "task": "provision redis",
  "output": "✓ Successfully provisioned redis container\n\nConnection Info:\n  Host: localhost\n  Ports: {6379=32768}\n  Status: RUNNING\n\nContainer ID: abc123...",
  "success": true,
  "metadata": {
    "containerType": "redis",
    "containerId": "abc123...",
    "host": "localhost",
    "ports": {"6379": 32768},
    "taskNumber": 1
  },
  "durationMs": 1250
}
```

### List Containers

```bash
curl http://localhost:8080/containers
```

Response:

```json
{
  "redis": {
    "id": "abc123...",
    "host": "localhost",
    "ports": {"6379": 32768},
    "status": "RUNNING"
  }
}
```

## Testing

28 comprehensive unit tests covering:
- Agent metadata verification
- Task routing (provision, list, connection info, status, stop)
- Statistics tracking
- Metadata verification
- Error handling
- Edge cases

Run tests:

```bash
mvn test
```

**Note:** Unit tests verify agent logic without requiring Docker. Full integration tests with actual container provisioning would require Docker to be running.

## Production Considerations

- **Docker Required:** Ensure Docker is running for actual container provisioning
- **Resource Management:** Containers consume memory and CPU - monitor usage
- **Cleanup:** Always cleanup containers when done (`stop all containers`)
- **Security:** Use appropriate network configurations and credentials in production
- **Monitoring:** Implement container health checks and monitoring
- **Rate Limiting:** Add rate limiting for container provisioning
- **Error Handling:** Implement retry logic for transient failures

## Dependencies

- **agent-boot** (1.0.0-SNAPSHOT) - AgenticBoot framework
- **adentic-core** (1.0.0-SNAPSHOT) - Core Agent interface
- **adentic-core-impl** (0.2.0-SNAPSHOT) - DockerInfrastructureProvider
- **JUnit 5** (5.10.2) - Testing framework
- **Lombok** (1.18.34) - Boilerplate reduction

## Implementation Details

### InfrastructureProvider Integration

```java
public class ContainerAgent implements Agent {
    private final InfrastructureProvider infrastructureProvider;
    private final Map<String, ProvisioningResult> provisionedContainers;

    public ContainerAgent() {
        this.infrastructureProvider = DockerInfrastructureProvider.create();
        this.provisionedContainers = new ConcurrentHashMap<>();
    }

    private TaskResult provisionContainer(String containerType) {
        InfrastructureSpec spec = getInfrastructureSpec(containerType);
        ProvisioningResult result = infrastructureProvider.provision(spec).block();
        provisionedContainers.put(containerType, result);
        return TaskResult.success(...);
    }
}
```

### Natural Language Processing

Uses keyword-based task routing:

```java
if (task.contains("provision") || task.contains("start")) {
    return provisionContainer(request, task, startTime);
}
if (task.contains("list")) {
    return listContainers(request, startTime);
}
// ... more routing logic
```

## Related Examples

- **agenticboot-simple-agent-example** - Basic agent implementation
- **agenticboot-agent-with-tools-example** - Tool-calling agent

## License

Part of the Adentic Framework
