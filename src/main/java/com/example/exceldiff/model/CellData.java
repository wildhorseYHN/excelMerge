package com.example.exceldiff.model;

import org.apache.poi.ss.usermodel.CellType;

import java.util.Date;
import java.util.Objects;

/**
 * Lightweight cell snapshot used for comparison (values only, no styles).
 */
public class CellData {

    private Object value;
    private CellType cellType;
    private String formula;
    private int columnIndex;
    private String columnName;

    public CellData() {
    }

    public CellData(int columnIndex, String columnName, Object value, CellType cellType, String formula) {
        this.columnIndex = columnIndex;
        this.columnName = columnName;
        this.value = value;
        this.cellType = cellType;
        this.formula = formula;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    public CellType getCellType() {
        return cellType;
    }

    public void setCellType(CellType cellType) {
        this.cellType = cellType;
    }

    public String getFormula() {
        return formula;
    }

    public void setFormula(String formula) {
        this.formula = formula;
    }

    public int getColumnIndex() {
        return columnIndex;
    }

    public void setColumnIndex(int columnIndex) {
        this.columnIndex = columnIndex;
    }

    public String getColumnName() {
        return columnName;
    }

    public void setColumnName(String columnName) {
        this.columnName = columnName;
    }

    public boolean hasFormula() {
        return formula != null && !formula.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        CellData cellData = (CellData) o;
        return columnIndex == cellData.columnIndex
                && Objects.equals(normalize(value), normalize(cellData.value))
                && cellType == cellData.cellType
                && Objects.equals(formula, cellData.formula);
    }

    @Override
    public int hashCode() {
        return Objects.hash(columnIndex, normalize(value), cellType, formula);
    }

    private static Object normalize(Object value) {
        if (value instanceof Date) {
            return ((Date) value).getTime();
        }
        if (value instanceof Double || value instanceof Float) {
            return Math.round(((Number) value).doubleValue() * 1_000_000d) / 1_000_000d;
        }
        return value;
    }
}
