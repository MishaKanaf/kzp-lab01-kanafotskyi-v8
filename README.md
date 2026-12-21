# KZP - Lab 7 (Variant 8: Movie Catalog)

## Purpose
Refactor dictionary-based records from Lab 6 into an object-oriented Python model with encapsulated state, `@property` validation, immutable `@dataclass(frozen=True)`, special methods, subtypes, `Protocol`, and a custom context manager (`CsvSource`).

## Domain Model (Variant 8 - Movie Catalog)
- Base class: `Movie` (`title`, `director`, `year`, `duration`, `rating`)
- Subtypes: `FeatureFilm`, `Documentary`
- Shared operation: `recommendation_score()`
- Immutable summary: `@dataclass(frozen=True)` `MovieSummary`
- Protocols: `MovieProtocol`, `DetailedMovieProtocol` (`@runtime_checkable`)
- Context manager: `CsvSource` (`src/kzp_lab06/resources.py`)

## Project Structure
- `src/kzp_lab06/models.py` - object model, subtypes, protocols, `MovieSummary`
- `src/kzp_lab06/resources.py` - custom context manager `CsvSource`
- `src/kzp_lab06/loader.py` - CSV loading and validation
- `src/kzp_lab06/analysis.py` - data analysis
- `src/kzp_lab06/report.py` - report formatting and writing
- `src/kzp_lab06/cli.py` - command-line interface (`kzp-report`)
- `src/kzp_lab06/errors.py` - custom `DataError`
- `src/kzp_lab06/streaming.py` - streaming analysis
- `tests/` - unit and behavioral tests (`pytest`)

## Local Checks
Run in PowerShell:
    python -m venv .venv
    .\.venv\Scripts\Activate.ps1
    python -m pip install -e ".[dev]"
    ruff check .
    ruff format --check .
    python -m pytest -v
    python -m build --wheel

## CLI
    kzp-report data/input.csv reports/summary.txt

## Version
- Package version: `7.0.0` (Git tag `v7.0.0`)
- Tests passed: `25 passed`