"""Tests for CLI entry point exit codes and output."""

from pathlib import Path

from kzp_lab06.cli import main


def test_cli_success(tmp_path: Path) -> None:
    out = tmp_path / "summary.txt"
    code = main(["data/input.csv", str(out)])
    assert code == 0
    assert out.exists()
    content = out.read_text(encoding="utf-8")
    assert "Кількість фільмів: 6" in content


def test_cli_invalid_csv_returns_2(tmp_path: Path) -> None:
    bad = tmp_path / "bad.csv"
    bad.write_text("title,director,year,duration,rating\nX,Y,2020,abc,8.0\n", encoding="utf-8")
    out = tmp_path / "out.txt"
    code = main([str(bad), str(out)])
    assert code == 2
    assert not out.exists()
