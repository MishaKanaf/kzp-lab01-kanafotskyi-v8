package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MovieQueriesTest {

    private final List<Movie> sample = List.of(
            new FeatureFilm("Тіні забутих предків", "Сергій Параджанов", 1965, 97, 8.2),
            new FeatureFilm("Поводир", "Олесь Санін", 2014, 122, 8.0),
            new FeatureFilm("Довбуш", "Олесь Санін", 2023, 120, 8.1),
            new FeatureFilm("Земля", "Олександр Довженко", 1930, 75, 8.1),
            new FeatureFilm("Захар Беркут", "Ахтем Сеітаблаєв", 2019, 132, 7.4),
            new Documentary("Документальний світ", "Автор", 2022, 55, 7.5)
    );

    @Test
    void filtersByMinRatingIncludingBoundary() {
        List<Movie> filtered = MovieQueries.filterByMinRating(sample, 8.0);
        assertEquals(4, filtered.size());
        assertTrue(filtered.stream().anyMatch(m -> m.getTitle().equals("Поводир")));
    }

    @Test
    void mapsTitlesInOriginalOrder() {
        List<String> titles = MovieQueries.titles(sample);
        assertEquals(6, titles.size());
        assertEquals("Тіні забутих предків", titles.get(0));
        assertEquals("Документальний світ", titles.get(5));
    }

    @Test
    void groupsAverageRatingByDirector() {
        Map<String, Double> avg = MovieQueries.averageRatingByDirector(sample);
        assertEquals(8.05, avg.get("Олесь Санін"), 1e-6);
        assertEquals(8.2, avg.get("Сергій Параджанов"), 1e-6);
    }

    @Test
    void summarizesMinutesAndMatchesLoop() {
        IntSummaryStatistics stats = MovieQueries.minutesStatistics(sample);
        int loopSum = 0;
        for (Movie m : sample) {
            loopSum += m.getMinutes();
        }
        assertEquals(6, stats.getCount());
        assertEquals(loopSum, stats.getSum());
        assertEquals(55, stats.getMin());
        assertEquals(132, stats.getMax());
    }

    @Test
    void topByRatingUsesSecondaryTitleSortAndLimits() {
        List<Movie> top5 = MovieQueries.topByRating(sample, 5);
        assertEquals(5, top5.size());
        assertEquals("Тіні забутих предків", top5.get(0).getTitle());
        assertEquals("Довбуш", top5.get(1).getTitle());
        assertEquals("Земля", top5.get(2).getTitle());
        assertEquals(List.of(), MovieQueries.topByRating(sample, 0));
        assertEquals(6, MovieQueries.topByRating(sample, 10).size());
        assertThrows(IllegalArgumentException.class, () -> MovieQueries.topByRating(sample, -1));
    }

    @Test
    void findByTitleReturnsOptionalAndHandlesMissing() {
        Optional<Movie> found = MovieQueries.findByTitle(sample, "Довбуш");
        assertTrue(found.isPresent());
        assertEquals("Олесь Санін", found.get().getDirector());
        assertTrue(MovieQueries.findByTitle(sample, "Неіснуючий фільм").isEmpty());
    }

    @Test
    void nestedGroupingByKindAndDirectorWorks() {
        Map<MovieKind, Map<String, Double>> nested = MovieQueries.averageRatingByKindAndDirector(sample);
        assertEquals(8.05, nested.get(MovieKind.FEATURE).get("Олесь Санін"), 1e-6);
        assertEquals(7.5, nested.get(MovieKind.DOCUMENTARY).get("Автор"), 1e-6);
    }

    @Test
    void handlesEmptyInputAndDoesNotMutateSource() {
        assertTrue(MovieQueries.filterByMinRating(List.of(), 8.0).isEmpty());
        assertTrue(MovieQueries.titles(List.of()).isEmpty());
        assertEquals(0, MovieQueries.minutesStatistics(List.of()).getCount());
        assertTrue(MovieQueries.findByTitle(List.of(), "Довбуш").isEmpty());

        List<Movie> mutable = new ArrayList<>(sample);
        List<Movie> before = List.copyOf(mutable);
        MovieQueries.filterByMinRating(mutable, 8.0);
        MovieQueries.titles(mutable);
        MovieQueries.averageRatingByDirector(mutable);
        MovieQueries.minutesStatistics(mutable);
        MovieQueries.topByRating(mutable, 5);
        MovieQueries.findByTitle(mutable, "Довбуш");
        MovieQueries.averageRatingByKindAndDirector(mutable);
        assertEquals(before, mutable);
    }
}