package com.example.exceldiff.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Comparison configuration: primary key, header row, ignored fields, etc.
 */
public class CompareConfig {

    private String primaryKeyColumn;
    private int headerRowIndex = 0;
    private Integer rightHeaderRowIndex;
    private int dataStartRowIndex = 1;
    private Integer rightDataStartRowIndex;
    private int sheetIndex = 0;
    private Integer rightSheetIndex;
    private boolean useEasyExcelRead = false;
    private Set<String> ignoreFields = new HashSet<>();
    private int primaryKeyColumnIndex = -1;
    private List<String> columnHeaders = new ArrayList<>();

    public String getPrimaryKeyColumn() {
        return primaryKeyColumn;
    }

    public void setPrimaryKeyColumn(String primaryKeyColumn) {
        this.primaryKeyColumn = primaryKeyColumn;
    }

    public int getHeaderRowIndex() {
        return headerRowIndex;
    }

    public void setHeaderRowIndex(int headerRowIndex) {
        this.headerRowIndex = headerRowIndex;
    }

    public Integer getRightHeaderRowIndex() {
        return rightHeaderRowIndex;
    }

    public void setRightHeaderRowIndex(Integer rightHeaderRowIndex) {
        this.rightHeaderRowIndex = rightHeaderRowIndex;
    }

    public int getEffectiveRightHeaderRowIndex() {
        return rightHeaderRowIndex == null ? headerRowIndex : rightHeaderRowIndex;
    }

    public int getDataStartRowIndex() {
        return dataStartRowIndex;
    }

    public void setDataStartRowIndex(int dataStartRowIndex) {
        this.dataStartRowIndex = dataStartRowIndex;
    }

    public Integer getRightDataStartRowIndex() {
        return rightDataStartRowIndex;
    }

    public void setRightDataStartRowIndex(Integer rightDataStartRowIndex) {
        this.rightDataStartRowIndex = rightDataStartRowIndex;
    }

    public int getEffectiveRightDataStartRowIndex() {
        return rightDataStartRowIndex == null ? dataStartRowIndex : rightDataStartRowIndex;
    }

    public int getSheetIndex() {
        return sheetIndex;
    }

    public void setSheetIndex(int sheetIndex) {
        this.sheetIndex = sheetIndex;
    }

    public Integer getRightSheetIndex() {
        return rightSheetIndex;
    }

    public void setRightSheetIndex(Integer rightSheetIndex) {
        this.rightSheetIndex = rightSheetIndex;
    }

    public int getEffectiveRightSheetIndex() {
        return rightSheetIndex == null ? sheetIndex : rightSheetIndex;
    }

    public boolean isUseEasyExcelRead() {
        return useEasyExcelRead;
    }

    public void setUseEasyExcelRead(boolean useEasyExcelRead) {
        this.useEasyExcelRead = useEasyExcelRead;
    }

    public Set<String> getIgnoreFields() {
        return ignoreFields;
    }

    public Set<String> ignoreFields() {
        return ignoreFields;
    }

    public void setIgnoreFields(Set<String> ignoreFields) {
        this.ignoreFields = ignoreFields == null ? new HashSet<String>() : new HashSet<>(ignoreFields);
    }

    public void addIgnoreField(String field) {
        ignoreFields.add(field);
    }

    public int getPrimaryKeyColumnIndex() {
        return primaryKeyColumnIndex;
    }

    public void setPrimaryKeyColumnIndex(int primaryKeyColumnIndex) {
        this.primaryKeyColumnIndex = primaryKeyColumnIndex;
    }

    public List<String> getColumnHeaders() {
        return columnHeaders;
    }

    public void setColumnHeaders(List<String> columnHeaders) {
        this.columnHeaders = columnHeaders == null ? new ArrayList<String>() : new ArrayList<>(columnHeaders);
    }

    public String getColumnName(int columnIndex) {
        if (columnIndex >= 0 && columnIndex < columnHeaders.size()) {
            return columnHeaders.get(columnIndex);
        }
        return "COL_" + columnIndex;
    }
}
