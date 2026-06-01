package com.example.exceldiff.service;

import com.example.exceldiff.model.CellData;
import com.example.exceldiff.model.CellDiff;
import com.example.exceldiff.model.CompareConfig;
import com.example.exceldiff.model.DiffResult;
import com.example.exceldiff.model.BatchMergeItem;
import com.example.exceldiff.model.BatchMergeRequest;
import com.example.exceldiff.model.MergeDecision;
import com.example.exceldiff.model.RowData;
import com.example.exceldiff.model.SheetSummary;
import com.example.exceldiff.model.WorkbookSummary;
import com.example.exceldiff.model.RowDiff;
import com.example.exceldiff.model.SheetMatch;
import com.example.exceldiff.model.VisualDiffCell;
import com.example.exceldiff.model.VisualDiffPage;
import com.example.exceldiff.model.VisualDiffRow;
import com.example.exceldiff.model.VisualDiffSession;
import com.example.exceldiff.model.VisualSheetInfo;
import com.example.exceldiff.writer.ExcelMergeWriter;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class VisualExcelDiffService {

    private final ExcelDiffService excelDiffService;
    private final ConflictResolver conflictResolver;
    private final ExcelMergeWriter excelMergeWriter;
    private final ExcelStructureAnalyzer excelStructureAnalyzer;
    private final SheetMatcher sheetMatcher;
    private final Map<String, VisualDiffSession> sessions = new ConcurrentHashMap<>();

    public VisualExcelDiffService(ExcelDiffService excelDiffService,
                                  ConflictResolver conflictResolver,
                                  ExcelMergeWriter excelMergeWriter,
                                  ExcelStructureAnalyzer excelStructureAnalyzer,
                                  SheetMatcher sheetMatcher) {
        this.excelDiffService = excelDiffService;
        this.conflictResolver = conflictResolver;
        this.excelMergeWriter = excelMergeWriter;
        this.excelStructureAnalyzer = excelStructureAnalyzer;
        this.sheetMatcher = sheetMatcher;
    }

    public VisualDiffSession createSession(MultipartFile oldFile,
                                           MultipartFile newFile,
                                           String primaryKeyColumn,
                                           int headerRowIndex,
                                           int dataStartRowIndex,
                                           String ignoreFields) throws IOException {
        Path oldTemp = Files.createTempFile("excel-visual-old-", ".xlsx");
        Path newTemp = Files.createTempFile("excel-visual-new-", ".xlsx");
        oldFile.transferTo(oldTemp.toFile());
        newFile.transferTo(newTemp.toFile());
        return finishSession(oldTemp, newTemp,
                oldFile.getOriginalFilename(),
                newFile.getOriginalFilename(),
                primaryKeyColumn,
                headerRowIndex,
                dataStartRowIndex,
                ignoreFields);
    }

    public VisualDiffSession createSessionFromPaths(String oldPath,
                                                    String newPath,
                                                    String primaryKeyColumn,
                                                    int headerRowIndex,
                                                    int dataStartRowIndex,
                                                    String ignoreFields) throws IOException {
        Path oldSource = resolveExcelPath(oldPath);
        Path newSource = resolveExcelPath(newPath);
        Path oldTemp = Files.createTempFile("excel-visual-old-", ".xlsx");
        Path newTemp = Files.createTempFile("excel-visual-new-", ".xlsx");
        Files.copy(oldSource, oldTemp, StandardCopyOption.REPLACE_EXISTING);
        Files.copy(newSource, newTemp, StandardCopyOption.REPLACE_EXISTING);
        VisualDiffSession session = finishSession(oldTemp, newTemp,
                oldSource.getFileName().toString(),
                newSource.getFileName().toString(),
                primaryKeyColumn,
                headerRowIndex,
                dataStartRowIndex,
                ignoreFields);
        session.setOldSourcePath(oldSource.toString());
        session.setNewSourcePath(newSource.toString());
        return session;
    }

    private VisualDiffSession finishSession(Path oldTemp,
                                            Path newTemp,
                                            String oldFileName,
                                            String newFileName,
                                            String primaryKeyColumn,
                                            int headerRowIndex,
                                            int dataStartRowIndex,
                                            String ignoreFields) throws IOException {
        VisualDiffSession session = new VisualDiffSession();
        session.setSessionId(UUID.randomUUID().toString());
        session.setOldFileName(oldFileName);
        session.setNewFileName(newFileName);
        session.setPrimaryKeyColumn(primaryKeyColumn);
        session.setHeaderRowIndex(headerRowIndex);
        session.setDataStartRowIndex(dataStartRowIndex);
        session.setIgnoreFields(parseIgnoreFields(ignoreFields));
        session.setOldFile(oldTemp);
        session.setNewFile(newTemp);
        session.setSheets(readSheets(oldTemp, newTemp));

        sessions.put(session.getSessionId(), session);
        return session;
    }

    private Path resolveExcelPath(String pathStr) {
        if (pathStr == null || pathStr.trim().isEmpty()) {
            throw new IllegalArgumentException("文件路径不能为空");
        }
        String trimmed = pathStr.trim();
        Path direct = Paths.get(trimmed);
        if (Files.isRegularFile(direct)) {
            return direct.toAbsolutePath().normalize();
        }
        Path relative = Paths.get("").toAbsolutePath().resolve(trimmed);
        if (Files.isRegularFile(relative)) {
            return relative.normalize();
        }
        String home = System.getProperty("user.home");
        for (String folder : new String[]{"Downloads", "Desktop", "Documents", "下载", "桌面", "文档"}) {
            Path candidate = Paths.get(home, folder, trimmed);
            if (Files.isRegularFile(candidate)) {
                return candidate.normalize();
            }
        }
        throw new IllegalArgumentException("找不到文件: " + trimmed);
    }

    public VisualDiffPage getDiffPage(String sessionId,
                                      int sheetIndex,
                                      int page,
                                      int pageSize,
                                      String status,
                                      String keyword) throws IOException {
        VisualDiffSession session = getSession(sessionId);
        DiffResult diffResult = getDiffResult(session, sheetIndex);
        List<VisualDiffRow> allRows = toVisualRows(session, sheetIndex, diffResult);
        List<VisualDiffRow> filtered = filterRows(allRows, status, keyword);

        int safePage = Math.max(page, 1);
        int maxPageSize = isFullRowMode(status) ? 5000 : 500;
        int safePageSize = Math.max(1, Math.min(pageSize, maxPageSize));
        int from = Math.min((safePage - 1) * safePageSize, filtered.size());
        int to = Math.min(from + safePageSize, filtered.size());

        ConflictSummary conflictSummary = summarizeConflicts(session, sheetIndex, allRows);
        int unchangedRows = 0;
        for (VisualDiffRow row : allRows) {
            if ("unchanged".equals(row.getStatus())) {
                unchangedRows++;
            }
        }

        VisualDiffPage result = new VisualDiffPage();
        result.setSessionId(sessionId);
        result.setSheetIndex(sheetIndex);
        result.setPage(safePage);
        result.setPageSize(safePageSize);
        result.setTotal(filtered.size());
        result.setSheetRowCount(allRows.size());
        result.setUnchangedRowCount(unchangedRows);
        result.setStatistics(diffResult.getStatistics());
        result.setConflictCellCount(conflictSummary.conflictCellCount);
        result.setResolvedConflictCount(conflictSummary.resolvedConflictCount);
        result.setUnresolvedConflictCount(conflictSummary.unresolvedConflictCount);
        result.setRows(filtered.subList(from, to));
        return result;
    }

    public void applyDecision(String sessionId, MergeDecision decision) {
        conflictResolver.applyDecision(getSession(sessionId), decision);
    }

    public WorkbookSummary getWorkbookSummary(String sessionId) throws IOException {
        VisualDiffSession session = getSession(sessionId);
        WorkbookSummary summary = new WorkbookSummary();
        summary.setSheetCount(session.getSheets().size());

        int totalAdded = 0;
        int totalDeleted = 0;
        int totalModified = 0;
        int totalConflict = 0;
        int totalResolved = 0;

        for (VisualSheetInfo sheetInfo : session.getSheets()) {
            int sheetIndex = sheetInfo.getIndex();
            DiffResult diffResult = getDiffResult(session, sheetIndex);
            List<VisualDiffRow> allRows = toVisualRows(session, sheetIndex, diffResult);
            ConflictSummary conflictSummary = summarizeConflicts(session, sheetIndex, allRows);

            SheetSummary sheetSummary = new SheetSummary();
            sheetSummary.setSheetIndex(sheetIndex);
            sheetSummary.setName(sheetInfo.getName());
            sheetSummary.setNewName(sheetInfo.getNewName());
            sheetSummary.setRowCount(allRows.size());
            sheetSummary.setAddedRowCount(diffResult.getStatistics().getAddedRowCount());
            sheetSummary.setDeletedRowCount(diffResult.getStatistics().getDeletedRowCount());
            sheetSummary.setModifiedRowCount(diffResult.getStatistics().getModifiedRowCount());
            sheetSummary.setConflictCellCount(conflictSummary.conflictCellCount);
            sheetSummary.setResolvedConflictCount(conflictSummary.resolvedConflictCount);
            sheetSummary.setUnresolvedConflictCount(conflictSummary.unresolvedConflictCount);
            summary.getSheets().add(sheetSummary);

            totalAdded += sheetSummary.getAddedRowCount();
            totalDeleted += sheetSummary.getDeletedRowCount();
            totalModified += sheetSummary.getModifiedRowCount();
            totalConflict += conflictSummary.conflictCellCount;
            totalResolved += conflictSummary.resolvedConflictCount;
        }

        summary.setAddedRowCount(totalAdded);
        summary.setDeletedRowCount(totalDeleted);
        summary.setModifiedRowCount(totalModified);
        summary.setConflictCellCount(totalConflict);
        summary.setResolvedConflictCount(totalResolved);
        summary.setUnresolvedConflictCount(totalConflict - totalResolved);
        return summary;
    }

    public int applyBatchDecisions(String sessionId, BatchMergeRequest request) throws IOException {
        VisualDiffSession session = getSession(sessionId);
        if (request == null || request.getSide() == null) {
            throw new IllegalArgumentException("Batch merge side is required: left or right");
        }
        boolean useLeft = isLeftSide(request.getSide());
        int sheetIndex = request.getSheetIndex();
        List<BatchMergeItem> targets = resolveBatchTargets(session, request);

        int applied = 0;
        for (BatchMergeItem item : targets) {
            String decisionKey = conflictResolver.key(sheetIndex, item.getPrimaryKey(), item.getField());
            if (session.getDecisions().containsKey(decisionKey)) {
                continue;
            }
            VisualDiffCell cell = findConflictCell(session, sheetIndex, item.getPrimaryKey(), item.getField());
            if (cell == null) {
                continue;
            }
            Object finalValue = useLeft ? cell.getOldValue() : cell.getNewValue();
            MergeDecision decision = new MergeDecision();
            decision.setSheetIndex(sheetIndex);
            decision.setPrimaryKey(item.getPrimaryKey());
            decision.setField(item.getField());
            decision.setFinalValue(finalValue);
            conflictResolver.applyDecision(session, decision);
            cell.setFinalValue(finalValue);
            applied++;
        }
        return applied;
    }

    private List<BatchMergeItem> resolveBatchTargets(VisualDiffSession session, BatchMergeRequest request)
            throws IOException {
        String scope = request.getScope() == null ? "selected" : request.getScope().trim().toLowerCase();
        if ("sheet".equals(scope)) {
            return listConflictItems(session, request.getSheetIndex());
        }
        if ("page".equals(scope) || "selected".equals(scope)) {
            if (request.getItems() != null && !request.getItems().isEmpty()) {
                return request.getItems();
            }
        }
        throw new IllegalArgumentException("Batch items are required for scope: " + scope);
    }

    private List<BatchMergeItem> listConflictItems(VisualDiffSession session, int sheetIndex) throws IOException {
        List<BatchMergeItem> items = new ArrayList<>();
        List<VisualDiffRow> allRows = toVisualRows(session, sheetIndex, getDiffResult(session, sheetIndex));
        for (VisualDiffRow row : allRows) {
            for (VisualDiffCell cell : row.getColumns()) {
                if (!"conflict".equals(cell.getStatus())) {
                    continue;
                }
                BatchMergeItem item = new BatchMergeItem();
                item.setPrimaryKey(row.getRowId());
                item.setField(cell.getField());
                items.add(item);
            }
        }
        return items;
    }

    private VisualDiffCell findConflictCell(VisualDiffSession session,
                                            int sheetIndex,
                                            String primaryKey,
                                            String field) throws IOException {
        List<VisualDiffRow> allRows = toVisualRows(session, sheetIndex, getDiffResult(session, sheetIndex));
        for (VisualDiffRow row : allRows) {
            if (primaryKey != null && row.getRowId() != null && !primaryKey.equals(row.getRowId())) {
                continue;
            }
            for (VisualDiffCell cell : row.getColumns()) {
                if ("conflict".equals(cell.getStatus()) && field != null && field.equals(cell.getField())) {
                    return cell;
                }
            }
        }
        return null;
    }

    private boolean isLeftSide(String side) {
        String normalized = side.trim().toLowerCase();
        return "left".equals(normalized) || "old".equals(normalized) || "左".equals(normalized);
    }

    public Path exportMerged(String sessionId, int sheetIndex) throws IOException {
        VisualDiffSession session = getSession(sessionId);
        DiffResult diffResult = getDiffResult(session, sheetIndex);
        Path output = Files.createTempFile("excel-merged-", ".xlsx");
        excelMergeWriter.writeMerged(session, sheetIndex, diffResult, output);
        return output;
    }

    private DiffResult getDiffResult(VisualDiffSession session, int sheetIndex) throws IOException {
        VisualSheetInfo sheet = resolveSheet(session, sheetIndex);
        int sheetKey = sheet.getIndex();
        DiffResult cached = session.getDiffCache().get(sheetKey);
        if (cached != null) {
            return cached;
        }
        CompareConfig config = new CompareConfig();
        config.setPrimaryKeyColumn(resolvePrimaryKeyColumn(session, sheet));
        config.setHeaderRowIndex(sheet.getHeaderRowIndex());
        config.setRightHeaderRowIndex(sheet.getNewHeaderRowIndex());
        config.setDataStartRowIndex(sheet.getDataStartRowIndex());
        config.setRightDataStartRowIndex(sheet.getNewDataStartRowIndex());
        config.setSheetIndex(sheet.getIndex());
        config.setRightSheetIndex(sheet.getNewIndex());
        config.setIgnoreFields(new java.util.HashSet<>(session.getIgnoreFields()));
        DiffResult diffResult = excelDiffService.compare(session.getOldFile(), session.getNewFile(), config);
        session.getDiffCache().put(sheetKey, diffResult);
        return diffResult;
    }

    private VisualSheetInfo resolveSheet(VisualDiffSession session, int sheetIndex) {
        for (VisualSheetInfo sheet : session.getSheets()) {
            if (sheet.getIndex() == sheetIndex) {
                return sheet;
            }
        }
        if (sheetIndex >= 0 && sheetIndex < session.getSheets().size()) {
            return session.getSheets().get(sheetIndex);
        }
        throw new IllegalArgumentException("Sheet not found: " + sheetIndex);
    }

    private void validateSheetIndex(VisualDiffSession session, int sheetIndex) {
        resolveSheet(session, sheetIndex);
    }

    private VisualDiffSession getSession(String sessionId) {
        VisualDiffSession session = sessions.get(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("Diff session not found: " + sessionId);
        }
        return session;
    }

    private List<VisualDiffRow> toVisualRows(VisualDiffSession session, int sheetIndex, DiffResult diffResult) {
        List<VisualDiffRow> rows = new ArrayList<>();
        for (RowDiff rowDiff : diffResult.getMatchedDiffs().values()) {
            VisualDiffRow row = new VisualDiffRow();
            row.setRowId(rowDiff.getPrimaryKey());
            row.setStatus(rowDiff.hasChanges() ? "conflict" : "unchanged");
            row.setOldRowIndex(rowDiff.getRowA().getRowIndex());
            row.setNewRowIndex(rowDiff.getRowB().getRowIndex());
            Map<Integer, CellDiff> diffByColumn = new LinkedHashMap<>();
            for (CellDiff diff : rowDiff.getCellDiffs()) {
                diffByColumn.put(diff.getColumnIndex(), diff);
            }
            Set<Integer> columns = new HashSet<>();
            columns.addAll(rowDiff.getRowA().getCells().keySet());
            columns.addAll(rowDiff.getRowB().getCells().keySet());
            List<Integer> sortedColumns = new ArrayList<>(columns);
            sortedColumns.sort(Integer::compareTo);
            for (Integer columnIndex : sortedColumns) {
                CellDiff diff = diffByColumn.get(columnIndex);
                if (diff != null) {
                    row.getColumns().add(toVisualCell(session, sheetIndex, diff, "conflict"));
                } else {
                    row.getColumns().add(toUnchangedVisualCell(rowDiff, columnIndex));
                }
            }
            rows.add(row);
        }
        for (RowData added : diffResult.getAddedRows()) {
            rows.add(toRowDataVisualRow(added, "added", false));
        }
        for (RowData deleted : diffResult.getDeletedRows()) {
            rows.add(toRowDataVisualRow(deleted, "deleted", true));
        }
        rows.sort(Comparator.comparingInt(row -> {
            int oldIndex = row.getOldRowIndex();
            return oldIndex >= 0 ? oldIndex : row.getNewRowIndex();
        }));
        return rows;
    }

    private VisualDiffCell toVisualCell(VisualDiffSession session, int sheetIndex, CellDiff diff, String status) {
        VisualDiffCell cell = new VisualDiffCell();
        cell.setField(diff.getColumnName());
        cell.setColumnIndex(diff.getColumnIndex());
        cell.setOldValue(diff.getOldValue());
        cell.setNewValue(diff.getNewValue());
        cell.setFinalValue(conflictResolver.resolveFinalValue(session, sheetIndex, diff));
        cell.setStatus(status);
        return cell;
    }

    private VisualDiffCell toUnchangedVisualCell(RowDiff rowDiff, int columnIndex) {
        CellData left = rowDiff.getRowA().getCell(columnIndex);
        CellData right = rowDiff.getRowB().getCell(columnIndex);
        Object oldValue = left == null ? null : left.getValue();
        Object newValue = right == null ? null : right.getValue();
        VisualDiffCell cell = new VisualDiffCell();
        cell.setField(resolveColumnName(left, right, columnIndex));
        cell.setColumnIndex(columnIndex);
        cell.setOldValue(oldValue);
        cell.setNewValue(newValue);
        cell.setFinalValue(newValue);
        cell.setStatus("unchanged");
        return cell;
    }

    private String resolveColumnName(CellData left, CellData right, int columnIndex) {
        if (left != null && left.getColumnName() != null) {
            return left.getColumnName();
        }
        if (right != null && right.getColumnName() != null) {
            return right.getColumnName();
        }
        return "COL_" + columnIndex;
    }

    private VisualDiffRow toRowDataVisualRow(RowData rowData, String status, boolean oldSide) {
        VisualDiffRow row = new VisualDiffRow();
        row.setRowId(rowData.getPrimaryKey());
        row.setStatus(status);
        row.setOldRowIndex(oldSide ? rowData.getRowIndex() : -1);
        row.setNewRowIndex(oldSide ? -1 : rowData.getRowIndex());
        for (CellData data : rowData.getCells().values()) {
            VisualDiffCell cell = new VisualDiffCell();
            cell.setField(data.getColumnName());
            cell.setColumnIndex(data.getColumnIndex());
            cell.setStatus(status);
            if (oldSide) {
                cell.setOldValue(data.getValue());
                cell.setFinalValue(data.getValue());
            } else {
                cell.setNewValue(data.getValue());
                cell.setFinalValue(data.getValue());
            }
            row.getColumns().add(cell);
        }
        return row;
    }

    private List<VisualDiffRow> filterRows(List<VisualDiffRow> rows, String status, String keyword) {
        List<VisualDiffRow> filtered = new ArrayList<>();
        String normalizedStatus = status == null ? "" : status.trim();
        String normalizedKeyword = keyword == null ? "" : keyword.trim().toLowerCase();
        for (VisualDiffRow row : rows) {
            if (!normalizedKeyword.isEmpty() && !matchesKeyword(row, normalizedKeyword)) {
                continue;
            }
            if (isFullRowMode(normalizedStatus)) {
                filtered.add(row);
                continue;
            }
            if (!normalizedStatus.isEmpty() && !"all".equalsIgnoreCase(normalizedStatus)) {
                if (!normalizedStatus.equalsIgnoreCase(row.getStatus())) {
                    continue;
                }
            } else if ("unchanged".equalsIgnoreCase(row.getStatus())) {
                continue;
            }
            filtered.add(row);
        }
        return filtered;
    }

    private boolean isFullRowMode(String status) {
        if (status == null || status.isEmpty()) {
            return false;
        }
        String normalized = status.trim();
        return "full".equalsIgnoreCase(normalized)
                || "allrows".equalsIgnoreCase(normalized)
                || "rows".equalsIgnoreCase(normalized)
                || "全部行".equals(normalized);
    }

    private boolean matchesKeyword(VisualDiffRow row, String keyword) {
        if (row.getRowId() != null && row.getRowId().toLowerCase().contains(keyword)) {
            return true;
        }
        for (VisualDiffCell cell : row.getColumns()) {
            if (cell.getField() != null && cell.getField().toLowerCase().contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private List<VisualSheetInfo> readSheets(Path oldFile, Path newFile) throws IOException {
        List<VisualSheetInfo> sheets = new ArrayList<>();
        List<SheetMatch> matches = sheetMatcher.match(excelStructureAnalyzer.analyze(oldFile), excelStructureAnalyzer.analyze(newFile));
        for (SheetMatch match : matches) {
            VisualSheetInfo info = new VisualSheetInfo(
                    match.getLeft().getSheetIndex(),
                    match.getLeft().getSheetName(),
                    match.getLeft().getRowCount(),
                    match.getRight().getRowCount()
            );
            info.setNewIndex(match.getRight().getSheetIndex());
            info.setNewName(match.getRight().getSheetName());
            info.setHeaderRowIndex(match.getLeft().getHeaderRowIndex());
            info.setNewHeaderRowIndex(match.getRight().getHeaderRowIndex());
            info.setDataStartRowIndex(match.getLeft().getDataStartRowIndex());
            info.setNewDataStartRowIndex(match.getRight().getDataStartRowIndex());
            info.setDetectedKeyColumn(resolveDetectedKey(match));
            info.setMatchScore(match.getScore());
            sheets.add(info);
        }
        return sheets;
    }

    private String resolvePrimaryKeyColumn(VisualDiffSession session, VisualSheetInfo sheet) {
        if (session.getPrimaryKeyColumn() != null && !session.getPrimaryKeyColumn().trim().isEmpty()) {
            return session.getPrimaryKeyColumn();
        }
        return sheet.getDetectedKeyColumn();
    }

    private String resolveDetectedKey(SheetMatch match) {
        String leftKey = match.getLeft().getDetectedKeyColumn();
        String rightKey = match.getRight().getDetectedKeyColumn();
        if (leftKey != null && rightKey != null && leftKey.equalsIgnoreCase(rightKey)) {
            return leftKey;
        }
        return null;
    }

    private List<String> parseIgnoreFields(String ignoreFields) {
        if (ignoreFields == null || ignoreFields.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.asList(ignoreFields.split(",")));
    }

    private ConflictSummary summarizeConflicts(VisualDiffSession session, int sheetIndex, List<VisualDiffRow> rows) {
        int conflictCells = 0;
        int resolved = 0;
        for (VisualDiffRow row : rows) {
            for (VisualDiffCell cell : row.getColumns()) {
                if (!"conflict".equals(cell.getStatus())) {
                    continue;
                }
                conflictCells++;
                String decisionKey = conflictResolver.key(sheetIndex, row.getRowId(), cell.getField());
                if (session.getDecisions().containsKey(decisionKey)) {
                    resolved++;
                }
            }
        }
        return new ConflictSummary(conflictCells, resolved, conflictCells - resolved);
    }

    private static final class ConflictSummary {
        private final int conflictCellCount;
        private final int resolvedConflictCount;
        private final int unresolvedConflictCount;

        private ConflictSummary(int conflictCellCount, int resolvedConflictCount, int unresolvedConflictCount) {
            this.conflictCellCount = conflictCellCount;
            this.resolvedConflictCount = resolvedConflictCount;
            this.unresolvedConflictCount = unresolvedConflictCount;
        }
    }
}
