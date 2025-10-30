package com.example.agent;

import adeengineer.dev.agent.AgentInfo;
import adeengineer.dev.agent.TaskRequest;
import adeengineer.dev.agent.TaskResult;
import dev.adeengineer.adentic.boot.annotations.RestController;
import dev.adeengineer.adentic.boot.web.annotations.GetMapping;
import dev.adeengineer.adentic.boot.web.annotations.PostMapping;
import dev.adeengineer.adentic.boot.web.annotations.RequestBody;
import java.util.Map;

/**
 * REST controller for SimpleAgent.
 *
 * <p>Provides HTTP endpoints to interact with the agent:
 *
 * <ul>
 *   <li>POST /task - Execute a task
 *   <li>GET /info - Get agent information
 *   <li>GET /stats - Get agent statistics
 * </ul>
 */
@RestController
public class SimpleAgentController {
  private final SimpleAgent agent;

  public SimpleAgentController() {
    this.agent = new SimpleAgent();
  }

  /**
   * Execute a task.
   *
   * <p>Request body:
   *
   * <pre>{@code
   * {
   *   "agentName": "SimpleAgent",
   *   "task": "What can you do?",
   *   "context": {
   *     "key": "value"
   *   }
   * }
   * }</pre>
   *
   * @param request Task request
   * @return Task result
   */
  @PostMapping("/task")
  public TaskResult executeTask(@RequestBody final TaskRequest request) {
    return agent.executeTask(request);
  }

  /**
   * Get agent information.
   *
   * <p>Returns agent metadata including name, description, and capabilities.
   *
   * @return Agent info
   */
  @GetMapping("/info")
  public AgentInfo getInfo() {
    return agent.getAgentInfo();
  }

  /**
   * Get agent statistics.
   *
   * <p>Returns statistics about agent usage.
   *
   * @return Statistics map
   */
  @GetMapping("/stats")
  public Map<String, Object> getStats() {
    return Map.of(
        "taskCount", agent.getTaskCount(),
        "totalTokensUsed", agent.getTotalTokensUsed(),
        "avgTokensPerTask",
            agent.getTaskCount() > 0
                ? (double) agent.getTotalTokensUsed() / agent.getTaskCount()
                : 0.0);
  }
}
