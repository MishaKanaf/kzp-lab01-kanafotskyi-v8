package ua.lpnu.kzp;

/** Документальний фільм каталогу. */
public final class Documentary extends Movie {

    /** Створює документальний фільм. */
    public Documentary(String title, String director, int year, int minutes, double rating) {
        super(title, director, year, minutes, rating, MovieKind.DOCUMENTARY);
    }

    /** Обчислює рекомендаційний бал для документального фільму. */
    @Override
    public double recommendationScore() {
        return getRating() * 0.95 + 0.5;
    }
}