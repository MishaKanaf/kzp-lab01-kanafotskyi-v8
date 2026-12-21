package ua.lpnu.kzp;

import java.util.List;
import java.util.Objects;

/** Плоский персистентний запис фільму для CSV/JSON round-trip (варіант №8). */
public final class MovieRecord {
    @CsvColumn("назва")
    private final String title;

    @CsvColumn("режисер")
    private final String director;

    @CsvColumn("рік")
    private final int year;

    @CsvColumn("тривалість")
    private final int durationMinutes;

    @CsvColumn("оцінка")
    private final double rating;

    /** Створює валідований запис фільму. */
    public MovieRecord(String title, String director, int year, int durationMinutes, double rating) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Назва фільму не може бути порожньою");
        }
        if (director == null || director.isBlank()) {
            throw new IllegalArgumentException("Ім'я режисера не може бути порожнім");
        }
        if (year < 1888 || year > 2100) {
            throw new IllegalArgumentException("Некоректний рік випуску: " + year);
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Тривалість має бути додатною: " + durationMinutes);
        }
        if (!Double.isFinite(rating) || rating < 0.0 || rating > 10.0) {
            throw new IllegalArgumentException("Рейтинг має бути в межах [0.0; 10.0]: " + rating);
        }
        this.title = title;
        this.director = director;
        this.year = year;
        this.durationMinutes = durationMinutes;
        this.rating = rating;
    }

    public String title() { return title; }
    public String director() { return director; }
    public int year() { return year; }
    public int durationMinutes() { return durationMinutes; }
    public double rating() { return rating; }

    /** Відновлює запис із одного CSV-рядка. */
    public static MovieRecord fromCsv(String line) throws DataStorageException {
        return fromCsvFields(CsvParser.parse(line));
    }

    /** Відновлює запис із 5 полів у порядку: director, durationMinutes, rating, title, year. */
    public static MovieRecord fromCsvFields(List<String> fields) throws DataStorageException {
        if (fields.size() != 5) {
            throw new DataStorageException("Очікується 5 CSV-полів для MovieRecord, отримано: " + fields.size());
        }
        try {
            String director = fields.get(0);
            int durationMinutes = Integer.parseInt(fields.get(1));
            double rating = Double.parseDouble(fields.get(2));
            String title = fields.get(3);
            int year = Integer.parseInt(fields.get(4));
            return new MovieRecord(title, director, year, durationMinutes, rating);
        } catch (IllegalArgumentException e) {
            throw new DataStorageException("Некоректні значення у CSV-рядку MovieRecord", e);
        }
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof MovieRecord m)) return false;
        return year == m.year
                && durationMinutes == m.durationMinutes
                && Double.compare(rating, m.rating) == 0
                && title.equals(m.title)
                && director.equals(m.director);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, director, year, durationMinutes, rating);
    }
}
