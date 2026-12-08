# Лабораторная работа 7: Лямбды и Stream API

Условие: [`assignments/lab07-stream-api.md`](../assignments/lab07-stream-api.md).

Профиль: **09.03.01 «Информатика и вычислительная техника», Инженерия систем искусственного интеллекта**.

## Состав реализации

### Подготовительная часть
- `StringPipeline.normalizeAndSort(List<String>)` — последовательный stream-конвейер: фильтрация пустых строк, приведение к верхнему регистру (`Locale.ROOT`), сортировка по длине и затем по алфавиту без изменения входного списка.

### Обязательная часть (вариант ИИ)
- `SampleStatus` и `DataSample` — автономная неизменяемая модель наблюдения (`id`, `label`, `source`, `featureCount`, `status`) внутри `lab07`.
- `DataAnalytics` — последовательный Stream API без циклов, без внешней мутации и без `parallelStream`:
  - `filterByStatus` — фильтрация по `SampleStatus`;
  - `normalizedSortedLabels` — нормализация меток (`strip`, `toLowerCase(Locale.ROOT)`), уникальность (`distinct`) и сортировка (`sorted`);
  - `countBySource` — подсчёт числа наблюдений по источнику через `Collectors.groupingBy` + `LinkedHashMap::new` + `Collectors.counting()`;
  - `findMaxFeatureSample` — поиск наблюдения с максимальным `featureCount` с возвратом `Optional<DataSample>`;
  - `sortByFeatureCountAndLabel` — новый список, отсортированный по `featureCount`, нормализованной `label` и `id`.

### Дополнительная часть
- `DataAnalytics.averageFeatureCountBySource` — среднее число признаков по источникам через `Collectors.groupingBy` + `LinkedHashMap::new` + `Collectors.averagingInt`.

## Запуск тестов

Из корня репозитория:

```bash
./mvnw -pl lab07 test
```

Windows PowerShell:

```powershell
.\mvnw.cmd -pl lab07 test
```
