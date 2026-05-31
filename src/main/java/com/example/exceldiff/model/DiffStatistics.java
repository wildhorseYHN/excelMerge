package com.example.exceldiff.model;

/**
 * Aggregate statistics for a compare run.
 */
public class DiffStatistics {

    private int addedRowCount;
    private int deletedRowCount;
    private int modifiedRowCount;
    private int modifiedFieldCount;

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

    public int getModifiedFieldCount() {
        return modifiedFieldCount;
    }

    public void setModifiedFieldCount(int modifiedFieldCount) {
        this.modifiedFieldCount = modifiedFieldCount;
    }
}
