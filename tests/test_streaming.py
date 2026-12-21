"""Tests for streaming vs in-memory analysis equivalence."""

from pathlib import Path

import pytest

from kzp_lab06.streaming import analyze_in_memory, analyze_streaming


def test_streaming_matches_in_memory() -> None:
    path = Path("data/input.csv")
    mem = analyze_in_memory(path, threshold=8.0)
    stream = analyze_streaming(path, threshold=8.0, batch_size=2)
    assert mem["count"] == stream["count"] == 6
    assert mem["unique_directors"] == stream["unique_directors"] == 5
    assert mem["selected_count"] == stream["selected_count"] == 4
    assert mem["longest_title"] == stream["longest_title"] == "Поводир"
    assert mem["average_rating"] == pytest.approx(stream["average_rating"])
