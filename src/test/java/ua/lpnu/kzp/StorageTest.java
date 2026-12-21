package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StorageTest {
    @TempDir
    Path tempDir;

    private static class BaseRecord {
        @CsvColumn("база")
        private final String baseField;
        BaseRecord(String baseField) { this.baseField = baseField; }
    }

    private static class ChildRecord extends BaseRecord {
        @CsvColumn("нащадок")
        private final String childField;
        ChildRecord(String baseField, String childField) {
            super(baseField);
            this.childField = childField;
        }
    }

    @Test
    void repositoryIsGenericImmutableAndFindsByPredicate() {
        Repository<MovieRecord> repo = new Repository<>();
        repo.add(new MovieRecord("Тіні забутих предків", "Параджанов", 1965, 97, 8.8));
        repo.add(new MovieRecord("Земля", "Довженко", 1930, 75, 8.2));
        assertEquals(1, repo.find(m -> m.rating() >= 8.5).size());
        assertThrows(UnsupportedOperationException.class, () -> repo.all().clear());
        assertThrows(NullPointerException.class, () -> repo.add(null));
    }

    @Test
    void exportEscapesSpecialCharsAndRoundTripPreservesAllFiveRecords() throws Exception {
        List<MovieRecord> original = List.of(
                new MovieRecord("Тіні забутих предків", "Сергій Параджанов", 1965, 97, 8.8),
                new MovieRecord("Земля", "Олександр Довженко", 1930, 75, 8.2),
                new MovieRecord("Поводир", "Олесь Санін", 2014, 122, 7.6),
                new MovieRecord("Мої думки тихі", "Антоніо Лукіч", 2019, 104, 8.0),
                new MovieRecord("Фільм, \"нічний\"\nпоказ", "Іван Франко", 2026, 110, 9.1)
        );
        Path csvPath = tempDir.resolve("movies.csv");
        CsvExporter.write(csvPath, MovieRecord.class, original);

        String csv = Files.readString(csvPath, StandardCharsets.UTF_8);
        List<List<String>> rows = CsvParser.parseDocument(csv);
        assertEquals("режисер,тривалість,оцінка,назва,рік", String.join(",", rows.get(0)));
        assertEquals(6, rows.size());

        List<MovieRecord> restored = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            restored.add(MovieRecord.fromCsvFields(rows.get(i)));
        }
        assertEquals(original, restored);
        assertTrue(csv.contains("\"Фільм, \"\"нічний\"\"\nпоказ\""));
    }

    @Test
    void handlesEmptyInvalidCsvAndFileErrorCause() throws Exception {
        Path emptyPath = tempDir.resolve("empty.csv");
        CsvExporter.write(emptyPath, MovieRecord.class, List.of());
        assertEquals(List.of(List.of("режисер", "тривалість", "оцінка", "назва", "рік")),
                CsvParser.parseDocument(Files.readString(emptyPath, StandardCharsets.UTF_8)));

        assertThrows(DataStorageException.class, () -> MovieRecord.fromCsv("broken,row"));
        assertThrows(DataStorageException.class, () -> MovieRecord.fromCsv("Dir,100,notNumber,Title,2020"));
        assertThrows(IllegalArgumentException.class, () -> new MovieRecord("", "Dir", 2020, 100, 8.0));
        assertThrows(IllegalArgumentException.class, () -> new MovieRecord("T", "Dir", 2020, 100, Double.NaN));

        Path dir = tempDir.resolve("not-a-file");
        Files.createDirectory(dir);
        DataStorageException ex = assertThrows(DataStorageException.class,
                () -> CsvExporter.write(dir, MovieRecord.class, List.of()));
        assertTrue(ex.getCause() instanceof IOException);
    }

    @Test
    void jsonExporterAndInheritedFieldsWork() throws Exception {
        List<MovieRecord> movies = List.of(
                new MovieRecord("Земля", "Довженко", 1930, 75, 8.2)
        );
        Path jsonPath = tempDir.resolve("movies.json");
        Exporter<MovieRecord> json = new JsonExporter<>();
        json.export(jsonPath, MovieRecord.class, movies);
        String jsonText = Files.readString(jsonPath, StandardCharsets.UTF_8);
        assertTrue(jsonText.contains("\"назва\": \"Земля\""));

        Path inheritedPath = tempDir.resolve("inherited.csv");
        CsvExporter.write(inheritedPath, ChildRecord.class, List.of(new ChildRecord("B1", "C1")));
        String inheritedCsv = Files.readString(inheritedPath, StandardCharsets.UTF_8);
        assertTrue(inheritedCsv.contains("база,нащадок"));
        assertTrue(inheritedCsv.contains("B1,C1"));
    }

    @Test
    void benchmarkReflectionCacheCsvExport() throws Exception {
        List<MovieRecord> records = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            records.add(new MovieRecord("Film " + i, "Director " + (i % 10), 2000 + (i % 25), 90 + (i % 40), 7.5));
        }
        Path uncachedPath = tempDir.resolve("uncached.csv");
        Path cachedPath = tempDir.resolve("cached.csv");

        long t0 = System.nanoTime();
        for (int i = 0; i < 20; i++) {
            CsvExporter.writeUncached(uncachedPath, MovieRecord.class, records);
        }
        long uncachedNs = System.nanoTime() - t0;

        long t1 = System.nanoTime();
        for (int i = 0; i < 20; i++) {
            CsvExporter.write(cachedPath, MovieRecord.class, records);
        }
        long cachedNs = System.nanoTime() - t1;

        System.out.printf("CSV export without cache: %d ns%n", uncachedNs);
        System.out.printf("CSV export with cache: %d ns%n", cachedNs);
        System.out.printf("CSV export cache ratio: %.2fx%n", (double) uncachedNs / Math.max(1, cachedNs));
        assertTrue(Files.exists(cachedPath));
    }
}
