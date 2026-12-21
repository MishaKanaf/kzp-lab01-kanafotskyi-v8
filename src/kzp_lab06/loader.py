"""CSV loading, validation, and streaming iterator for movie records."""

from collections.abc import Iterator
import csv
import math
from pathlib import Path

from .errors import DataError

REQUIRED_FIELDS = ("title", "director", "year", "duration", "rating")


def parse_text(value: object, field: str, row_number: int) -> str:
    """Validate non-empty text and normalize CRLF/CR to LF."""
    if not isinstance(value, str):
        raise DataError(f"Рядок {row_number}: поле {field} має бути текстом")
    cleaned = value.replace("\r\n", "\n").replace("\r", "\n").strip()
    if not cleaned:
        raise DataError(f"Рядок {row_number}: поле {field} не може бути порожнім")
    return cleaned


def parse_int(value: object, field: str, row_number: int, *, minimum: int = 0) -> int:
    """Parse integer field and validate lower bound."""
    try:
        parsed = int(str(value).strip())
    except (TypeError, ValueError) as error:
        raise DataError(f"Рядок {row_number}: поле {field} має бути цілим числом") from error
    if parsed < minimum:
        raise DataError(f"Рядок {row_number}: поле {field} не може бути меншим за {minimum}")
    return parsed


def parse_rating(value: object, row_number: int) -> float:
    """Parse finite rating value in [0.0, 10.0]."""
    try:
        parsed = float(str(value).strip())
    except (TypeError, ValueError) as error:
        raise DataError(f"Рядок {row_number}: поле rating має бути числом") from error
    if not math.isfinite(parsed) or parsed < 0.0 or parsed > 10.0:
        raise DataError(f"Рядок {row_number}: поле rating має бути в межах [0.0; 10.0]")
    return parsed


def iter_records(path: Path) -> Iterator[dict[str, object]]:
    """Lazily read, validate, and yield movie records from a UTF-8 CSV file."""
    try:
        with path.open("r", encoding="utf-8", newline="") as source:
            reader = csv.DictReader(source, strict=True)
            if reader.fieldnames is None or set(reader.fieldnames) != set(REQUIRED_FIELDS):
                raise DataError(f"Некоректний заголовок CSV у файлі {path}")
            for row_number, row in enumerate(reader, start=2):
                if None in row or any(v is None for v in row.values()):
                    raise DataError(f"Рядок {row_number}: некоректна кількість стовпців")
                title = parse_text(row["title"], "title", row_number)
                director = parse_text(row["director"], "director", row_number)
                year = parse_int(row["year"], "year", row_number, minimum=1888)
                duration = parse_int(row["duration"], "duration", row_number, minimum=1)
                rating = parse_rating(row["rating"], row_number)
                yield {
                    "title": title,
                    "director": director,
                    "year": year,
                    "duration": duration,
                    "rating": rating,
                }
    except DataError:
        raise
    except (OSError, UnicodeError, csv.Error) as error:
        raise DataError(f"Помилка читання CSV-файлу {path}: {error}") from error


def load_records(path: Path) -> list[dict[str, object]]:
    """Load all validated movie records into memory."""
    return list(iter_records(path))
