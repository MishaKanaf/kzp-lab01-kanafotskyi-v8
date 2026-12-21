from __future__ import annotations

from dataclasses import dataclass
import math
from typing import Protocol, runtime_checkable


class MovieProtocol(Protocol):
    """Мінімальний протокол для фільмів із рекомендаційним балом."""

    @property
    def director(self) -> str: ...

    def recommendation_score(self) -> float: ...


@runtime_checkable
class DetailedMovieProtocol(MovieProtocol, Protocol):
    """Розширений протокол із властивостями для повного аналізу."""

    @property
    def title(self) -> str: ...

    @property
    def year(self) -> int: ...

    @property
    def duration(self) -> int: ...

    @property
    def rating(self) -> float: ...


class Movie:
    """Базова сутність фільму з інкапсульованим станом та валідацією."""

    def __init__(
        self,
        title: str,
        director: str,
        year: int,
        duration: int,
        rating: float,
    ) -> None:
        self.title = title
        self.director = director
        self.year = year
        self.duration = duration
        self.rating = rating

    @property
    def title(self) -> str:
        return self._title

    @title.setter
    def title(self, value: str) -> None:
        if not isinstance(value, str) or not value.strip():
            raise ValueError("Назва фільму не може бути порожньою")
        self._title = value.strip()

    @property
    def director(self) -> str:
        return self._director

    @director.setter
    def director(self, value: str) -> None:
        if not isinstance(value, str) or not value.strip():
            raise ValueError("Режисер не може бути порожнім")
        self._director = value.strip()

    @property
    def year(self) -> int:
        return self._year

    @year.setter
    def year(self, value: int) -> None:
        if isinstance(value, bool) or not isinstance(value, int) or value < 1888:
            raise ValueError("Рік випуску має бути цілим числом >= 1888")
        self._year = value

    @property
    def duration(self) -> int:
        return self._duration

    @duration.setter
    def duration(self, value: int) -> None:
        if isinstance(value, bool) or not isinstance(value, int) or value < 1:
            raise ValueError("Тривалість має бути цілим числом >= 1")
        self._duration = value

    @property
    def rating(self) -> float:
        return self._rating

    @rating.setter
    def rating(self, value: float) -> None:
        if (
            isinstance(value, bool)
            or not isinstance(value, (int, float))
            or not math.isfinite(value)
            or not (0.0 <= float(value) <= 10.0)
        ):
            raise ValueError("Оцінка має бути числом у межах [0.0; 10.0]")
        self._rating = float(value)

    def recommendation_score(self) -> float:
        """Обчислює базовий рекомендаційний бал."""
        return self.rating * 10.0 + self.duration * 0.1

    def sort_key(self) -> tuple[float, int, str]:
        """Явний ключ впорядкування (за оцінкою, роком, назвою)."""
        return (-self.rating, -self.year, self.title.casefold())

    def __str__(self) -> str:
        return f"{self.title} ({self.year}), {self.director} — {self.rating:.2f}"

    def __repr__(self) -> str:
        return (
            f"{type(self).__name__}(title={self.title!r}, director={self.director!r}, "
            f"year={self.year!r}, duration={self.duration!r}, rating={self.rating!r})"
        )

    def __eq__(self, other: object) -> bool:
        if not isinstance(other, Movie):
            return NotImplemented
        return (
            type(self) is type(other)
            and self.title == other.title
            and self.director == other.director
            and self.year == other.year
            and self.duration == other.duration
            and self.rating == other.rating
        )


class FeatureFilm(Movie):
    """Художній фільм (з акцентною вагою оцінки та бонусом за хронометраж)."""

    def __init__(
        self,
        title: str,
        director: str,
        year: int,
        duration: int,
        rating: float,
        genre_bonus: float = 0.0,
    ) -> None:
        super().__init__(title, director, year, duration, rating)
        self.genre_bonus = float(genre_bonus)

    def recommendation_score(self) -> float:
        return self.rating * 12.0 + self.duration * 0.15 + self.genre_bonus


class Documentary(Movie):
    """Документальний фільм (з вищою вагою лаконічності та глибини)."""

    def __init__(
        self,
        title: str,
        director: str,
        year: int,
        duration: int,
        rating: float,
        research_bonus: float = 5.0,
    ) -> None:
        super().__init__(title, director, year, duration, rating)
        self.research_bonus = float(research_bonus)

    def recommendation_score(self) -> float:
        return self.rating * 10.0 + min(self.duration, 120) * 0.2 + self.research_bonus


@dataclass(frozen=True)
class MovieSummary:
    """Незмінний підсумок аналізу каталогу фільмів."""

    count: int
    average_rating: float
    counts_by_director: tuple[tuple[str, int], ...]
    top_director: str | None
