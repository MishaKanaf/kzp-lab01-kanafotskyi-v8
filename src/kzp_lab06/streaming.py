"""In-memory vs streaming batch analysis using generators and itertools."""

from contextlib import closing
from itertools import islice
from pathlib import Path

from .loader import iter_records, load_records


def analyze_in_memory(path: Path, threshold: float = 8.0) -> dict[str, object]:
    """Analyze CSV by loading all records into memory first."""
    records = load_records(path)
    counts: dict[str, int] = {}
    rating_sum = 0.0
    selected_count = 0
    longest_duration = -1
    longest_title = ""
    for record in records:
        director = str(record["director"])
        counts[director] = counts.get(director, 0) + 1
        rating = float(record["rating"])
        rating_sum += rating
        if rating >= threshold:
            selected_count += 1
        duration = int(record["duration"])
        title = str(record["title"])
        if duration > longest_duration:
            longest_duration = duration
            longest_title = title
    count = len(records)
    return {
        "count": count,
        "unique_directors": len(counts),
        "average_rating": rating_sum / count if count else 0.0,
        "selected_count": selected_count,
        "longest_title": longest_title,
        "longest_duration": longest_duration if count else 0,
    }


def analyze_streaming(
    path: Path,
    threshold: float = 8.0,
    batch_size: int = 1024,
) -> dict[str, object]:
    """Analyze CSV lazily in bounded batches using itertools.islice."""
    counts: dict[str, int] = {}
    rating_sum = 0.0
    selected_count = 0
    count = 0
    longest_duration = -1
    longest_title = ""
    with closing(iter_records(path)) as records:
        while batch := list(islice(records, batch_size)):
            for record in batch:
                count += 1
                director = str(record["director"])
                counts[director] = counts.get(director, 0) + 1
                rating = float(record["rating"])
                rating_sum += rating
                if rating >= threshold:
                    selected_count += 1
                duration = int(record["duration"])
                title = str(record["title"])
                if duration > longest_duration:
                    longest_duration = duration
                    longest_title = title
    return {
        "count": count,
        "unique_directors": len(counts),
        "average_rating": rating_sum / count if count else 0.0,
        "selected_count": selected_count,
        "longest_title": longest_title,
        "longest_duration": longest_duration if count else 0,
    }
