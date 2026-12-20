package ua.lpnu.kzp;

import java.util.Locale;
import java.util.Objects;

public final class Movie {
    private final String title;
    private final String director;
    private final int year;
    private final int minutes;
    private final double rating;

    public Movie(String title, String director, int year, int minutes, double rating) {
        this.title = Objects.requireNonNull(title, "Назва фільму не може бути null");
        if (title.isBlank()) {
            throw new IllegalArgumentException("Назва фільму не може бути порожньою");
        }
        this.director = Objects.requireNonNull(director, "Режисер не може бути null");
        if (director.isBlank()) {
            throw new IllegalArgumentException("Режисер не може бути порожнім");
        }
        if (year <= 0) {
            throw new IllegalArgumentException("Рік випуску має бути додатним");
        }
        if (minutes <= 0) {
            throw new IllegalArgumentException("Тривалість фільму має бути додатною");
        }
        if (!Double.isFinite(rating) || rating < 0.0 || rating > 10.0) {
            throw new IllegalArgumentException("Рейтинг має бути скінченним числом у діапазоні від 0 до 10");
        }
        this.year = year;
        this.minutes = minutes;
        this.rating = rating;
    }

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
            return new Movie(title, director, year, minutes, rating);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("помилковий формат числового поля", exception);
        }
    }

    public String getTitle() { return title; }
    public String getDirector() { return director; }
    public int getYear() { return year; }
    public int getMinutes() { return minutes; }
    public double getRating() { return rating; }

    public YearRating toYearRating() {
        return new YearRating(year, rating);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s (%s, %d): %d хв, рейтинг %.2f",
                title, director, year, minutes, rating);
    }
}
