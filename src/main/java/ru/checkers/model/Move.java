package ru.checkers.model;

import java.util.List;
import java.util.Objects;

/**
 * Ход: откуда, куда и кого побили по дороге. Неизменяемый, поэтому годится
 * и для журнала партии, и для сравнения в тестах.
 */
public final class Move {

    private final Cell from;
    private final Cell to;
    private final List<Cell> captured;
    private final boolean promotion;

    public Move(Cell from, Cell to, List<Cell> captured, boolean promotion) {
        this.from = Objects.requireNonNull(from, "Начальная клетка не задана");
        this.to = Objects.requireNonNull(to, "Конечная клетка не задана");
        this.captured = List.copyOf(Objects.requireNonNull(captured, "Список взятий не задан"));

        if (from.equals(to)) {
            throw new IllegalArgumentException("Ход не может начинаться и заканчиваться в одной клетке: " + from);
        }
        this.promotion = promotion;
    }

    public Move(Cell from, Cell to, List<Cell> captured) {
        this(from, to, captured, false);
    }

    public Cell from() {
        return from;
    }

    public Cell to() {
        return to;
    }

    public List<Cell> captured() {
        return captured;
    }

    public boolean isCapture() {
        return !captured.isEmpty();
    }

    public int capturedCount() {
        return captured.size();
    }

    public boolean isPromotion() {
        return promotion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Move move = (Move) o;
        return promotion == move.promotion
                && from.equals(move.from)
                && to.equals(move.to)
                && captured.equals(move.captured);
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to, captured, promotion);
    }

    // в журнале пишем коротко: c3-d4, а взятия помечаем x2
    @Override
    public String toString() {
        String base = from + "-" + to;
        if (isCapture()) {
            base += "x" + captured.size();
        }
        return promotion ? base + "=K" : base;
    }
}
