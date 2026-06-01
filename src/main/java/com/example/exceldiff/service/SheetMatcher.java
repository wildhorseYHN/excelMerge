package com.example.exceldiff.service;

import com.example.exceldiff.model.SheetMatch;
import com.example.exceldiff.model.SheetStructure;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Component
public class SheetMatcher {

    public List<SheetMatch> match(List<SheetStructure> leftSheets, List<SheetStructure> rightSheets) {
        List<SheetMatch> matches = new ArrayList<>();
        Set<Integer> usedRight = new HashSet<>();
        for (SheetStructure left : leftSheets) {
            SheetStructure bestRight = null;
            double bestScore = -1;
            for (SheetStructure right : rightSheets) {
                if (usedRight.contains(right.getSheetIndex())) {
                    continue;
                }
                double score = score(left, right);
                if (score > bestScore) {
                    bestScore = score;
                    bestRight = right;
                }
            }
            if (bestRight != null) {
                usedRight.add(bestRight.getSheetIndex());
                SheetMatch match = new SheetMatch();
                match.setLeft(left);
                match.setRight(bestRight);
                match.setScore(bestScore);
                matches.add(match);
            }
        }
        return matches;
    }

    private double score(SheetStructure left, SheetStructure right) {
        return nameSimilarity(left.getSheetName(), right.getSheetName()) * 0.35
                + headerSimilarity(left, right) * 0.65;
    }

    private double nameSimilarity(String left, String right) {
        String a = normalize(left);
        String b = normalize(right);
        if (a.equals(b)) {
            return 1.0;
        }
        if (a.contains(b) || b.contains(a)) {
            return 0.75;
        }
        return 0.0;
    }

    private double headerSimilarity(SheetStructure left, SheetStructure right) {
        Set<String> leftHeaders = normalizeHeaders(left);
        Set<String> rightHeaders = normalizeHeaders(right);
        if (leftHeaders.isEmpty() && rightHeaders.isEmpty()) {
            return 1.0;
        }
        Set<String> intersection = new HashSet<>(leftHeaders);
        intersection.retainAll(rightHeaders);
        Set<String> union = new HashSet<>(leftHeaders);
        union.addAll(rightHeaders);
        return union.isEmpty() ? 0 : intersection.size() * 1.0 / union.size();
    }

    private Set<String> normalizeHeaders(SheetStructure structure) {
        Set<String> result = new HashSet<>();
        for (String header : structure.getHeaders()) {
            String normalized = normalize(header);
            if (!normalized.isEmpty()) {
                result.add(normalized);
            }
        }
        return result;
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT).replace(" ", "");
    }
}
