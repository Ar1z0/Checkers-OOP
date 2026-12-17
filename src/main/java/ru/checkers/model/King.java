package ru.checkers.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Дамка. Ходит и бьёт по всей диагонали, встаёт на любое поле за побитой шашкой.
 */
public final class King extends Piece {

    public King(Color color) {
        super(color);
    }

    @Override
    public boolean isKing() {
        return true;
    }

    @Override
    public Piece promote() {
        return this;
    }

    @Override
    public char symbol() {
        return getColor() == Color.WHITE ? 'W' : 'B';
    }

    @Override
    public List<Move> simpleMoves(Board board, Cell from) {
        List<Move> moves = new ArrayList<>();

        // идём по диагонали, пока не упрёмся в фигуру или в край доски
        for (int[] d : Man.DIAGONALS) {
            int row = from.row() + d[0];
            int col = from.col() + d[1];
            while (board.inside(row, col)) {
                Cell to = board.cell(row, col);
                if (!board.isEmpty(to)) break;

                moves.add(new Move(from, to, List.of(), false));
                row += d[0];
                col += d[1];
            }
        }
        return moves;
    }

    @Override
    public List<Move> captureSteps(Board board, Cell from) {
        List<Move> moves = new ArrayList<>();

        for (int[] d : Man.DIAGONALS) {
            Cell victim = findVictim(board, from, d);
            if (victim == null) continue;

            // за побитой шашкой можно встать на любое свободное поле
            int row = victim.row() + d[0];
            int col = victim.col() + d[1];
            while (board.inside(row, col)) {
                Cell landing = board.cell(row, col);
                if (!board.isEmpty(landing)) break;

                moves.add(new Move(from, landing, List.of(victim), false));
                row += d[0];
                col += d[1];
            }
        }
        return moves;
    }

    // первая фигура на диагонали, если она чужая
    private Cell findVictim(Board board, Cell from, int[] d) {
        int row = from.row() + d[0];
        int col = from.col() + d[1];

        while (board.inside(row, col)) {
            Cell cell = board.cell(row, col);
            if (!board.isEmpty(cell)) {
                return board.hasEnemy(cell, getColor()) ? cell : null;
            }
            row += d[0];
            col += d[1];
        }
        return null;
    }
}
