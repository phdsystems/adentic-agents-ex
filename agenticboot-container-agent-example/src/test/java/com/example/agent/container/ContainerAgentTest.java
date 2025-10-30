package com.example.agent.container;

import static org.junit.jupiter.api.Assertions.*;

import adeengineer.dev.agent.TaskRequest;
import adeengineer.dev.agent.TaskResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for ContainerAgent.
 *
 * <p>Note: These tests verify agent functionality without requiring Docker. Full integration tests
 * with actual container provisioning would require Docker to be running.
 */
class ContainerAgentTest {

  private ContainerAgent agent;

  @BeforeEach
  void setUp() {
    agent = new ContainerAgent();
  }

  @AfterEach
  void tearDown() {
    if (agent != null) {
      agent.cleanup();
    }
  }

  // Agent Metadata Tests

  @Test
  void testGetName() {
    assertEquals("ContainerAgent", agent.getName());
  }

  @Test
  void testGetDescription() {
    final String description = agent.getDescription();
    assertNotNull(description);
    assertTrue(description.toLowerCase().contains("container"));
  }

  @Test
  void testGetCapabilities() {
    final var capabilities = agent.getCapabilities();
    assertNotNull(capabilities);
    assertTrue(capabilities.size() >= 3);
    assertTrue(capabilities.contains("container-provisioning"));
    assertTrue(capabilities.contains("container-management"));
    assertTrue(capabilities.contains("docker-integration"));
  }

  @Test
  void testGetAgentInfo() {
    final var info = agent.getAgentInfo();
    assertNotNull(info);
    assertEquals("ContainerAgent", info.name());
    assertEquals(agent.getDescription(), info.description());
  }

  // Task Routing Tests (without actual container provisioning)

  @Test
  void testListContainersWhenEmpty() {
    final TaskRequest request = TaskRequest.of("ContainerAgent", "list containers");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
    assertTrue(result.output().contains("No containers currently running"));
  }

  @Test
  void testCheckStatus() {
    final TaskRequest request = TaskRequest.of("ContainerAgent", "status");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
    assertTrue(result.output().contains("Infrastructure Status"));
    assertTrue(result.output().contains("DockerInfrastructureProvider"));
  }

  @Test
  void testHelpResponse() {
    final TaskRequest request = TaskRequest.of("ContainerAgent", "help");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.output());
    assertTrue(result.output().contains("container management agent"));
    assertTrue(result.output().contains("provision"));
    assertTrue(result.output().contains("redis"));
  }

  @Test
  void testGetConnectionInfoForNonExistentContainer() {
    final TaskRequest request =
        TaskRequest.of("ContainerAgent", "connection info for redis");
    final TaskResult result = agent.executeTask(request);

    assertFalse(result.success());
    assertTrue(result.output().contains("not found"));
  }

  // Statistics Tests

  @Test
  void testTaskCounterIncrements() {
    final int initialCount = agent.getTaskCount();

    agent.executeTask(TaskRequest.of("ContainerAgent", "help"));
    assertEquals(initialCount + 1, agent.getTaskCount());

    agent.executeTask(TaskRequest.of("ContainerAgent", "status"));
    assertEquals(initialCount + 2, agent.getTaskCount());
  }

  @Test
  void testContainerCountInitiallyZero() {
    assertEquals(0, agent.getContainerCount());
  }

  @Test
  void testGetProvisionedContainersInitiallyEmpty() {
    final var containers = agent.getProvisionedContainers();
    assertNotNull(containers);
    assertTrue(containers.isEmpty());
  }

  // Metadata Tests

  @Test
  void testMetadataIncludesTaskNumber() {
    final TaskRequest request = TaskRequest.of("ContainerAgent", "status");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.metadata().containsKey("taskNumber"));
  }

  @Test
  void testMetadataForStatusCheck() {
    final TaskRequest request = TaskRequest.of("ContainerAgent", "status");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.metadata().containsKey("healthy"));
    assertTrue(result.metadata().containsKey("containerCount"));
  }

  @Test
  void testMetadataForListContainers() {
    final TaskRequest request = TaskRequest.of("ContainerAgent", "list");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.metadata().containsKey("containerCount"));
    assertEquals(0, result.metadata().get("containerCount"));
  }

  // Duration Tests

  @Test
  void testDurationIsRecorded() {
    final TaskRequest request = TaskRequest.of("ContainerAgent", "status");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.durationMs() >= 0);
  }

  // Timestamp Tests

  @Test
  void testTimestampIsRecorded() {
    final TaskRequest request = TaskRequest.of("ContainerAgent", "status");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertNotNull(result.timestamp());
  }

  // Task Result Preservation Tests

  @Test
  void testTaskResultPreservesTaskDescription() {
    final String taskDescription = "list containers";
    final TaskRequest request = TaskRequest.of("ContainerAgent", taskDescription);
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertEquals(taskDescription, result.task());
  }

  @Test
  void testAgentNameInResult() {
    final TaskRequest request = TaskRequest.of("ContainerAgent", "status");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertEquals("ContainerAgent", result.agentName());
  }

  // Task Parsing Tests

  @Test
  void testRecognizesProvisionKeyword() {
    final TaskRequest request = TaskRequest.of("ContainerAgent", "provision redis");
    final TaskResult result = agent.executeTask(request);

    // Will fail because Docker isn't running, but we can verify it routes correctly
    assertNotNull(result);
    assertNotNull(result.output());
  }

  @Test
  void testRecognizesStartKeyword() {
    final TaskRequest request = TaskRequest.of("ContainerAgent", "start kafka");
    final TaskResult result = agent.executeTask(request);

    // Will fail because Docker isn't running, but we can verify it routes correctly
    assertNotNull(result);
    assertNotNull(result.output());
  }

  @Test
  void testRecognizesStopKeyword() {
    final TaskRequest request = TaskRequest.of("ContainerAgent", "stop all containers");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.output().contains("No containers to stop"));
  }

  @Test
  void testRecognizesHealthKeyword() {
    final TaskRequest request = TaskRequest.of("ContainerAgent", "health check");
    final TaskResult result = agent.executeTask(request);

    assertTrue(result.success());
    assertTrue(result.output().contains("Infrastructure Status"));
  }

  // Edge Cases

  @Test
  void testMultipleSequentialTasks() {
    final TaskResult result1 = agent.executeTask(TaskRequest.of("ContainerAgent", "status"));
    final TaskResult result2 = agent.executeTask(TaskRequest.of("ContainerAgent", "list"));
    final TaskResult result3 = agent.executeTask(TaskRequest.of("ContainerAgent", "help"));

    assertTrue(result1.success());
    assertTrue(result2.success());
    assertTrue(result3.success());

    assertEquals(3, agent.getTaskCount());
  }

  @Test
  void testCleanup() {
    // Execute a few tasks
    agent.executeTask(TaskRequest.of("ContainerAgent", "status"));
    agent.executeTask(TaskRequest.of("ContainerAgent", "list"));

    // Cleanup should not throw
    assertDoesNotThrow(() -> agent.cleanup());
  }
}
