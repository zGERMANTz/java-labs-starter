package edu.course.lab05;

import java.util.Objects;

/**
 * Ошибка валидации отдельной строки или заголовка файла.
 */
public final class ValidationError {

    private final int lineNumber;
    private final String field;
    private final String message;

    public ValidationError(int lineNumber, String field, String message) {
        if (lineNumber < 1) {
            throw new IllegalArgumentException("Line number must be at least 1");
        }
        if (field == null || field.isBlank()) {
            throw new IllegalArgumentException("Field name must not be null or blank");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message must not be null or blank");
        }
        this.lineNumber = lineNumber;
        this.field = field;
        this.message = message;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getField() {
        return field;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ValidationError other)) {
            return false;
        }
        return lineNumber == other.lineNumber
                && field.equals(other.field)
                && message.equals(other.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lineNumber, field, message);
    }

    @Override
    public String toString() {
        return "ValidationError{lineNumber=" + lineNumber + ", field='" + field
                + "', message='" + message + "'}";
    }
}
