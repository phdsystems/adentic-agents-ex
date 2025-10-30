package com.example.dataanalysis.processor;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import lombok.extern.slf4j.Slf4j;

/** Processes CSV files for analysis. */
@Slf4j
public class CsvProcessor {

  public Map<String, Object> analyzeCSV(Path csvFile) throws IOException, CsvException {
    try (CSVReader reader = new CSVReader(new FileReader(csvFile.toFile()))) {
      List<String[]> allData = reader.readAll();

      if (allData.isEmpty()) {
        return Map.of("error", "Empty CSV file");
      }

      String[] headers = allData.get(0);
      List<String[]> dataRows = allData.subList(1, allData.size());

      Map<String, Object> statistics = new HashMap<>();
      statistics.put("totalRecords", dataRows.size());
      statistics.put("columns", headers.length);
      statistics.put("columnNames", Arrays.asList(headers));

      // Analyze numeric columns
      Map<String, Double> numericAverages = new HashMap<>();
      for (int i = 0; i < headers.length; i++) {
        List<Double> numericValues = extractNumericColumn(dataRows, i);
        if (!numericValues.isEmpty()) {
          double average =
              numericValues.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
          numericAverages.put(headers[i], average);
        }
      }

      if (!numericAverages.isEmpty()) {
        statistics.put("numericAverages", numericAverages);
      }

      return statistics;
    }
  }

  private List<Double> extractNumericColumn(List<String[]> rows, int columnIndex) {
    List<Double> values = new ArrayList<>();
    for (String[] row : rows) {
      if (columnIndex < row.length) {
        try {
          values.add(Double.parseDouble(row[columnIndex]));
        } catch (NumberFormatException e) {
          // Not a numeric value, skip
        }
      }
    }
    return values;
  }
}
