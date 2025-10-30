package com.example.trading.strategy;

import com.example.trading.model.TradingSignal;
import dev.adeengineer.adentic.tool.marketdata.model.OHLCBar;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

/** Simple Moving Average (SMA) crossover strategy. */
@Slf4j
public class SimpleMovingAverageStrategy {

  private final int shortPeriod;
  private final int longPeriod;

  public SimpleMovingAverageStrategy(int shortPeriod, int longPeriod) {
    this.shortPeriod = shortPeriod;
    this.longPeriod = longPeriod;
    log.info("SMA Strategy initialized: short={}, long={}", shortPeriod, longPeriod);
  }

  /**
   * Analyzes price data and generates trading signal.
   *
   * @param symbol the trading symbol
   * @param ohlcData historical OHLC data
   * @return trading signal
   */
  public TradingSignal analyze(String symbol, List<OHLCBar> ohlcData) {
    if (ohlcData == null || ohlcData.size() < longPeriod) {
      return createHoldSignal(symbol, "Insufficient data for analysis");
    }

    BigDecimal shortSMA = calculateSMA(ohlcData, shortPeriod);
    BigDecimal longSMA = calculateSMA(ohlcData, longPeriod);
    BigDecimal currentPrice = ohlcData.get(ohlcData.size() - 1).getClose();

    log.debug("SMA Analysis: short={}, long={}, price={}", shortSMA, longSMA, currentPrice);

    // Simple crossover strategy
    if (shortSMA.compareTo(longSMA) > 0) {
      return TradingSignal.builder()
          .symbol(symbol)
          .action(TradingSignal.Action.BUY)
          .price(currentPrice)
          .quantity(BigDecimal.valueOf(100))
          .reason(
              String.format(
                  "Short SMA (%.2f) > Long SMA (%.2f) - Bullish signal", shortSMA, longSMA))
          .timestamp(Instant.now())
          .confidence(0.75)
          .build();
    } else if (shortSMA.compareTo(longSMA) < 0) {
      return TradingSignal.builder()
          .symbol(symbol)
          .action(TradingSignal.Action.SELL)
          .price(currentPrice)
          .quantity(BigDecimal.valueOf(100))
          .reason(
              String.format(
                  "Short SMA (%.2f) < Long SMA (%.2f) - Bearish signal", shortSMA, longSMA))
          .timestamp(Instant.now())
          .confidence(0.75)
          .build();
    } else {
      return createHoldSignal(symbol, "SMAs converged - no clear signal");
    }
  }

  private BigDecimal calculateSMA(List<OHLCBar> data, int period) {
    int size = data.size();
    BigDecimal sum = BigDecimal.ZERO;

    for (int i = size - period; i < size; i++) {
      sum = sum.add(data.get(i).getClose());
    }

    return sum.divide(BigDecimal.valueOf(period), 2, RoundingMode.HALF_UP);
  }

  private TradingSignal createHoldSignal(String symbol, String reason) {
    return TradingSignal.builder()
        .symbol(symbol)
        .action(TradingSignal.Action.HOLD)
        .price(BigDecimal.ZERO)
        .quantity(BigDecimal.ZERO)
        .reason(reason)
        .timestamp(Instant.now())
        .confidence(0.0)
        .build();
  }
}
