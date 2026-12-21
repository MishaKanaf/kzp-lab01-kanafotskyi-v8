"""Benchmark comparing peak memory and runtime of in-memory vs streaming analysis."""

import csv
import gc
from itertools import cycle, islice
import math
from pathlib import Path
from time import perf_counter
import tracemalloc

from .loader import REQUIRED_FIELDS, load_records
from .streaming import analyze_in_memory, analyze_streaming


def generate_large_csv(source: Path, target: Path, total_rows: int = 100_000) -> None:
    """Generate a large CSV by cycling records from source."""
    sample = load_records(source)
    target.parent.mkdir(parents=True, exist_ok=True)
    with target.open("w", encoding="utf-8", newline="") as out:
        writer = csv.DictWriter(out, fieldnames=REQUIRED_FIELDS)
        writer.writeheader()
        for record in islice(cycle(sample), total_rows):
            writer.writerow(record)


def _measure(func, path: Path) -> tuple[dict[str, object], float, float]:
    gc.collect()
    tracemalloc.start()
    start = perf_counter()
    result = func(path)
    elapsed = perf_counter() - start
    _, peak = tracemalloc.get_traced_memory()
    tracemalloc.stop()
    return result, peak / (1024 * 1024), elapsed


def main() -> int:
    source = Path("data/input.csv")
    large = Path("reports/large-input.csv")
    total_rows = 100_000
    generate_large_csv(source, large, total_rows=total_rows)
    csv_mib = large.stat().st_size / (1024 * 1024)

    mem_res, mem_peak, mem_time = _measure(analyze_in_memory, large)
    str_res, str_peak, str_time = _measure(analyze_streaming, large)

    match = (
        mem_res["count"] == str_res["count"]
        and mem_res["unique_directors"] == str_res["unique_directors"]
        and mem_res["selected_count"] == str_res["selected_count"]
        and math.isclose(float(mem_res["average_rating"]), float(str_res["average_rating"]))
    )
    reduction = (1.0 - str_peak / mem_peak) * 100.0 if mem_peak else 0.0
    ratio = mem_peak / str_peak if str_peak else 0.0

    print("CSV MEMORY BENCHMARK")
    print(f"Records: {total_rows}")
    print("Batch size: 1024")
    print(f"CSV size: {csv_mib:.2f} MiB")
    print("\nIN-MEMORY ANALYSIS")
    print(f"Peak memory: {mem_peak:.3f} MiB")
    print(f"Execution time: {mem_time:.3f} s")
    print("\nSTREAMING ANALYSIS")
    print(f"Peak memory: {str_peak:.3f} MiB")
    print(f"Execution time: {str_time:.3f} s")
    print("\nCOMPARISON")
    print(f"Results match: {match}")
    print(f"Memory reduction: {reduction:.2f}%")
    print(f"Memory ratio: {ratio:.2f}x")
    print("\nCONTROL RESULTS")
    print(f"Average rating: {str_res['average_rating']:.2f}")
    print(f"Unique directors: {str_res['unique_directors']}")
    print(f"Selected (rating >= 8.0): {str_res['selected_count']}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
