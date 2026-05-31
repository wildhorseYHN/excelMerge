package com.example.exceldiff.model;

/**
 * Single cell difference between source A and target B.
 */
public class CellDiff {

    public enum ChangeType {
        MODIFIED,
        ADDED,
        DELETED
    }

    private String primaryKey;
    private int rowIndexA;
    private int rowIndexB;
    private int columnIndex;
    private String columnName;
    private Object oldValue;
    private Object newValue;
    private ChangeType changeType;

    public CellDiff() {
    }

    public CellDiff(String primaryKey, int rowIndexA, int rowIndexB, int columnIndex, String columnName,
                    Object oldValue, Object newValue, ChangeType changeType) {
        this.primaryKey = primaryKey;
        this.rowIndexA = rowIndexA;
        this.rowIndexB = rowIndexB;
        this.columnIndex = columnIndex;
        this.columnName = columnName;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.changeType = changeType;
    }

    public String getPrimaryKey() {
        return primaryKey;
    }

    public int getRowIndexA() {
        return rowIndexA;
    }

    public int getRowIndexB() {
        return rowIndexB;
    }

    public int getColumnIndex() {
        return columnIndex;
    }

    public String getColumnName() {
        return columnName;
    }

    public Object getOldValue() {
        return oldValue;
    }

    public Object getNewValue() {
        return newValue;
    }

    public ChangeType getChangeType() {
        return changeType;
    }
}
