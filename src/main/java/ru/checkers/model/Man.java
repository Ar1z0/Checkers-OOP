package ru.checkers.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Простая шашка. Ходит на клетку вперёд, а бьёт в любую сторону.
 */
public final class Man extends Piece {

    // четыре диагонали: влево-вверх, вправо-вверх, влево-вниз, вправо-вниз
    static final int[][] DIAGONALS = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};

    public Man(Color color) {
        super(color);
    }

    @Override
    public boolean isKing() {
        return false;
    }

    @Override
    public Piece promote() {
        return new King(getColor());
    }

    @Override
    public char symbol() {
        return getColor() == Color.WHITE ? 'w' : 'b';
    }

    @Override
    public List<Move> simpleMoves(Board board, Cell from) {
        List<Move> moves = new ArrayList<>();
        int step = getColor().forwardStep();

        // вперёд всего две диагонали
        for (int side = -1; side <= 1; side += 2) {
            if (!from.canOffset(step, side)) continue;

            Cell to = from.offset(step, side);
            if (board.isEmpty(to)) {
                moves.add(new Move(from, to, List.of(), isPromotionRow(getColor(), to)));
            }
        }
        return moves;
    }

    @Override
    public List<Move> captureSteps(Board board, Cell from) {
        List<Move> moves = new ArrayList<>();

        // а бьёт шашка по всем четырём, включая ход назад
        for (int[] d : DIAGONALS) {
            if (!from.canOffset(2 * d[0], 2 * d[1])) continue;

            Cell victim = from.offset(d[0], d[1]);
            Cell landing = from.offset(2 * d[0], 2 * d[1]);
            if (board.hasEnemy(victim, getColor()) && board.isEmpty(landing)) {
                moves.add(new Move(from, landing, List.of(victim), false));
            }
        }
        return moves;
    }
}
