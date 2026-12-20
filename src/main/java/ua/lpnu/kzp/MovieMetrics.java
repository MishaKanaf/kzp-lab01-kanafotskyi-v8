package ua.lpnu.kzp;

import java.util.List;

/** Обчислює чотири показники каталогу фільмів (Варіант 8). */
public final class MovieMetrics {
    /** Агреговані показники каталогу фільмів. */
    public record Summary(int validCount, double averageRating, int maxMinutes, int oldestYear) {
    }

    private MovieMetrics() {
    }

    /**
     * Обчислює кількість, середній рейтинг, максимальну тривалість і найстаріший рік.
     *
     * @param movies список коректних записів
     * @return обчислені показники
     */
    public static Summary calculate(List<Movie> movies) {
        if (movies.isEmpty()) {
            return new Summary(0, 0.0, 0, 0);
        }
        double totalRating = 0.0;
        int maxMinutes = movies.get(0).getMinutes();
        int oldestYear = movies.get(0).getYear();

        for (Movie movie : movies) {
            totalRating += movie.getRating();
            maxMinutes = Math.max(maxMinutes, movie.getMinutes());
            oldestYear = Math.min(oldestYear, movie.getYear());
        }
        double averageRating = totalRating / movies.size();
        return new Summary(movies.size(), averageRating, maxMinutes, oldestYear);
    }
}