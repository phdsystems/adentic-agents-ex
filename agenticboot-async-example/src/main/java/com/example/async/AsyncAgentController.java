package com.example.async;

import dev.adeengineer.adentic.boot.annotations.Inject;
import dev.adeengineer.adentic.boot.annotations.RestController;
import dev.adeengineer.adentic.boot.web.ResponseEntity;
import dev.adeengineer.adentic.boot.web.annotations.*;

import lombok.extern.slf4j.Slf4j;

/**
 * REST controller for async agent operations - MIGRATED TO AGENTICBOOT.
 *
 * <p><b>BEFORE (Spring Boot):</b>
 *
 * <pre>{@code
 * @RestController
 * @RequestMapping("/api/v1/async")
 * public class AsyncAgentController {
 *     @Autowired private AsyncAgentOrchestrator orchestrator;
 *
 *     @PostMapping("/tasks")
 *     public ResponseEntity<AsyncTaskResponse> submitTask(@RequestBody AsyncTaskRequest request) {
 *         // ...
 *     }
 * }
 * }</pre>
 *
 * <p><b>AFTER (AgenticBoot):</b>
 *
 * <pre>{@code
 * @RestController
 * @RequestMapping("/api/v1/async")
 * public class AsyncAgentController {
 *     private final AsyncAgentOrchestrator orchestrator;
 *
 *     @Inject
 *     public AsyncAgentController(AsyncAgentOrchestrator orchestrator) {
 *         this.orchestrator = orchestrator;
 *     }
 *
 *     @PostMapping("/tasks")
 *     public ResponseEntity<AsyncTaskResponse> submitTask(@RequestBody AsyncTaskRequest request) {
 *         // Same code!
 *     }
 * }
 * }</pre>
 *
 * <p><b>Changes:</b>
 *
 * <ul>
 *   <li>✅ @Autowired → @Inject (constructor)
 *   <li>✅ Same annotations: @RestController, @RequestMapping, @PostMapping, @GetMapping
 *   <li>✅ Same patterns: @RequestBody, @PathVariable, ResponseEntity
 *   <li>✅ Zero Spring dependencies
 * </ul>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/async")
public class AsyncAgentController {

  private final AsyncAgentOrchestrator orchestrator;

  @Inject
  public AsyncAgentController(final AsyncAgentOrchestrator orchestrator) {
    this.orchestrator = orchestrator;
  }

  /**
   * Submit an async task.
   *
   * <p>Example:
   *
   * <pre>
   * curl -X POST http://localhost:8080/api/v1/async/tasks \
   *   -H "Content-Type: application/json" \
   *   -d '{"agentName": "Developer", "task": "Write authentication module"}'
   * </pre>
   *
   * @param request task request
   * @return task response with task ID
   */
  @PostMapping("/tasks")
  public ResponseEntity<AsyncTaskResponse> submitTask(@RequestBody final AsyncTaskRequest request) {
    log.info("Submitting task for agent: {}", request.agentName());

    AgentTask task = AgentTask.create(request.agentName(), request.task());
    String taskId = orchestrator.submitTask(task);

    AsyncTaskResponse response =
        new AsyncTaskResponse(taskId, request.agentName(), System.currentTimeMillis());

    return ResponseEntity.accepted().body(response);
  }

  /**
   * Get task status.
   *
   * <p>Example:
   *
   * <pre>
   * curl http://localhost:8080/api/v1/async/tasks/{taskId}
   * </pre>
   *
   * @param taskId task ID
   * @return task status response
   */
  @GetMapping("/tasks/{taskId}")
  public ResponseEntity<TaskStatusResponse> getTaskStatus(@PathVariable final String taskId) {
    TaskState state = orchestrator.getTaskStatus(taskId);

    if (state == null) {
      return ResponseEntity.notFound().build();
    }

    TaskStatusResponse response = new TaskStatusResponse(taskId, state.name());
    return ResponseEntity.ok(response);
  }

  // DTOs
  public record AsyncTaskRequest(String agentName, String task) {}

  public record AsyncTaskResponse(String taskId, String agentName, long submittedAt) {}

  public record TaskStatusResponse(String taskId, String state) {}
}
