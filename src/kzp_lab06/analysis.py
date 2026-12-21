"""Pure analysis functions for movie catalog records."""

from collections.abc import Iterable


def filter_by_rating(
    records: Iterable[dict[str, object]],
    threshold: float = 8.0,
) -> list[dict[str, object]]:
    """Return records with rating >= threshold."""
    return [record for record in records if float(record["rating"]) >= threshold]


def count_by_director(records: Iterable[dict[str, object]]) -> dict[str, int]:
    """Count movies per director in deterministic alphabetical order."""
    counts: dict[str, int] = {}
    for record in records:
        director = str(record["director"])
        counts[director] = counts.get(director, 0) + 1
    return dict(sorted(counts.items()))


def unique_directors(records: Iterable[dict[str, object]]) -> set[str]:
    """Return unique director names."""
    return {str(record["director"]) for record in records}


def average_rating(records: list[dict[str, object]]) -> float:
    """Calculate arithmetic mean rating, or 0.0 for empty input."""
    if not records:
        return 0.0
    return sum(float(record["rating"]) for record in records) / len(records)


def longest_movie(records: list[dict[str, object]]) -> dict[str, object] | None:
    """Return the movie with the maximum duration, or None if empty."""
    if not records:
        return None
    return max(records, key=lambda r: (int(r["duration"]), str(r["title"])))


def summarize(
    records: list[dict[str, object]],
    *metrics: str,
    threshold: float = 8.0,
    **labels: str,
) -> dict[str, object]:
    """Build summary dict with default threshold, *metrics, and **labels."""
    selected = filter_by_rating(records, threshold=threshold)
    allowed = {"duration", "rating"}
    result: dict[str, object] = {
        "count": len(selected),
        "directors": unique_directors(selected),
    }
    for metric in metrics:
        if metric not in allowed:
            raise ValueError(f"Невідома метрика: {metric}")
        label = labels.get(metric, metric)
        if not selected:
            result[label] = 0.0
        elif metric == "rating":
            result[label] = sum(float(r["rating"]) for r in selected) / len(selected)
        else:
            result[label] = float(sum(int(r["duration"]) for r in selected))
    return result
