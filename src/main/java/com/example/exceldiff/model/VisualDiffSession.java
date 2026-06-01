package com.example.exceldiff.model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class VisualDiffSession {

    private String sessionId;
    private Path oldFile;
    private Path newFile;
    private String oldFileName;
    private String newFileName;
    private String oldSourcePath;
    private String newSourcePath;
    private String primaryKeyColumn;
    private int headerRowIndex;
    private int dataStartRowIndex;
    private List<String> ignoreFields = new ArrayList<>();
    private List<VisualSheetInfo> sheets = new ArrayList<>();
    private Map<Integer, DiffResult> diffCache = new ConcurrentHashMap<>();
    private Map<String, Object> decisions = new ConcurrentHashMap<>();

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Path getOldFile() {
        return oldFile;
    }

    public void setOldFile(Path oldFile) {
        this.oldFile = oldFile;
    }

    public Path getNewFile() {
        return newFile;
    }

    public void setNewFile(Path newFile) {
        this.newFile = newFile;
    }

    public String getOldFileName() {
        return oldFileName;
    }

    public void setOldFileName(String oldFileName) {
        this.oldFileName = oldFileName;
    }

    public String getNewFileName() {
        return newFileName;
    }

    public void setNewFileName(String newFileName) {
        this.newFileName = newFileName;
    }

    public String getOldSourcePath() {
        return oldSourcePath;
    }

    public void setOldSourcePath(String oldSourcePath) {
        this.oldSourcePath = oldSourcePath;
    }

    public String getNewSourcePath() {
        return newSourcePath;
    }

    public void setNewSourcePath(String newSourcePath) {
        this.newSourcePath = newSourcePath;
    }

    public String getPrimaryKeyColumn() {
        return primaryKeyColumn;
    }

    public void setPrimaryKeyColumn(String primaryKeyColumn) {
        this.primaryKeyColumn = primaryKeyColumn;
    }

    public int getHeaderRowIndex() {
        return headerRowIndex;
    }

    public void setHeaderRowIndex(int headerRowIndex) {
        this.headerRowIndex = headerRowIndex;
    }

    public int getDataStartRowIndex() {
        return dataStartRowIndex;
    }

    public void setDataStartRowIndex(int dataStartRowIndex) {
        this.dataStartRowIndex = dataStartRowIndex;
    }

    public List<String> getIgnoreFields() {
        return ignoreFields;
    }

    public void setIgnoreFields(List<String> ignoreFields) {
        this.ignoreFields = ignoreFields;
    }

    public List<VisualSheetInfo> getSheets() {
        return sheets;
    }

    public void setSheets(List<VisualSheetInfo> sheets) {
        this.sheets = sheets;
    }

    public Map<Integer, DiffResult> getDiffCache() {
        return diffCache;
    }

    public Map<String, Object> getDecisions() {
        return decisions;
    }
}
