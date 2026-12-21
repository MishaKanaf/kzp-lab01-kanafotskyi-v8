package ua.lpnu.kzp;

import java.util.Locale;
import java.util.Objects;

/**
 * Спільний базовий запечатаний клас для фільмів каталогу.
 */
public abstract sealed class Movie permits FeatureFilm, Documentary {
    private final String title;
    private final String director;
    private final int year;
    private final int minutes;
    private final double rating;
    private final MovieKind kind;

    /**
     * Створює фільм із перевіреними спільними полями.
     */
    protected Movie(String title, String director, int year, int minutes, double rating, MovieKind kind) {
        this(
                validateText(title, "Назва фільму"),
                validateText(director, "Режисер"),
                validatePositive(year, "Рік випуску"),
                validatePositive(minutes, "Тривалість фільму"),
                validateRating(rating),
                Objects.requireNonNull(kind, "Категорія фільму не може бути null"),
                true
        );
    }

    private Movie(String title, String director, int year, int minutes, double rating, MovieKind kind, boolean validated) {
        this.title = title;
        this.director = director;
        this.year = year;
        this.minutes = minutes;
        this.rating = rating;
        this.kind = kind;
    }

    private static String validateText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " не може бути null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " не може бути порожнім");
        }
        return value;
    }

    private static int validatePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " має бути додатним");
        }
        return value;
    }

    private static double validateRating(double rating) {
        if (!Double.isFinite(rating) || rating < 0.0 || rating > 10.0) {
            throw new IllegalArgumentException("Рейтинг має бути скінченним числом у діапазоні від 0 до 10");
        }
        return rating;
    }

    /**
     * Створює конкретний підтип Movie з одного CSV-рядка.
     * Формат: назва;режисер;рік;хвилини;рейтинг
     */
    public static Movie fromCsv(String line) {
        Objects.requireNonNull(line, "Рядок не може бути null");
        String[] fields = line.split(";", -1);
        if (fields.length != 5) {
            throw new IllegalArgumentException("Очікується 5 полів");
        }
        try {
            String title = fields[0].trim();
            String director = fields[1].trim();
            int year = Integer.parseInt(fields[2].trim());
            int minutes = Integer.parseInt(fields[3].trim());
            double rating = Double.parseDouble(fields[4].trim());

            String lowerTitle = title.toLowerCase(Locale.ROOT);
            if (lowerTitle.contains("документ") || lowerTitle.contains("doc")) {
                return new Documentary(title, director, year, minutes, rating);
            }
            return new FeatureFilm(title, director, year, minutes, rating);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("помилковий формат числового поля", exception);
        }
    }

    /** Поліморфний розрахунок рекомендаційного балу фільму. */
    public abstract double recommendationScore();

    public String getTitle() { return title; }
    public String getDirector() { return director; }
    public int getYear() { return year; }
    public int getMinutes() { return minutes; }
    public double getRating() { return rating; }
    public MovieKind getKind() { return kind; }

    public YearRating toYearRating() {
        return new YearRating(year, rating);
    }

    /** Опис специфіки підтипу через вичерпний switch для sealed-ієрархії. */
    public String formatCategoryNote() {
        return switch (this) {
            case FeatureFilm f -> f.getKind().label() + " (рекомендовано для кінотеатру)";
            case Documentary d -> d.getKind().label() + " (освітній формат)";
        };
    }

    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Movie movie = (Movie) other;
        return year == movie.year
                && minutes == movie.minutes
                && Double.compare(movie.rating, rating) == 0
                && title.equals(movie.title)
                && director.equals(movie.director)
                && kind == movie.kind;
    }

    @Override
    public final int hashCode() {
        return Objects.hash(getClass(), title, director, year, minutes, rating, kind);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s [%s] (%s, %d): %d хв, рейтинг %.2f, рекомендація %.2f",
                title, kind.label(), director, year, minutes, rating, recommendationScore());
    }
}