package com.example.exceldiff.reader;

import com.example.exceldiff.model.CompareConfig;
import com.example.exceldiff.model.RowData;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Reads Excel rows into primary-key indexed maps with batched processing for large files.
 */
public interface ExcelReader {

    Map<String, RowData> readToMap(Path filePath, CompareConfig config) throws IOException;

    Map<String, RowData> readToMap(InputStream inputStream, CompareConfig config) throws IOException;

    /**
     * Stream rows in batches to limit peak memory when only iteration is needed.
     */
    void readInBatches(Path filePath, CompareConfig config, Consumer<Map<String, RowData>> batchConsumer)
            throws IOException;
}
