package com.example.exceldiff.controller;

import com.example.exceldiff.model.CompareConfig;
import com.example.exceldiff.service.ExcelDiffService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;

@RestController
@RequestMapping("/api/excel-diff")
public class ExcelDiffController {

    private final ExcelDiffService excelDiffService;

    public ExcelDiffController(ExcelDiffService excelDiffService) {
        this.excelDiffService = excelDiffService;
    }

    @PostMapping(value = "/compare", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> compare(
            @RequestParam("fileA") MultipartFile fileA,
            @RequestParam("fileB") MultipartFile fileB,
            @RequestParam(value = "primaryKeyColumn", required = false) String primaryKeyColumn,
            @RequestParam(value = "headerRowIndex", defaultValue = "0") int headerRowIndex,
            @RequestParam(value = "dataStartRowIndex", defaultValue = "1") int dataStartRowIndex,
            @RequestParam(value = "sheetIndex", defaultValue = "0") int sheetIndex,
            @RequestParam(value = "ignoreFields", required = false) String ignoreFields) throws Exception {

        CompareConfig config = buildConfig(primaryKeyColumn, headerRowIndex, dataStartRowIndex, sheetIndex, ignoreFields);

        Path tempA = Files.createTempFile("excel-a-", ".xlsx");
        Path tempB = Files.createTempFile("excel-b-", ".xlsx");
        Path output = Files.createTempFile("excel-out-", ".xlsx");
        try {
            fileA.transferTo(tempA.toFile());
            fileB.transferTo(tempB.toFile());
            excelDiffService.compareAndWrite(tempA, tempB, output, config);
            byte[] bytes = Files.readAllBytes(output);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=merged-diff.xlsx")
                    .contentType(MediaType.parseMediaType(
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(bytes);
        } finally {
            Files.deleteIfExists(tempA);
            Files.deleteIfExists(tempB);
            Files.deleteIfExists(output);
        }
    }

    private CompareConfig buildConfig(String primaryKeyColumn,
                                      int headerRowIndex,
                                      int dataStartRowIndex,
                                      int sheetIndex,
                                      String ignoreFields) {
        CompareConfig config = new CompareConfig();
        config.setPrimaryKeyColumn(primaryKeyColumn);
        config.setHeaderRowIndex(headerRowIndex);
        config.setDataStartRowIndex(dataStartRowIndex);
        config.setSheetIndex(sheetIndex);
        if (ignoreFields != null && !ignoreFields.trim().isEmpty()) {
            config.setIgnoreFields(new HashSet<>(Arrays.asList(ignoreFields.split(","))));
        }
        return config;
    }
}
