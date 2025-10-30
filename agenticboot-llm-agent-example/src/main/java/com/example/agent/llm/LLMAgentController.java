package com.example.agent.llm;

import adeengineer.dev.agent.AgentInfo;
import adeengineer.dev.agent.TaskRequest;
import adeengineer.dev.agent.TaskResult;
import dev.adeengineer.adentic.boot.annotations.RestController;
import dev.adeengineer.adentic.boot.web.annotations.GetMapping;
import dev.adeengineer.adentic.boot.web.annotations.PostMapping;
import dev.adeengineer.adentic.boot.web.annotations.RequestBody;
import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for LLMAgent.
 *
 * <p>Provides HTTP endpoints for LLM-powered natural language processing through the agent.
 */
@RestController
public class LLMAgentController {

  private final LLMAgent agent;

  public LLMAgentController() {
    this.agent = new LLMAgent();
  }

  /**
   * Execute an LLM-powered task.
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
    stats.put("totalTokensUsed", agent.getTotalTokensUsed());
    stats.put("averageTokensPerTask", agent.getAverageTokensPerTask());
    stats.put("provider", agent.getProvider().getProviderName());
    stats.put("model", agent.getProvider().getModel());
    stats.put("providerHealthy", agent.getProvider().isHealthy());
    return stats;
  }

  /**
   * Get LLM provider information.
   *
   * @return provider info
   */
  @GetMapping("/provider")
  public Map<String, Object> getProviderInfo() {
    final Map<String, Object> providerInfo = new HashMap<>();
    providerInfo.put("name", agent.getProvider().getProviderName());
    providerInfo.put("model", agent.getProvider().getModel());
    providerInfo.put("healthy", agent.getProvider().isHealthy());
    providerInfo.put("supportsStreaming", agent.getProvider().supportsStreaming());
    return providerInfo;
  }
}
