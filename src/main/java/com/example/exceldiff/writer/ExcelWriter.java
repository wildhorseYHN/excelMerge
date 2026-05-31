package com.example.exceldiff.writer;

import com.example.exceldiff.model.CellDiff;
import com.example.exceldiff.model.DiffResult;
import com.example.exceldiff.model.DiffStatistics;
import com.example.exceldiff.merger.ExcelMerger;
import com.example.exceldiff.util.CellValueUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Writes merged workbook plus diff log and statistics sheets.
 */
@Component
public class ExcelWriter {

    private static final String MERGED_SHEET_DEFAULT_NAME = "合并结果";
    private static final String DIFF_LOG_SHEET_NAME = "变更明细";
    private static final String STATS_SHEET_NAME = "统计信息";

    private final ExcelMerger excelMerger;

    public ExcelWriter(ExcelMerger excelMerger) {
        this.excelMerger = excelMerger;
    }

    public void write(Path baselineFile, DiffResult diffResult, Path outputFile) throws IOException {
        try (InputStream inputStream = Files.newInputStream(baselineFile);
             Workbook workbook = new XSSFWorkbook(inputStream)) {
            prepareMergedSheet(workbook, diffResult);
            excelMerger.merge(workbook, diffResult);
            writeDiffLogSheet(workbook, diffResult);
            writeStatisticsSheet(workbook, diffResult);
            try (OutputStream outputStream = Files.newOutputStream(outputFile)) {
                workbook.write(outputStream);
            }
        }
    }

    public void write(InputStream baselineStream, DiffResult diffResult, OutputStream outputStream)
            throws IOException {
        try (Workbook workbook = new XSSFWorkbook(baselineStream)) {
            prepareMergedSheet(workbook, diffResult);
            excelMerger.merge(workbook, diffResult);
            writeDiffLogSheet(workbook, diffResult);
            writeStatisticsSheet(workbook, diffResult);
            workbook.write(outputStream);
        }
    }

    private void prepareMergedSheet(Workbook workbook, DiffResult diffResult) {
        Sheet sheet = workbook.getSheetAt(diffResult.getConfig().getSheetIndex());
        workbook.setSheetName(workbook.getSheetIndex(sheet), MERGED_SHEET_DEFAULT_NAME);
    }

    private void writeDiffLogSheet(Workbook workbook, DiffResult diffResult) {
        Sheet sheet = workbook.createSheet(DIFF_LOG_SHEET_NAME);
        String[] headers = {"主键", "变更类型", "行号(A)", "行号(B)", "列名", "原值", "新值"};
        writeHeaderRow(workbook, sheet, headers);

        int rowIndex = 1;
        for (CellDiff diff : diffResult.getAllCellDiffs()) {
            Row row = sheet.createRow(rowIndex++);
            createCell(row, 0, diff.getPrimaryKey());
            createCell(row, 1, diff.getChangeType().name());
            createCell(row, 2, diff.getRowIndexA() >= 0 ? diff.getRowIndexA() + 1 : "");
            createCell(row, 3, diff.getRowIndexB() >= 0 ? diff.getRowIndexB() + 1 : "");
            createCell(row, 4, diff.getColumnName());
            createCell(row, 5, CellValueUtils.formatValue(diff.getOldValue()));
            createCell(row, 6, CellValueUtils.formatValue(diff.getNewValue()));
        }
        autosize(sheet, headers.length);
    }

    private void writeStatisticsSheet(Workbook workbook, DiffResult diffResult) {
        Sheet sheet = workbook.createSheet(STATS_SHEET_NAME);
        DiffStatistics stats = diffResult.getStatistics();

        CellStyle titleStyle = workbook.createCellStyle();
        Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleStyle.setFont(titleFont);
        titleStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        titleStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        Row header = sheet.createRow(0);
        Cell metricCell = header.createCell(0);
        metricCell.setCellValue("指标");
        metricCell.setCellStyle(titleStyle);
        Cell valueCell = header.createCell(1);
        valueCell.setCellValue("数值");
        valueCell.setCellStyle(titleStyle);

        writeStatRow(sheet, 1, "新增行数", stats.getAddedRowCount());
        writeStatRow(sheet, 2, "删除行数", stats.getDeletedRowCount());
        writeStatRow(sheet, 3, "修改行数", stats.getModifiedRowCount());
        writeStatRow(sheet, 4, "修改字段数量", stats.getModifiedFieldCount());

        Row blank = sheet.createRow(6);
        blank.createCell(0).setCellValue("变更明细数量");
        blank.createCell(1).setCellValue(diffResult.getAllCellDiffs().size());

        autosize(sheet, 2);
    }

    private void writeStatRow(Sheet sheet, int rowIndex, String label, int value) {
        Row row = sheet.createRow(rowIndex);
        row.createCell(0).setCellValue(label);
        row.createCell(1).setCellValue(value);
    }

    private void writeHeaderRow(Workbook workbook, Sheet sheet, String[] headers) {
        Row row = sheet.createRow(0);
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(style);
        }
    }

    private void createCell(Row row, int column, Object value) {
        Cell cell = row.createCell(column);
        CellValueUtils.writeCellValue(cell, value);
    }

    private void autosize(Sheet sheet, int columnCount) {
        for (int i = 0; i < columnCount; i++) {
            try {
                sheet.autoSizeColumn(i);
            } catch (Exception ignored) {
                sheet.setColumnWidth(i, 4000);
            }
        }
    }
}
