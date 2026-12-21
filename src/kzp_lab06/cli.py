"""Command-line interface for KZP Lab 6 movie catalog report."""

import argparse
from pathlib import Path
import sys

from .errors import DataError
from .loader import load_records
from .report import format_report, write_report


def _configure_stdio() -> None:
    for stream in (sys.stdout, sys.stderr):
        try:
            stream.reconfigure(encoding="utf-8")
        except (AttributeError, ValueError):
            pass


def main(argv: list[str] | None = None) -> int:
    """Parse CLI arguments, analyze CSV, and write the report."""
    _configure_stdio()
    parser = argparse.ArgumentParser(description="Movie catalog CSV report (variant 8)")
    parser.add_argument("input_csv", type=Path, help="Path to input UTF-8 CSV file")
    parser.add_argument("output_report", type=Path, help="Path to output UTF-8 report file")
    parser.add_argument(
        "--threshold",
        type=float,
        default=8.0,
        help="Minimum rating threshold (default: 8.0)",
    )
    args = parser.parse_args(argv)

    try:
        records = load_records(args.input_csv)
        text = format_report(records, threshold=args.threshold)
        write_report(args.output_report, text)
    except (DataError, OSError) as error:
        print(f"Помилка даних: {error}", file=sys.stderr)
        return 2

    print(text, end="")
    print(f"Звіт збережено: {args.output_report}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
