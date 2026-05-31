package com.example.exceldiff.comparator;

import com.example.exceldiff.model.CellData;
import com.example.exceldiff.model.CellDiff;
import com.example.exceldiff.model.CompareConfig;
import com.example.exceldiff.model.DiffResult;
import com.example.exceldiff.model.DiffStatistics;
import com.example.exceldiff.model.RowData;
import com.example.exceldiff.model.RowDiff;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Compares two primary-key indexed datasets and produces structured diff results.
 */
@Component
public class ExcelComparator {

    public DiffResult compare(Map<String, RowData> rowsA,
                              Map<String, RowData> rowsB,
                              CompareConfig config,
                              FieldCompareStrategy strategy) {
        FieldCompareStrategy compareStrategy = resolveStrategy(strategy, config);

        DiffResult result = new DiffResult();
        result.setConfig(config);

        Set<String> keysA = rowsA.keySet();
        Set<String> keysB = rowsB.keySet();
        Set<String> allKeys = new HashSet<>();
        allKeys.addAll(keysA);
        allKeys.addAll(keysB);

        int modifiedRows = 0;
        int modifiedFields = 0;

        for (String key : allKeys) {
            RowData rowA = rowsA.get(key);
            RowData rowB = rowsB.get(key);

            if (rowA != null && rowB != null) {
                RowDiff rowDiff = compareRow(key, rowA, rowB, config, compareStrategy);
                if (rowDiff.hasChanges()) {
                    result.getMatchedDiffs().put(key, rowDiff);
                    modifiedRows++;
                    modifiedFields += rowDiff.getCellDiffs().size();
                    result.getAllCellDiffs().addAll(rowDiff.getCellDiffs());
                }
            } else if (rowA != null) {
                result.getDeletedRows().add(rowA);
                CellDiff rowLevel = new CellDiff(
                        key,
                        rowA.getRowIndex(),
                        -1,
                        -1,
                        "(row)",
                        "exists",
                        null,
                        CellDiff.ChangeType.DELETED
                );
                result.getAllCellDiffs().add(rowLevel);
            } else {
                result.getAddedRows().add(rowB);
                CellDiff rowLevel = new CellDiff(
                        key,
                        -1,
                        rowB.getRowIndex(),
                        -1,
                        "(row)",
                        null,
                        "exists",
                        CellDiff.ChangeType.ADDED
                );
                result.getAllCellDiffs().add(rowLevel);
            }
        }

        DiffStatistics stats = result.getStatistics();
        stats.setAddedRowCount(result.getAddedRows().size());
        stats.setDeletedRowCount(result.getDeletedRows().size());
        stats.setModifiedRowCount(modifiedRows);
        stats.setModifiedFieldCount(modifiedFields);
        return result;
    }

    private RowDiff compareRow(String primaryKey,
                               RowData rowA,
                               RowData rowB,
                               CompareConfig config,
                               FieldCompareStrategy strategy) {
        RowDiff rowDiff = new RowDiff(primaryKey, rowA, rowB);
        Set<Integer> columns = new HashSet<>();
        columns.addAll(rowA.getCells().keySet());
        columns.addAll(rowB.getCells().keySet());

        for (Integer columnIndex : columns) {
            CellData cellA = rowA.getCell(columnIndex);
            CellData cellB = rowB.getCell(columnIndex);
            String columnName = resolveColumnName(cellA, cellB, config, columnIndex);

            if (!strategy.shouldCompare(columnName, columnIndex)) {
                continue;
            }
            if (!strategy.equals(cellA, cellB)) {
                Object oldValue = cellA == null ? null : cellA.getValue();
                Object newValue = cellB == null ? null : cellB.getValue();
                CellDiff cellDiff = new CellDiff(
                        primaryKey,
                        rowA.getRowIndex(),
                        rowB.getRowIndex(),
                        columnIndex,
                        columnName,
                        oldValue,
                        newValue,
                        CellDiff.ChangeType.MODIFIED
                );
                rowDiff.addCellDiff(cellDiff);
            }
        }
        return rowDiff;
    }

    private String resolveColumnName(CellData cellA, CellData cellB, CompareConfig config, int columnIndex) {
        if (cellA != null && cellA.getColumnName() != null) {
            return cellA.getColumnName();
        }
        if (cellB != null && cellB.getColumnName() != null) {
            return cellB.getColumnName();
        }
        return config.getColumnName(columnIndex);
    }

    private FieldCompareStrategy resolveStrategy(FieldCompareStrategy strategy, CompareConfig config) {
        if (strategy instanceof IgnoreFieldsCompareStrategy) {
            return ((IgnoreFieldsCompareStrategy) strategy).withConfig(config);
        }
        if (config.ignoreFields().isEmpty()) {
            return strategy;
        }
        return new IgnoreFieldsCompareStrategy(strategy, config.ignoreFields());
    }
}
