package com.example.exceldiff.util;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Workbook;

import java.util.EnumMap;
import java.util.Map;

public final class StyleUtils {

    public enum HighlightType {
        MODIFIED,
        ADDED,
        DELETED
    }

    private final Map<HighlightType, CellStyle> cache = new EnumMap<>(HighlightType.class);

    public CellStyle getHighlightStyle(Workbook workbook, HighlightType type) {
        return cache.computeIfAbsent(type, highlightType -> createHighlightStyle(workbook, highlightType));
    }

    public CellStyle createMergedStyle(Workbook workbook, CellStyle base, HighlightType highlightType) {
        CellStyle style = workbook.createCellStyle();
        if (base != null) {
            style.cloneStyleFrom(base);
        }
        applyHighlight(style, highlightType);
        return style;
    }

    private CellStyle createHighlightStyle(Workbook workbook, HighlightType type) {
        CellStyle style = workbook.createCellStyle();
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        applyHighlight(style, type);
        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        return style;
    }

    private void applyHighlight(CellStyle style, HighlightType type) {
        switch (type) {
            case MODIFIED:
                style.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
                break;
            case ADDED:
                style.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
                break;
            case DELETED:
                style.setFillForegroundColor(IndexedColors.ROSE.getIndex());
                break;
            default:
                break;
        }
    }

    public void applyHighlight(Cell cell, Workbook workbook, CellStyle originalStyle, HighlightType type) {
        CellStyle merged = createMergedStyle(workbook, originalStyle, type);
        cell.setCellStyle(merged);
    }
}
