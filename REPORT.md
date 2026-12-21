# Звіт до лабораторної роботи №3

**Тема:** Спадкування, інтерфейси й поліморфізм у Java-проєкті
**Варіант:** 8 («Каталог фільмів»)
**Версія:** 3.0.0 (`v3.0.0`)

## Основні зміни
- Базовий тип: `public abstract sealed class Movie permits FeatureFilm, Documentary` (спільні поля та статична валідація без `CT_CONSTRUCTOR_THROW`).
- Підтипи: `FeatureFilm` (`recommendationScore() = rating * 1.1`) та `Documentary` (`recommendationScore() = rating * 0.95 + 0.5`).
- Enum: `MovieKind` (`FEATURE`, `DOCUMENTARY`).
- Рівність: узгоджені `equals()` та `hashCode()`, перевірені через `HashSet`.
- Поліморфізм: колекція `List<Movie>` обробляється через `recommendationScore()` без розгалужень за типом.
- Завдання із зірочкою: `sealed`-ієрархія та вичерпний pattern matching `switch` у `formatCategoryNote()`.

## Порівняння показників Lab 2 і Lab 3
- Коректних записів: 3 -> 3
- Середній рейтинг: 8.03 -> 8.03
- Найдовший фільм (хв): 122 -> 122
- Найстаріший рік: 1965 -> 1965

## Перевірка
- `.\mvnw.cmd clean verify`: Tests run: 6, Failures: 0, Errors: 0, SpotBugs 0 дефектів.
- GitHub Actions CI: ubuntu-latest, windows-latest, macos-latest — Success.
- Issues: #14–#17, PR: #18.