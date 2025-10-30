package com.example.agent.container;

import adeengineer.dev.agent.Agent;
import adeengineer.dev.agent.AgentInfo;
import adeengineer.dev.agent.TaskRequest;
import adeengineer.dev.agent.TaskResult;
import dev.adeengineer.adentic.providers.infrastructure.DockerInfrastructureProvider;
import dev.adeengineer.infrastructure.InfrastructureProvider;
import dev.adeengineer.infrastructure.model.ConnectionInfo;
import dev.adeengineer.infrastructure.model.InfrastructureSpec;
import dev.adeengineer.infrastructure.model.ProvisioningResult;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.extern.slf4j.Slf4j;

/**
 * Agent that manages Docker containers through natural language commands.
 *
 * <p>This agent demonstrates integration between the Agent interface and InfrastructureProvider,
 * allowing container management through natural language tasks.
 *
 * <p>Supported containers:
 *
 * <ul>
 *   <li>redis - Redis cache
 *   <li>kafka - Apache Kafka message broker
 *   <li>rabbitmq - RabbitMQ message broker
 *   <li>weaviate - Weaviate vector database
 *   <li>chromadb - ChromaDB vector database
 *   <li>milvus - Milvus vector database
 *   <li>qdrant - Qdrant vector database
 *   <li>pgvector - PostgreSQL with pgvector extension
 * </ul>
 *
 * <p>Example tasks:
 *
 * <pre>{@code
 * agent.executeTask(TaskRequest.of("ContainerAgent", "provision redis"));
 * agent.executeTask(TaskRequest.of("ContainerAgent", "list containers"));
 * agent.executeTask(TaskRequest.of("ContainerAgent", "connection info for redis"));
 * agent.executeTask(TaskRequest.of("ContainerAgent", "stop all containers"));
 * }</pre>
 */
@Slf4j
public class ContainerAgent implements Agent {

  private static final String AGENT_NAME = "ContainerAgent";
  private static final String AGENT_DESCRIPTION =
      "An agent that manages Docker containers (redis, kafka, postgres, vector databases) through natural language";

  private final InfrastructureProvider infrastructureProvider;
  private final Map<String, ProvisioningResult> provisionedContainers;
  private final AtomicInteger taskCounter = new AtomicInteger(0);

  public ContainerAgent() {
    this.infrastructureProvider = new DockerInfrastructureProvider();
    this.provisionedContainers = new ConcurrentHashMap<>();
    log.info("ContainerAgent initialized with DockerInfrastructureProvider");
  }

  @Override
  public String getName() {
    return AGENT_NAME;
  }

  @Override
  public String getDescription() {
    return AGENT_DESCRIPTION;
  }

  @Override
  public List<String> getCapabilities() {
    return List.of(
        "container-provisioning",
        "container-management",
        "docker-integration",
        "infrastructure-automation",
        "connection-info-retrieval");
  }

  @Override
  public AgentInfo getAgentInfo() {
    return AgentInfo.of(getName(), getDescription(), getCapabilities());
  }

  @Override
  public TaskResult executeTask(final TaskRequest request) {
    final long startTime = System.currentTimeMillis();
    log.info("Executing task: {}", request.task());

    try {
      final String task = request.task().toLowerCase();

      // Provision container
      if (task.contains("provision") || task.contains("start")) {
        return provisionContainer(request, task, startTime);
      }

      // List containers
      if (task.contains("list")) {
        return listContainers(request, startTime);
      }

      // Get connection info
      if (task.contains("connection") || task.contains("info")) {
        return getConnectionInfo(request, task, startTime);
      }

      // Stop/cleanup containers
      if (task.contains("stop") || task.contains("cleanup")) {
        return stopContainers(request, startTime);
      }

      // Status check
      if (task.contains("status") || task.contains("health")) {
        return checkStatus(request, startTime);
      }

      // Default response
      return generateHelpResponse(request, startTime);

    } catch (final Exception e) {
      log.error("Task execution failed", e);
      return TaskResult.failureWithException(AGENT_NAME, request.task(), e);
    }
  }

