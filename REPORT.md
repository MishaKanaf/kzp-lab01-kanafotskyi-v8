# Report - Lab 7

## 1. Topic, Number, and Variant
- Course: Cross-platform Programming Tools
- Topic: Object-oriented data processing in Python
- Variant: 8 - Movie Catalog
- OS: Windows, Python 3.12.10, Visual Studio Code

## 2. Before and After
| Feature | Lab 6 | Lab 7 |
|---|---|---|
| Representation | `dict` | `Movie`, `FeatureFilm`, `Documentary` |
| Validation | `loader.py` | `loader.py`, `@property` setter |
| Recommendation score | external functions | `recommendation_score()` |
| Shared contract | - | `MovieProtocol`, `DetailedMovieProtocol` |
| Summary | dict | `@dataclass(frozen=True)` `MovieSummary` |
| File handling | `open()` | `CsvSource` context manager |
| Package version | `6.0.0` | `7.0.0` |
| Tests | 17 | 25 |

## 3. Model, Dataclass, Subtypes, and Protocol
Implemented base class `Movie` with properties `title`, `director`, `year`, `duration`, `rating`, setter validation, `__str__`, `__repr__`, `__eq__`, and `sort_key()`.
Subtypes `FeatureFilm` and `Documentary` override `recommendation_score()`.
Immutable `MovieSummary` is implemented with `@dataclass(frozen=True)`.
Shared contract is defined via `MovieProtocol` and `@runtime_checkable DetailedMovieProtocol`.

## 4. Testing and Checks
- `ruff check .` - All checks passed
- `ruff format --check .` - OK
- `python -m pytest -v` - 25 passed
  - `tests/test_models.py` - 4 tests
  - `tests/test_protocol.py` - 2 tests
  - `tests/test_resources.py` - 2 tests
  - Existing Lab 6 tests - 17 tests

## 5. GitHub Issues, Pull Request, Actions, and Tag
- Working branch: `lab7` -> Pull Request into `python`
- Git tag: `v7.0.0`
- Cross-platform CI: GitHub Actions (Ubuntu, Windows, macOS)