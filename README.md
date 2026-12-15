# Log Analyzer

CLI-приложение на Java: построчно читает лог-файлы, разбирает строки парсерами
(текстовый logback/slf4j-стиль и JSON Lines), накапливает агрегаты и печатает отчёт.

## Требования

1. Читать лог-файл построчно, не загружая его целиком в память.
2. Поддерживать два формата: текст в logback/slf4j-стиле и JSON Lines (один объект на строку).
3. Формат определять по содержимому строки (`supports`), а не по расширению и не по имени файла.
4. По корректной строке создавать неизменяемую `io.github.litninginmyeyes.loganalyzer.core.LogEntry` с полями `ts`, `level`, `logger`,
   `thread`, `message` — без поля `raw`.
5. Уровень нормализуется в одном месте (`io.github.litninginmyeyes.loganalyzer.core.Level.fromRaw`). Алиасы: `WARNING → WARN`,
   `ERR / FATAL / CRIT / CRITICAL → ERROR`. Уровень не распознан → `io.github.litninginmyeyes.loganalyzer.core.LogEntry` не создаётся,
   строка идёт в неопознанные; константы `UNKNOWN` нет.
6. Ни одна строка не теряется:
   - ни один парсер не подошёл → **неопознанная** строка;
   - `supports` подошёл, но `parse` бросил `io.github.litninginmyeyes.loganalyzer.core.LogParseException` → **битая** строка.
   Обе попадают в отчёт с номером строки.
7. Агрегаты накапливаются инкрементально: количество по уровням, топ-N ошибок
   (строки-заглушки не учитываются), распределение по часам.
8. Отчёт печатает `ReportBuilder`; `LogReport` — неизменяемые данные, всё через конструктор.
9. Рекурсии по папке нет: `io.github.litninginmyeyes.loganalyzer.Main` перечисляет `*.log`, на каждый файл свой
   reader / service / analyzer, каждый поток возвращает локальный `LogReport`,
   слияние в `io.github.litninginmyeyes.loganalyzer.Main` через `List<Future<LogReport>>`. В общий отчёт потоки не пишут.
10. Строгий режим `--strict`: сломанная строка → код возврата 1; файл недоступен → 2; иначе 0.

## Архитектура

### Диаграмма классов

![Диаграмма классов](img/architecture.png)

### Ответственности словами

- `LogFileReader` — читает **один** файл, отдаёт строки вместе с номерами. Про формат не знает ничего.
- `LogParserRegistry` — по строке выбирает первый парсер с `supports == true`; `Optional.empty()` — неопознанная строка.
- `LogProcessingService` — на каждую строку: нет парсера → коллектор (неопознанная);
  `parse` бросил `io.github.litninginmyeyes.loganalyzer.core.LogParseException` → коллектор (битая); вернулся `io.github.litninginmyeyes.loganalyzer.core.LogEntry` → анализатор.
- `InvalidLineCollector` — полный счётчик, номера и тексты первых 20 невалидных строк.
- `LogAnalyzer` — только агрегаты по потоку `io.github.litninginmyeyes.loganalyzer.core.LogEntry`. Файлы не читает, строки не парсит, не печатает,
  о битых строках не знает — получает коллектор лишь в `buildReport`.
- `LogReport` — неизменяемые данные, всё приходит через конструктор.
- `ReportBuilder` — печать отчёта и слияние частичных отчётов из потоков.
- `io.github.litninginmyeyes.loganalyzer.Main` — разбор аргументов, обход `*.log`, поток на файл, слияние, код возврата.

## Структура проекта

```
src/main/java/.../
  io.github.litninginmyeyes.loganalyzer.Main.java
  cli/CliArgs.java
  core/io.github.litninginmyeyes.loganalyzer.core.LogEntry.java  core/io.github.litninginmyeyes.loganalyzer.core.Level.java  core/io.github.litninginmyeyes.loganalyzer.core.LogParseException.java
  parser/io.github.litninginmyeyes.loganalyzer.parser.LogParser.java  parser/io.github.litninginmyeyes.loganalyzer.parser.TextLogParser.java  parser/io.github.litninginmyeyes.loganalyzer.parser.JsonLogParser.java
  parser/LogParserRegistry.java
  io/LogFileReader.java  io/Line.java
  analyze/LogAnalyzer.java  analyze/InvalidLineCollector.java
  report/LogReport.java  report/ReportBuilder.java
  service/LogProcessingService.java
```

