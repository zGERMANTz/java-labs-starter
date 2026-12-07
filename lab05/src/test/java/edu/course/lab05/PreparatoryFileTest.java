package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Подготовительная часть ЛР 5: работа с @TempDir, UTF-8, Files.readAllLines,
 * обычным циклом преобразования чисел и NumberFormatException.
 */
class PreparatoryFileTest {

    @TempDir
    Path tempDir;

    @Test
    void writesAndReadsUtf8LinesWithReadAllLines() throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        Files.write(file, List.of("10", "bad", "20"), StandardCharsets.UTF_8);

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        assertEquals(List.of("10", "bad", "20"), lines);
    }

    @Test
    void parsesValidIntegerLinesUsingRegularLoop() throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        Files.write(file, List.of("10", "bad", "20"), StandardCharsets.UTF_8);

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        List<Integer> parsedNumbers = new ArrayList<>();
        List<String> invalidLines = new ArrayList<>();

        for (String line : lines) {
            try {
                parsedNumbers.add(Integer.parseInt(line));
            } catch (NumberFormatException e) {
                invalidLines.add(line);
            }
        }

        assertEquals(List.of(10, 20), parsedNumbers);
        assertEquals(List.of("bad"), invalidLines);
    }

    @Test
    void throwsNumberFormatExceptionForBadLine() throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        Files.write(file, List.of("10", "bad", "20"), StandardCharsets.UTF_8);

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        assertThrows(NumberFormatException.class, () -> Integer.parseInt(lines.get(1)));
    }
}
