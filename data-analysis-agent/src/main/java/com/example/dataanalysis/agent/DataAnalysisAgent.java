package com.example.dataanalysis.agent;

import com.example.dataanalysis.model.DataInsights;
import com.example.dataanalysis.processor.CsvProcessor;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/** Agent that performs data analysis on CSV files. */
@Slf4j
public class DataAnalysisAgent {

  private final CsvProcessor csvProcessor;

  public DataAnalysisAgent() {
    this.csvProcessor = new CsvProcessor();
    log.info("DataAnalysisAgent initialized");
  }

  /**
   * Analyzes a CSV file.
   *
   * @param csvPath path to the CSV file
   * @return a Mono containing the analysis insights
   */
  public Mono<DataInsights> analyze(Path csvPath) {
    log.info("Analyzing CSV file: {}", csvPath);

    return Mono.fromCallable(
            () -> {
              Map<String, Object> statistics = csvProcessor.analyzeCSV(csvPath);
              int recordCount = (int) statistics.getOrDefault("totalRecords", 0);

              String summary = generateSummary(statistics);

              return DataInsights.builder()
                  .dataSource(csvPath.getFileName().toString())
                  .recordsAnalyzed(recordCount)
                  .statistics(statistics)
                  .summary(summary)
                  .timestamp(Instant.now())
                  .build();
            })
        .doOnSuccess(
            insights ->
                log.info("Analysis complete: {} records analyzed", insights.getRecordsAnalyzed()))
        .doOnError(error -> log.error("Analysis failed: {}", error.getMessage(), error));
  }

  private String generateSummary(Map<String, Object> statistics) {
    int records = (int) statistics.getOrDefault("totalRecords", 0);
    int columns = (int) statistics.getOrDefault("columns", 0);

    return String.format(
        "Dataset contains %d records across %d columns. "
            + "Statistical analysis includes numeric averages and column distributions.",
        records, columns);
  }
}
