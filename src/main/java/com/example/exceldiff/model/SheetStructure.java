package com.example.exceldiff.model;

import java.util.ArrayList;
import java.util.List;

public class SheetStructure {

    private int sheetIndex;
    private String sheetName;
    private int headerRowIndex;
    private int dataStartRowIndex;
    private int rowCount;
    private List<String> headers = new ArrayList<>();
    private String detectedKeyColumn;

    public int getSheetIndex() {
        return sheetIndex;
    }

    public void setSheetIndex(int sheetIndex) {
        this.sheetIndex = sheetIndex;
    }

    public String getSheetName() {
        return sheetName;
    }

    public void setSheetName(String sheetName) {
        this.sheetName = sheetName;
    }

    public int getHeaderRowIndex() {
        return headerRowIndex;
    }

    public void setHeaderRowIndex(int headerRowIndex) {
        this.headerRowIndex = headerRowIndex;
    }

    public int getDataStartRowIndex() {
        return dataStartRowIndex;
    }

    public void setDataStartRowIndex(int dataStartRowIndex) {
        this.dataStartRowIndex = dataStartRowIndex;
    }

    public int getRowCount() {
        return rowCount;
    }

    public void setRowCount(int rowCount) {
        this.rowCount = rowCount;
    }

    public List<String> getHeaders() {
        return headers;
    }

    public void setHeaders(List<String> headers) {
        this.headers = headers == null ? new ArrayList<String>() : new ArrayList<>(headers);
    }

    public String getDetectedKeyColumn() {
        return detectedKeyColumn;
    }

    public void setDetectedKeyColumn(String detectedKeyColumn) {
        this.detectedKeyColumn = detectedKeyColumn;
    }
}
