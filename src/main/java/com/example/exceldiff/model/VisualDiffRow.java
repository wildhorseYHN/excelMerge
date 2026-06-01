package com.example.exceldiff.model;

import java.util.ArrayList;
import java.util.List;

public class VisualDiffRow {

    private String rowId;
    private String status;
    private int oldRowIndex;
    private int newRowIndex;
    private List<VisualDiffCell> columns = new ArrayList<>();

    public String getRowId() {
        return rowId;
    }

    public void setRowId(String rowId) {
        this.rowId = rowId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getOldRowIndex() {
        return oldRowIndex;
    }

    public void setOldRowIndex(int oldRowIndex) {
        this.oldRowIndex = oldRowIndex;
    }

    public int getNewRowIndex() {
        return newRowIndex;
    }

    public void setNewRowIndex(int newRowIndex) {
        this.newRowIndex = newRowIndex;
    }

    public List<VisualDiffCell> getColumns() {
        return columns;
    }

    public void setColumns(List<VisualDiffCell> columns) {
        this.columns = columns;
    }
}