  private TaskResult provisionContainer(
      final TaskRequest request, final String task, final long startTime) {
    final String containerType = extractContainerType(task);

    if (containerType == null) {
      return TaskResult.failure(
          AGENT_NAME,
          request.task(),
          "Could not identify container type. Supported: redis, kafka, rabbitmq, weaviate, chromadb, milvus, qdrant, pgvector");
    }

    try {
      final InfrastructureSpec spec = getInfrastructureSpec(containerType);
      final ProvisioningResult result = infrastructureProvider.provision(spec);

      if (result.isSuccessful()) {
        provisionedContainers.put(containerType, result);
        final ConnectionInfo info = result.connectionInfo();

        final String output =
            String.format(
                "✓ Successfully provisioned %s container\n\n"
                    + "Connection Info:\n"
                    + "  Host: %s\n"
                    + "  Ports: %s\n"
                    + "  Status: RUNNING",
                containerType,
                info.host(),
                info.ports());

        final long durationMs = System.currentTimeMillis() - startTime;
        final Map<String, Object> metadata = buildMetadata(containerType, result);

        log.info("Successfully provisioned {} container in {}ms", containerType, durationMs);
        return TaskResult.success(AGENT_NAME, request.task(), output, metadata, durationMs);
      } else {
        final String error =
            result.error().isPresent()
                ? result.error().get().getMessage()
                : "Unknown provisioning error";
        return TaskResult.failure(
            AGENT_NAME, request.task(), "Failed to provision " + containerType + ": " + error);
      }
    } catch (final Exception e) {
      log.error("Failed to provision container: {}", containerType, e);
      return TaskResult.failure(
          AGENT_NAME,
          request.task(),
          "Error provisioning " + containerType + ": " + e.getMessage());
    }
  }

  private TaskResult listContainers(final TaskRequest request, final long startTime) {
    final StringBuilder output = new StringBuilder();
    output.append("Running Containers:\n\n");

    if (provisionedContainers.isEmpty()) {
      output.append("No containers currently running.\n\n");
      output.append("Try: 'provision redis' or 'provision postgres'");
    } else {
      int index = 1;
      for (final Map.Entry<String, ProvisioningResult> entry :
          provisionedContainers.entrySet()) {
        final String type = entry.getKey();
        final ProvisioningResult result = entry.getValue();
        final ConnectionInfo info = result.connectionInfo();

        output.append(
            String.format(
                "%d. %s\n" + "   Host: %s\n" + "   Ports: %s\n\n",
                index++, type.toUpperCase(), info.host(), info.ports()));
      }
    }

    final long durationMs = System.currentTimeMillis() - startTime;
    final Map<String, Object> metadata = new HashMap<>();
    metadata.put("containerCount", provisionedContainers.size());
    metadata.put("taskNumber", taskCounter.incrementAndGet());

    return TaskResult.success(
        AGENT_NAME, request.task(), output.toString(), metadata, durationMs);
  }

  private TaskResult getConnectionInfo(
      final TaskRequest request, final String task, final long startTime) {
    final String containerType = extractContainerType(task);

    if (containerType == null) {
      return TaskResult.failure(
          AGENT_NAME, request.task(), "Please specify container type (e.g., 'connection info for redis')");
    }

    final ProvisioningResult result = provisionedContainers.get(containerType);
    if (result == null) {
      return TaskResult.failure(
          AGENT_NAME,
          request.task(),
          "Container '" + containerType + "' not found. Provision it first with 'provision " + containerType + "'");
    }

    final ConnectionInfo info = result.connectionInfo();
    final String output =
        String.format(
            "Connection Information for %s:\n\n"
                + "Host: %s\n"
                + "Ports: %s\n"
                + "Status: RUNNING",
            containerType.toUpperCase(), info.host(), info.ports());

    final long durationMs = System.currentTimeMillis() - startTime;
    final Map<String, Object> metadata = buildMetadata(containerType, result);

    return TaskResult.success(AGENT_NAME, request.task(), output, metadata, durationMs);
  }

  private TaskResult stopContainers(final TaskRequest request, final long startTime) {
    final int count = provisionedContainers.size();

    if (count == 0) {
      return TaskResult.success(
          AGENT_NAME,
          request.task(),
          "No containers to stop.",
          Map.of("stoppedCount", 0),
          System.currentTimeMillis() - startTime);
    }

    try {
      infrastructureProvider.close();
      provisionedContainers.clear();

      final String output =
          String.format("✓ Stopped and cleaned up %d container(s) successfully.", count);

      final long durationMs = System.currentTimeMillis() - startTime;
      final Map<String, Object> metadata = new HashMap<>();
      metadata.put("stoppedCount", count);
      metadata.put("taskNumber", taskCounter.incrementAndGet());

      log.info("Stopped {} containers in {}ms", count, durationMs);
      return TaskResult.success(AGENT_NAME, request.task(), output, metadata, durationMs);

    } catch (final Exception e) {
      log.error("Error stopping containers", e);
      return TaskResult.failure(
          AGENT_NAME, request.task(), "Error stopping containers: " + e.getMessage());
    }
  }

