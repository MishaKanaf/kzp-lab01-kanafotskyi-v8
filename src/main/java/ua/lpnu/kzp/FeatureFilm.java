package ua.lpnu.kzp;

/** Художній фільм каталогу. */
public final class FeatureFilm extends Movie {

    /** Створює художній фільм. */
    public FeatureFilm(String title, String director, int year, int minutes, double rating) {
        super(title, director, year, minutes, rating, MovieKind.FEATURE);
    }

    /** Обчислює рекомендаційний бал для художнього фільму. */
    @Override
    public double recommendationScore() {
        return getRating() * 1.1;
    }
}