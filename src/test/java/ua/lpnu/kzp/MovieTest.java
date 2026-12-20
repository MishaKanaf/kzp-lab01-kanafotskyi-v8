package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class MovieTest {
    @Test
    void versionContainsProjectVersionAndBuildNumber() {
        String version = BuildInfo.version();
        assertTrue(version.matches("\\d+\\.\\d+\\.\\d+\\+\\w+"),
                "Неочікуваний формат версії: %s".formatted(version));
    }

    @Test
    void parserAcceptsValidUkrainianRowsAndReportsErrors() {
        List<String> lines = List.of(
                "Тіні забутих предків;Сергій Параджанов;1965;97;8.2",
                "",
                "Короткий;рядок;2020",
                "Від'ємний;Режисер;-2020;90;7.0",
                "Битий;Режисер;2021;abc;6.5"
        );
        MovieParser.ParseResult result = MovieParser.parse(lines);
        assertEquals(1, result.movies().size());
        assertEquals(4, result.errors().size());
    }

    @Test
    void metricsCalculateCorrectly() {
        List<Movie> movies = List.of(
                new Movie("Тіні забутих предків", "Сергій Параджанов", 1965, 97, 8.2),
                new Movie("Поводир", "Олесь Санін", 2014, 122, 7.8),
                new Movie("Довбуш", "Олесь Санін", 2023, 120, 8.1)
        );
        MovieMetrics.Summary summary = MovieMetrics.calculate(movies);
        assertEquals(3, summary.validCount());
        assertEquals(8.0333, summary.averageRating(), 0.001);
        assertEquals(122, summary.maxMinutes());
        assertEquals(1965, summary.oldestYear());
    }

    @Test
    void metricsHandleEmptyList() {
        MovieMetrics.Summary summary = MovieMetrics.calculate(List.of());
        assertEquals(0, summary.validCount());
        assertEquals(0.0, summary.averageRating(), 0.0001);
    }
}
