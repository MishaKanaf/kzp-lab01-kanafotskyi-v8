package ua.lpnu.kzp;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Кешує анотовані @CsvColumn поля класу та його суперкласів у детермінованому порядку. */
final class ExportFieldCache {
    private static final Map<Class<?>, List<Field>> CACHE = new ConcurrentHashMap<>();

    private ExportFieldCache() {
    }

    static List<Field> getFields(Class<?> type) throws DataStorageException {
        List<Field> cached = CACHE.get(type);
        if (cached != null) {
            return cached;
        }
        List<Field> resolved = resolveUncached(type);
        List<Field> existing = CACHE.putIfAbsent(type, resolved); return existing != null ? existing : resolved;
    }

    static List<Field> resolveUncached(Class<?> type) throws DataStorageException {
        List<Field> fields = new ArrayList<>();
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            fields.addAll(Arrays.stream(current.getDeclaredFields())
                    .filter(field -> field.isAnnotationPresent(CsvColumn.class))
                    .toList());
        }
        fields.sort(Comparator.comparing(Field::getName)
                .thenComparing(field -> field.getDeclaringClass().getName()));
        for (Field field : fields) {
            if (!field.trySetAccessible()) {
                throw new DataStorageException("Немає доступу до поля " + field.getName());
            }
        }
        return List.copyOf(fields);
    }
}
