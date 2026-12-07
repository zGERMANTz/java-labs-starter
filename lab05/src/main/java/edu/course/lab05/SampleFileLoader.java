package edu.course.lab05;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Загрузчик наблюдений DataSample из текстового UTF-8-файла с разделителем ';'.
 * Разделяет ошибки источника (DataLoadingException) и ошибки отдельных записей (ValidationError).
 */
public final class SampleFileLoader {

    private static final List<String> EXPECTED_HEADER =
            List.of("id", "label", "source", "featureCount", "status");
    private static final int EXPECTED_COLUMN_COUNT = EXPECTED_HEADER.size();

    private final DelimitedLineParser lineParser = new DelimitedLineParser(';');

    public LoadResult load(Path path) {
        if (path == null) {
            throw new IllegalArgumentException("Path must not be null");
        }

        List<DataSample> samples = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                errors.add(new ValidationError(1, "header", "File is empty: missing header"));
                return new LoadResult(samples, errors);
            }

            if (!isValidHeader(stripBom(headerLine))) {
                errors.add(new ValidationError(
                        1,
                        "header",
                        "Invalid header: expected 'id;label;source;featureCount;status'"));
                return new LoadResult(samples, errors);
            }

            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                parseRow(line, lineNumber, samples, errors);
            }
        } catch (IOException e) {
            throw new DataLoadingException("Cannot read " + path, e);
        }

        return new LoadResult(samples, errors);
    }

    private boolean isValidHeader(String headerLine) {
        List<String> columns;
        try {
            columns = lineParser.parse(headerLine);
        } catch (IllegalArgumentException e) {
            return false;
        }
        if (columns.size() != EXPECTED_COLUMN_COUNT) {
            return false;
        }
        for (int i = 0; i < EXPECTED_COLUMN_COUNT; i++) {
            if (!EXPECTED_HEADER.get(i).equals(columns.get(i).strip())) {
                return false;
            }
        }
        return true;
    }

    private void parseRow(
            String line,
            int lineNumber,
            List<DataSample> samples,
            List<ValidationError> errors) {
        List<String> fields;
        try {
            fields = lineParser.parse(line);
        } catch (IllegalArgumentException e) {
            errors.add(new ValidationError(lineNumber, "row", e.getMessage()));
            return;
        }

        if (fields.size() != EXPECTED_COLUMN_COUNT) {
            errors.add(new ValidationError(
                    lineNumber,
                    "row",
                    "Expected " + EXPECTED_COLUMN_COUNT + " columns, but got " + fields.size()));
            return;
        }

        boolean rowHasError = false;

        String id = fields.get(0).strip();
        if (id.isBlank()) {
            errors.add(new ValidationError(lineNumber, "id", "Field 'id' must not be empty"));
            rowHasError = true;
        }

        String label = fields.get(1).strip();
        if (label.isBlank()) {
            errors.add(new ValidationError(lineNumber, "label", "Field 'label' must not be empty"));
            rowHasError = true;
        }

        String source = fields.get(2).strip();
        if (source.isBlank()) {
            errors.add(new ValidationError(lineNumber, "source", "Field 'source' must not be empty"));
            rowHasError = true;
        }

        int featureCount = 0;
        String rawFeatureCount = fields.get(3).strip();
        if (rawFeatureCount.isBlank()) {
            errors.add(new ValidationError(
                    lineNumber, "featureCount", "Field 'featureCount' must not be empty"));
            rowHasError = true;
        } else {
            try {
                featureCount = Integer.parseInt(rawFeatureCount);
                if (featureCount <= 0) {
                    errors.add(new ValidationError(
                            lineNumber,
                            "featureCount",
                            "Feature count must be positive: " + featureCount));
                    rowHasError = true;
                }
            } catch (NumberFormatException e) {
                errors.add(new ValidationError(
                        lineNumber,
                        "featureCount",
                        "Invalid integer value: '" + rawFeatureCount + "'"));
                rowHasError = true;
            }
        }

        SampleStatus status = null;
        String rawStatus = fields.get(4).strip();
        if (rawStatus.isBlank()) {
            errors.add(new ValidationError(lineNumber, "status", "Field 'status' must not be empty"));
            rowHasError = true;
        } else {
            try {
                status = SampleStatus.valueOf(rawStatus);
            } catch (IllegalArgumentException e) {
                errors.add(new ValidationError(
                        lineNumber, "status", "Unknown status: '" + rawStatus + "'"));
                rowHasError = true;
            }
        }

        if (!rowHasError) {
            samples.add(new DataSample(id, label, source, featureCount, status));
        }
    }

    private String stripBom(String line) {
        if (!line.isEmpty() && line.charAt(0) == '\uFEFF') {
            return line.substring(1);
        }
        return line;
    }
}
