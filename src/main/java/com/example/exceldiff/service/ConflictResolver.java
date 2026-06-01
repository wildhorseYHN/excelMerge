package com.example.exceldiff.service;

import com.example.exceldiff.model.CellDiff;
import com.example.exceldiff.model.MergeDecision;
import com.example.exceldiff.model.VisualDiffSession;
import org.springframework.stereotype.Component;

/**
 * Stores and resolves user choices for changed cells.
 */
@Component
public class ConflictResolver {

    public void applyDecision(VisualDiffSession session, MergeDecision decision) {
        session.getDecisions().put(key(decision.getSheetIndex(), decision.getPrimaryKey(), decision.getField()),
                decision.getFinalValue());
    }

    public Object resolveFinalValue(VisualDiffSession session, int sheetIndex, CellDiff diff) {
        String key = key(sheetIndex, diff.getPrimaryKey(), diff.getColumnName());
        if (session.getDecisions().containsKey(key)) {
            return session.getDecisions().get(key);
        }
        if (diff.getChangeType() == CellDiff.ChangeType.DELETED) {
            return diff.getOldValue();
        }
        return diff.getNewValue();
    }

    public String key(int sheetIndex, String primaryKey, String field) {
        return sheetIndex + "|" + nullToEmpty(primaryKey) + "|" + nullToEmpty(field);
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
