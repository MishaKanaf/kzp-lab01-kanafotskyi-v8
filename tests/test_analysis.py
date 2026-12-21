"""Tests for movie catalog analysis functions."""

import pytest

from kzp_lab06.analysis import (
    average_rating,
    count_by_director,
    filter_by_rating,
    longest_movie,
    summarize,
    unique_directors,
)

SAMPLE = [
    {"title": "A", "director": "Dir2", "year": 2020, "duration": 90, "rating": 8.0},
    {"title": "B", "director": "Dir1", "year": 2021, "duration": 120, "rating": 9.0},
    {"title": "C", "director": "Dir1", "year": 2022, "duration": 100, "rating": 7.5},
]


def test_filter_by_rating_includes_boundary() -> None:
    result = filter_by_rating(SAMPLE, threshold=8.0)
    assert [r["title"] for r in result] == ["A", "B"]


def test_count_by_director_sorted() -> None:
    assert list(count_by_director(SAMPLE).items()) == [("Dir1", 2), ("Dir2", 1)]


def test_unique_directors() -> None:
    assert unique_directors(SAMPLE) == {"Dir1", "Dir2"}


def test_average_rating_and_empty() -> None:
    assert average_rating(SAMPLE) == pytest.approx((8.0 + 9.0 + 7.5) / 3)
    assert average_rating([]) == 0.0


def test_longest_movie_and_empty() -> None:
    assert longest_movie(SAMPLE)["title"] == "B"
    assert longest_movie([]) is None


def test_summarize_with_args_defaults_and_kwargs() -> None:
    result = summarize(
        SAMPLE,
        "duration",
        "rating",
        threshold=8.0,
        duration="Сумарна тривалість",
        rating="Середня оцінка",
    )
    assert result["count"] == 2
    assert result["Сумарна тривалість"] == 210.0
    assert result["Середня оцінка"] == pytest.approx(8.5)


def test_summarize_unknown_metric_raises() -> None:
    with pytest.raises(ValueError, match="Невідома метрика"):
        summarize(SAMPLE, "unknown")
