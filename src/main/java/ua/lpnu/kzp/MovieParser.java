package ua.lpnu.kzp;

import java.util.ArrayList;
import java.util.List;

/** Розбирає та валідує рядки CSV каталогу фільмів. */
public final class MovieParser {
    private static final int EXPECTED_FIELDS = 5;

    /** Результат розбору вхідних рядків. */
    public record ParseResult(List<Movie> movies, List<String> errors) {
        public ParseResult {
            movies = List.copyOf(movies);
            errors = List.copyOf(errors);
        }
    }

    private MovieParser() {
    }

    /**
     * Розбирає список рядків формату {@code title;director;year;minutes;rating}.
     *
     * @param lines рядки CSV-файла
     * @return валідні фільми та список повідомлень про пропущені рядки
     */
    public static ParseResult parse(List<String> lines) {
        List<Movie> movies = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (int index = 0; index < lines.size(); index++) {
            int lineNumber = index + 1;
            String line = lines.get(index);
            if (line == null || line.isBlank()) {
                errors.add("Рядок %d: порожній рядок".formatted(lineNumber));
                continue;
            }

            String[] fields = line.split(";", -1);
            if (fields.length != EXPECTED_FIELDS) {
                errors.add("Рядок %d: очікується %d полів, отримано %d"
                        .formatted(lineNumber, EXPECTED_FIELDS, fields.length));
                continue;
            }

            String title = fields[0].trim();
            String director = fields[1].trim();
            if (title.isEmpty() || director.isEmpty()) {
                errors.add("Рядок %d: порожня назва фільму або ім'я режисера".formatted(lineNumber));
                continue;
            }

            try {
                int year = Integer.parseInt(fields[2].trim());
                int minutes = Integer.parseInt(fields[3].trim());
                double rating = Double.parseDouble(fields[4].trim());

                if (year <= 0 || minutes <= 0 || rating < 0.0 || !Double.isFinite(rating)) {
                    errors.add("Рядок %d: числові значення мають бути коректними та додатними"
                            .formatted(lineNumber));
                    continue;
                }

                movies.add(new FeatureFilm(title, director, year, minutes, rating));
            } catch (NumberFormatException exception) {
                errors.add("Рядок %d: помилковий формат числового поля".formatted(lineNumber));
            }
        }
        return new ParseResult(movies, errors);
    }
}