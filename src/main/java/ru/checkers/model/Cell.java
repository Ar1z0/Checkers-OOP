package ru.checkers.model;

import java.util.Objects;

/**
 * Клетка доски. Строка 0 — восьмой ряд (сторона чёрных), столбец 0 — вертикаль «a».
 */
public final class Cell implements Comparable<Cell> {

    public static final int SIZE = 8;

    private final int row;
    private final int col;

    public Cell(int row, int col) {
        if (!inside(row, col)) {
            throw new IllegalArgumentException("Координаты вне доски: " + row + ", " + col);
        }
        this.row = row;
        this.col = col;
    }

    /** Проверка, что координаты вообще существуют. */
    public static boolean inside(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    public int row() {
        return row;
    }

    public int col() {
        return col;
    }

    /** Игра идёт только по тёмным клеткам. */
    public boolean isDark() {
        return (row + col) % 2 == 1;
    }

    /** Сдвиг на диагональ; за доску не выходим. */
    public Cell offset(int deltaRow, int deltaCol) {
        return new Cell(row + deltaRow, col + deltaCol);
    }

    public boolean canOffset(int deltaRow, int deltaCol) {
        return inside(row + deltaRow, col + deltaCol);
    }

    @Override
    public int compareTo(Cell other) {
        int byRow = Integer.compare(row, other.row);
        return byRow != 0 ? byRow : Integer.compare(col, other.col);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cell cell = (Cell) o;
        return row == cell.row && col == cell.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    // печатаем как в шахматах: a1, c3, h8
    @Override
    public String toString() {
        return String.valueOf((char) ('a' + col)) + (SIZE - row);
    }
}
