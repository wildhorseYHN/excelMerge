package com.example.exceldiff.controller;

import com.example.exceldiff.model.BatchMergeRequest;
import com.example.exceldiff.model.MergeDecision;
import com.example.exceldiff.model.VisualDiffPage;
import com.example.exceldiff.model.VisualDiffSession;
import com.example.exceldiff.model.WorkbookSummary;
import com.example.exceldiff.service.VisualExcelDiffService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/workspace")
public class ExcelWorkspaceController {

    private final VisualExcelDiffService visualExcelDiffService;

    public ExcelWorkspaceController(VisualExcelDiffService visualExcelDiffService) {
        this.visualExcelDiffService = visualExcelDiffService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> upload(@RequestParam("oldFile") MultipartFile oldFile,
                                      @RequestParam("newFile") MultipartFile newFile,
                                      @RequestParam(value = "primaryKeyColumn", required = false) String primaryKeyColumn,
                                      @RequestParam(value = "headerRowIndex", defaultValue = "0") int headerRowIndex,
                                      @RequestParam(value = "dataStartRowIndex", defaultValue = "1") int dataStartRowIndex,
                                      @RequestParam(value = "ignoreFields", required = false) String ignoreFields)
            throws Exception {
        VisualDiffSession session = visualExcelDiffService.createSession(
                oldFile, newFile, primaryKeyColumn, headerRowIndex, dataStartRowIndex, ignoreFields);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("sessionId", session.getSessionId());
        response.put("oldFileName", session.getOldFileName());
        response.put("newFileName", session.getNewFileName());
        if (session.getOldSourcePath() != null) {
            response.put("oldPath", session.getOldSourcePath());
        }
        if (session.getNewSourcePath() != null) {
            response.put("newPath", session.getNewSourcePath());
        }
        response.put("sheets", session.getSheets());
        response.put("workbookSummary", visualExcelDiffService.getWorkbookSummary(session.getSessionId()));
        return response;
    }

    @PostMapping(value = "/upload-by-path", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public Map<String, Object> uploadByPath(@RequestParam("oldPath") String oldPath,
                                            @RequestParam("newPath") String newPath,
                                            @RequestParam(value = "primaryKeyColumn", required = false) String primaryKeyColumn,
                                            @RequestParam(value = "headerRowIndex", defaultValue = "0") int headerRowIndex,
                                            @RequestParam(value = "dataStartRowIndex", defaultValue = "1") int dataStartRowIndex,
                                            @RequestParam(value = "ignoreFields", required = false) String ignoreFields)
            throws Exception {
        VisualDiffSession session = visualExcelDiffService.createSessionFromPaths(
                oldPath, newPath, primaryKeyColumn, headerRowIndex, dataStartRowIndex, ignoreFields);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("sessionId", session.getSessionId());
        response.put("oldFileName", session.getOldFileName());
        response.put("newFileName", session.getNewFileName());
        if (session.getOldSourcePath() != null) {
            response.put("oldPath", session.getOldSourcePath());
        }
        if (session.getNewSourcePath() != null) {
            response.put("newPath", session.getNewSourcePath());
        }
        response.put("sheets", session.getSheets());
        response.put("workbookSummary", visualExcelDiffService.getWorkbookSummary(session.getSessionId()));
        return response;
    }

    @GetMapping("/{sessionId}/summary")
    public WorkbookSummary summary(@PathVariable String sessionId) throws Exception {
        return visualExcelDiffService.getWorkbookSummary(sessionId);
    }

    @GetMapping("/{sessionId}/diff")
    public VisualDiffPage diff(@PathVariable String sessionId,
                               @RequestParam(value = "sheetIndex", defaultValue = "0") int sheetIndex,
                               @RequestParam(value = "page", defaultValue = "1") int page,
                               @RequestParam(value = "pageSize", defaultValue = "100") int pageSize,
                               @RequestParam(value = "status", defaultValue = "all") String status,
                               @RequestParam(value = "keyword", required = false) String keyword) throws Exception {
        return visualExcelDiffService.getDiffPage(sessionId, sheetIndex, page, pageSize, status, keyword);
    }

    @PostMapping("/{sessionId}/decision")
    public Map<String, Object> decision(@PathVariable String sessionId,
                                        @RequestBody MergeDecision decision) {
        visualExcelDiffService.applyDecision(sessionId, decision);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("ok", true);
        return response;
    }

    @PostMapping("/{sessionId}/decisions/batch")
    public Map<String, Object> batchDecisions(@PathVariable String sessionId,
                                              @RequestBody BatchMergeRequest request) throws Exception {
        int applied = visualExcelDiffService.applyBatchDecisions(sessionId, request);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("ok", true);
        response.put("applied", applied);
        response.put("workbookSummary", visualExcelDiffService.getWorkbookSummary(sessionId));
        return response;
    }

    @GetMapping("/{sessionId}/export")
    public ResponseEntity<InputStreamResource> export(@PathVariable String sessionId,
                                                      @RequestParam(value = "sheetIndex", defaultValue = "0") int sheetIndex)
            throws Exception {
        Path output = visualExcelDiffService.exportMerged(sessionId, sheetIndex);
        InputStreamResource resource = new InputStreamResource(Files.newInputStream(output));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=merged.xlsx")
                .contentLength(Files.size(output))
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(resource);
    }
}
