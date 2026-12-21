# Кросплатформні засоби програмування — Lab 6

**Варіант:** №8 — «Каталог фільмів»
**Гілка:** `python` (змерджено в `main` через PR #37)
**Реліз / Тег:** `v6.0.0`
**Середовище:** Python 3.12.10, pytest 9.2.0, ruff 0.17.8

## Структура проєкту

    src/kzp_lab06/
      __init__.py    # метадані пакета
      errors.py      # виняток DataError
      loader.py      # читання, валідація та генератор iter_records()
      analysis.py    # відбір, агрегування, множина, summarize(*args, **kwargs)
      report.py      # детермінований звіт та запис у UTF-8/LF
      cli.py         # CLI з кодами завершення 0 і 2
      streaming.py   # потоковий аналіз (itertools.islice)
      benchmark.py   # порівняння пам'яті та часу на 100 000 записів
    tests/           # 17 модульних тестів pytest
    data/input.csv   # контрольний набір (6 логічних записів)
    .github/workflows/python-ci.yml  # CI на ubuntu, windows, macos

## Формат вхідних даних (CSV)

Обов'язкові поля: `title,director,year,duration,rating`.
Поріг відбору за замовчуванням: `rating >= 8.0`.

## Команди запуску

    python -m venv .venv
    .\.venv\Scripts\python.exe -m pip install -e ".[dev]"

    # Запуск CLI (успішний — код 0)
    .\.venv\Scripts\python.exe -m kzp_lab06.cli data\input.csv reports\summary.txt

    # Запуск Benchmark (100 000 записів)
    .\.venv\Scripts\python.exe -m kzp_lab06.benchmark

    # Тести та якість коду
    .\.venv\Scripts\python.exe -m pytest -v
    .\.venv\Scripts\ruff.exe check .
    .\.venv\Scripts\ruff.exe format --check .

    # Збірка та перевірка wheel
    .\.venv\Scripts\python.exe -m build

## Результати перевірок

* **CLI (`data/input.csv`):** 6 фільмів, 5 унікальних режисерів, середня оцінка `8.27`, найдовший фільм — «Поводир» (122 хв), відібрано (`rating >= 8.00`) — 4 фільми (`8.53`). Код завершення: `0`.
* **Некоректний CSV:** виведено повідомлення про помилку в рядку 2 (`duration`), код завершення: `2`.
* **Тести (`pytest`):** `17 passed in 0.13s`.
* **Лінтер та форматування (`ruff`):** `All checks passed!`, `15 files already formatted`.
* **Benchmark (100 000 записів, `6.74 MiB`):**
  * In-memory: пікова пам'ять `39.805 MiB`, час `2.057 s`
  * Streaming: пікова пам'ять `0.892 MiB`, час `1.939 s`
  * Результати збігаються: `True`, економія пам'яті **`97.76%` (`44.61x`)**
* **Пакування (`wheel`):** зібрано `kzp_movie_report-6.0.0-py3-none-any.whl`, перевірено в ізольованому `.venv-wheel` (`pip check` — `No broken requirements found.`).
* **GitHub Flow & CI:**
  * Issues: `#30`–`#36` (усі закриті)
  * Pull Request: `#37` (`python` → `main`, `Merged`)
  * CI (`Python checks`): матриця `ubuntu-latest`, `windows-latest`, `macos-latest` із завантаженням артефактів wheel.
  * Тег релізу: `v6.0.0`