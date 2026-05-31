package com.example.exceldiff.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Row snapshot keyed by column index for efficient diff.
 */
public class RowData {

    private int rowIndex;
    private String primaryKey;
    private Map<Integer, CellData> cells = new LinkedHashMap<>();

    public RowData() {
    }

    public RowData(int rowIndex, String primaryKey) {
        this.rowIndex = rowIndex;
        this.primaryKey = primaryKey;
    }

    public int getRowIndex() {
        return rowIndex;
    }

    public void setRowIndex(int rowIndex) {
        this.rowIndex = rowIndex;
    }

    public String getPrimaryKey() {
        return primaryKey;
    }

    public void setPrimaryKey(String primaryKey) {
        this.primaryKey = primaryKey;
    }

    public Map<Integer, CellData> getCells() {
        return cells;
    }

    public void setCells(Map<Integer, CellData> cells) {
        this.cells = cells;
    }

    public void putCell(CellData cellData) {
        cells.put(cellData.getColumnIndex(), cellData);
    }

    public CellData getCell(int columnIndex) {
        return cells.get(columnIndex);
    }
}
