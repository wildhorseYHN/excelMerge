package com.example.exceldiff.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Batch apply left/right for conflict cells.
 * scope: selected | page | sheet
 */
public class BatchMergeRequest {

    private int sheetIndex;
    /** left or right */
    private String side;
    private String scope = "selected";
    private List<BatchMergeItem> items = new ArrayList<>();

    public int getSheetIndex() {
        return sheetIndex;
    }

    public void setSheetIndex(int sheetIndex) {
        this.sheetIndex = sheetIndex;
    }

    public String getSide() {
        return side;
    }

    public void setSide(String side) {
        this.side = side;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public List<BatchMergeItem> getItems() {
        return items;
    }

    public void setItems(List<BatchMergeItem> items) {
        this.items = items;
    }
}
