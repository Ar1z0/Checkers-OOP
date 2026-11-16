package ru.checkers.model;

/**
 * Сторона игры. Белые стартуют снизу и идут вверх, чёрные наоборот.
 */
public enum Color {

    WHITE,
    BLACK;

    /** Противоположная сторона. */
    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    /** Шаг по строке при обычном ходе. */
    public int forwardStep() {
        return this == WHITE ? -1 : 1;
    }
}
