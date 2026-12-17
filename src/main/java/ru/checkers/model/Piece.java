package ru.checkers.model;

import java.util.List;
import java.util.Objects;

/**
 * Фигура на доске. Общее для простой шашки и дамки — цвет и превращение,
 * а ходы каждая фигура считает сама.
 */
public abstract class Piece {

    private final Color color;

    protected Piece(Color color) {
        this.color = Objects.requireNonNull(color, "Цвет фигуры не может быть null");
    }

    public final Color getColor() {
        return color;
    }

    public abstract boolean isKing();

    /** Простая шашка превращается в дамку, дамка остаётся собой. */
    public abstract Piece promote();

    public abstract char symbol();

    /** Тихие ходы из клетки. */
    public abstract List<Move> simpleMoves(Board board, Cell from);

    /** Взятия ровно в один прыжок, цепочки собирает слой правил. */
    public abstract List<Move> captureSteps(Board board, Cell from);

    /** Последний ряд своего цвета — там шашка становится дамкой. */
    public static boolean isPromotionRow(Color color, Cell cell) {
        return color == Color.WHITE ? cell.row() == 0 : cell.row() == cell.size() - 1;
    }

    @Override
    public String toString() {
        return String.valueOf(symbol());
    }
}
