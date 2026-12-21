# Каталог фільмів (kzp-lab01-kanafotskyi-v8)

Навчальний Java-проєкт із курсу «Кросплатформні засоби програмування» (варіант №8 — «Каталог фільмів»).

## Версія
Поточна версія: **4.0.0** (тег `v4.0.0`).

## Реалізація (Lab 4 — Java Stream API)
Клас `ua.lpnu.kzp.MovieQueries`:
- `filterByMinRating(List<Movie>, double)` — `filter` (рейтинг >= 8.0);
- `titles(List<Movie>)` — `map` (список назв);
- `averageRatingByDirector(List<Movie>)` — `groupingBy` + `averagingDouble`;
- `minutesStatistics(List<Movie>)` — `summarizingInt` (`IntSummaryStatistics`);
- `topByRating(List<Movie>, int)` — `sorted` (рейтинг ↓, назва ↑) + `limit`;
- `findByTitle(List<Movie>, String)` — `Optional` + `findFirst`;
- `averageRatingByKindAndDirector(List<Movie>)` — дворівневе `groupingBy` (`MovieKind` -> режисер -> середній рейтинг).

## Збірка та запуск
```bash
.\mvnw.cmd clean verify
java -jar target\lab01-4.0.0.jar --version
java -jar target\lab01-4.0.0.jar
```

## Тестування
- JUnit 5: **14 тестів** (`MovieTest`: 6, `MovieQueriesTest`: 8).
- SpotBugs 4.9.7.0: **0 дефектів**.
- CI: GitHub Actions (Ubuntu, Windows, macOS).