# Трекер тренировок (РГР по Java, вариант 18)

Консольное приложение на Java Core: читает журнал тренировок из файла, считает прогресс
по упражнению, суммарный тоннаж за период и топ упражнений по объёму. Статистика по
упражнениям считается параллельно: отдельный `Callable` на каждое упражнение, слияние
результатов через `ExecutorService.invokeAll`.

Автор: Воскресенский И. А., группа БОМ31ПИА.
Репозиторий: https://github.com/Loretiks/workout-tracker

## Требования

- Java 25 (JDK 25 LTS, допустимо 21+)
- Maven 3.9+

## Сборка и проверка

```bash
mvn verify          # компиляция, тесты JUnit, проверка формата (Spotless) и стиля (Checkstyle)
mvn spotless:apply  # автоформатирование кода (google-java-format)
```

Готовый jar: `target/workout-tracker-1.0.0.jar`.

## Запуск

```bash
java -jar target/workout-tracker-1.0.0.jar \
  --input data/workouts.csv --from 2026-10-01 --to 2026-10-31 \
  --exercise "Жим лёжа" --top 3 --threads 4 --output out/report.txt
```

| Параметр | Назначение | По умолчанию |
|---|---|---|
| `--input` | входной файл | `data/workouts.csv` |
| `--output` | файл отчёта | `out/report.txt` |
| `--from`, `--to` | период (гггг-мм-дд) | весь журнал |
| `--exercise` | упражнение для отчёта о прогрессе | `Жим лёжа` |
| `--top` | размер топа упражнений | `3` |
| `--threads` | число потоков в пуле | число ядер |

В IntelliJ IDEA: открыть папку проекта (импорт Maven), запустить конфигурацию `WorkoutTracker`.

## Формат входных данных

Текстовый файл UTF-8, одна тренировка в строке:

```
дата;упражнение;подходы;повторения;вес
2026-10-01;Жим лёжа;4;8;82.5
```

Строки, начинающиеся с `#`, и пустые строки пропускаются. Битая строка (не то число полей,
неверная дата или число, отрицательный вес, пустое название) пропускается с предупреждением
в журнал, разбор остальных строк продолжается. Пример — `data/sample.csv`, полный журнал —
`data/workouts.csv` (≈500 записей за июнь–декабрь 2026, генератор — `data/generate.py`).

## Результат

Отчёт выводится в консоль и сохраняется в файл `--output`:

```
1. Суммарный тоннаж за период: ...
2. Топ-3 упражнений по объёму за период: ...
3. Прогресс «Жим лёжа» за период (макс. вес по датам): ...
4. Сводка по упражнениям: ...
```

## Журнал

Используется `java.util.logging` (настройка — `src/main/resources/logging.properties`):
все события уровня INFO и выше пишутся в `logs/workout-tracker.log`, предупреждения
(WARNING) и ошибки (SEVERE) дополнительно выводятся в консоль.

## Структура

```
ru.dvgups.workout
├── App                 точка входа
├── cli.Options         разбор параметров командной строки
├── model               Workout, Period, ExerciseStats (record)
├── io                  WorkoutParser, WorkoutReader, ReadResult, WorkoutFormatException
├── service             ExerciseAnalyzer (Callable), WorkoutAnalytics (пул, invokeAll)
└── report              ReportBuilder, ReportData, ReportWriter
```
