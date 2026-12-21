# Каталог фільмів (kzp-lab01-kanafotskyi-v8)

Навчальний проєкт із курсу «Кросплатформні засоби програмування» (варіант №8 — «Каталог фільмів»).

## Версія

Поточна версія: **7.0.0** (тег `v7.0.0`).

## Реалізація (Lab 7 — об’єктно-орієнтована обробка даних у Python)

Словникові записи з Lab 6 перетворено на об’єктно-орієнтовану модель із інкапсульованим станом, валідацією, поліморфізмом, протоколами та власним контекстним менеджером:

- `Movie` — базовий клас із `@property` та setter-валідацією (`title`, `director`, `year`, `duration`, `rating`), а також спеціальними методами `__str__`, `__repr__`, `__eq__`, `sort_key()`;
- `FeatureFilm`, `Documentary` — підтипи зі спільною операцією `recommendation_score()` (поліморфні формули оцінювання);
- `MovieSummary` — незмінний `@dataclass(frozen=True)` для підсумкових показників (кількість, середня оцінка, розподіл за режисерами, топ-режисер);
- `MovieProtocol`, `DetailedMovieProtocol` — структурні контракти (`@runtime_checkable`) для підтримки качиної типізації (duck typing);
- `CsvSource` (`src/kzp_lab06/resources.py`) — власний контекстний менеджер для безпечного читання CSV-файлів із гарантованим закриттям ресурсу;
- `loader.py`, `analysis.py`, `report.py`, `cli.py`, `errors.py`, `streaming.py` — модульна структура проєкту.

## Попередні можливості

- **Lab 6** — читання та валідація CSV у Python, потокова обробка (`streaming.py`), формування звіту та CLI (`kzp-report`);
- **Lab 5** — Java: `Repository<T>`, `DataStorageException`, `@CsvColumn`, `MovieRecord`, `Exporter<T>`, `CsvExporter<T>`, `JsonExporter<T>`, `ExportFieldCache`, `CsvParser` (гілка `java`, версія `5.0.0`);
- **Lab 4** — Java Stream API (`ua.lpnu.kzp.MovieQueries`).

## Збірка, тестування та запуск (Python)

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -e ".[dev]"

ruff check .
ruff format --check .
python -m pytest -v
python -m build --wheel

kzp-report data/input.csv reports/summary.txt
