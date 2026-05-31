package com.example.exceldiff.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Full comparison result between file A (baseline) and file B (target).
 */
public class DiffResult {

    private CompareConfig config;
    private Map<String, RowDiff> matchedDiffs = new LinkedHashMap<>();
    private List<RowData> deletedRows = new ArrayList<>();
    private List<RowData> addedRows = new ArrayList<>();
    private List<CellDiff> allCellDiffs = new ArrayList<>();
    private DiffStatistics statistics = new DiffStatistics();

    public CompareConfig getConfig() {
        return config;
    }

    public void setConfig(CompareConfig config) {
        this.config = config;
    }

    public Map<String, RowDiff> getMatchedDiffs() {
        return matchedDiffs;
    }

    public List<RowData> getDeletedRows() {
        return deletedRows;
    }

    public List<RowData> getAddedRows() {
        return addedRows;
    }

    public List<CellDiff> getAllCellDiffs() {
        return allCellDiffs;
    }

    public DiffStatistics getStatistics() {
        return statistics;
    }
}
