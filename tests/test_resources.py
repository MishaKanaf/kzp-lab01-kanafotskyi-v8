from __future__ import annotations

from pathlib import Path
import pytest

from kzp_lab06.resources import CsvSource


def test_csv_source_closes_on_normal_exit(tmp_path: Path) -> None:
    csv_file = tmp_path / "test.csv"
    csv_file.write_text("title,director\nA,B\n", encoding="utf-8")

    src = CsvSource(csv_file)
    with src as f:
        assert not f.closed
        assert "title,director" in f.read()
    assert src.closed


def test_csv_source_closes_on_exception(tmp_path: Path) -> None:
    csv_file = tmp_path / "test.csv"
    csv_file.write_text("title,director\nA,B\n", encoding="utf-8")

    src = CsvSource(csv_file)
    with pytest.raises(RuntimeError, match="boom"):
        with src:
            raise RuntimeError("boom")
    assert src.closed
