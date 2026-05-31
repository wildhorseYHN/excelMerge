package com.example.exceldiff.util;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellReference;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public final class CellValueUtils {

    private static final DecimalFormat NUMBER_FORMAT = new DecimalFormat("#.##########");

    private CellValueUtils() {
    }

    public static Object readCellValue(Cell cell, FormulaEvaluator evaluator) {
        if (cell == null) {
            return null;
        }
        CellType type = cell.getCellType();
        if (type == CellType.FORMULA) {
            if (evaluator != null) {
                try {
                    CellType cached = cell.getCachedFormulaResultType();
                    return readTypedValue(cell, cached, evaluator);
                } catch (Exception ignored) {
                    return cell.getCellFormula();
                }
            }
            return cell.getCellFormula();
        }
        return readTypedValue(cell, type, evaluator);
    }

    private static Object readTypedValue(Cell cell, CellType type, FormulaEvaluator evaluator) {
        switch (type) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue();
                }
                return cell.getNumericCellValue();
            case BOOLEAN:
                return cell.getBooleanCellValue();
            case BLANK:
                return null;
            case ERROR:
                return CellReference.convertNumToColString(cell.getColumnIndex()) + (cell.getRowIndex() + 1) + "#ERR";
            default:
                return cell.toString();
        }
    }

    public static String formatValue(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof Date) {
            return String.valueOf(((Date) value).getTime());
        }
        if (value instanceof Double || value instanceof Float) {
            return NUMBER_FORMAT.format(((Number) value).doubleValue());
        }
        return String.valueOf(value);
    }

    public static void writeCellValue(Cell cell, Object value) {
        if (value == null) {
            cell.setBlank();
            return;
        }
        if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
            return;
        }
        if (value instanceof Date) {
            cell.setCellValue((Date) value);
            return;
        }
        if (value instanceof Boolean) {
            cell.setCellValue((Boolean) value);
            return;
        }
        cell.setCellValue(String.valueOf(value));
    }

    public static List<String> readHeaderRow(Sheet sheet, int headerRowIndex) {
        List<String> headers = new ArrayList<>();
        Row row = sheet.getRow(headerRowIndex);
        if (row == null) {
            return headers;
        }
        int lastCell = row.getLastCellNum();
        if (lastCell < 0) {
            return headers;
        }
        for (int i = 0; i < lastCell; i++) {
            Cell cell = row.getCell(i);
            headers.add(cell == null ? "" : String.valueOf(readCellValue(cell, null)).trim());
        }
        return headers;
    }

    public static int resolveColumnIndex(List<String> headers, String columnName) {
        for (int i = 0; i < headers.size(); i++) {
            if (columnName.equalsIgnoreCase(headers.get(i))) {
                return i;
            }
        }
        throw new IllegalArgumentException("Primary key column not found in header: " + columnName);
    }

    public static String normalizePrimaryKey(Object value) {
        if (value == null) {
            return "";
        }
        return String.valueOf(value).trim();
    }
}
