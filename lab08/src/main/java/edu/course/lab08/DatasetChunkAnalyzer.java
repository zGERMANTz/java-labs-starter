package edu.course.lab08;

/**
 * Профильная задача (вариант ИИ): вычисляет сумму и среднее числовой части набора данных.
 * Класс не имеет изменяемого состояния и потокобезопасен.
 */
public final class DatasetChunkAnalyzer implements TaskFunction<double[], ChunkSummary> {

    @Override
    public ChunkSummary apply(double[] chunk) {
        if (chunk == null || chunk.length == 0) {
            throw new IllegalArgumentException("Dataset chunk must not be null or empty");
        }

        double sum = 0.0;
        for (double value : chunk) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Dataset chunk contains non-finite value: " + value);
            }
            sum += value;
        }
        double average = sum / chunk.length;
        return new ChunkSummary(sum, average, chunk.length);
    }
}
