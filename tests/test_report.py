"""Tests for report formatting and UTF-8 file writing."""

from pathlib import Path

from kzp_lab06.report import format_report, write_report


def test_format_and_write_report(tmp_path: Path) -> None:
    records = [
        {
            "title": "Фільм, тест",
            "director": "Режисер 1",
            "year": 2020,
            "duration": 100,
            "rating": 8.5,
        },
    ]
    text = format_report(records, threshold=8.0)
    assert "ЗВІТ КАТАЛОГУ ФІЛЬМІВ" in text
    assert "Кількість фільмів: 1" in text
    out = tmp_path / "reports" / "summary.txt"
    write_report(out, text)
    assert out.read_text(encoding="utf-8") == text
