from __future__ import annotations

from pathlib import Path
from typing import TextIO


class CsvSource:
    """Власний контекстний менеджер для безпечного читання CSV-файлу."""

    def __init__(self, path: Path) -> None:
        self.path = path
        self._file: TextIO | None = None
        self.closed: bool = False

    def __enter__(self) -> TextIO:
        if self._file is not None and not self._file.closed:
            raise RuntimeError("CsvSource вже відкрито")
        self._file = self.path.open("r", encoding="utf-8", newline="")
        self.closed = False
        return self._file

    def __exit__(self, exc_type, exc_val, exc_tb) -> bool:
        if self._file is not None:
            self._file.close()
            self.closed = True
            self._file = None
        return False
