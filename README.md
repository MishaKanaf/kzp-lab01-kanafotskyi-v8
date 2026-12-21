# Каталог фільмів (Варіант 8) — v3.0.0

Консольний Java-застосунок для аналізу каталогу фільмів із CSV-файлу (`data/input.csv`).

## Зміни у лабораторній роботі №3
- `Movie` перетворено на `public abstract sealed class Movie permits FeatureFilm, Documentary`.
- Додано підтипи `FeatureFilm` (художній фільм) та `Documentary` (документальний фільм).
- Додано `enum MovieKind` (`FEATURE`, `DOCUMENTARY`) із текстовими мітками.
- Реалізовано поліморфний метод `recommendationScore()` без `if`/`switch` за типом.
- Реалізовано узгоджені `equals()` і `hashCode()` (перевірено у `HashSet`).
- Додано вичерпний pattern matching `switch` у `formatCategoryNote()`.
- Версію оновлено до `3.0.0`, тег `v3.0.0`.

## Збірка та запуск
Команди: `.\mvnw.cmd clean verify`, `java -jar target\lab01-3.0.0.jar --version`, `java -jar target\lab01-3.0.0.jar`.