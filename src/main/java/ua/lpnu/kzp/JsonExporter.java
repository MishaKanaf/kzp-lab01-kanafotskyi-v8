package ua.lpnu.kzp;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Objects;

/** Експортує анотовані @CsvColumn поля об'єктів у JSON (UTF-8). */
public final class JsonExporter<T> implements Exporter<T> {
    @Override
    public void export(Path path, Class<T> type, List<? extends T> records) throws DataStorageException {
        write(path, type, records);
    }

    public static <T> void write(Path path, Class<T> type, List<? extends T> records) throws DataStorageException {
        Objects.requireNonNull(path, "Шлях не може бути null");
        Objects.requireNonNull(type, "Тип не може бути null");
        Objects.requireNonNull(records, "Записи не можуть бути null");

        List<Field> fields = ExportFieldCache.getFields(type);
        if (fields.isEmpty()) {
            throw new DataStorageException("Клас " + type.getSimpleName() + " не має анотованих @CsvColumn полів");
        }

        StringBuilder json = new StringBuilder("[").append(System.lineSeparator());
        for (int i = 0; i < records.size(); i++) {
            T record = records.get(i);
            if (record == null) {
                throw new DataStorageException("Список містить null-запис");
            }
            json.append("  {");
            for (int j = 0; j < fields.size(); j++) {
                Field field = fields.get(j);
                String key = field.getAnnotation(CsvColumn.class).value();
                try {
                    Object value = field.get(record);
                    json.append("\"").append(escapeJson(key)).append("\": ");
                    if (value instanceof Number || value instanceof Boolean) {
                        json.append(value);
                    } else {
                        json.append("\"").append(escapeJson(Objects.toString(value, ""))).append("\"");
                    }
                } catch (IllegalAccessException e) {
                    throw new DataStorageException("Не вдалося прочитати поле " + field.getName(), e);
                }
                if (j + 1 < fields.size()) {
                    json.append(", ");
                }
            }
            json.append("}");
            if (i + 1 < records.size()) {
                json.append(",");
            }
            json.append(System.lineSeparator());
        }
        json.append("]").append(System.lineSeparator());

        try {
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(path, json.toString(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE);
        } catch (IOException e) {
            throw new DataStorageException("Не вдалося записати JSON: " + path, e);
        }
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }
}
