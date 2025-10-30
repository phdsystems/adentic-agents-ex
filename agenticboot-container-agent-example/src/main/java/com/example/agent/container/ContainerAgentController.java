package com.example.agent.container;

import adeengineer.dev.agent.AgentInfo;
import adeengineer.dev.agent.TaskRequest;
import adeengineer.dev.agent.TaskResult;
import dev.adeengineer.adentic.boot.annotations.RestController;
import dev.adeengineer.adentic.boot.web.annotations.GetMapping;
import dev.adeengineer.adentic.boot.web.annotations.PostMapping;
import dev.adeengineer.adentic.boot.web.annotations.RequestBody;
import dev.adeengineer.infrastructure.model.ProvisioningResult;
import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for ContainerAgent.
 *
 * <p>Provides HTTP endpoints for container management through the agent.
 */
@RestController
public class ContainerAgentController {

  private final ContainerAgent agent;

  public ContainerAgentController() {
    this.agent = new ContainerAgent();
  }

  /**
   * Execute a container management task.
   *
   * @param request task request
   * @return task result
   */
  @PostMapping("/task")
  public TaskResult executeTask(@RequestBody final TaskRequest request) {
    return agent.executeTask(request);
  }

  /**
   * Get agent information.
   *
   * @return agent info
   */
  @GetMapping("/info")
  public AgentInfo getInfo() {
    return agent.getAgentInfo();
  }

  /**
   * Get agent statistics.
   *
   * @return statistics map
   */
  @GetMapping("/stats")
  public Map<String, Object> getStats() {
    final Map<String, Object> stats = new HashMap<>();
    stats.put("taskCount", agent.getTaskCount());
    stats.put("containerCount", agent.getContainerCount());
    stats.put("providerType", "DockerInfrastructureProvider");
    return stats;
  }

  /**
   * Get list of provisioned containers.
   *
   * @return map of container type to connection info
   */
  @GetMapping("/containers")
  public Map<String, Map<String, Object>> getContainers() {
    final Map<String, Map<String, Object>> containers = new HashMap<>();

    for (final Map.Entry<String, ProvisioningResult> entry :
        agent.getProvisionedContainers().entrySet()) {
      final String type = entry.getKey();
      final ProvisioningResult result = entry.getValue();

      final Map<String, Object> containerInfo = new HashMap<>();
      containerInfo.put("type", type);
      containerInfo.put("host", result.connectionInfo().host());
      containerInfo.put("ports", result.connectionInfo().ports());
      containerInfo.put("status", result.isSuccessful() ? "RUNNING" : "FAILED");

      containers.put(type, containerInfo);
    }

    return containers;
  }
}
