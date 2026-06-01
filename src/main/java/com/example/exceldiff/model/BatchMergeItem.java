package com.example.exceldiff.model;

/**
 * One conflict cell target for batch merge.
 */
public class BatchMergeItem {

    private String primaryKey;
    private String field;

    public String getPrimaryKey() {
        return primaryKey;
    }

    public void setPrimaryKey(String primaryKey) {
        this.primaryKey = primaryKey;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }
}
