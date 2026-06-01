package com.example.exceldiff;

import com.example.exceldiff.comparator.DefaultFieldCompareStrategy;
import com.example.exceldiff.comparator.ExcelComparator;
import com.example.exceldiff.comparator.IgnoreFieldsCompareStrategy;
import com.example.exceldiff.config.ExcelDiffProperties;
import com.example.exceldiff.merger.ExcelMerger;
import com.example.exceldiff.model.CellDiff;
import com.example.exceldiff.model.CompareConfig;
import com.example.exceldiff.model.DiffResult;
import com.example.exceldiff.reader.EasyExcelAssistReader;
import com.example.exceldiff.reader.PoiStreamingExcelReader;
import com.example.exceldiff.service.ExcelDiffService;
import com.example.exceldiff.writer.ExcelWriter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExcelDiffIntegrationTest {

    @TempDir
    Path tempDir;

    private ExcelDiffService excelDiffService;

    @BeforeEach
    void setUp() {
        ExcelDiffProperties properties = new ExcelDiffProperties();
        properties.setBatchSize(500);
        PoiStreamingExcelReader reader = new PoiStreamingExcelReader(properties.getBatchSize());
        EasyExcelAssistReader easyExcelAssistReader = new EasyExcelAssistReader();
        ExcelComparator comparator = new ExcelComparator();
        ExcelMerger merger = new ExcelMerger();
        ExcelWriter writer = new ExcelWriter(merger);
        excelDiffService = new ExcelDiffService(
                reader,
                easyExcelAssistReader,
                comparator,
                writer,
                new IgnoreFieldsCompareStrategy(new DefaultFieldCompareStrategy(), properties.getDefaultIgnoreFields())
        );
    }

    @Test
    void compareAndWrite_detectsAddedDeletedAndModifiedRows() throws IOException {
        Path fileA = tempDir.resolve("a.xlsx");
        Path fileB = tempDir.resolve("b.xlsx");
        Path output = tempDir.resolve("out.xlsx");

        createWorkbook(fileA, new String[][]{
                {"id", "name", "amount", "updateTime"},
                {"1", "Alice", "100", "2024-01-01"},
                {"2", "Bob", "200", "2024-01-01"},
                {"3", "Carol", "300", "2024-01-01"}
        });

        createWorkbook(fileB, new String[][]{
                {"id", "name", "amount", "updateTime"},
                {"1", "Alice", "150", "2024-06-01"},
                {"2", "Bob", "200", "2024-01-01"},
                {"4", "Dave", "400", "2024-01-01"}
        });

        CompareConfig config = new CompareConfig();
        config.setPrimaryKeyColumn("id");
        config.setIgnoreFields(new HashSet<>(Arrays.asList("updateTime")));

        DiffResult result = excelDiffService.compare(fileA, fileB, config);
        assertEquals(1, result.getStatistics().getAddedRowCount());
        assertEquals(1, result.getStatistics().getDeletedRowCount());
        assertEquals(1, result.getStatistics().getModifiedRowCount());
        assertEquals(1, result.getStatistics().getModifiedFieldCount());

        excelDiffService.compareAndWrite(fileA, fileB, output, config);
        assertTrue(Files.exists(output));
        assertTrue(Files.size(output) > 0);

        try (Workbook workbook = new XSSFWorkbook(Files.newInputStream(output))) {
            assertEquals(1, workbook.getNumberOfSheets());
            assertEquals("data", workbook.getSheetName(0));

            boolean hasModified = false;
            for (CellDiff diff : result.getAllCellDiffs()) {
                if (diff.getChangeType() == CellDiff.ChangeType.MODIFIED) {
                    hasModified = true;
                    break;
                }
            }
            assertTrue(hasModified);
        }
    }

    @Test
    void compare_withoutPrimaryKey_matchesRowsByExcelRowNumber() throws IOException {
        Path fileA = tempDir.resolve("no-key-a.xlsx");
        Path fileB = tempDir.resolve("no-key-b.xlsx");

        createWorkbook(fileA, new String[][]{
                {"name", "amount", "status"},
                {"Alice", "100", "ACTIVE"},
                {"Bob", "200", "ACTIVE"}
        });

        createWorkbook(fileB, new String[][]{
                {"name", "amount", "status"},
                {"Alice", "150", "ACTIVE"},
                {"Bob", "200", "INACTIVE"}
        });

        CompareConfig config = new CompareConfig();

        DiffResult result = excelDiffService.compare(fileA, fileB, config);
        assertEquals(0, result.getStatistics().getAddedRowCount());
        assertEquals(0, result.getStatistics().getDeletedRowCount());
        assertEquals(2, result.getStatistics().getModifiedRowCount());
        assertEquals(2, result.getStatistics().getModifiedFieldCount());
    }

    @Test
    void compare_withDifferentColumnOrder_matchesByHeaderName() throws IOException {
        Path fileA = tempDir.resolve("ordered-a.xlsx");
        Path fileB = tempDir.resolve("ordered-b.xlsx");

        createWorkbook(fileA, new String[][]{
                {"id", "name", "amount"},
                {"1", "Alice", "100"},
                {"2", "Bob", "200"}
        });

        createWorkbook(fileB, new String[][]{
                {"amount", "id", "name"},
                {"150", "1", "Alice"},
                {"200", "2", "Bob"}
        });

        CompareConfig config = new CompareConfig();
        config.setPrimaryKeyColumn("id");

        DiffResult result = excelDiffService.compare(fileA, fileB, config);
        assertEquals(1, result.getStatistics().getModifiedRowCount());
        assertEquals(1, result.getStatistics().getModifiedFieldCount());
    }

    private void createWorkbook(Path path, String[][] rows) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("data");
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            for (int r = 0; r < rows.length; r++) {
                Row row = sheet.createRow(r);
                for (int c = 0; c < rows[r].length; c++) {
                    Cell cell = row.createCell(c);
                    cell.setCellValue(rows[r][c]);
                    if (r == 0) {
                        cell.setCellStyle(headerStyle);
                    }
                }
            }
            try (java.io.OutputStream out = Files.newOutputStream(path)) {
                workbook.write(out);
            }
        }
    }
}
