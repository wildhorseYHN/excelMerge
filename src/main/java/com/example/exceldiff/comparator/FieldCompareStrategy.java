package com.example.exceldiff.comparator;

import com.example.exceldiff.model.CellData;

/**
 * Strategy for field-level comparison. Extend to customize ignore rules or type coercion.
 */
public interface FieldCompareStrategy {

    boolean shouldCompare(String columnName, int columnIndex);

    boolean equals(CellData left, CellData right);
}
