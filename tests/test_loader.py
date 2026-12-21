"""Tests for CSV loading, validation, and DataError handling."""

from pathlib import Path

import pytest

from kzp_lab06.errors import DataError
from kzp_lab06.loader import iter_records, load_records


def test_load_sample_csv() -> None:
    records = load_records(Path("data/input.csv"))
    assert len(records) == 6
    assert records[0]["title"] == "Тіні забутих предків"
    assert records[0]["year"] == 1965
    assert records[0]["duration"] == 97
    assert records[0]["rating"] == 8.8
    assert "\n" in str(records[4]["title"])


def test_empty_csv_with_header_returns_empty_list(tmp_path: Path) -> None:
    csv_file = tmp_path / "empty.csv"
    csv_file.write_text("title,director,year,duration,rating\n", encoding="utf-8")
    assert load_records(csv_file) == []


def test_missing_column_raises_data_error(tmp_path: Path) -> None:
    csv_file = tmp_path / "bad_header.csv"
    csv_file.write_text("title,director,year,duration\nA,B,2020,90\n", encoding="utf-8")
    with pytest.raises(DataError, match="заголовок"):
        load_records(csv_file)


def test_invalid_number_raises_data_error_with_cause(tmp_path: Path) -> None:
    csv_file = tmp_path / "bad_num.csv"
    csv_file.write_text(
        "title,director,year,duration,rating\nFilm,Dir,2020,abc,8.5\n",
        encoding="utf-8",
    )
    with pytest.raises(DataError, match="Рядок 2") as exc_info:
        load_records(csv_file)
    assert isinstance(exc_info.value.__cause__, ValueError)


def test_out_of_range_rating_raises_data_error(tmp_path: Path) -> None:
    csv_file = tmp_path / "bad_rating.csv"
    csv_file.write_text(
        "title,director,year,duration,rating\nFilm,Dir,2020,90,11.0\n",
        encoding="utf-8",
    )
    with pytest.raises(DataError, match="rating"):
        load_records(csv_file)


def test_missing_file_raises_data_error(tmp_path: Path) -> None:
    with pytest.raises(DataError):
        list(iter_records(tmp_path / "missing.csv"))
