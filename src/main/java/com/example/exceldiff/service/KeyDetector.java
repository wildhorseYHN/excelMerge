package com.example.exceldiff.service;

import com.example.exceldiff.model.SheetStructure;
import com.example.exceldiff.util.CellValueUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

@Component
public class KeyDetector {

    private static final int SAMPLE_ROWS = 500;

    public String detectKeyColumn(Sheet sheet, SheetStructure structure) {
        String bestHeader = null;
        double bestScore = 0;
        for (int columnIndex = 0; columnIndex < structure.getHeaders().size(); columnIndex++) {
            String header = structure.getHeaders().get(columnIndex);
            if (!isKeyHeaderCandidate(header)) {
                continue;
            }
            double score = scoreColumn(sheet, structure, columnIndex, header);
            if (score > bestScore) {
                bestScore = score;
                bestHeader = header;
            }
        }
        return bestScore >= 0.85 ? bestHeader : null;
    }

    private double scoreColumn(Sheet sheet, SheetStructure structure, int columnIndex, String header) {
        int total = 0;
        int nonBlank = 0;
        Set<String> unique = new HashSet<>();
        int endRow = Math.min(sheet.getLastRowNum(), structure.getDataStartRowIndex() + SAMPLE_ROWS - 1);
        for (int rowIndex = structure.getDataStartRowIndex(); rowIndex <= endRow; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) {
                continue;
            }
            total++;
            String value = CellValueUtils.formatValue(CellValueUtils.readCellValue(row.getCell(columnIndex), null)).trim();
            if (!value.isEmpty()) {
                nonBlank++;
                unique.add(value);
            }
        }
        if (total == 0 || nonBlank == 0) {
            return 0;
        }
        double fillRate = nonBlank * 1.0 / total;
        double uniqueRate = unique.size() * 1.0 / nonBlank;
        return fillRate * uniqueRate * headerWeight(header);
    }

    private double headerWeight(String header) {
        String normalized = header == null ? "" : header.toLowerCase(Locale.ROOT).replace("_", "").replace("-", "");
        if ("id".equals(normalized) || normalized.endsWith("id")) {
            return 1.25;
        }
        if ("code".equals(normalized) || normalized.endsWith("code") || normalized.contains("编码")) {
            return 1.18;
        }
        if ("name".equals(normalized) || normalized.contains("名称") || normalized.contains("姓名")) {
            return 1.05;
        }
        return 1.0;
    }

    private boolean isKeyHeaderCandidate(String header) {
        if (header == null) {
            return false;
        }
        String trimmed = header.trim();
        if (trimmed.isEmpty() || trimmed.startsWith("COL_") || trimmed.matches("-?\\d+(\\.\\d+)?")) {
            return false;
        }
        String normalized = trimmed.toLowerCase(Locale.ROOT);
        if ("指标".equals(normalized) || "数值".equals(normalized) || "metric".equals(normalized) || "value".equals(normalized)) {
            return false;
        }
        return normalized.matches(".*[a-zA-Z\\u4e00-\\u9fa5].*");
    }
}
