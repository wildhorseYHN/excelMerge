package com.example.exceldiff.comparator;

import com.example.exceldiff.model.CellData;
import com.example.exceldiff.model.CompareConfig;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Decorator that skips configured ignore fields (e.g. updateTime, remark).
 */
public class IgnoreFieldsCompareStrategy implements FieldCompareStrategy {

    private final FieldCompareStrategy delegate;
    private final Set<String> ignoreFields;

    public IgnoreFieldsCompareStrategy(FieldCompareStrategy delegate, Set<String> ignoreFields) {
        this.delegate = delegate;
        this.ignoreFields = normalize(ignoreFields);
    }

    public IgnoreFieldsCompareStrategy(FieldCompareStrategy delegate, Iterable<String> ignoreFields) {
        this(delegate, toSet(ignoreFields));
    }

    @Override
    public boolean shouldCompare(String columnName, int columnIndex) {
        if (columnName != null && ignoreFields.contains(columnName.toLowerCase(Locale.ROOT))) {
            return false;
        }
        return delegate.shouldCompare(columnName, columnIndex);
    }

    @Override
    public boolean equals(CellData left, CellData right) {
        return delegate.equals(left, right);
    }

    public FieldCompareStrategy withConfig(CompareConfig config) {
        Set<String> merged = new HashSet<>(ignoreFields);
        if (config != null) {
            for (String field : config.ignoreFields()) {
                merged.add(field.toLowerCase(Locale.ROOT));
            }
        }
        return new IgnoreFieldsCompareStrategy(delegate, merged);
    }

    private static Set<String> normalize(Set<String> fields) {
        Set<String> normalized = new HashSet<>();
        if (fields != null) {
            for (String field : fields) {
                if (field != null && !field.trim().isEmpty()) {
                    normalized.add(field.trim().toLowerCase(Locale.ROOT));
                }
            }
        }
        return normalized;
    }

    private static Set<String> toSet(Iterable<String> fields) {
        Set<String> set = new HashSet<>();
        if (fields != null) {
            for (String field : fields) {
                if (field != null && !field.trim().isEmpty()) {
                    set.add(field.trim().toLowerCase(Locale.ROOT));
                }
            }
        }
        return set;
    }
}
