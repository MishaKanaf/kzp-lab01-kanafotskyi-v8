package ua.lpnu.kzp;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** Універсальний рефлексивний CSV-експортер із явним UTF-8. */
public final class CsvExporter<T> implements Exporter<T> {
    @Override
    public void export(Path path, Class<T> type, List<? extends T> records) throws DataStorageException {
        write(path, type, records);
    }

    public static <T> void write(Path path, Class<T> type, List<? extends T> records) throws DataStorageException {
        writeInternal(path, type, records, true);
    }

    static <T> void writeUncached(Path path, Class<T> type, List<? extends T> records) throws DataStorageException {
        writeInternal(path, type, records, false);
    }

    private static <T> void writeInternal(Path path, Class<T> type, List<? extends T> records, boolean useCache)
            throws DataStorageException {
        Objects.requireNonNull(path, "Шлях не може бути null");
        Objects.requireNonNull(type, "Тип не може бути null");
        Objects.requireNonNull(records, "Записи не можуть бути null");

        List<Field> fields = useCache ? ExportFieldCache.getFields(type) : ExportFieldCache.resolveUncached(type);
        if (fields.isEmpty()) {
            throw new DataStorageException("Клас " + type.getSimpleName() + " не має анотованих @CsvColumn полів");
        }

        String header = fields.stream()
                .map(field -> escape(field.getAnnotation(CsvColumn.class).value()))
                .collect(Collectors.joining(","));
        StringBuilder csv = new StringBuilder(header).append(System.lineSeparator());

        for (T record : records) {
            if (record == null) {
                throw new DataStorageException("Список містить null-запис");
            }
            List<String> values = new ArrayList<>();
            for (Field field : fields) {
                try {
                    values.add(escape(field.get(record)));
                } catch (IllegalAccessException e) {
                    throw new DataStorageException("Не вдалося прочитати поле " + field.getName(), e);
                }
            }
            csv.append(String.join(",", values)).append(System.lineSeparator());
        }

        try {
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(path, csv.toString(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE);
        } catch (IOException e) {
            throw new DataStorageException("Не вдалося записати CSV: " + path, e);
        }
    }

    static String escape(Object value) {
        String text = Objects.toString(value, "");
        boolean quoted = text.contains(",") || text.contains("\"") || text.contains("\r") || text.contains("\n");
        return quoted ? "\"" + text.replace("\"", "\"\"") + "\"" : text;
    }
}
