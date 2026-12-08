# Лабораторная работа 6: Коллекции и дженерики

Условие: [`assignments/lab06-generics-collections.md`](../assignments/lab06-generics-collections.md).

Профиль: **09.03.01 «Информатика и вычислительная техника», Инженерия систем искусственного интеллекта**.

## Состав реализации

### Подготовительная часть
- `Box<T>` — параметризованный контейнер с полем типа `T`, конструктором, `get`, `set`, `equals`, `hashCode`, `toString`.

### Обязательная часть
- `Stack<T>` — параметризованный стек (LIFO) с операциями `push`, `pop`, `peek`, `size`, `isEmpty`. Внутри использует `ArrayList<T>`, запрещает `null` (`IllegalArgumentException`), а `pop`/`peek` пустого стека выбрасывают `NoSuchElementException`.
- `SampleStatus` и `DataSample` — автономная модель наблюдения для аналитики в `lab06`.
- `SampleAnalytics` — аналитика циклами и стандартными коллекциями (без Stream API):
  - `countByStatus(List<DataSample>)` — число наблюдений по статусам;
  - `uniqueSources(List<DataSample>)` — множество уникальных источников;
  - `sortByFeatureCountAndId(List<DataSample>)` — новый отсортированный список по числу признаков и `id` через `Comparator` (`Integer.compare` + `String.compareTo`, без вычитания и без изменения исходного списка).

### Дополнительная часть (PECS)
- `CollectionUtils.copyAll(Collection<? extends T> source, Collection<? super T> destination)` — параметризованный метод копирования по принципу **PECS (Producer Extends, Consumer Super)**:
  - `source` только отдаёт элементы (producer) → `? extends T`, поэтому можно передать, например, `List<Integer>` там, где `T = Number`;
  - `destination` только принимает элементы (consumer) → `? super T`, поэтому можно передать `List<Number>` или `List<Object>`.

## Обоснование выбора коллекций

- **`ArrayList<T>` внутри `Stack<T>`:** вершина стека расположена в конце списка (`size - 1`), поэтому `push` выполняется за амортизированное `O(1)`, а `pop` и `peek` — строго за `O(1)` без сдвига элементов. В прикладном коде предпочтительнее использовать `ArrayDeque<T>`.
- **`EnumMap<SampleStatus, Integer>` в `countByStatus`:** ключами выступают константы перечисления `SampleStatus`. `EnumMap` хранит значения в компактном массиве по `ordinal()`, не вычисляет хеш-коды, не имеет коллизий (`O(1)`) и сохраняет детерминированный порядок объявления констант (`RAW`, `VALIDATED`, `READY`).
- **`LinkedHashSet<String>` в `uniqueSources`:** обеспечивает уникальность элементов за `O(1)` (как `HashSet`), но в отличие от `HashSet` сохраняет предсказуемый порядок первого появления источников, без накладных расходов `O(log n)` на балансировку дерева как в `TreeSet`.
- **`ArrayList<DataSample>` в `sortByFeatureCountAndId`:** создаётся копия исходного списка, чтобы не мутировать входные данные, и сортируется через `List.sort(Comparator)` (TimSort, `O(n log n)`). Сравнение чисел выполняется через `Integer.compare`, что исключает переполнение `int` при вычитании `a - b`.

## Запуск тестов

Из корня репозитория:

```bash
./mvnw -pl lab06 test
```

Windows PowerShell:

```powershell
.\mvnw.cmd -pl lab06 test
```
