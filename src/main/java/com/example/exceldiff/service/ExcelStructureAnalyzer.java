package com.example.exceldiff.service;

import com.example.exceldiff.model.SheetStructure;
import com.example.exceldiff.util.CellValueUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Component
public class ExcelStructureAnalyzer {

    private static final int HEADER_SCAN_ROWS = 20;

    private final KeyDetector keyDetector;

    public ExcelStructureAnalyzer(KeyDetector keyDetector) {
        this.keyDetector = keyDetector;
    }

    public List<SheetStructure> analyze(Path file) throws IOException {
        List<SheetStructure> structures = new ArrayList<>();
        try (Workbook workbook = new XSSFWorkbook(Files.newInputStream(file))) {
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                SheetStructure structure = analyzeSheet(sheet, i);
                structure.setDetectedKeyColumn(keyDetector.detectKeyColumn(sheet, structure));
                structures.add(structure);
            }
        }
        return structures;
    }

    private SheetStructure analyzeSheet(Sheet sheet, int sheetIndex) {
        int headerRowIndex = detectHeaderRow(sheet);
        SheetStructure structure = new SheetStructure();
        structure.setSheetIndex(sheetIndex);
        structure.setSheetName(sheet.getSheetName());
        structure.setHeaderRowIndex(headerRowIndex);
        structure.setDataStartRowIndex(headerRowIndex + 1);
        structure.setRowCount(sheet.getLastRowNum() + 1);
        structure.setHeaders(readHeaders(sheet, headerRowIndex));
        return structure;
    }

    private int detectHeaderRow(Sheet sheet) {
        int bestRow = 0;
        int bestScore = -1;
        int maxRow = Math.min(sheet.getLastRowNum(), HEADER_SCAN_ROWS - 1);
        for (int rowIndex = 0; rowIndex <= maxRow; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            int score = nonEmptyCellCount(row);
            if (score > bestScore) {
                bestScore = score;
                bestRow = rowIndex;
            }
        }
        return bestRow;
    }

    private int nonEmptyCellCount(Row row) {
        if (row == null || row.getLastCellNum() < 0) {
            return 0;
        }
        int count = 0;
        for (int i = 0; i < row.getLastCellNum(); i++) {
            String value = CellValueUtils.formatValue(CellValueUtils.readCellValue(row.getCell(i), null)).trim();
            if (!value.isEmpty()) {
                count++;
            }
        }
        return count;
    }

    private List<String> readHeaders(Sheet sheet, int headerRowIndex) {
        List<String> headers = CellValueUtils.readHeaderRow(sheet, headerRowIndex);
        for (int i = 0; i < headers.size(); i++) {
            if (headers.get(i) == null || headers.get(i).trim().isEmpty()) {
                headers.set(i, "COL_" + i);
            }
        }
        return headers;
    }
}
