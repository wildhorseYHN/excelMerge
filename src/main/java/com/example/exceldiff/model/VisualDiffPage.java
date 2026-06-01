package com.example.exceldiff.model;

import java.util.ArrayList;
import java.util.List;

public class VisualDiffPage {

    private String sessionId;
    private int sheetIndex;
    private int page;
    private int pageSize;
    private int total;
    private DiffStatistics statistics;
    /** Conflict cells on this sheet (all rows, before pagination filter). */
    private int conflictCellCount;
    /** Conflict cells with an explicit user decision saved. */
    private int resolvedConflictCount;
    private int unresolvedConflictCount;
    /** Rows on sheet before status filter (matched + added + deleted). */
    private int sheetRowCount;
    private int unchangedRowCount;
    private List<VisualDiffRow> rows = new ArrayList<>();

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public int getSheetIndex() {
        return sheetIndex;
    }

    public void setSheetIndex(int sheetIndex) {
        this.sheetIndex = sheetIndex;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public DiffStatistics getStatistics() {
        return statistics;
    }

    public void setStatistics(DiffStatistics statistics) {
        this.statistics = statistics;
    }

    public int getConflictCellCount() {
        return conflictCellCount;
    }

    public void setConflictCellCount(int conflictCellCount) {
        this.conflictCellCount = conflictCellCount;
    }

    public int getResolvedConflictCount() {
        return resolvedConflictCount;
    }

    public void setResolvedConflictCount(int resolvedConflictCount) {
        this.resolvedConflictCount = resolvedConflictCount;
    }

    public int getUnresolvedConflictCount() {
        return unresolvedConflictCount;
    }

    public void setUnresolvedConflictCount(int unresolvedConflictCount) {
        this.unresolvedConflictCount = unresolvedConflictCount;
    }

    public int getSheetRowCount() {
        return sheetRowCount;
    }

    public void setSheetRowCount(int sheetRowCount) {
        this.sheetRowCount = sheetRowCount;
    }

    public int getUnchangedRowCount() {
        return unchangedRowCount;
    }

    public void setUnchangedRowCount(int unchangedRowCount) {
        this.unchangedRowCount = unchangedRowCount;
    }

    public List<VisualDiffRow> getRows() {
        return rows;
    }

    public void setRows(List<VisualDiffRow> rows) {
        this.rows = rows;
    }
}
