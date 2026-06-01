package com.example.exceldiff.demo;

import com.example.exceldiff.comparator.DefaultFieldCompareStrategy;
import com.example.exceldiff.comparator.ExcelComparator;
import com.example.exceldiff.comparator.IgnoreFieldsCompareStrategy;
import com.example.exceldiff.config.ExcelDiffProperties;
import com.example.exceldiff.merger.ExcelMerger;
import com.example.exceldiff.model.CompareConfig;
import com.example.exceldiff.model.DiffResult;
import com.example.exceldiff.reader.EasyExcelAssistReader;
import com.example.exceldiff.reader.PoiStreamingExcelReader;
import com.example.exceldiff.service.ExcelDiffService;
import com.example.exceldiff.writer.ExcelWriter;
import org.apache.poi.ss.usermodel.Cell;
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
 * Multi-sheet demo: creates baseline/target with 3 data sheets, compares each.
 *
 * Run: mvn -q exec:java -Dexec.mainClass=com.example.exceldiff.demo.MultiSheetDemoRunner
 */
public class MultiSheetDemoRunner {

    private static final Path DEMO_DIR = Paths.get("demo-data");

    public static void main(String[] args) throws Exception {
        System.out.println("=== Multi-Sheet Excel Diff Demo ===\n");

        Files.createDirectories(DEMO_DIR);
        Path fileA = DEMO_DIR.resolve("multi-baseline.xlsx");
        Path fileB = DEMO_DIR.resolve("multi-target.xlsx");

        createMultiSheetWorkbook(fileA, true);
        createMultiSheetWorkbook(fileB, false);

        System.out.println("[1] Multi-sheet test files created:");
        printWorkbookInfo(fileA, "baseline (A)");
        printWorkbookInfo(fileB, "target (B)");

        ExcelDiffService service = buildService();
        String[] sheetNames = {"订单", "客户", "产品"};
        String primaryKey = "id";

        for (int i = 0; i < sheetNames.length; i++) {
            CompareConfig config = new CompareConfig();
            config.setPrimaryKeyColumn(primaryKey);
            config.setSheetIndex(i);
            config.setIgnoreFields(new HashSet<>(Arrays.asList("updateTime", "remark")));

            Path output = DEMO_DIR.resolve("merged-diff-" + sheetNames[i] + ".xlsx");
            DiffResult result = service.compare(fileA, fileB, config);
            service.compareAndWrite(fileA, fileB, output, config);

            System.out.printf("%n[Sheet %d: %s]%n", i, sheetNames[i]);
            System.out.printf("    Added: %d, Deleted: %d, Modified rows: %d, Modified fields: %d%n",
                    result.getStatistics().getAddedRowCount(),
                    result.getStatistics().getDeletedRowCount(),
                    result.getStatistics().getModifiedRowCount(),
                    result.getStatistics().getModifiedFieldCount());
            System.out.println("    Output: " + output.toAbsolutePath());
        }

        System.out.println("\n=== Multi-sheet demo complete ===");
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

    private static void createMultiSheetWorkbook(Path path, boolean isBaseline) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            addSheet(workbook, "订单", isBaseline ? new String[][]{
                    {"id", "orderNo", "amount", "status", "updateTime", "remark"},
                    {"1", "ORD-001", "1000", "PAID", "2024-01-01", "ok"},
                    {"2", "ORD-002", "2000", "PENDING", "2024-01-01", "ok"},
                    {"3", "ORD-003", "3000", "PAID", "2024-01-01", "ok"}
            } : new String[][]{
                    {"id", "orderNo", "amount", "status", "updateTime", "remark"},
                    {"1", "ORD-001", "1500", "PAID", "2024-06-01", "amount changed"},
                    {"2", "ORD-002", "2000", "PAID", "2024-01-01", "status changed"},
                    {"4", "ORD-004", "4000", "PAID", "2024-01-01", "new order"}
            });

            addSheet(workbook, "客户", isBaseline ? new String[][]{
                    {"id", "name", "city", "level", "updateTime", "remark"},
                    {"101", "张三", "北京", "VIP", "2024-01-01", ""},
                    {"102", "李四", "上海", "NORMAL", "2024-01-01", ""},
                    {"103", "王五", "广州", "VIP", "2024-01-01", ""}
            } : new String[][]{
                    {"id", "name", "city", "level", "updateTime", "remark"},
                    {"101", "张三", "北京", "VIP", "2024-06-01", ""},
                    {"102", "李四", "深圳", "VIP", "2024-01-01", "city+level changed"},
                    {"104", "赵六", "杭州", "NORMAL", "2024-01-01", "new customer"}
            });

            addSheet(workbook, "产品", isBaseline ? new String[][]{
                    {"id", "productName", "price", "stock", "updateTime", "remark"},
                    {"P1", "键盘", "199", "100", "2024-01-01", ""},
                    {"P2", "鼠标", "99", "200", "2024-01-01", ""},
                    {"P3", "显示器", "1299", "50", "2024-01-01", ""}
            } : new String[][]{
                    {"id", "productName", "price", "stock", "updateTime", "remark"},
                    {"P1", "键盘", "219", "100", "2024-06-01", "price up"},
                    {"P2", "鼠标", "99", "180", "2024-01-01", "stock down"},
                    {"P4", "耳机", "299", "80", "2024-01-01", "new product"}
            });

            try (java.io.OutputStream out = Files.newOutputStream(path)) {
                workbook.write(out);
            }
        }
    }

    private static void addSheet(Workbook workbook, String name, String[][] rows) {
        Sheet sheet = workbook.createSheet(name);
        for (int r = 0; r < rows.length; r++) {
            Row row = sheet.createRow(r);
            for (int c = 0; c < rows[r].length; c++) {
                Cell cell = row.createCell(c);
                cell.setCellValue(rows[r][c]);
            }
        }
    }

    private static void printWorkbookInfo(Path file, String label) throws IOException {
        try (Workbook wb = new XSSFWorkbook(Files.newInputStream(file))) {
            System.out.println("    " + label + ": " + file.toAbsolutePath());
            System.out.println("    Sheets (" + wb.getNumberOfSheets() + "):");
            for (int i = 0; i < wb.getNumberOfSheets(); i++) {
                Sheet sheet = wb.getSheetAt(i);
                System.out.printf("      [%d] %s - %d rows%n", i, sheet.getSheetName(), sheet.getLastRowNum() + 1);
            }
        }
    }
}
