package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MovieTest {

    @Test
    void createsValidFeatureFilmFromCsv() {
        Movie movie = Movie.fromCsv("Тіні забутих предків;Сергій Параджанов;1965;97;8.2");
        assertEquals("Тіні забутих предків", movie.getTitle());
        assertEquals("Сергій Параджанов", movie.getDirector());
        assertEquals(1965, movie.getYear());
        assertEquals(97, movie.getMinutes());
        assertEquals(8.2, movie.getRating(), 1e-6);
        assertEquals(MovieKind.FEATURE, movie.getKind());
    }

    @Test
    void rejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class,
                () -> new FeatureFilm("", "Режисер", 2020, 90, 7.0));
        assertThrows(IllegalArgumentException.class,
                () -> new FeatureFilm("Назва", "Режисер", -2020, 90, 7.0));
        assertThrows(IllegalArgumentException.class,
                () -> new Documentary("Док", "Режисер", 2020, 0, 7.0));
        assertThrows(IllegalArgumentException.class,
                () -> new FeatureFilm("Назва", "Режисер", 2020, 90, Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> new FeatureFilm("Назва", "Режисер", 2020, 90, Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class,
                () -> new FeatureFilm("Назва", "Режисер", 2020, 90, 11.0));
    }

    @Test
    void yearRatingRecordWorks() {
        Movie movie = new FeatureFilm("Довбуш", "Олесь Санін", 2023, 120, 8.1);
        YearRating yr = movie.toYearRating();
        assertEquals(2023, yr.year());
        assertEquals(8.1, yr.rating(), 1e-6);
    }

    @Test
    void polymorphismProducesDifferentRecommendationScores() {
        List<Movie> catalog = List.of(
                new FeatureFilm("Поводир", "Олесь Санін", 2014, 122, 8.0),
                new Documentary("Документальний фільм", "Режисер", 2020, 60, 8.0)
        );
        assertNotEquals(catalog.get(0).recommendationScore(), catalog.get(1).recommendationScore());
        assertEquals(8.8, catalog.get(0).recommendationScore(), 1e-6);
        assertEquals(8.1, catalog.get(1).recommendationScore(), 1e-6);
    }

    @Test
    void equalObjectsHaveOneEntryInHashSet() {
        Set<Movie> unique = new HashSet<>();
        unique.add(new FeatureFilm("Довбуш", "Олесь Санін", 2023, 120, 8.1));
        unique.add(new FeatureFilm("Довбуш", "Олесь Санін", 2023, 120, 8.1));
        unique.add(new Documentary("Довбуш", "Олесь Санін", 2023, 120, 8.1));
        assertEquals(2, unique.size());
    }

    @Test
    void sealedSwitchFormatsCategoryNotes() {
        Movie f = new FeatureFilm("Довбуш", "Олесь Санін", 2023, 120, 8.1);
        Movie d = Movie.fromCsv("Документальний світ;Автор;2022;55;7.5");
        assertTrue(f.formatCategoryNote().contains("художній"));
        assertTrue(d.formatCategoryNote().contains("документальний"));
    }
}