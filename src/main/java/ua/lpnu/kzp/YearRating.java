package ua.lpnu.kzp;

public record YearRating(int year, double rating) {
    public YearRating {
        if (year <= 0) {
            throw new IllegalArgumentException("Рік випуску має бути додатним");
        }
        if (!Double.isFinite(rating) || rating < 0.0 || rating > 10.0) {
            throw new IllegalArgumentException("Рейтинг має бути скінченним числом у діапазоні від 0 до 10");
        }
    }
}
