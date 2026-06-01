package com.example.exceldiff.model;

/**
 * Per-sheet aggregate statistics for the workbook summary API.
 */
public class SheetSummary {

    private int sheetIndex;
    private String name;
    private String newName;
    private int rowCount;
    private int addedRowCount;
    private int deletedRowCount;
    private int modifiedRowCount;
    private int conflictCellCount;
    private int resolvedConflictCount;
    private int unresolvedConflictCount;

    public int getSheetIndex() {
        return sheetIndex;
    }

    public void setSheetIndex(int sheetIndex) {
        this.sheetIndex = sheetIndex;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNewName() {
        return newName;
    }

    public void setNewName(String newName) {
        this.newName = newName;
    }

    public int getRowCount() {
        return rowCount;
    }

    public void setRowCount(int rowCount) {
        this.rowCount = rowCount;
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
}
