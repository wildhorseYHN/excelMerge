package com.example.exceldiff.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Row-level diff for a matched primary key.
 */
public class RowDiff {

    private String primaryKey;
    private RowData rowA;
    private RowData rowB;
    private List<CellDiff> cellDiffs = new ArrayList<>();

    public RowDiff(String primaryKey, RowData rowA, RowData rowB) {
        this.primaryKey = primaryKey;
        this.rowA = rowA;
        this.rowB = rowB;
    }

    public String getPrimaryKey() {
        return primaryKey;
    }

    public RowData getRowA() {
        return rowA;
    }

    public RowData getRowB() {
        return rowB;
    }

    public List<CellDiff> getCellDiffs() {
        return cellDiffs;
    }

    public void addCellDiff(CellDiff cellDiff) {
        cellDiffs.add(cellDiff);
    }

    public boolean hasChanges() {
        return !cellDiffs.isEmpty();
    }
}
