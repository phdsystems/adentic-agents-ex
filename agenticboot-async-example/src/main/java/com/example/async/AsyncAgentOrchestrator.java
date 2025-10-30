package com.example.async;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import dev.adeengineer.adentic.boot.annotations.Inject;
import dev.adeengineer.adentic.boot.annotations.Service;
import dev.adeengineer.adentic.boot.event.EventBus;

import lombok.extern.slf4j.Slf4j;

/**
 * Async agent orchestrator - MIGRATED TO AGENTICBOOT.
 *
 * <p><b>BEFORE (Spring Boot):</b>
 *
 * <pre>{@code
 * @Service
 * public class AsyncAgentOrchestrator {
 *     @Autowired private ApplicationEventPublisher eventPublisher;
 *     @Autowired private AgentRegistry agentRegistry;
 * }
 * }</pre>
 *
 * <p><b>AFTER (AgenticBoot):</b>
 *
 * <pre>{@code
 * @Service
 * public class AsyncAgentOrchestrator {
 *     private final EventBus eventBus;
 *
 *     @Inject
 *     public AsyncAgentOrchestrator(EventBus eventBus) {
 *         this.eventBus = eventBus;
 *     }
 * }
 * }</pre>
 *
 * <p><b>Changes:</b>
 *
 * <ul>
 *   <li>✅ @Autowired → @Inject (constructor injection)
 *   <li>✅ ApplicationEventPublisher → EventBus
 *   <li>✅ publishEvent() → publish()
 *   <li>✅ Zero Spring dependencies
 * </ul>
 */
@Slf4j
@Service
public class AsyncAgentOrchestrator {

  private final EventBus eventBus;
  private final ExecutorService agentExecutor;
  private final Map<String, TaskState> taskRegistry = new ConcurrentHashMap<>();

  @Inject
  public AsyncAgentOrchestrator(final EventBus eventBus) {
    this.eventBus = eventBus;
    this.agentExecutor = Executors.newFixedThreadPool(20);
  }

  /**
   * Submit a task asynchronously.
   *
   * @param task the task to submit
   * @return task ID
   */
  public String submitTask(final AgentTask task) {
    taskRegistry.put(task.getId(), TaskState.QUEUED);

    // Publish event using EventBus (not Spring's ApplicationEventPublisher)
    eventBus.publish(new TaskSubmittedEvent(task.getId(), task.getAgentName()));

    CompletableFuture.supplyAsync(
            () -> {
              taskRegistry.put(task.getId(), TaskState.RUNNING);
              eventBus.publish(new TaskStartedEvent(task.getId(), task.getAgentName()));

              // Simulate agent execution
              try {
                Thread.sleep(1000 + (long) (Math.random() * 2000));
              } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
              }

              taskRegistry.put(task.getId(), TaskState.COMPLETED);
              eventBus.publish(new TaskCompletedEvent(task.getId(), task.getAgentName()));

              return "Result from " + task.getAgentName();
            },
            agentExecutor)
        .exceptionally(
            error -> {
              taskRegistry.put(task.getId(), TaskState.FAILED);
              eventBus.publish(new TaskFailedEvent(task.getId(), task.getAgentName(), error));
              return null;
            });

    log.info("Task submitted: {} (agent: {})", task.getId(), task.getAgentName());
    return task.getId();
  }

  /**
   * Get task status.
   *
   * @param taskId task ID
   * @return task state
   */
  public TaskState getTaskStatus(final String taskId) {
    return taskRegistry.get(taskId);
  }

  // Event classes (simple POJOs, no Spring ApplicationEvent)
  public record TaskSubmittedEvent(String taskId, String agentName) {}

  public record TaskStartedEvent(String taskId, String agentName) {}

  public record TaskCompletedEvent(String taskId, String agentName) {}

  public record TaskFailedEvent(String taskId, String agentName, Throwable error) {}
}
