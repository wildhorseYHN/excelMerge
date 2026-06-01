package com.example.exceldiff.reader;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.example.exceldiff.model.CellData;
import com.example.exceldiff.model.CompareConfig;
import com.example.exceldiff.model.RowData;
import com.example.exceldiff.util.CellValueUtils;
import org.apache.poi.ss.usermodel.CellType;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * EasyExcel-assisted lightweight reader for high-throughput value extraction.
 * Use when formulas are not required; POI remains the source of truth for formatted writes.
 */
@Component
public class EasyExcelAssistReader {

    public Map<String, RowData> readToMap(Path filePath, CompareConfig config) throws Exception {
        Map<String, RowData> rows = new LinkedHashMap<>();
        readInBatches(filePath, config, rows::putAll);
        return rows;
    }

    public void readInBatches(Path filePath, CompareConfig config, Consumer<Map<String, RowData>> batchConsumer)
            throws Exception {
        try (InputStream inputStream = Files.newInputStream(filePath)) {
            readInBatches(inputStream, config, batchConsumer);
        }
    }

    public void readInBatches(InputStream inputStream,
                            CompareConfig config,
                            Consumer<Map<String, RowData>> batchConsumer) {
        final List<String> headers = new ArrayList<>();
        final Map<String, RowData> batch = new LinkedHashMap<>();
        final int batchSize = 1000;
        final int[] counter = {0};

        EasyExcel.read(inputStream, new AnalysisEventListener<Map<Integer, String>>() {
            @Override
            public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
                headers.clear();
                int max = headMap.keySet().stream().mapToInt(Integer::intValue).max().orElse(-1);
                for (int i = 0; i <= max; i++) {
                    headers.add(headMap.getOrDefault(i, ""));
                }
                config.setColumnHeaders(headers);
                if (hasPrimaryKeyColumn(config)) {
                    config.setPrimaryKeyColumnIndex(
                            CellValueUtils.resolveColumnIndex(headers, config.getPrimaryKeyColumn()));
                }
            }

            @Override
            public void invoke(Map<Integer, String> data, AnalysisContext context) {
                int rowIndex = context.readRowHolder().getRowIndex();
                if (rowIndex < config.getDataStartRowIndex()) {
                    return;
                }
                RowData rowData = toRowData(rowIndex, data, config);
                if (rowData.getPrimaryKey() == null || rowData.getPrimaryKey().isEmpty()) {
                    return;
                }
                batch.put(rowData.getPrimaryKey(), rowData);
                counter[0]++;
                if (counter[0] >= batchSize) {
                    batchConsumer.accept(new LinkedHashMap<>(batch));
                    batch.clear();
                    counter[0] = 0;
                }
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
                if (!batch.isEmpty()) {
                    batchConsumer.accept(new LinkedHashMap<>(batch));
                    batch.clear();
                }
            }
        }).sheet(config.getSheetIndex()).headRowNumber(config.getHeaderRowIndex() + 1).doRead();
    }

    private RowData toRowData(int rowIndex, Map<Integer, String> data, CompareConfig config) {
        RowData rowData = new RowData(rowIndex, null);
        for (Map.Entry<Integer, String> entry : data.entrySet()) {
            int columnIndex = entry.getKey();
            String columnName = config.getColumnName(columnIndex);
            String raw = entry.getValue();
            Object value = raw;
            CellType type = CellType.STRING;
            if (raw != null && raw.matches("-?\\d+(\\.\\d+)?")) {
                value = Double.parseDouble(raw);
                type = CellType.NUMERIC;
            }
            rowData.putCell(new CellData(columnIndex, columnName, value, type, null));
        }
        if (config.getPrimaryKeyColumnIndex() >= 0) {
            CellData keyCell = rowData.getCell(config.getPrimaryKeyColumnIndex());
            if (keyCell != null) {
                rowData.setPrimaryKey(CellValueUtils.normalizePrimaryKey(keyCell.getValue()));
            }
        } else {
            rowData.setPrimaryKey(String.valueOf(rowIndex + 1));
        }
        return rowData;
    }

    private boolean hasPrimaryKeyColumn(CompareConfig config) {
        return config.getPrimaryKeyColumn() != null && !config.getPrimaryKeyColumn().trim().isEmpty();
    }
}
