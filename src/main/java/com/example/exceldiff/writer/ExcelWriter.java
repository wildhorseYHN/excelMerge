package com.example.exceldiff.writer;

import com.example.exceldiff.model.DiffResult;
import com.example.exceldiff.merger.ExcelMerger;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Writes merged values onto the baseline workbook copy, preserving original sheet names.
 */
@Component
public class ExcelWriter {

    private final ExcelMerger excelMerger;

    public ExcelWriter(ExcelMerger excelMerger) {
        this.excelMerger = excelMerger;
    }

    public void write(Path baselineFile, DiffResult diffResult, Path outputFile) throws IOException {
        try (InputStream inputStream = Files.newInputStream(baselineFile);
             Workbook workbook = new XSSFWorkbook(inputStream)) {
            excelMerger.merge(workbook, diffResult);
            try (OutputStream outputStream = Files.newOutputStream(outputFile)) {
                workbook.write(outputStream);
            }
        }
    }

    public void write(InputStream baselineStream, DiffResult diffResult, OutputStream outputStream)
            throws IOException {
        try (Workbook workbook = new XSSFWorkbook(baselineStream)) {
            excelMerger.merge(workbook, diffResult);
            workbook.write(outputStream);
        }
    }
}
