package com.example.exceldiff.writer;

import com.example.exceldiff.model.CellDiff;
import com.example.exceldiff.model.DiffResult;
import com.example.exceldiff.model.RowDiff;
import com.example.exceldiff.model.VisualDiffSession;
import com.example.exceldiff.service.ConflictResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

/**
 * Builds the final workbook from user confirmed values.
 */
@Component
public class ExcelMergeWriter {

    private final ExcelWriter excelWriter;
    private final ConflictResolver conflictResolver;

    public ExcelMergeWriter(ExcelWriter excelWriter, ConflictResolver conflictResolver) {
        this.excelWriter = excelWriter;
        this.conflictResolver = conflictResolver;
    }

    public void writeMerged(VisualDiffSession session, int sheetIndex, DiffResult diffResult, Path output) throws IOException {
        excelWriter.write(session.getOldFile(), resolveUserChoices(session, sheetIndex, diffResult), output);
    }

    private DiffResult resolveUserChoices(VisualDiffSession session, int sheetIndex, DiffResult source) {
        DiffResult resolved = new DiffResult();
        resolved.setConfig(source.getConfig());
        resolved.getAddedRows().addAll(source.getAddedRows());
        resolved.getDeletedRows().addAll(source.getDeletedRows());
        resolved.getStatistics().setAddedRowCount(source.getStatistics().getAddedRowCount());
        resolved.getStatistics().setDeletedRowCount(source.getStatistics().getDeletedRowCount());
        resolved.getStatistics().setModifiedRowCount(source.getStatistics().getModifiedRowCount());
        resolved.getStatistics().setModifiedFieldCount(source.getStatistics().getModifiedFieldCount());

        for (Map.Entry<String, RowDiff> entry : source.getMatchedDiffs().entrySet()) {
            RowDiff rowDiff = entry.getValue();
            RowDiff resolvedRow = new RowDiff(rowDiff.getPrimaryKey(), rowDiff.getRowA(), rowDiff.getRowB());
            for (CellDiff diff : rowDiff.getCellDiffs()) {
                Object finalValue = conflictResolver.resolveFinalValue(session, sheetIndex, diff);
                CellDiff resolvedCell = new CellDiff(
                        diff.getPrimaryKey(),
                        diff.getRowIndexA(),
                        diff.getRowIndexB(),
                        diff.getColumnIndex(),
                        diff.getColumnName(),
                        diff.getOldValue(),
                        finalValue,
                        diff.getChangeType()
                );
                resolvedRow.addCellDiff(resolvedCell);
                resolved.getAllCellDiffs().add(resolvedCell);
            }
            if (resolvedRow.hasChanges()) {
                resolved.getMatchedDiffs().put(entry.getKey(), resolvedRow);
            }
        }
        for (CellDiff diff : source.getAllCellDiffs()) {
            if (diff.getChangeType() != CellDiff.ChangeType.MODIFIED) {
                resolved.getAllCellDiffs().add(diff);
            }
        }
        return resolved;
    }
}
