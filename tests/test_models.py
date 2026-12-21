from __future__ import annotations

import dataclasses
import pytest

from kzp_lab06.models import Documentary, FeatureFilm, Movie, MovieSummary


def test_movie_properties_and_validation() -> None:
    movie = Movie("Тіні забутих предків", "Сергій Параджанов", 1964, 97, 8.9)
    assert movie.title == "Тіні забутих предків"
    assert movie.director == "Сергій Параджанов"
    assert movie.year == 1964
    assert movie.duration == 97
    assert movie.rating == 8.9

    movie.rating = 9.5
    assert movie.rating == 9.5

    with pytest.raises(ValueError):
        movie.title = "   "
    with pytest.raises(ValueError):
        movie.director = ""
    with pytest.raises(ValueError):
        movie.year = 1800
    with pytest.raises(ValueError):
        movie.duration = 0
    with pytest.raises(ValueError):
        movie.rating = 10.5
    with pytest.raises(ValueError):
        movie.rating = -1.0


def test_subtypes_have_different_scores() -> None:
    feature = FeatureFilm("Інтерстеллар", "Крістофер Нолан", 2014, 169, 8.7)
    doc = Documentary("Земля", "Олександр Довженко", 1930, 75, 8.2)
    assert feature.recommendation_score() != doc.recommendation_score()


def test_special_methods_and_equality() -> None:
    m1 = FeatureFilm("Дюна", "Дені Вільньов", 2021, 155, 8.0)
    m2 = FeatureFilm("Дюна", "Дені Вільньов", 2021, 155, 8.0)
    m3 = Documentary("Дюна", "Дені Вільньов", 2021, 155, 8.0)

    assert m1 == m2
    assert m1 != m3
    assert (m1 == "not a movie") is False
    assert "Дюна" in str(m1)
    assert "FeatureFilm(" in repr(m1)
    assert m1.sort_key() == m2.sort_key()


def test_movie_summary_is_immutable() -> None:
    summary = MovieSummary(
        count=2,
        average_rating=8.5,
        counts_by_director=(("Нолан", 2),),
        top_director="Нолан",
    )
    with pytest.raises(dataclasses.FrozenInstanceError):
        summary.count = 5  # type: ignore[misc]
