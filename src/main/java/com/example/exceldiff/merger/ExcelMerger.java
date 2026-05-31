package com.example.exceldiff.merger;

import com.example.exceldiff.model.CellDiff;
import com.example.exceldiff.model.CompareConfig;
import com.example.exceldiff.model.DiffResult;
import com.example.exceldiff.model.RowData;
import com.example.exceldiff.model.RowDiff;
import com.example.exceldiff.util.CellValueUtils;
import com.example.exceldiff.util.StyleUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Component;

/**
 * Applies diff annotations onto a format-preserving workbook copy (based on file A).
 */
@Component
public class ExcelMerger {

    private final StyleUtils styleUtils = new StyleUtils();

    public void merge(Workbook workbook, DiffResult diffResult) {
        CompareConfig config = diffResult.getConfig();
        Sheet sheet = workbook.getSheetAt(config.getSheetIndex());
        applyMatchedChanges(sheet, workbook, diffResult);
        applyDeletedRows(sheet, workbook, diffResult);
        int nextRow = sheet.getLastRowNum() + 1;
        appendAddedRows(sheet, workbook, diffResult, nextRow);
    }

    private void applyMatchedChanges(Sheet sheet, Workbook workbook, DiffResult diffResult) {
        for (RowDiff rowDiff : diffResult.getMatchedDiffs().values()) {
            Row row = sheet.getRow(rowDiff.getRowA().getRowIndex());
            if (row == null) {
                continue;
            }
            for (CellDiff cellDiff : rowDiff.getCellDiffs()) {
                if (cellDiff.getChangeType() != CellDiff.ChangeType.MODIFIED) {
                    continue;
                }
                int col = cellDiff.getColumnIndex();
                Cell cell = row.getCell(col);
                if (cell == null) {
                    cell = row.createCell(col);
                }
                CellStyle original = cell.getCellStyle();
                CellValueUtils.writeCellValue(cell, cellDiff.getNewValue());
                styleUtils.applyHighlight(cell, workbook, original, StyleUtils.HighlightType.MODIFIED);
            }
        }
    }

    private void applyDeletedRows(Sheet sheet, Workbook workbook, DiffResult diffResult) {
        for (RowData deleted : diffResult.getDeletedRows()) {
            Row row = sheet.getRow(deleted.getRowIndex());
            if (row == null) {
                continue;
            }
            highlightEntireRow(row, workbook, StyleUtils.HighlightType.DELETED);
        }
    }

    private void appendAddedRows(Sheet sheet, Workbook workbook, DiffResult diffResult, int startRow) {
        int rowIndex = startRow;
        for (RowData added : diffResult.getAddedRows()) {
            Row row = sheet.createRow(rowIndex++);
            for (CellDataLike cellData : toCellEntries(added)) {
                Cell cell = row.createCell(cellData.columnIndex);
                CellValueUtils.writeCellValue(cell, cellData.value);
                styleUtils.applyHighlight(cell, workbook, null, StyleUtils.HighlightType.ADDED);
            }
        }
    }

    private void highlightEntireRow(Row row, Workbook workbook, StyleUtils.HighlightType type) {
        int lastCell = row.getLastCellNum();
        if (lastCell < 0) {
            return;
        }
        for (int col = 0; col < lastCell; col++) {
            Cell cell = row.getCell(col);
            if (cell == null) {
                cell = row.createCell(col);
            }
            CellStyle original = cell.getCellStyle();
            styleUtils.applyHighlight(cell, workbook, original, type);
        }
    }

    private Iterable<CellDataLike> toCellEntries(RowData rowData) {
        java.util.List<CellDataLike> entries = new java.util.ArrayList<>();
        rowData.getCells().forEach((index, cell) ->
                entries.add(new CellDataLike(index, cell.getValue())));
        return entries;
    }

    private static final class CellDataLike {
        private final int columnIndex;
        private final Object value;

        private CellDataLike(int columnIndex, Object value) {
            this.columnIndex = columnIndex;
            this.value = value;
        }
    }
}
