package ua.lpnu.kzp;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Набір чистих потокових запитів Java Stream API до каталогу фільмів. */
public final class MovieQueries {

    /** Забороняє створення екземплярів утилітного класу. */
    private MovieQueries() {
    }

    /** Повертає фільми з рейтингом не нижче заданого порогу (включно). */
    public static List<Movie> filterByMinRating(List<Movie> movies, double minRating) {
        return streamOf(movies)
                .filter(movie -> movie.getRating() >= minRating)
                .toList();
    }

    /** Повертає список назв усіх фільмів у початковому порядку. */
    public static List<String> titles(List<Movie> movies) {
        return streamOf(movies)
                .map(Movie::getTitle)
                .toList();
    }

    /** Обчислює середній рейтинг фільмів для кожного режисера. */
    public static Map<String, Double> averageRatingByDirector(List<Movie> movies) {
        return streamOf(movies)
                .collect(Collectors.groupingBy(
                        Movie::getDirector,
                        Collectors.averagingDouble(Movie::getRating)
                ));
    }

    /** Обчислює зведену статистику тривалості фільмів у хвилинах. */
    public static IntSummaryStatistics minutesStatistics(List<Movie> movies) {
        return streamOf(movies)
                .collect(Collectors.summarizingInt(Movie::getMinutes));
    }

    /** Повертає top-N фільмів: рейтинг за спаданням, далі назва за зростанням. */
    public static List<Movie> topByRating(List<Movie> movies, int limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("Ліміт не може бути від'ємним");
        }
        Comparator<Movie> byRatingDescThenTitle = Comparator
                .comparingDouble(Movie::getRating)
                .reversed()
                .thenComparing(Movie::getTitle);
        return streamOf(movies)
                .sorted(byRatingDescThenTitle)
                .limit(limit)
                .toList();
    }

    /** Шукає перший фільм із заданою назвою або повертає Optional.empty(). */
    public static Optional<Movie> findByTitle(List<Movie> movies, String title) {
        Objects.requireNonNull(title, "Назва фільму не може бути null");
        return streamOf(movies)
                .filter(movie -> movie.getTitle().equals(title))
                .findFirst();
    }

    /** Дворівневе групування: категорія MovieKind -> режисер -> середній рейтинг. */
    public static Map<MovieKind, Map<String, Double>> averageRatingByKindAndDirector(List<Movie> movies) {
        return streamOf(movies)
                .collect(Collectors.groupingBy(
                        Movie::getKind,
                        () -> new EnumMap<>(MovieKind.class),
                        Collectors.groupingBy(
                                Movie::getDirector,
                                Collectors.averagingDouble(Movie::getRating)
                        )
                ));
    }

    private static Stream<Movie> streamOf(List<Movie> movies) {
        return Objects.requireNonNull(movies, "Список фільмів не може бути null").stream();
    }
}