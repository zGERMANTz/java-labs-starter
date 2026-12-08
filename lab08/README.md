# Лабораторная работа 8: `ExecutorService` и конкурентная обработка

Условие: [`assignments/lab08-concurrency.md`](../assignments/lab08-concurrency.md).

Профиль: **09.03.01 «Информатика и вычислительная техника», Инженерия систем искусственного интеллекта**.

## Состав реализации

### Стартовые контракты (без изменений)
- `TaskFunction<T, R>` — функциональный интерфейс прикладной задачи `R apply(T input) throws Exception`.
- `TaskResult<R>` — неизменяемый результат одного элемента (`success(index, value)` / `failure(index, error)`).

### Обязательная часть и дополнительная часть
- `BatchProcessor<T, R>`:
  - `processSequentially(inputs, function)` — последовательное выполнение с сохранением порядка, перехватом ошибок отдельных элементов в `TaskResult.failure` и без изменения входного списка.
  - `processConcurrently(inputs, function, executor)` — отправка `Callable<R>` в переданный `ExecutorService`, хранение `Future<R>` в порядке входа и сбор результатов в том же порядке без записи из задач в общую изменяемую коллекцию. `BatchProcessor` не завершает переданный `executor` (им владеет вызывающий код).
  - **Дополнительная часть (корректная отмена при interruption):** при перехвате `InterruptedException` (или `Error` / `RuntimeException` при отправке) все незавершённые `Future` отменяются через `future.cancel(true)`, а `InterruptedException` пробрасывается вызывающему коду без проглатывания.
- `ChunkSummary` и `DatasetChunkAnalyzer` — профильная задача ИИ: потокобезопасное вычисление суммы и среднего для числовой части набора данных (`double[]`) с отклонением `null`, пустых массивов и `NaN`/`Infinity`.

## Тесты
- `PreparatoryExecutorTest` — подготовительная часть: три `Callable<Integer>` (`10`, `20`, `30`), `Executors.newFixedThreadPool(2)`, сбор `Future` в порядке отправки и гарантированный `shutdown()` в `finally` без `Thread.sleep`.
- `DatasetChunkAnalyzerTest` — тесты вычисления суммы/среднего и валидации некорректных частей.
- `BatchProcessorTest` — все обязательные сценарии и доп. часть: пустой набор, успешная обработка нескольких частей, сохранение порядка при разном времени завершения (детерминированно через `CountDownLatch`, без `Thread.sleep`), одна ошибочная задача среди успешных, неизменяемость входного списка и массивов, владение и завершение `executor` в вызывающем коде, а также отмена незавершённых `Future` при `InterruptedException`.

## Запуск тестов

Из корня репозитория:

```bash
./mvnw -pl lab08 test
```

Windows PowerShell:

```powershell
.\mvnw.cmd -pl lab08 test
```
