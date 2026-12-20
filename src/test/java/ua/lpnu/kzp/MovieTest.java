package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MovieTest {
    @Test
    void fromCsvCreatesValidMovie() {
        Movie movie = Movie.fromCsv("Тіні забутих предків;Сергій Параджанов;1965;97;8.2");
        assertEquals("Тіні забутих предків", movie.getTitle());
        assertEquals(1965, movie.getYear());
        assertEquals(8.2, movie.getRating(), 0.0001);
    }

    @Test
    void constructorRejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> new Movie("", "Режисер", 2020, 100, 7.5));
        assertThrows(IllegalArgumentException.class, () -> new Movie("Фільм", "Режисер", -2020, 90, 7.0));
        assertThrows(IllegalArgumentException.class, () -> new Movie("Фільм", "Режисер", 2020, 90, 15.0));
    }

    @Test
    void yearRatingRecordEquality() {
        assertEquals(new YearRating(1965, 8.2), new YearRating(1965, 8.2));
        assertTrue(new Movie("Довбуш", "Олесь Санін", 2023, 120, 8.1).toString().contains("8.10"));
    }
}
