package com.example.agent.llm;

import dev.adeengineer.adentic.boot.AgenticApplication;
import dev.adeengineer.adentic.boot.annotations.AgenticBootApplication;

/**
 * Main application for LLMAgent example.
 *
 * <p>Demonstrates LLM-powered agent with AgenticBoot.
 *
 * <p>Start the application and use these endpoints:
 *
 * <ul>
 *   <li>POST /task - Execute LLM-powered tasks
 *   <li>GET /info - Get agent information
 *   <li>GET /stats - Get usage statistics
 *   <li>GET /provider - Get LLM provider information
 * </ul>
 */
@AgenticBootApplication
public class LLMAgentApplication {

  public static void main(final String[] args) {
    AgenticApplication.run(LLMAgentApplication.class, args);
  }
}
