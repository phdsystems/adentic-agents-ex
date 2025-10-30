package com.example.async;

import com.example.async.AsyncAgentOrchestrator.*;

import dev.adeengineer.adentic.boot.annotations.Component;
import dev.adeengineer.adentic.boot.annotations.Inject;
import dev.adeengineer.adentic.boot.event.EventBus;

import lombok.extern.slf4j.Slf4j;

/**
 * Event listener for task lifecycle events - MIGRATED TO AGENTICBOOT.
 *
 * <p><b>BEFORE (Spring Boot):</b>
 *
 * <pre>{@code
 * @Component
 * public class TaskEventListener {
 *
 *     @Async
 *     @EventListener
 *     public void onTaskCompleted(TaskCompletedEvent event) {
 *         log.info("Task completed: {}", event.taskId());
 *     }
 * }
 * }</pre>
 *
 * <p><b>AFTER (AgenticBoot):</b>
 *
 * <pre>{@code
 * @Component
 * public class TaskEventListener {
 *
 *     @Inject
 *     public TaskEventListener(EventBus eventBus) {
 *         // Subscribe in constructor
 *         eventBus.subscribeAsync(TaskCompletedEvent.class, this::onTaskCompleted);
 *     }
 *
 *     private void onTaskCompleted(TaskCompletedEvent event) {
 *         log.info("Task completed: {}", event.taskId());
 *     }
 * }
 * }</pre>
 *
 * <p><b>Changes:</b>
 *
 * <ul>
 *   <li>✅ @EventListener → eventBus.subscribe() in constructor
 *   <li>✅ @Async → eventBus.subscribeAsync()
 *   <li>✅ Explicit subscription (more control)
 *   <li>✅ Zero Spring dependencies
 * </ul>
 */
@Slf4j
@Component
public class TaskEventListener {

  @Inject
  public TaskEventListener(final EventBus eventBus) {
    // Subscribe to events in constructor (explicit vs Spring's @EventListener magic)
    eventBus.subscribe(TaskSubmittedEvent.class, this::onTaskSubmitted);
    eventBus.subscribeAsync(TaskStartedEvent.class, this::onTaskStarted);
    eventBus.subscribeAsync(TaskCompletedEvent.class, this::onTaskCompleted);
    eventBus.subscribeAsync(TaskFailedEvent.class, this::onTaskFailed);
  }

  private void onTaskSubmitted(final TaskSubmittedEvent event) {
    log.info("✅ Task submitted: {} (agent: {})", event.taskId(), event.agentName());
  }

  private void onTaskStarted(final TaskStartedEvent event) {
    log.info("🚀 Task started: {} (agent: {})", event.taskId(), event.agentName());
  }

  private void onTaskCompleted(final TaskCompletedEvent event) {
    log.info("✨ Task completed: {} (agent: {})", event.taskId(), event.agentName());
  }

  private void onTaskFailed(final TaskFailedEvent event) {
    log.error("❌ Task failed: {} (agent: {})", event.taskId(), event.agentName(), event.error());
  }
}
