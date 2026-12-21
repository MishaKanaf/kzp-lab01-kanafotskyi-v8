# Каталог фільмів (kzp-lab01-kanafotskyi-v8)

Навчальний Java-проєкт із курсу «Кросплатформні засоби програмування» (варіант №8 — «Каталог фільмів»).

## Версія

Поточна версія: **5.0.0** (тег v5.0.0).

## Реалізація (Lab 5 — параметризоване сховище, винятки й CSV/JSON-експорт)

Проєкт доповнено типобезпечним сховищем, власним checked exception та універсальним рефлексивним експортом/імпортом:

- Repository<T> — параметризоване сховище без raw types (add, незмінний знімок all() через List.copyOf, пошук find(Predicate<? super T>));
- DataStorageException — власний checked exception із підтримкою ланцюга причин (cause);
- @CsvColumn — runtime-анотація (@Retention(RUNTIME), @Target(FIELD)) для опису назв стовпців;
- MovieRecord — плоский персистентний запис варіанта №8 (title, director, year, durationMinutes, rating) із валідацією, Double.isFinite(), equals/hashCode та fromCsv/fromCsvFields;
- Exporter<T>, CsvExporter<T>, JsonExporter<T> — спільний контракт та універсальні рефлексивні експортери у UTF-8;
- ExportFieldCache — кешування рефлексивних полів у ConcurrentHashMap із підтримкою успадкованих @CsvColumn полів;
- CsvParser — документний state-machine парсер із підтримкою ком, подвійних лапок, multiline-полів, LF та CRLF.

## Формат CSV (варіант №8)

Детермінований порядок колонок за Java-іменами полів (director, durationMinutes, rating, title, year):

    режисер,тривалість,оцінка,назва,рік

Ключ round-trip: **title + year**.

## Попередні можливості (Lab 4 — Java Stream API)

Збережено всі потокові запити в ua.lpnu.kzp.MovieQueries (filter, map, groupingBy, summarizingInt, top-5, Optional, дворівневий groupingBy).

## Збірка, тестування та запуск

    .\mvnw.cmd clean verify
    java -jar target\lab01-5.0.0.jar --version

## Результати локальної перевірки

- JUnit 5 тести: **19** (MovieQueriesTest: 8, MovieTest: 6, StorageTest: 5), Failures: 0, Errors: 0, Skipped: 0;
- SpotBugs 4.9.7.0: BugInstance size is 0, Error size is 0;
- Benchmark кешу рефлексії (ExportFieldCache): без кешу 78548100 ns, з кешем 45452600 ns (прискорення **1.73x**);
- Версія виконуваного JAR: 5.0.0+local.
