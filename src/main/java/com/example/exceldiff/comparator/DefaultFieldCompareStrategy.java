package com.example.exceldiff.comparator;

import com.example.exceldiff.model.CellData;
import com.example.exceldiff.util.CellValueUtils;

/**
 * Default comparison: null-safe value equality with numeric/date normalization in CellData.
 */
public class DefaultFieldCompareStrategy implements FieldCompareStrategy {

    @Override
    public boolean shouldCompare(String columnName, int columnIndex) {
        return true;
    }

    @Override
    public boolean equals(CellData left, CellData right) {
        if (left == null && right == null) {
            return true;
        }
        if (left == null || right == null) {
            return bothEmpty(left, right);
        }
        if (left.hasFormula() || right.hasFormula()) {
            String leftFormula = left.getFormula();
            String rightFormula = right.getFormula();
            if (leftFormula != null && leftFormula.equals(rightFormula)) {
                return true;
            }
        }
        return CellValueUtils.formatValue(left.getValue()).equals(CellValueUtils.formatValue(right.getValue()));
    }

    private boolean bothEmpty(CellData left, CellData right) {
        Object leftValue = left == null ? null : left.getValue();
        Object rightValue = right == null ? null : right.getValue();
        return CellValueUtils.formatValue(leftValue).isEmpty()
                && CellValueUtils.formatValue(rightValue).isEmpty();
    }
}
