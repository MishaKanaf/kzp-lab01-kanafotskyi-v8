package ua.lpnu.kzp;

import java.util.List;
import java.util.Locale;

/** Форматує звіт для консолі та файла без залежності від локалі ОС. */
public final class ReportFormatter {
    private ReportFormatter() {
    }

    /**
     * Формує текст звіту за обчисленими показниками та переліком помилок.
     *
     * @param summary показники каталогу
     * @param errors повідомлення про пропущені рядки
     * @return відформатований текст звіту
     */
    public static String format(MovieMetrics.Summary summary, List<String> errors) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT, "Лабораторна робота №1. Варіант 8 (Каталог фільмів)%n"));
        sb.append(String.format(Locale.ROOT, "%-28s %10d%n", "Коректних записів:", summary.validCount()));
        sb.append(String.format(Locale.ROOT, "%-28s %10.2f%n", "Середній рейтинг:", summary.averageRating()));
        sb.append(String.format(Locale.ROOT, "%-28s %10d%n", "Найдовший фільм (хв):", summary.maxMinutes()));
        sb.append(String.format(Locale.ROOT, "%-28s %10d%n", "Найстаріший рік:", summary.oldestYear()));
        sb.append(String.format(Locale.ROOT, "Пропущених рядків: %d%n", errors.size()));
        for (String error : errors) {
            sb.append(String.format(Locale.ROOT, "%s%n", error));
        }
        return sb.toString();
    }
}