package ua.lpnu.kzp;

/** Категорія фільму у каталозі. */
public enum MovieKind {
    FEATURE("художній"),
    DOCUMENTARY("документальний");

    private final String label;

    MovieKind(String label) {
        this.label = label;
    }

    /** Повертає текстове подання категорії для звіту. */
    public String label() {
        return label;
    }
}