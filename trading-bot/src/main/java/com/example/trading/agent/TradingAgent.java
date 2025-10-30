package com.example.trading.agent;

import com.example.trading.config.TradingConfig;
import com.example.trading.model.TradingSignal;
import com.example.trading.strategy.SimpleMovingAverageStrategy;
import dev.adeengineer.adentic.tool.marketdata.model.OHLCResult;
import dev.adeengineer.adentic.tool.marketdata.model.TimeFrame;
import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/** Agent that analyzes market data and generates trading signals. */
@Slf4j
public class TradingAgent {

  private final TradingConfig config;
  private final SimpleMovingAverageStrategy strategy;

  public TradingAgent(TradingConfig config) {
    this.config = config;
    this.strategy = new SimpleMovingAverageStrategy(5, 20); // 5-day vs 20-day SMA
    log.info("TradingAgent initialized");
  }

  /**
   * Analyzes a symbol and generates trading signal.
   *
   * @param symbol the trading symbol (e.g., "AAPL")
   * @return a Mono containing the trading signal
   */
  public Mono<TradingSignal> analyze(String symbol) {
    log.info("Analyzing symbol: {}", symbol);

    // Fetch last 30 daily bars
    return config
        .getMarketDataTool()
        .getOHLCBars(symbol, TimeFrame.D1, 30)
        .map(ohlcResult -> analyzeOHLCData(symbol, ohlcResult))
        .doOnSuccess(
            signal -> log.info("Generated signal: {} - {}", signal.getAction(), signal.getReason()))
        .doOnError(error -> log.error("Analysis failed: {}", error.getMessage(), error))
        .onErrorReturn(createErrorSignal(symbol));
  }

  private TradingSignal analyzeOHLCData(String symbol, OHLCResult ohlcResult) {
    return strategy.analyze(symbol, ohlcResult.getBars());
  }

  private TradingSignal createErrorSignal(String symbol) {
    return TradingSignal.builder()
        .symbol(symbol)
        .action(TradingSignal.Action.HOLD)
        .reason("Error occurred during analysis")
        .timestamp(Instant.now())
        .confidence(0.0)
        .build();
  }
}
