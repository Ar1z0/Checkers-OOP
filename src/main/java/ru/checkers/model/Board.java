package ru.checkers.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * Позиция на доске 8×8 или 10×10. Фигуры лежат в закрытой карте, наружу
 * отдаём только запросы по клетке — менять позицию в обход движка нельзя.
 */
public final class Board {

    private final int side;
    private final NavigableMap<Cell, Piece> pieces = new TreeMap<>();

    public Board() {
        this(8);
    }

    public Board(int side) {
        if (side != 8 && side != 10) {
            throw new IllegalArgumentException("Доска бывает 8 или 10 клеток");
        }
        this.side = side;
    }

    /** Сторона доски: 8 или 10. */
    public int side() {
        return side;
    }

    public boolean inside(int row, int col) {
        return Cell.inside(row, col, side);
    }

    public Cell cell(int row, int col) {
        return new Cell(row, col, side);
    }

    /** Начальная расстановка для доски 8×8. */
    public static Board initial() {
        return initial(8);
    }

    // начальная расстановка: по три ряда шашек на 8×8 и по четыре на 10×10
    public static Board initial(int side) {
        Board board = new Board(side);
        int rows = side / 2 - 1;
        for (int row = 0; row < rows; row++) {
            fillRow(board, row, Color.BLACK);
        }
        for (int row = side - rows; row < side; row++) {
            fillRow(board, row, Color.WHITE);
        }
        return board;
    }

    private static void fillRow(Board board, int row, Color color) {
        for (int col = 0; col < board.side; col++) {
            Cell cell = board.cell(row, col);
            if (cell.isDark()) {
                board.place(cell, new Man(color));
            }
        }
    }

    public Piece get(Cell cell) {
        return pieces.get(cell);
    }

    public boolean isEmpty(Cell cell) {
        return !pieces.containsKey(cell);
    }

    public boolean hasPieceOf(Cell cell, Color color) {
        Piece piece = pieces.get(cell);
        return piece != null && piece.getColor() == color;
    }

    public boolean hasEnemy(Cell cell, Color color) {
        Piece piece = pieces.get(cell);
        return piece != null && piece.getColor() != color;
    }

    public void place(Cell cell, Piece piece) {
        pieces.put(cell, piece);
    }

    public Piece remove(Cell cell) {
        return pieces.remove(cell);
    }

    public Board copy() {
        Board clone = new Board(side);
        clone.pieces.putAll(pieces);
        return clone;
    }

    public List<Cell> occupiedBy(Color color) {
        List<Cell> cells = new ArrayList<>();
        for (Map.Entry<Cell, Piece> entry : pieces.entrySet()) {
            if (entry.getValue().getColor() == color) {
                cells.add(entry.getKey());
            }
        }
        return cells;
    }

    public int count(Color color) {
        int total = 0;
        for (Piece piece : pieces.values()) {
            if (piece.getColor() == color) total++;
        }
        return total;
    }

    /** Число фигур на доске. */
    public int size() {
        return pieces.size();
    }
}
