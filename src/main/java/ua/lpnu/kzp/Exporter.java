package ua.lpnu.kzp;

import java.nio.file.Path;
import java.util.List;

/** Спільний контракт експортера анотованих об'єктів. */
public interface Exporter<T> {
    void export(Path path, Class<T> type, List<? extends T> records) throws DataStorageException;
}
