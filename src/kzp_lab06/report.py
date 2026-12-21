"""Deterministic text report formatting and UTF-8 file writing."""

from pathlib import Path

from .analysis import (
    average_rating,
    count_by_director,
    filter_by_rating,
    longest_movie,
    unique_directors,
)


def _display_text(value: object) -> str:
    return str(value).replace("\n", "\\n")


def format_report(records: list[dict[str, object]], threshold: float = 8.0) -> str:
    """Format a deterministic Ukrainian report for movie catalog records."""
    directors_set = sorted(unique_directors(records))
    counts = count_by_director(records)
    avg = average_rating(records)
    longest = longest_movie(records)
    selected = filter_by_rating(records, threshold=threshold)
    selected_avg = average_rating(selected)

    lines = [
        "ЗВІТ КАТАЛОГУ ФІЛЬМІВ",
        "Лабораторна робота №6. Варіант №8",
        f"Кількість фільмів: {len(records)}",
        f"Кількість унікальних режисерів: {len(directors_set)}",
        f"Середня оцінка: {avg:.2f}",
        "",
        "НАЙДОВШИЙ ФІЛЬМ",
    ]
    if longest is not None:
        lines.extend(
            [
                f"Назва: {_display_text(longest['title'])}",
                f"Режисер: {_display_text(longest['director'])}",
                f"Рік: {longest['year']}",
                f"Тривалість: {longest['duration']} хв",
                f"Оцінка: {float(longest['rating']):.2f}",
            ]
        )
    else:
        lines.append("Немає даних")

    lines.extend(["", "КІЛЬКІСТЬ ФІЛЬМІВ ЗА РЕЖИСЕРАМИ"])
    for director, count in counts.items():
        lines.append(f"{_display_text(director)}: {count}")

    lines.extend(["", "УНІКАЛЬНІ РЕЖИСЕРИ"])
    for director in directors_set:
        lines.append(_display_text(director))

    lines.extend(
        [
            "",
            f"ВІДБІР ЗАПИСІВ: rating >= {threshold:.2f}",
            f"Кількість відібраних фільмів: {len(selected)}",
            f"Середня оцінка відібраних: {selected_avg:.2f}",
        ]
    )
    return "\n".join(lines) + "\n"


def write_report(path: Path, text: str) -> None:
    """Create parent directories and write UTF-8 report using LF newlines."""
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="\n") as target:
        target.write(text)
