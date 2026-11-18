package ru.checkers.rules;

import ru.checkers.model.Board;
import ru.checkers.model.Cell;
import ru.checkers.model.Color;
import ru.checkers.model.Move;

import java.util.ArrayList;
import java.util.List;

/**
 * Правила ходов. Бить обязательно, а из нескольких цепочек разрешена только
 * самая длинная — правило большинства из русских шашек.
 */
public final class Rules {

    private final CaptureFinder captureFinder;

    public Rules() {
        this(new CaptureFinder());
    }

    public Rules(CaptureFinder captureFinder) {
        this.captureFinder = captureFinder;
    }

    /** Что вообще можно сходить в этой позиции. */
    public List<Move> legalMoves(Board board, Color color) {
        List<Move> captures = new ArrayList<>();

        // сначала проверяем все цепочки взятий
        for (Cell cell : board.occupiedBy(color)) {
            captures.addAll(captureFinder.captureChains(board, cell));
        }
        if (!captures.isEmpty()) {
            return longest(captures);
        }

        // если бить нечем — обычные ходы
        List<Move> quiet = new ArrayList<>();
        for (Cell cell : board.occupiedBy(color)) {
            quiet.addAll(board.get(cell).simpleMoves(board, cell));
        }
        return quiet;
    }

    public boolean isLegal(Board board, Color color, Move move) {
        return legalMoves(board, color).contains(move);
    }

    // оставляем только цепочки с максимальным числом побитых шашек
    private List<Move> longest(List<Move> moves) {
        int max = 0;
        for (Move move : moves) {
            max = Math.max(max, move.capturedCount());
        }

        List<Move> result = new ArrayList<>();
        for (Move move : moves) {
            if (move.capturedCount() == max) result.add(move);
        }
        return result;
    }
}
