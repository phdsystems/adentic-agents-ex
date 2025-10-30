package com.example.trading;

import com.example.trading.agent.TradingAgent;
import com.example.trading.config.TradingConfig;
import com.example.trading.model.TradingSignal;
import java.time.Duration;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

/**
 * Main application demonstrating the Trading Bot.
 *
 * <p>This example shows how to use the Adentic Framework to build an intelligent trading bot that
 * analyzes market data and generates trading signals using technical analysis.
 */
@Slf4j
public class TradingBotApp {

  public static void main(String[] args) {
    log.info("Starting Trading Bot...");

    // Initialize configuration
    TradingConfig config = new TradingConfig();

    // Create trading agent
    TradingAgent agent = new TradingAgent(config);

    // Symbols to analyze
    List<String> symbols = List.of("AAPL", "GOOGL", "MSFT");

    // Analyze each symbol
    for (String symbol : symbols) {
      TradingSignal signal = agent.analyze(symbol).block(Duration.ofSeconds(30));

      if (signal != null) {
        displaySignal(signal);
      } else {
        log.error("Failed to generate signal for {}", symbol);
      }
    }

    log.info("Trading Bot completed");
  }

  private static void displaySignal(TradingSignal signal) {
    System.out.println("\n" + "=".repeat(80));
    System.out.println("TRADING SIGNAL: " + signal.getSymbol());
    System.out.println("=".repeat(80));
    System.out.printf("Action:     %s%n", signal.getAction());
    System.out.printf("Price:      $%.2f%n", signal.getPrice());
    System.out.printf("Quantity:   %.0f shares%n", signal.getQuantity());
    System.out.printf("Confidence: %.1f%%%n", signal.getConfidence() * 100);
    System.out.printf("Reason:     %s%n", signal.getReason());
    System.out.printf("Timestamp:  %s%n", signal.getTimestamp());
    System.out.println("=".repeat(80) + "\n");
  }
}
