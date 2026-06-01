package com.example.exceldiff.model;

/**
 * User selected final value for one diff cell.
 */
public class MergeDecision {

    private int sheetIndex;
    private String primaryKey;
    private String field;
    private Object finalValue;

    public int getSheetIndex() {
        return sheetIndex;
    }

    public void setSheetIndex(int sheetIndex) {
        this.sheetIndex = sheetIndex;
    }

    public String getPrimaryKey() {
        return primaryKey;
    }

    public void setPrimaryKey(String primaryKey) {
        this.primaryKey = primaryKey;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public Object getFinalValue() {
        return finalValue;
    }

    public void setFinalValue(Object finalValue) {
        this.finalValue = finalValue;
    }
}
