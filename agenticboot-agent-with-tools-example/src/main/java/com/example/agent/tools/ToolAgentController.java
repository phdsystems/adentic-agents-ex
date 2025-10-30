package com.example.agent.tools;

import adeengineer.dev.agent.AgentInfo;
import adeengineer.dev.agent.TaskRequest;
import adeengineer.dev.agent.TaskResult;
import dev.adeengineer.adentic.boot.annotations.RestController;
import dev.adeengineer.adentic.boot.web.annotations.GetMapping;
import dev.adeengineer.adentic.boot.web.annotations.PostMapping;
import dev.adeengineer.adentic.boot.web.annotations.RequestBody;
import java.util.List;
import java.util.Map;

/**
 * REST controller for ToolAgent.
 *
 * <p>Provides HTTP endpoints to interact with the tool-calling agent:
 *
 * <ul>
 *   <li>POST /task - Execute a task (may use tools)
 *   <li>GET /info - Get agent information
 *   <li>GET /tools - Get available tools
 *   <li>GET /stats - Get agent statistics
 * </ul>
 */
@RestController
public class ToolAgentController {
  private final ToolAgent agent;

  public ToolAgentController() {
    this.agent = new ToolAgent();
  }

  /**
   * Execute a task.
   *
   * <p>The agent will analyze the task, select appropriate tools if needed, and execute them.
   *
   * <p>Request body:
   *
   * <pre>{@code
   * {
   *   "agentName": "ToolAgent",
   *   "task": "What is 5 + 3?",
   *   "context": {
   *     "key": "value"
   *   }
   * }
   * }</pre>
   *
   * @param request Task request
   * @return Task result with tool execution details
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
   * Get available tools.
   *
   * <p>Returns list of tools the agent can use, including their parameters.
   *
   * @return List of tool information
   */
  @GetMapping("/tools")
  public List<ToolInfo> getTools() {
    return agent.getAvailableTools();
  }

  /**
   * Get agent statistics.
   *
   * <p>Returns statistics about agent usage and tool calls.
   *
   * @return Statistics map
   */
  @GetMapping("/stats")
  public Map<String, Object> getStats() {
    return Map.of(
        "taskCount", agent.getTaskCount(),
        "toolCallCount", agent.getToolCallCount(),
        "availableTools", agent.getAvailableTools().size());
  }
}