  private TaskResult checkStatus(final TaskRequest request, final long startTime) {
    final boolean healthy = infrastructureProvider.isHealthy();
    final int count = provisionedContainers.size();

    final String output =
        String.format(
            "Infrastructure Status:\n\n"
                + "Health: %s\n"
                + "Running Containers: %d\n"
                + "Provider: DockerInfrastructureProvider",
            healthy ? "HEALTHY" : "UNHEALTHY", count);

    final long durationMs = System.currentTimeMillis() - startTime;
    final Map<String, Object> metadata = new HashMap<>();
    metadata.put("healthy", healthy);
    metadata.put("containerCount", count);
    metadata.put("taskNumber", taskCounter.incrementAndGet());

    return TaskResult.success(AGENT_NAME, request.task(), output, metadata, durationMs);
  }

  private TaskResult generateHelpResponse(final TaskRequest request, final long startTime) {
    final String output =
        "I'm a container management agent. I can help you with:\n\n"
            + "1. Provision containers:\n"
            + "   - 'provision redis', 'start kafka', 'provision postgres'\n\n"
            + "2. List containers:\n"
            + "   - 'list containers', 'show containers'\n\n"
            + "3. Get connection info:\n"
            + "   - 'connection info for redis', 'info for kafka'\n\n"
            + "4. Check status:\n"
            + "   - 'status', 'health check'\n\n"
            + "5. Stop containers:\n"
            + "   - 'stop all containers', 'cleanup'\n\n"
            + "Supported containers:\n"
            + "  redis, kafka, rabbitmq, weaviate, chromadb, milvus, qdrant, pgvector";

    final long durationMs = System.currentTimeMillis() - startTime;
    final Map<String, Object> metadata = new HashMap<>();
    metadata.put("taskNumber", taskCounter.incrementAndGet());

    return TaskResult.success(AGENT_NAME, request.task(), output, metadata, durationMs);
  }

  private String extractContainerType(final String task) {
    final String[] supportedTypes = {
      "redis", "kafka", "rabbitmq", "weaviate", "chromadb", "milvus", "qdrant", "pgvector",
      "postgres"
    };

    for (final String type : supportedTypes) {
      if (task.contains(type)) {
        // Map postgres to pgvector
        return "postgres".equals(type) ? "pgvector" : type;
      }
    }
    return null;
  }

  private InfrastructureSpec getInfrastructureSpec(final String containerType) {
    return switch (containerType) {
      case "redis" -> InfrastructureSpec.redis();
      case "kafka" -> InfrastructureSpec.kafka();
      case "rabbitmq" -> InfrastructureSpec.rabbitmq();
      case "weaviate" -> InfrastructureSpec.weaviate();
      case "chromadb" -> InfrastructureSpec.chromadb();
      case "milvus" -> InfrastructureSpec.milvus();
      case "qdrant" -> InfrastructureSpec.qdrant();
      case "pgvector" -> InfrastructureSpec.pgvector();
      default ->
          throw new IllegalArgumentException("Unsupported container type: " + containerType);
    };
  }

  private Map<String, Object> buildMetadata(
      final String containerType, final ProvisioningResult result) {
    final Map<String, Object> metadata = new HashMap<>();
    metadata.put("containerType", containerType);
    metadata.put("host", result.connectionInfo().host());
    metadata.put("ports", result.connectionInfo().ports());
    metadata.put("taskNumber", taskCounter.incrementAndGet());
    return metadata;
  }

  /**
   * Get the total number of tasks processed.
   *
   * @return task count
   */
  public int getTaskCount() {
    return taskCounter.get();
  }

  /**
   * Get the number of currently running containers.
   *
   * @return container count
   */
  public int getContainerCount() {
    return provisionedContainers.size();
  }

  /**
   * Get the map of provisioned containers.
   *
   * @return map of container type to provisioning result
   */
  public Map<String, ProvisioningResult> getProvisionedContainers() {
    return new HashMap<>(provisionedContainers);
  }

  /**
   * Cleanup resources (close infrastructure provider).
   */
  public void cleanup() {
    try {
      infrastructureProvider.close();
      provisionedContainers.clear();
      log.info("ContainerAgent cleaned up successfully");
    } catch (final Exception e) {
      log.error("Error during cleanup", e);
    }
  }
}
