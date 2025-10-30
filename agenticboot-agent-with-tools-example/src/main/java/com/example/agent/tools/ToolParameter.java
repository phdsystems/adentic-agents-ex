package com.example.agent.tools;

/**
 * Tool parameter specification.
 *
 * <p>Defines a parameter that a tool accepts, including its name, type, description, and whether
 * it's required.
 *
 * <p>Example:
 *
 * <pre>{@code
 * ToolParameter param = new ToolParameter(
 *     "query",
 *     "string",
 *     "The search query to execute",
 *     true
 * );
 * }</pre>
 *
 * @param name Parameter name
 * @param type Parameter type (e.g., "string", "number", "boolean")
 * @param description What this parameter is for
 * @param required Whether this parameter is required
 */
public record ToolParameter(String name, String type, String description, boolean required) {

  /**
   * Compact constructor with validation.
   *
   * @param name Parameter name
   * @param type Parameter type
   * @param description Parameter description
   * @param required Whether required
   */
  public ToolParameter {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Parameter name cannot be null or blank");
    }
    if (type == null || type.isBlank()) {
      throw new IllegalArgumentException("Parameter type cannot be null or blank");
    }
    if (description == null || description.isBlank()) {
      throw new IllegalArgumentException("Parameter description cannot be null or blank");
    }
  }

  /**
   * Create a required parameter.
   *
   * @param name Parameter name
   * @param type Parameter type
   * @param description Parameter description
   * @return Required parameter
   */
  public static ToolParameter required(
      final String name, final String type, final String description) {
    return new ToolParameter(name, type, description, true);
  }

  /**
   * Create an optional parameter.
   *
   * @param name Parameter name
   * @param type Parameter type
   * @param description Parameter description
   * @return Optional parameter
   */
  public static ToolParameter optional(
      final String name, final String type, final String description) {
    return new ToolParameter(name, type, description, false);
  }
}
