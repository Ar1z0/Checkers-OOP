package ru.checkers.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * Позиция на доске 8x8. Фигуры лежат в закрытой карте, наружу отдаём
 * только запросы по клетке — менять позицию в обход движка нельзя.
 */
public final class Board {

    private final NavigableMap<Cell, Piece> pieces = new TreeMap<>();

    public Board() {
    }

    /** Начальная расстановка: по двенадцать шашек, чёрные сверху. */
    public static Board initial() {
        Board board = new Board();
        for (int row = 0; row < 3; row++) {
            fillRow(board, row, Color.BLACK);
        }
        for (int row = Cell.SIZE - 3; row < Cell.SIZE; row++) {
            fillRow(board, row, Color.WHITE);
        }
        return board;
    }

    private static void fillRow(Board board, int row, Color color) {
        for (int col = 0; col < Cell.SIZE; col++) {
            Cell cell = new Cell(row, col);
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

    /** Копия нужна поиску цепочек: там позиция меняется на каждом прыжке. */
    public Board copy() {
        Board clone = new Board();
        clone.pieces.putAll(pieces);
        return clone;
    }

    /** Порядок обхода фиксирован, поэтому генерация ходов воспроизводима. */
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

    public int size() {
        return pieces.size();
    }
}
