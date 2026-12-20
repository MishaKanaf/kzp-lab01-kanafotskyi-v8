package ua.lpnu.kzp;

/** Незмінна модель одного запису каталогу фільмів (Варіант 8). */
public record Movie(String title, String director, int year, int minutes, double rating) {
}
