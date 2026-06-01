package com.example.exceldiff.model;

public class VisualDiffCell {

    private String field;
    private int columnIndex;
    private Object oldValue;
    private Object newValue;
    private Object finalValue;
    private String status;

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public int getColumnIndex() {
        return columnIndex;
    }

    public void setColumnIndex(int columnIndex) {
        this.columnIndex = columnIndex;
    }

    public Object getOldValue() {
        return oldValue;
    }

    public void setOldValue(Object oldValue) {
        this.oldValue = oldValue;
    }

    public Object getNewValue() {
        return newValue;
    }

    public void setNewValue(Object newValue) {
        this.newValue = newValue;
    }

    public Object getFinalValue() {
        return finalValue;
    }

    public void setFinalValue(Object finalValue) {
        this.finalValue = finalValue;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
