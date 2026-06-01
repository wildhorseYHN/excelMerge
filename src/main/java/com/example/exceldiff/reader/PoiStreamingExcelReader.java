package com.example.exceldiff.reader;

import com.example.exceldiff.model.CellData;
import com.example.exceldiff.model.CompareConfig;
import com.example.exceldiff.model.RowData;
import com.example.exceldiff.util.CellValueUtils;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.eventusermodel.ReadOnlySharedStringsTable;
import org.apache.poi.xssf.eventusermodel.XSSFReader;
import org.apache.poi.xssf.eventusermodel.XSSFSheetXMLHandler;
import org.apache.poi.xssf.model.StylesTable;
import org.apache.poi.xssf.usermodel.XSSFComment;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.xml.sax.InputSource;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLReaderFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * POI-based reader: SAX streaming for values on large files, XSSF for header resolution.
 */
public class PoiStreamingExcelReader implements ExcelReader {

    private final int batchSize;

    public PoiStreamingExcelReader(int batchSize) {
        this.batchSize = Math.max(100, batchSize);
    }

    @Override
    public Map<String, RowData> readToMap(Path filePath, CompareConfig config) throws IOException {
        try (InputStream inputStream = Files.newInputStream(filePath)) {
            return readToMap(inputStream, config);
        }
    }

    @Override
    public Map<String, RowData> readToMap(InputStream inputStream, CompareConfig config) throws IOException {
        Map<String, RowData> result = new LinkedHashMap<>();
        readInBatchesInternal(inputStream, config, batch -> result.putAll(batch));
        return result;
    }

    @Override
    public void readInBatches(Path filePath, CompareConfig config, Consumer<Map<String, RowData>> batchConsumer)
            throws IOException {
        try (InputStream inputStream = Files.newInputStream(filePath)) {
            readInBatchesInternal(inputStream, config, batchConsumer);
        }
    }

    /**
     * Resolve headers and primary key column using a lightweight workbook pass.
     */
    public void resolveHeaders(Path filePath, CompareConfig config) throws IOException {
        try (InputStream inputStream = Files.newInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(inputStream)) {
            resolveHeaders(workbook, config);
        }
    }

    public void resolveHeaders(Workbook workbook, CompareConfig config) {
        Sheet sheet = workbook.getSheetAt(config.getSheetIndex());
        List<String> headers = CellValueUtils.readHeaderRow(sheet, config.getHeaderRowIndex());
        config.setColumnHeaders(headers);
        if (hasPrimaryKeyColumn(config)) {
            config.setPrimaryKeyColumnIndex(CellValueUtils.resolveColumnIndex(headers, config.getPrimaryKeyColumn()));
        }
    }

    private void readInBatchesInternal(InputStream inputStream, CompareConfig config,
                                       Consumer<Map<String, RowData>> batchConsumer) throws IOException {
        if (config.getPrimaryKeyColumnIndex() < 0 && hasPrimaryKeyColumn(config)) {
            byte[] bytes = toByteArray(inputStream);
            try (InputStream headerStream = new java.io.ByteArrayInputStream(bytes)) {
                resolveHeaders(headerStream, config);
            }
            inputStream = new java.io.ByteArrayInputStream(bytes);
        }

        try (OPCPackage pkg = OPCPackage.open(inputStream)) {
            XSSFReader reader = new XSSFReader(pkg);
            ReadOnlySharedStringsTable strings = new ReadOnlySharedStringsTable(pkg);
            StylesTable styles = reader.getStylesTable();
            XSSFReader.SheetIterator sheets = (XSSFReader.SheetIterator) reader.getSheetsData();

            int currentSheet = 0;
            while (sheets.hasNext()) {
                try (InputStream sheetStream = sheets.next()) {
                    if (currentSheet++ != config.getSheetIndex()) {
                        continue;
                    }
                    streamSheet(sheetStream, strings, styles, config, batchConsumer);
                    return;
                }
            }
            throw new IllegalArgumentException("Sheet index out of range: " + config.getSheetIndex());
        } catch (Exception ex) {
            if (ex instanceof IOException) {
                throw (IOException) ex;
            }
            throw new IOException("Failed to read Excel via streaming parser", ex);
        }
    }

