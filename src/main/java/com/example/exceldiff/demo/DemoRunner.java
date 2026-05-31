package com.example.exceldiff.demo;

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
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;

/**
 * Generates sample Excel files, runs diff, and prints a human-readable report.
 *
 * Run: mvn -q exec:java -Dexec.mainClass=com.example.exceldiff.demo.DemoRunner
 */
public class DemoRunner {

    private static final Path DEMO_DIR = Paths.get("demo-data");

    public static void main(String[] args) throws Exception {
        System.out.println("=== Excel Diff Tool Demo ===\n");

        Files.createDirectories(DEMO_DIR);
        Path fileA = DEMO_DIR.resolve("baseline.xlsx");
        Path fileB = DEMO_DIR.resolve("target.xlsx");
        Path output = DEMO_DIR.resolve("merged-diff.xlsx");

        createSampleWorkbooks(fileA, fileB);
        System.out.println("[1] Sample files created:");
        System.out.println("    A (baseline): " + fileA.toAbsolutePath());
        System.out.println("    B (target):   " + fileB.toAbsolutePath());
        printFilePreview(fileA, "baseline");
        printFilePreview(fileB, "target");

        ExcelDiffService service = buildService();
        CompareConfig config = new CompareConfig();
        config.setPrimaryKeyColumn("id");
        config.setIgnoreFields(new HashSet<>(Arrays.asList("updateTime", "remark")));

        DiffResult result = service.compare(fileA, fileB, config);
        service.compareAndWrite(fileA, fileB, output, config);

        System.out.println("\n[2] Diff statistics:");
        System.out.println("    Added rows:     " + result.getStatistics().getAddedRowCount());
        System.out.println("    Deleted rows:   " + result.getStatistics().getDeletedRowCount());
        System.out.println("    Modified rows:  " + result.getStatistics().getModifiedRowCount());
        System.out.println("    Modified fields:" + result.getStatistics().getModifiedFieldCount());

        System.out.println("\n[3] Change details:");
        for (CellDiff diff : result.getAllCellDiffs()) {
            System.out.printf("    [%s] key=%s col=%s old=%s new=%s%n",
                    diff.getChangeType(),
                    diff.getPrimaryKey(),
                    diff.getColumnName(),
                    format(diff.getOldValue()),
                    format(diff.getNewValue()));
        }

        System.out.println("\n[4] Output file:");
        System.out.println("    " + output.toAbsolutePath());
        System.out.println("    Size: " + Files.size(output) + " bytes");
        printOutputSheets(output);

        System.out.println("\n=== Demo complete. Open merged-diff.xlsx in Excel to see highlights ===");
    }

    private static ExcelDiffService buildService() {
        ExcelDiffProperties properties = new ExcelDiffProperties();
        properties.setBatchSize(500);
        PoiStreamingExcelReader reader = new PoiStreamingExcelReader(properties.getBatchSize());
        EasyExcelAssistReader easyReader = new EasyExcelAssistReader();
        ExcelComparator comparator = new ExcelComparator();
        ExcelMerger merger = new ExcelMerger();
        ExcelWriter writer = new ExcelWriter(merger);
        return new ExcelDiffService(
                reader,
                easyReader,
                comparator,
                writer,
                new IgnoreFieldsCompareStrategy(new DefaultFieldCompareStrategy(), properties.getDefaultIgnoreFields())
        );
    }

    private static void createSampleWorkbooks(Path fileA, Path fileB) throws IOException {
        createWorkbook(fileA, new String[][]{
                {"id", "name", "amount", "status", "updateTime", "remark"},
                {"1", "Alice", "100", "ACTIVE", "2024-01-01", "baseline"},
                {"2", "Bob", "200", "ACTIVE", "2024-01-01", "baseline"},
                {"3", "Carol", "300", "INACTIVE", "2024-01-01", "baseline"},
                {"5", "Eve", "500", "ACTIVE", "2024-01-01", "will delete"}
        });

        createWorkbook(fileB, new String[][]{
                {"id", "name", "amount", "status", "updateTime", "remark"},
                {"1", "Alice", "150", "ACTIVE", "2024-06-01", "changed remark"},
                {"2", "Bob", "200", "INACTIVE", "2024-01-01", "status changed"},
                {"3", "Carol", "300", "INACTIVE", "2024-01-01", "baseline"},
                {"4", "Dave", "400", "ACTIVE", "2024-01-01", "new row"}
        });
    }

    private static void createWorkbook(Path path, String[][] rows) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("data");
            sheet.setColumnWidth(0, 2500);
            sheet.setColumnWidth(1, 4000);
            sheet.setColumnWidth(2, 3500);
            sheet.setColumnWidth(3, 3500);
            sheet.setColumnWidth(4, 4500);
            sheet.setColumnWidth(5, 4500);

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);

            for (int r = 0; r < rows.length; r++) {
                Row row = sheet.createRow(r);
                row.setHeightInPoints(20);
                for (int c = 0; c < rows[r].length; c++) {
                    Cell cell = row.createCell(c);
                    cell.setCellValue(rows[r][c]);
                    cell.setCellStyle(r == 0 ? headerStyle : dataStyle);
                }
            }
            try (java.io.OutputStream out = Files.newOutputStream(path)) {
                workbook.write(out);
            }
        }
    }

    private static void printFilePreview(Path file, String label) throws IOException {
        System.out.println("\n    --- " + label + " preview ---");
        try (Workbook wb = new XSSFWorkbook(Files.newInputStream(file))) {
            Sheet sheet = wb.getSheetAt(0);
            for (int r = 0; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                StringBuilder sb = new StringBuilder("    ");
                for (int c = 0; c < row.getLastCellNum(); c++) {
                    Cell cell = row.getCell(c);
                    if (c > 0) sb.append(" | ");
                    sb.append(cell == null ? "" : cell.toString());
                }
                System.out.println(sb);
            }
        }
    }

    private static void printOutputSheets(Path output) throws IOException {
        try (Workbook wb = new XSSFWorkbook(Files.newInputStream(output))) {
            System.out.println("    Sheets: " + wb.getNumberOfSheets());
            for (int i = 0; i < wb.getNumberOfSheets(); i++) {
                Sheet sheet = wb.getSheetAt(i);
                System.out.println("      - Sheet" + (i + 1) + ": " + sheet.getSheetName()
                        + " (" + (sheet.getLastRowNum() + 1) + " rows)");
            }
        }
    }

    private static String format(Object value) {
        return value == null ? "" : String.valueOf(value);
    }
}
