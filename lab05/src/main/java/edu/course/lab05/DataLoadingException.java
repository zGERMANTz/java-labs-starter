package edu.course.lab05;

/**
 * Исключение уровня источника данных (файл отсутствует, недоступен или не читается в UTF-8).
 * Всегда сохраняет исходную причину (cause).
 */
public final class DataLoadingException extends RuntimeException {

    public DataLoadingException(String message, Throwable cause) {
        super(message, cause);
    }
}
