package ru.checkers.model;

import java.util.Objects;

/**
 * Клетка доски. Строка 0 — верхний ряд, столбец 0 — вертикаль «a».
 * Размер доски хранится в клетке: русские шашки 8×8, международные 10×10.
 */
public final class Cell implements Comparable<Cell> {

    public static final int SIZE = 8;
    public static final int MAX_SIZE = 10;

    private final int row;
    private final int col;
    private final int size;

    public Cell(int row, int col) {
        this(row, col, SIZE);
    }

    public Cell(int row, int col, int size) {
        if (!inside(row, col, size)) {
            throw new IllegalArgumentException("Координаты вне доски: " + row + ", " + col);
        }
        this.row = row;
        this.col = col;
        this.size = size;
    }

    public static boolean inside(int row, int col, int size) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }

    public static boolean inside(int row, int col) {
        return inside(row, col, SIZE);
    }

    public int row() {
        return row;
    }

    public int col() {
        return col;
    }

    public int size() {
        return size;
    }

    public boolean isDark() {
        return (row + col) % 2 == 1;
    }

    public Cell offset(int deltaRow, int deltaCol) {
        return new Cell(row + deltaRow, col + deltaCol, size);
    }

    public boolean canOffset(int deltaRow, int deltaCol) {
        return inside(row + deltaRow, col + deltaCol, size);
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

    @Override
    public String toString() {
        return String.valueOf((char) ('a' + col)) + (size - row);
    }
}
