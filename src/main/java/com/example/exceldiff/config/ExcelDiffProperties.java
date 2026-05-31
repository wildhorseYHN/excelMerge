package com.example.exceldiff.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "excel.diff")
public class ExcelDiffProperties {

    private int batchSize = 1000;
    private List<String> defaultIgnoreFields = new ArrayList<>();

    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }

    public List<String> getDefaultIgnoreFields() {
        return defaultIgnoreFields;
    }

    public void setDefaultIgnoreFields(List<String> defaultIgnoreFields) {
        this.defaultIgnoreFields = defaultIgnoreFields;
    }
}
