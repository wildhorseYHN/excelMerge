package com.example.exceldiff.service;

import com.example.exceldiff.comparator.ExcelComparator;
import com.example.exceldiff.comparator.FieldCompareStrategy;
import com.example.exceldiff.model.CompareConfig;
import com.example.exceldiff.model.DiffResult;
import com.example.exceldiff.model.RowData;
import com.example.exceldiff.reader.EasyExcelAssistReader;
import com.example.exceldiff.reader.PoiStreamingExcelReader;
import com.example.exceldiff.writer.ExcelWriter;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Orchestrates read → compare → merge → write pipeline.
 */
@Service
public class ExcelDiffService {

    private final PoiStreamingExcelReader excelReader;
    private final EasyExcelAssistReader easyExcelAssistReader;
    private final ExcelComparator excelComparator;
    private final ExcelWriter excelWriter;
    private final FieldCompareStrategy fieldCompareStrategy;

    public ExcelDiffService(PoiStreamingExcelReader excelReader,
                            EasyExcelAssistReader easyExcelAssistReader,
                            ExcelComparator excelComparator,
                            ExcelWriter excelWriter,
                            FieldCompareStrategy fieldCompareStrategy) {
        this.excelReader = excelReader;
        this.easyExcelAssistReader = easyExcelAssistReader;
        this.excelComparator = excelComparator;
        this.excelWriter = excelWriter;
        this.fieldCompareStrategy = fieldCompareStrategy;
    }

    public DiffResult compare(Path fileA, Path fileB, CompareConfig config) throws IOException {
        CompareConfig effectiveConfig = prepareConfig(fileA, config, config.getSheetIndex());
        CompareConfig rightConfig = prepareRightConfig(fileB, config);
        Map<String, RowData> rowsA = readRows(fileA, effectiveConfig);
        Map<String, RowData> rowsB = normalizeRowsByHeader(readRows(fileB, rightConfig), effectiveConfig, rightConfig);
        DiffResult result = excelComparator.compare(rowsA, rowsB, effectiveConfig, fieldCompareStrategy);
        result.setConfig(effectiveConfig);
        return result;
    }

    public void compareAndWrite(Path fileA, Path fileB, Path outputFile, CompareConfig config) throws IOException {
        DiffResult diffResult = compare(fileA, fileB, config);
        excelWriter.write(fileA, diffResult, outputFile);
    }

    public void compareAndWrite(InputStream streamA,
                                      InputStream streamB,
                                      InputStream baselineForFormat,
                                      OutputStream outputStream,
                                      CompareConfig config) throws IOException {
        CompareConfig effectiveConfig = prepareConfig(streamA, config);
        Map<String, RowData> rowsA = readRows(streamA, effectiveConfig);
        Map<String, RowData> rowsB = readRows(streamB, effectiveConfig);
        DiffResult diffResult = excelComparator.compare(rowsA, rowsB, effectiveConfig, fieldCompareStrategy);
        excelWriter.write(baselineForFormat, diffResult, outputStream);
    }

    private CompareConfig prepareConfig(Path fileA, CompareConfig config) throws IOException {
        return prepareConfig(fileA, config, config.getSheetIndex());
    }

    private CompareConfig prepareConfig(Path fileA, CompareConfig config, int sheetIndex) throws IOException {
        CompareConfig copy = copyConfig(config);
        copy.setSheetIndex(sheetIndex);
        excelReader.resolveHeaders(fileA, copy);
        validateConfig(copy);
        return copy;
    }

    private CompareConfig prepareRightConfig(Path fileB, CompareConfig config) throws IOException {
        CompareConfig copy = copyConfig(config);
        copy.setSheetIndex(config.getEffectiveRightSheetIndex());
        copy.setHeaderRowIndex(config.getEffectiveRightHeaderRowIndex());
        copy.setDataStartRowIndex(config.getEffectiveRightDataStartRowIndex());
        excelReader.resolveHeaders(fileB, copy);
        validateConfig(copy);
        return copy;
    }

    private CompareConfig prepareConfig(InputStream streamA, CompareConfig config) throws IOException {
        CompareConfig copy = copyConfig(config);
        byte[] bytes = toByteArray(streamA);
        try (InputStream headerStream = new java.io.ByteArrayInputStream(bytes)) {
            excelReader.resolveHeaders(headerStream, copy);
        }
        validateConfig(copy);
        return copy;
    }

