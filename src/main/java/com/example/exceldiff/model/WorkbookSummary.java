package com.example.exceldiff.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Aggregated statistics across all matched sheets in a session.
 */
public class WorkbookSummary {

    private int sheetCount;
    private int addedRowCount;
    private int deletedRowCount;
    private int modifiedRowCount;
    private int conflictCellCount;
    private int resolvedConflictCount;
    private int unresolvedConflictCount;
    private List<SheetSummary> sheets = new ArrayList<>();

    public int getSheetCount() {
        return sheetCount;
    }

    public void setSheetCount(int sheetCount) {
        this.sheetCount = sheetCount;
    }

    public int getAddedRowCount() {
        return addedRowCount;
    }

    public void setAddedRowCount(int addedRowCount) {
        this.addedRowCount = addedRowCount;
    }

    public int getDeletedRowCount() {
        return deletedRowCount;
    }

    public void setDeletedRowCount(int deletedRowCount) {
        this.deletedRowCount = deletedRowCount;
    }

    public int getModifiedRowCount() {
        return modifiedRowCount;
    }

    public void setModifiedRowCount(int modifiedRowCount) {
        this.modifiedRowCount = modifiedRowCount;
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

    public List<SheetSummary> getSheets() {
        return sheets;
    }

    public void setSheets(List<SheetSummary> sheets) {
        this.sheets = sheets;
    }
}
