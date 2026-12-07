package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SampleFileLoaderTest {

    private static final String VALID_HEADER = "id;label;source;featureCount;status";

    @TempDir
    Path tempDir;

    private final SampleFileLoader loader = new SampleFileLoader();

    @Test
    void loadsValidFileSuccessfully() throws IOException {
        Path file = tempDir.resolve("valid.csv");
        Files.write(file, List.of(
                VALID_HEADER,
                "S-101;cat;camera-1;128;READY",
                "S-102;dog;camera-2;256;VALIDATED",
                "S-103;bird;microphone-1;64;RAW"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertFalse(result.hasErrors());
        assertEquals(3, result.getSamples().size());
        assertEquals(
                new DataSample("S-101", "cat", "camera-1", 128, SampleStatus.READY),
                result.getSamples().get(0));
        assertEquals(
                new DataSample("S-102", "dog", "camera-2", 256, SampleStatus.VALIDATED),
                result.getSamples().get(1));
        assertEquals(
                new DataSample("S-103", "bird", "microphone-1", 64, SampleStatus.RAW),
                result.getSamples().get(2));
    }

    @Test
    void loadsCyrillicAndUnicodeTextInUtf8() throws IOException {
        Path file = tempDir.resolve("unicode.csv");
        Files.write(file, List.of(
                VALID_HEADER,
                "Н-001;кошка;камера-север;128;READY",
                "Н-002;собака-№2;датчик-юг-📷;64;VALIDATED"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertFalse(result.hasErrors());
        assertEquals(2, result.getSamples().size());
        assertEquals("кошка", result.getSamples().get(0).getLabel());
        assertEquals("камера-север", result.getSamples().get(0).getSource());
        assertEquals("датчик-юг-📷", result.getSamples().get(1).getSource());
    }

    @Test
    void reportsErrorForEmptyOrBlankField() throws IOException {
        Path file = tempDir.resolve("empty-field.csv");
        Files.write(file, List.of(
                VALID_HEADER,
                ";cat;camera-1;128;READY",
                "S-102;   ;camera-1;128;READY",
                "S-103;cat;camera-1;128;"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(3, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("id", result.getErrors().get(0).getField());
        assertEquals(3, result.getErrors().get(1).getLineNumber());
        assertEquals("label", result.getErrors().get(1).getField());
        assertEquals(4, result.getErrors().get(2).getLineNumber());
        assertEquals("status", result.getErrors().get(2).getField());
    }

    @Test
    void reportsErrorForInvalidFeatureCountNumber() throws IOException {
        Path file = tempDir.resolve("bad-number.csv");
        Files.write(file, List.of(
                VALID_HEADER,
                "S-101;cat;camera-1;abc;READY",
                "S-102;cat;camera-1;12.5;READY",
                "S-103;cat;camera-1;0;READY",
                "S-104;cat;camera-1;-10;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(4, result.getErrors().size());
        for (int i = 0; i < 4; i++) {
            assertEquals(i + 2, result.getErrors().get(i).getLineNumber());
            assertEquals("featureCount", result.getErrors().get(i).getField());
        }
    }

    @Test
    void reportsErrorForUnknownStatus() throws IOException {
        Path file = tempDir.resolve("bad-status.csv");
        Files.write(file, List.of(
                VALID_HEADER,
                "S-101;cat;camera-1;128;ARCHIVED",
                "S-102;dog;camera-1;64;ready"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(2, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("status", result.getErrors().get(0).getField());
        assertEquals(3, result.getErrors().get(1).getLineNumber());
        assertEquals("status", result.getErrors().get(1).getField());
    }

    @Test
    void reportsErrorForWrongColumnCount() throws IOException {
        Path file = tempDir.resolve("wrong-columns.csv");
        Files.write(file, List.of(
                VALID_HEADER,
                "S-101;cat;camera-1;128",
                "S-102;dog;camera-2;64;READY;extra"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(2, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("row", result.getErrors().get(0).getField());
        assertEquals(3, result.getErrors().get(1).getLineNumber());
        assertEquals("row", result.getErrors().get(1).getField());
    }

    @Test
    void keepsValidRowsAndCollectsErrorsWithAccurateLineNumbers() throws IOException {
        Path file = tempDir.resolve("mixed.csv");
        Files.write(file, List.of(
                VALID_HEADER,
                "S-101;cat;camera-1;128;READY",
                "",
                "S-102;dog;camera-2;not-a-number;READY",
                "S-103;fox;camera-3;64;UNKNOWN",
                "S-104;wolf;camera-4;32;VALIDATED",
                "S-105;broken-columns"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(2, result.getSamples().size());
        assertEquals("S-101", result.getSamples().get(0).getId());
        assertEquals("S-104", result.getSamples().get(1).getId());

        assertEquals(3, result.getErrors().size());
        assertEquals(4, result.getErrors().get(0).getLineNumber());
        assertEquals("featureCount", result.getErrors().get(0).getField());
        assertEquals(5, result.getErrors().get(1).getLineNumber());
        assertEquals("status", result.getErrors().get(1).getField());
        assertEquals(7, result.getErrors().get(2).getLineNumber());
        assertEquals("row", result.getErrors().get(2).getField());
    }

    @Test
    void throwsDataLoadingExceptionWithCauseWhenFileIsMissing() {
        Path missing = tempDir.resolve("does-not-exist.csv");

        DataLoadingException exception =
                assertThrows(DataLoadingException.class, () -> loader.load(missing));

        assertNotNull(exception.getCause());
        assertInstanceOf(NoSuchFileException.class, exception.getCause());
    }

    @Test
    void throwsDataLoadingExceptionWithCauseForInvalidUtf8Bytes() throws IOException {
        Path invalidUtf8 = tempDir.resolve("invalid-utf8.csv");
        Files.write(invalidUtf8, new byte[]{(byte) 0xFF, (byte) 0xFE, (byte) 0xFD});

        DataLoadingException exception =
                assertThrows(DataLoadingException.class, () -> loader.load(invalidUtf8));

        assertNotNull(exception.getCause());
        assertInstanceOf(MalformedInputException.class, exception.getCause());
    }

    @Test
    void validatesHeaderSeparatelyAndHandlesEmptyFile() throws IOException {
        Path badHeader = tempDir.resolve("bad-header.csv");
        Files.write(badHeader, List.of(
                "id;title;category;estimatedHours;status",
                "S-101;cat;camera-1;128;READY"
        ), StandardCharsets.UTF_8);

        LoadResult badHeaderResult = loader.load(badHeader);
        assertTrue(badHeaderResult.getSamples().isEmpty());
        assertEquals(1, badHeaderResult.getErrors().size());
        assertEquals(1, badHeaderResult.getErrors().get(0).getLineNumber());
        assertEquals("header", badHeaderResult.getErrors().get(0).getField());

        Path emptyFile = tempDir.resolve("empty.csv");
        Files.write(emptyFile, List.of(), StandardCharsets.UTF_8);

        LoadResult emptyResult = loader.load(emptyFile);
        assertTrue(emptyResult.getSamples().isEmpty());
        assertEquals(1, emptyResult.getErrors().size());
        assertEquals(1, emptyResult.getErrors().get(0).getLineNumber());
        assertEquals("header", emptyResult.getErrors().get(0).getField());
    }

    @Test
    void supportsQuotedFieldsWithSemicolonAndEscapedQuotes() throws IOException {
        Path file = tempDir.resolve("quoted.csv");
        Files.write(file, List.of(
                VALID_HEADER,
                "S-201;\"cat; indoor\";\"camera \"\"north\"\"\";128;READY",
                "S-202;\"unclosed quote;camera-2;64;RAW",
                "S-203;\"dog; outdoor\";camera-3;32;VALIDATED"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(2, result.getSamples().size());
        assertEquals("cat; indoor", result.getSamples().get(0).getLabel());
        assertEquals("camera \"north\"", result.getSamples().get(0).getSource());
        assertEquals("dog; outdoor", result.getSamples().get(1).getLabel());

        assertEquals(1, result.getErrors().size());
        assertEquals(3, result.getErrors().get(0).getLineNumber());
        assertEquals("row", result.getErrors().get(0).getField());
    }

    @Test
    void rejectsNullPathAndReturnsUnmodifiableResultLists() throws IOException {
        assertThrows(IllegalArgumentException.class, () -> loader.load(null));

        Path file = tempDir.resolve("single.csv");
        Files.write(file, List.of(
                VALID_HEADER,
                "S-101;cat;camera-1;128;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertThrows(UnsupportedOperationException.class, () -> result.getSamples().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> result.getErrors().add(new ValidationError(1, "row", "injected")));
    }
}
