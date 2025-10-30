package com.example.agent.tools;

import java.util.List;

/**
 * Tool information for agent discovery.
 *
 * <p>Contains metadata about a tool that helps agents decide when to use it.
 *
 * @param name Tool name
 * @param description Tool description
 * @param parameters Tool parameters
 */
public record ToolInfo(String name, String description, List<ToolParameter> parameters) {

  /**
   * Compact constructor with validation.
   *
   * @param name Tool name
   * @param description Tool description
   * @param parameters Tool parameters
   */
  public ToolInfo {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Tool name cannot be null or blank");
    }
    if (description == null || description.isBlank()) {
      throw new IllegalArgumentException("Tool description cannot be null or blank");
    }
    if (parameters == null) {
      throw new IllegalArgumentException("Tool parameters cannot be null");
    }
  }
}
