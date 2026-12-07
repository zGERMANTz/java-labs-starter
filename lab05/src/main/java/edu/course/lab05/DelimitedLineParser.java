package edu.course.lab05;

import java.util.ArrayList;
import java.util.List;

/**
 * Пошаговый разбор строки с разделителем на основе конечного автомата (без regex).
 * Поддерживает поля в двойных кавычках, разделитель внутри кавычек и экранированную кавычку "".
 */
public final class DelimitedLineParser {

    private enum State {
        START,
        UNQUOTED,
        QUOTED,
        AFTER_QUOTE
    }

    private final char delimiter;

    public DelimitedLineParser(char delimiter) {
        if (delimiter == '"' || delimiter == '\r' || delimiter == '\n') {
            throw new IllegalArgumentException("Invalid delimiter character");
        }
        this.delimiter = delimiter;
    }

    public List<String> parse(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Line must not be null");
        }

        State state = State.START;
        List<String> result = new ArrayList<>();
        StringBuilder field = new StringBuilder();

        for (int offset = 0; offset < line.length(); ) {
            int currentOffset = offset;
            int cp = line.codePointAt(offset);
            offset += Character.charCount(cp);

            switch (state) {
                case START -> {
                    if (cp == '"') {
                        state = State.QUOTED;
                    } else if (cp == delimiter) {
                        result.add("");
                    } else {
                        field.appendCodePoint(cp);
                        state = State.UNQUOTED;
                    }
                }
                case UNQUOTED -> {
                    if (cp == delimiter) {
                        result.add(field.toString());
                        field.setLength(0);
                        state = State.START;
                    } else if (cp == '"') {
                        throw new IllegalArgumentException(
                                "Unexpected quote in unquoted field at offset " + currentOffset);
                    } else {
                        field.appendCodePoint(cp);
                    }
                }
                case QUOTED -> {
                    if (cp == '"') {
                        state = State.AFTER_QUOTE;
                    } else {
                        field.appendCodePoint(cp);
                    }
                }
                case AFTER_QUOTE -> {
                    if (cp == '"') {
                        field.appendCodePoint('"');
                        state = State.QUOTED;
                    } else if (cp == delimiter) {
                        result.add(field.toString());
                        field.setLength(0);
                        state = State.START;
                    } else {
                        throw new IllegalArgumentException(
                                "Unexpected character after closing quote at offset " + currentOffset);
                    }
                }
            }
        }

        if (state == State.QUOTED) {
            throw new IllegalArgumentException("Unclosed quoted field");
        }

        result.add(field.toString());
        return result;
    }
}