    public void resolveHeaders(InputStream inputStream, CompareConfig config) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            resolveHeaders(workbook, config);
        }
    }

    private void streamSheet(InputStream sheetStream,
                             ReadOnlySharedStringsTable strings,
                             StylesTable styles,
                             CompareConfig config,
                             Consumer<Map<String, RowData>> batchConsumer) throws Exception {
        StreamingSheetHandler handler = new StreamingSheetHandler(config, batchConsumer);
        XMLReader parser = XMLReaderFactory.createXMLReader();
        parser.setContentHandler(new XSSFSheetXMLHandler(styles, strings, handler, false));
        parser.parse(new InputSource(sheetStream));

        if (!handler.currentBatch.isEmpty()) {
            batchConsumer.accept(handler.currentBatch);
        }
    }

    private static byte[] toByteArray(InputStream inputStream) throws IOException {
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        byte[] data = new byte[8192];
        int n;
        while ((n = inputStream.read(data)) != -1) {
            buffer.write(data, 0, n);
        }
        return buffer.toByteArray();
    }

    private class StreamingSheetHandler implements XSSFSheetXMLHandler.SheetContentsHandler {

        private final CompareConfig config;
        private final Consumer<Map<String, RowData>> batchConsumer;
        private final Map<String, RowData> currentBatch = new LinkedHashMap<>();
        private RowData currentRow;
        private int processedInBatch;

        private StreamingSheetHandler(CompareConfig config, Consumer<Map<String, RowData>> batchConsumer) {
            this.config = config;
            this.batchConsumer = batchConsumer;
        }

        @Override
        public void startRow(int rowNum) {
            if (rowNum < config.getDataStartRowIndex()) {
                currentRow = null;
                return;
            }
            currentRow = new RowData(rowNum, null);
        }

        @Override
        public void endRow(int rowNum) {
            if (currentRow == null) {
                return;
            }
            if (currentRow.getCells().isEmpty()) {
                currentRow = null;
                return;
            }
            String primaryKey;
            if (config.getPrimaryKeyColumnIndex() >= 0) {
                CellData keyCell = currentRow.getCell(config.getPrimaryKeyColumnIndex());
                if (keyCell == null || CellValueUtils.formatValue(keyCell.getValue()).isEmpty()) {
                    currentRow = null;
                    return;
                }
                primaryKey = CellValueUtils.normalizePrimaryKey(keyCell.getValue());
            } else {
                primaryKey = String.valueOf(rowNum + 1);
            }
            currentRow.setPrimaryKey(primaryKey);
            currentBatch.put(primaryKey, currentRow);
            processedInBatch++;
            if (processedInBatch >= batchSize) {
                flushBatch();
            }
            currentRow = null;
        }

        @Override
        public void cell(String cellReference, String formattedValue, XSSFComment comment) {
            if (currentRow == null) {
                return;
            }
            int[] ref = parseCellReference(cellReference);
            int columnIndex = ref[0];
            String columnName = config.getColumnName(columnIndex);
            Object value = parseValue(formattedValue);
            CellData cellData = new CellData(columnIndex, columnName, value, inferType(value), null);
            currentRow.putCell(cellData);
        }

        @Override
        public void headerFooter(String text, boolean isHeader, String tagName) {
            // no-op
        }

        private void flushBatch() {
            if (currentBatch.isEmpty()) {
                return;
            }
            batchConsumer.accept(new LinkedHashMap<>(currentBatch));
            currentBatch.clear();
            processedInBatch = 0;
        }

        private Object parseValue(String formattedValue) {
            if (formattedValue == null || formattedValue.isEmpty()) {
                return null;
            }
            try {
                if (formattedValue.matches("-?\\d+(\\.\\d+)?")) {
                    return Double.parseDouble(formattedValue);
                }
            } catch (NumberFormatException ignored) {
                // keep as string
            }
            return formattedValue;
        }

        private CellType inferType(Object value) {
            if (value == null) {
                return CellType.BLANK;
            }
            if (value instanceof Number) {
                return CellType.NUMERIC;
            }
            if (value instanceof Boolean) {
                return CellType.BOOLEAN;
            }
            return CellType.STRING;
        }

        private int[] parseCellReference(String cellReference) {
            int column = 0;
            int i = 0;
            while (i < cellReference.length() && Character.isLetter(cellReference.charAt(i))) {
                column = column * 26 + (Character.toUpperCase(cellReference.charAt(i)) - 'A' + 1);
                i++;
            }
            return new int[]{column - 1};
        }
    }

    /**
     * Full XSSF read for scenarios requiring formulas and rich types (used as fallback helper).
     */
    public Map<String, RowData> readWithFormulas(InputStream inputStream, CompareConfig config) throws IOException {
        Map<String, RowData> rows = new LinkedHashMap<>();
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            resolveHeaders(workbook, config);
            rows.putAll(readSheetWithFormulas(workbook, config));
        }
        return rows;
    }

    public Map<String, RowData> readWithFormulas(Path filePath, CompareConfig config) throws IOException {
        try (InputStream inputStream = Files.newInputStream(filePath)) {
            return readWithFormulas(inputStream, config);
        }
    }

    private Map<String, RowData> readSheetWithFormulas(Workbook workbook, CompareConfig config) {
        Map<String, RowData> rows = new LinkedHashMap<>();
        Sheet sheet = workbook.getSheetAt(config.getSheetIndex());
        FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
        int lastRow = sheet.getLastRowNum();
        Map<String, RowData> batch = new HashMap<>();
        int count = 0;

        for (int rowIndex = config.getDataStartRowIndex(); rowIndex <= lastRow; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) {
                continue;
            }
            RowData rowData = toRowData(row, rowIndex, config, evaluator);
            if (rowData.getPrimaryKey() == null || rowData.getPrimaryKey().isEmpty()) {
                continue;
            }
            batch.put(rowData.getPrimaryKey(), rowData);
            count++;
            if (count >= batchSize) {
                rows.putAll(batch);
                batch.clear();
                count = 0;
            }
        }
        rows.putAll(batch);
        return rows;
    }

    private RowData toRowData(Row row, int rowIndex, CompareConfig config, FormulaEvaluator evaluator) {
        RowData rowData = new RowData(rowIndex, null);
        int lastCell = row.getLastCellNum();
        if (lastCell < 0) {
            return rowData;
        }
        for (int col = 0; col < lastCell; col++) {
            Cell cell = row.getCell(col);
            String columnName = config.getColumnName(col);
            Object value = CellValueUtils.readCellValue(cell, evaluator);
            CellType type = cell == null ? CellType.BLANK : cell.getCellType();
            String formula = (cell != null && cell.getCellType() == CellType.FORMULA) ? cell.getCellFormula() : null;
            rowData.putCell(new CellData(col, columnName, value, type, formula));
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
