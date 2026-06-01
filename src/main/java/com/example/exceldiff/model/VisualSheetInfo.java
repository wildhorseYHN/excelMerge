package com.example.exceldiff.model;

public class VisualSheetInfo {

    private int index;
    private String name;
    private int newIndex;
    private String newName;
    private int oldRowCount;
    private int newRowCount;
    private int headerRowIndex;
    private int newHeaderRowIndex;
    private int dataStartRowIndex;
    private int newDataStartRowIndex;
    private String detectedKeyColumn;
    private double matchScore;

    public VisualSheetInfo() {
    }

    public VisualSheetInfo(int index, String name, int oldRowCount, int newRowCount) {
        this.index = index;
        this.name = name;
        this.newIndex = index;
        this.newName = name;
        this.oldRowCount = oldRowCount;
        this.newRowCount = newRowCount;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getNewIndex() {
        return newIndex;
    }

    public void setNewIndex(int newIndex) {
        this.newIndex = newIndex;
    }

    public String getNewName() {
        return newName;
    }

    public void setNewName(String newName) {
        this.newName = newName;
    }

    public int getOldRowCount() {
        return oldRowCount;
    }

    public void setOldRowCount(int oldRowCount) {
        this.oldRowCount = oldRowCount;
    }

    public int getNewRowCount() {
        return newRowCount;
    }

    public void setNewRowCount(int newRowCount) {
        this.newRowCount = newRowCount;
    }

    public int getHeaderRowIndex() {
        return headerRowIndex;
    }

    public void setHeaderRowIndex(int headerRowIndex) {
        this.headerRowIndex = headerRowIndex;
    }

    public int getNewHeaderRowIndex() {
        return newHeaderRowIndex;
    }

    public void setNewHeaderRowIndex(int newHeaderRowIndex) {
        this.newHeaderRowIndex = newHeaderRowIndex;
    }

    public int getDataStartRowIndex() {
        return dataStartRowIndex;
    }

    public void setDataStartRowIndex(int dataStartRowIndex) {
        this.dataStartRowIndex = dataStartRowIndex;
    }

    public int getNewDataStartRowIndex() {
        return newDataStartRowIndex;
    }

    public void setNewDataStartRowIndex(int newDataStartRowIndex) {
        this.newDataStartRowIndex = newDataStartRowIndex;
    }

    public String getDetectedKeyColumn() {
        return detectedKeyColumn;
    }

    public void setDetectedKeyColumn(String detectedKeyColumn) {
        this.detectedKeyColumn = detectedKeyColumn;
    }

    public double getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(double matchScore) {
        this.matchScore = matchScore;
    }
}
