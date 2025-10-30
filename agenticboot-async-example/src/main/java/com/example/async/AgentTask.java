package com.example.async;

import java.util.UUID;

import lombok.Getter;

/**
 * Represents an async agent task.
 *
 * <p>This is a framework-agnostic POJO (no Spring dependencies).
 */
@Getter
public class AgentTask {

  private final String id;
  private final String agentName;
  private final String taskDescription;
  private final String groupId;
  private final long submittedAt;

  public AgentTask(
      final String id,
      final String agentName,
      final String taskDescription,
      final String groupId) {
    this.id = id;
    this.agentName = agentName;
    this.taskDescription = taskDescription;
    this.groupId = groupId;
    this.submittedAt = System.currentTimeMillis();
  }

  public AgentTask(final String id, final String agentName, final String taskDescription) {
    this(id, agentName, taskDescription, null);
  }

  public static AgentTask create(final String agentName, final String taskDescription) {
    return new AgentTask(UUID.randomUUID().toString(), agentName, taskDescription);
  }

  public boolean isPartOfGroup() {
    return groupId != null;
  }
}