    private Map<String, RowData> readRows(Path path, CompareConfig config) throws IOException {
        if (config.isUseEasyExcelRead()) {
            try {
                return easyExcelAssistReader.readToMap(path, config);
            } catch (Exception ex) {
                throw new IOException("EasyExcel read failed", ex);
            }
        }
        return excelReader.readWithFormulas(path, config);
    }

    private Map<String, RowData> readRows(InputStream stream, CompareConfig config) throws IOException {
        byte[] bytes = toByteArray(stream);
        if (config.isUseEasyExcelRead()) {
            try (InputStream input = new java.io.ByteArrayInputStream(bytes)) {
                Map<String, RowData> rows = new LinkedHashMap<>();
                easyExcelAssistReader.readInBatches(input, config, rows::putAll);
                return rows;
            } catch (Exception ex) {
                throw new IOException("EasyExcel read failed", ex);
            }
        }
        try (InputStream input = new java.io.ByteArrayInputStream(bytes)) {
            return excelReader.readWithFormulas(input, config);
        }
    }

    private CompareConfig copyConfig(CompareConfig config) {
        CompareConfig copy = new CompareConfig();
        copy.setPrimaryKeyColumn(config.getPrimaryKeyColumn());
        copy.setHeaderRowIndex(config.getHeaderRowIndex());
        copy.setRightHeaderRowIndex(config.getRightHeaderRowIndex());
        copy.setDataStartRowIndex(config.getDataStartRowIndex());
        copy.setRightDataStartRowIndex(config.getRightDataStartRowIndex());
        copy.setSheetIndex(config.getSheetIndex());
        copy.setRightSheetIndex(config.getRightSheetIndex());
        copy.setUseEasyExcelRead(config.isUseEasyExcelRead());
        copy.setIgnoreFields(new HashSet<>(config.ignoreFields()));
        copy.setPrimaryKeyColumnIndex(config.getPrimaryKeyColumnIndex());
        copy.setColumnHeaders(config.getColumnHeaders());
        return copy;
    }

    private void validateConfig(CompareConfig config) {
        if (hasPrimaryKeyColumn(config) && config.getPrimaryKeyColumnIndex() < 0) {
            throw new IllegalArgumentException("Unable to resolve primary key column: " + config.getPrimaryKeyColumn());
        }
    }

    private boolean hasPrimaryKeyColumn(CompareConfig config) {
        return config.getPrimaryKeyColumn() != null && !config.getPrimaryKeyColumn().trim().isEmpty();
    }

    private Map<String, RowData> normalizeRowsByHeader(Map<String, RowData> sourceRows,
                                                       CompareConfig leftConfig,
                                                       CompareConfig rightConfig) {
        if (leftConfig.getColumnHeaders().equals(rightConfig.getColumnHeaders())) {
            return sourceRows;
        }
        Map<String, Integer> leftIndexByHeader = new LinkedHashMap<>();
        for (int i = 0; i < leftConfig.getColumnHeaders().size(); i++) {
            leftIndexByHeader.put(normalizeHeader(leftConfig.getColumnHeaders().get(i)), i);
        }
        Map<String, RowData> normalized = new LinkedHashMap<>();
        for (Map.Entry<String, RowData> entry : sourceRows.entrySet()) {
            RowData source = entry.getValue();
            RowData target = new RowData(source.getRowIndex(), source.getPrimaryKey());
            for (Map.Entry<Integer, com.example.exceldiff.model.CellData> cellEntry : source.getCells().entrySet()) {
                String rightHeader = rightConfig.getColumnName(cellEntry.getKey());
                Integer leftIndex = leftIndexByHeader.get(normalizeHeader(rightHeader));
                if (leftIndex == null) {
                    leftIndex = cellEntry.getKey();
                }
                com.example.exceldiff.model.CellData cell = cellEntry.getValue();
                target.putCell(new com.example.exceldiff.model.CellData(
                        leftIndex,
                        leftConfig.getColumnName(leftIndex),
                        cell.getValue(),
                        cell.getCellType(),
                        cell.getFormula()
                ));
            }
            normalized.put(entry.getKey(), target);
        }
        return normalized;
    }

    private String normalizeHeader(String header) {
        return header == null ? "" : header.trim().toLowerCase();
    }

    private static byte[] toByteArray(InputStream inputStream) throws IOException {
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int read;
        while ((read = inputStream.read(chunk)) != -1) {
            buffer.write(chunk, 0, read);
        }
        return buffer.toByteArray();
    }
}
