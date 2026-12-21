from __future__ import annotations

from kzp_lab06.models import DetailedMovieProtocol, Documentary, FeatureFilm


class CustomFilm:
    """Незалежний клас для перевірки duck typing без наслідування Movie."""

    def __init__(self, director: str, score: float) -> None:
        self._director = director
        self._score = score

    @property
    def director(self) -> str:
        return self._director

    def recommendation_score(self) -> float:
        return self._score


def test_detailed_protocol_runtime_check() -> None:
    feature = FeatureFilm("Матриця", "Вачовскі", 1999, 136, 8.7)
    doc = Documentary("Космос", "Карл Саган", 1980, 60, 9.0)
    assert isinstance(feature, DetailedMovieProtocol)
    assert isinstance(doc, DetailedMovieProtocol)


def test_duck_typing_best_movie() -> None:
    items = [
        FeatureFilm("Фільм A", "Режисер 1", 2020, 100, 7.0),
        Documentary("Док B", "Режисер 2", 2021, 80, 8.0),
        CustomFilm("Незалежний", 999.0),
    ]
    best = max(items, key=lambda x: x.recommendation_score())
    assert best.director == "Незалежний"
