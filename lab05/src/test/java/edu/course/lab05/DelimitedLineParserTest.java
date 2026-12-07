package edu.course.lab05;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DelimitedLineParserTest {

    private final DelimitedLineParser parser = new DelimitedLineParser(';');

    @Test
    void parsesSimpleDelimitedLine() {
        List<String> fields = parser.parse("S-101;cat;camera-1;128;READY");

        assertEquals(List.of("S-101", "cat", "camera-1", "128", "READY"), fields);
    }

    @Test
    void preservesEmptyFieldsAtStartMiddleAndEnd() {
        List<String> fields = parser.parse(";cat;;128;");

        assertEquals(List.of("", "cat", "", "128", ""), fields);
    }

    @Test
    void parsesQuotedFieldsWithDelimiterAndEscapedQuotesInside() {
        String line = "S-201;\"cat; indoor\";\"camera \"\"north\"\"\";64;READY";

        List<String> fields = parser.parse(line);

        assertEquals(List.of("S-201", "cat; indoor", "camera \"north\"", "64", "READY"), fields);
    }

    @Test
    void parsesUnicodeAndSupplementaryCodePointsCorrectly() {
        String line = "С-1;\"кошка; 📷\";камера-№1;32;VALIDATED";

        List<String> fields = parser.parse(line);

        assertEquals(List.of("С-1", "кошка; 📷", "камера-№1", "32", "VALIDATED"), fields);
    }

    @Test
    void rejectsMalformedQuotes() {
        assertThrows(IllegalArgumentException.class,
                () -> parser.parse("S-1;\"unclosed;camera-1;10;READY"));
        assertThrows(IllegalArgumentException.class,
                () -> parser.parse("S-1;ab\"cd;camera-1;10;READY"));
        assertThrows(IllegalArgumentException.class,
                () -> parser.parse("S-1;\"cat\"extra;camera-1;10;READY"));
        assertThrows(IllegalArgumentException.class,
                () -> parser.parse(null));
    }
}
