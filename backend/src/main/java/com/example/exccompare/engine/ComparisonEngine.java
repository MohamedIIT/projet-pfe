package com.example.exccompare.engine;

import com.example.exccompare.config.SheetConfig;
import com.example.exccompare.config.YamlConfig;
import com.example.exccompare.model.CellDiff;
import com.example.exccompare.model.JobRun;
import com.example.exccompare.model.SheetSummary;
import com.example.exccompare.repository.CellDiffRepository;
import com.example.exccompare.repository.SheetSummaryRepository;
import com.github.pjfanning.xlsx.StreamingReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ComparisonEngine {

    private final CellDiffRepository cellDiffRepository;
    private final SheetSummaryRepository sheetSummaryRepository;
    private final com.example.exccompare.repository.StockRepository stockRepository;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    private static final int BATCH_SIZE = 1000;

    @org.springframework.transaction.annotation.Transactional
    public void executeComparison(JobRun job, YamlConfig config) throws Exception {
        boolean isSourceCsv = job.getSourceFilePath().toLowerCase().endsWith(".csv");
        boolean isTargetCsv = job.getTargetFilePath().toLowerCase().endsWith(".csv");

        // Cleanup any partial stock from previous runs
        stockRepository.deleteByJobRunId(job.getId());

        for (SheetConfig sheetConfig : config.getSheets()) {
            log.info("Parsing to Stock for sheet: {}", sheetConfig.getName());

            // 1. Store SOURCE
            if (isSourceCsv) {
                parseAndStoreCsv(job, sheetConfig, "SOURCE", job.getSourceFilePath());
            } else {
                parseAndStoreExcel(job, sheetConfig, "SOURCE", job.getSourceFilePath());
            }

            // 2. Store TARGET
            if (isTargetCsv) {
                parseAndStoreCsv(job, sheetConfig, "TARGET", job.getTargetFilePath());
            } else {
                parseAndStoreExcel(job, sheetConfig, "TARGET", job.getTargetFilePath());
            }

            // 3. Compare from Stock
            compareFromStock(job, sheetConfig);
        }
    }

    private void parseAndStoreCsv(JobRun job, SheetConfig sheetConfig, String fileType, String filePath)
            throws Exception {
        String sheetName = sheetConfig.getName();
        List<String> keyColumns = sheetConfig.getJoinKeys() != null ? sheetConfig.getJoinKeys() : new ArrayList<>();
        List<com.example.exccompare.model.Stock> batch = new ArrayList<>();

        try (Reader reader = new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8);
                CSVParser csvParser = new CSVParser(reader,
                        CSVFormat.Builder.create().setHeader().setIgnoreHeaderCase(true).setTrim(true).build())) {

            List<String> headers = csvParser.getHeaderNames();
            int rowIndex = 1;
            for (CSVRecord record : csvParser) {
                BaseRowData rowData = extractCsvRowData(record, headers, sheetName, rowIndex++);
                String key = generateKey(rowData, keyColumns, String.valueOf(rowIndex));

                com.example.exccompare.model.Stock stock = new com.example.exccompare.model.Stock();
                stock.setJobRun(job);
                stock.setFileType(fileType);
                stock.setSheetName(sheetName);
                stock.setRowIndex(rowIndex - 1);
                stock.setJoinKey(key);
                stock.setRowData(objectMapper.writeValueAsString(rowData.getCellValues()));
                batch.add(stock);

                if (batch.size() >= BATCH_SIZE) {
                    stockRepository.saveAll(batch);
                    batch.clear();
                }
            }
        }
        if (!batch.isEmpty()) {
            stockRepository.saveAll(batch);
        }
    }

    private void parseAndStoreExcel(JobRun job, SheetConfig sheetConfig, String fileType, String filePath)
            throws Exception {
        String sheetName = sheetConfig.getName();
        List<String> keyColumns = sheetConfig.getJoinKeys() != null ? sheetConfig.getJoinKeys() : new ArrayList<>();
        List<com.example.exccompare.model.Stock> batch = new ArrayList<>();
        List<String> headers = new ArrayList<>();

        try (InputStream is = new FileInputStream(filePath);
                Workbook workbook = StreamingReader.builder().rowCacheSize(100).bufferSize(4096).open(is)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("Failed to find sheet " + sheetName + " in " + fileType + " file.");
            }

            for (Row r : sheet) {
                if (r.getRowNum() == 0) {
                    headers = extractHeaders(r);
                    continue;
                }
                BaseRowData rowData = extractRowData(r, headers, sheetName);
                String key = generateKey(rowData, keyColumns, String.valueOf(r.getRowNum()));

                com.example.exccompare.model.Stock stock = new com.example.exccompare.model.Stock();
                stock.setJobRun(job);
                stock.setFileType(fileType);
                stock.setSheetName(sheetName);
                stock.setRowIndex(r.getRowNum());
                stock.setJoinKey(key);
                stock.setRowData(objectMapper.writeValueAsString(rowData.getCellValues()));
                batch.add(stock);

                if (batch.size() >= BATCH_SIZE) {
                    stockRepository.saveAll(batch);
                    batch.clear();
                }
            }
        }
        if (!batch.isEmpty()) {
            stockRepository.saveAll(batch);
        }
    }

    private void compareFromStock(JobRun job, SheetConfig sheetConfig) throws Exception {
        String sheetName = sheetConfig.getName();
        log.info("Comparing from stock for sheet: {}", sheetName);

        SheetSummary summary = new SheetSummary();
        summary.setJobRun(job);
        summary.setSheetName(sheetName);

        List<com.example.exccompare.model.Stock> sources = stockRepository
                .findByJobRunIdAndFileTypeAndSheetName(job.getId(), "SOURCE", sheetName);
        List<com.example.exccompare.model.Stock> targets = stockRepository
                .findByJobRunIdAndFileTypeAndSheetName(job.getId(), "TARGET", sheetName);

        summary.setTotalRowsSource(sources.size());
        summary.setTotalRowsTarget(targets.size());

        Map<String, com.example.exccompare.model.Stock> sourceIndex = sources.stream()
                .collect(Collectors.toMap(com.example.exccompare.model.Stock::getJoinKey, s -> s, (v1, v2) -> v1));

        List<CellDiff> differencesBatch = new ArrayList<>();

        for (com.example.exccompare.model.Stock target : targets) {
            com.example.exccompare.model.Stock source = sourceIndex.remove(target.getJoinKey());
            if (source == null) {
                summary.setMissingLeftCount(summary.getMissingLeftCount() + 1);
                CellDiff diff = createDiff(job, sheetName, target.getJoinKey(), CellDiff.DiffType.MISSING_LEFT, null,
                        target.getRowData());
                differencesBatch.add(diff);
            } else {
                compareStockData(job, sheetName, target.getJoinKey(), source, target, differencesBatch, summary);
            }

            if (differencesBatch.size() >= BATCH_SIZE) {
                cellDiffRepository.saveAll(differencesBatch);
                differencesBatch.clear();
            }
        }

        for (Map.Entry<String, com.example.exccompare.model.Stock> entry : sourceIndex.entrySet()) {
            summary.setMissingRightCount(summary.getMissingRightCount() + 1);
            CellDiff diff = createDiff(job, sheetName, entry.getKey(), CellDiff.DiffType.MISSING_RIGHT,
                    entry.getValue().getRowData(), null);
            differencesBatch.add(diff);
        }

        if (!differencesBatch.isEmpty()) {
            cellDiffRepository.saveAll(differencesBatch);
        }

        int totalExpected = summary.getTotalRowsSource();
        int matchedRows = totalExpected - summary.getMissingRightCount();
        if (totalExpected > 0) {
            summary.setCoverageRate(BigDecimal.valueOf(((double) matchedRows / totalExpected) * 100));
        } else {
            summary.setCoverageRate(BigDecimal.ZERO);
        }

        sheetSummaryRepository.save(summary);
    }

    private void compareStockData(JobRun job, String sheetName, String key, com.example.exccompare.model.Stock source,
            com.example.exccompare.model.Stock target, List<CellDiff> batch, SheetSummary summary) throws Exception {
        Map<String, String> sourceMap = objectMapper.readValue(source.getRowData(),
                new com.fasterxml.jackson.core.type.TypeReference<Map<String, String>>() {
                });
        Map<String, String> targetMap = objectMapper.readValue(target.getRowData(),
                new com.fasterxml.jackson.core.type.TypeReference<Map<String, String>>() {
                });

        Set<String> allColumns = new HashSet<>();
        allColumns.addAll(sourceMap.keySet());
        allColumns.addAll(targetMap.keySet());

        for (String col : allColumns) {
            String val1 = sourceMap.getOrDefault(col, "");
            String val2 = targetMap.getOrDefault(col, "");

            if (!val1.trim().equals(val2.trim())) {
                summary.setMismatchCount(summary.getMismatchCount() + 1);
                CellDiff diff = createDiff(job, sheetName, key, CellDiff.DiffType.MISMATCH, val1, val2);
                diff.setColumnName(col);
                batch.add(diff);
            }
        }
    }

    private CellDiff createDiff(JobRun job, String sheetName, String key, CellDiff.DiffType diffType, String src,
            String tgt) {
        CellDiff diff = new CellDiff();
        diff.setJobRun(job);
        diff.setSheetName(sheetName);
        diff.setRowKey(key);
        diff.setDiffType(diffType);
        diff.setSourceValue(src);
        diff.setTargetValue(tgt);
        diff.setSeverity(CellDiff.Severity.ERROR);
        return diff;
    }

    private BaseRowData extractCsvRowData(CSVRecord record, List<String> headers, String sheetName, int rowIndex) {
        BaseRowData data = new BaseRowData();
        data.setSheetName(sheetName);
        data.setRowIndex(rowIndex);

        for (String header : headers) {
            String val = record.isMapped(header) ? record.get(header) : "";
            data.addCell(header, val != null ? val : "");
        }
        return data;
    }

    private List<String> extractHeaders(Row headerRow) {
        List<String> headers = new ArrayList<>();
        for (Cell cell : headerRow) {
            headers.add(cell.getStringCellValue().trim());
        }
        return headers;
    }

    private BaseRowData extractRowData(Row row, List<String> headers, String sheetName) {
        BaseRowData data = new BaseRowData();
        data.setSheetName(sheetName);
        data.setRowIndex(row.getRowNum());

        for (int i = 0; i < headers.size(); i++) {
            Cell cell = row.getCell(i, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            String val = getCellValueAsString(cell);
            data.addCell(headers.get(i), val);
        }
        return data;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null)
            return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return "";
        }
    }

    private String generateKey(BaseRowData data, List<String> keyColumns, String defaultKey) {
        if (keyColumns == null || keyColumns.isEmpty()) {
            return "ROW_" + defaultKey;
        }
        return keyColumns.stream()
                .map(col -> data.getCell(col) != null ? data.getCell(col) : "")
                .collect(Collectors.joining("|"));
    }
}
