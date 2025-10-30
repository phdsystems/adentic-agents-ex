package com.example.trading.config;

import dev.adeengineer.adentic.tool.marketdata.MarketDataTool;
import dev.adeengineer.adentic.tool.marketdata.config.MarketDataConfig;
import lombok.extern.slf4j.Slf4j;

/** Configuration for the Trading Bot. */
@Slf4j
public class TradingConfig {

  private final MarketDataTool marketDataTool;

  public TradingConfig() {
    // Configure market data - use defaults for demonstration
    MarketDataConfig config = MarketDataConfig.defaults();

    this.marketDataTool = new MarketDataTool(config);
    log.info("Trading configuration initialized");
  }

  public MarketDataTool getMarketDataTool() {
    return marketDataTool;
  }
}
