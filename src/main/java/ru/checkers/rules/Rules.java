package ru.checkers.rules;

import ru.checkers.model.Board;
import ru.checkers.model.Cell;
import ru.checkers.model.Color;
import ru.checkers.model.Move;

import java.util.ArrayList;
import java.util.List;

/**
 * Правила ходов на одном движке. В русских шашках бой берется самый длинный,
 * в международных можно выбрать любой бой, но бить всё равно обязательно.
 */
public final class Rules {

    private final CaptureFinder captureFinder;
    private final RuleVariant variant;

    public Rules() {
        this(RuleVariant.RUSSIAN);
    }

    public Rules(RuleVariant variant) {
        this.variant = variant;
        this.captureFinder = new CaptureFinder(variant);
    }

    public Rules(CaptureFinder captureFinder) {
        this.captureFinder = captureFinder;
        this.variant = RuleVariant.RUSSIAN;
    }

    public RuleVariant variant() {
        return variant;
    }

    /** Что вообще можно сходить в этой позиции. */
    public List<Move> legalMoves(Board board, Color color) {
        List<Move> captures = new ArrayList<>();

        // сначала проверяем все цепочки взятий
        for (Cell cell : board.occupiedBy(color)) {
            captures.addAll(captureFinder.captureChains(board, cell));
        }
        if (!captures.isEmpty()) {
            // правило большинства есть только в русских шашках
            return variant == RuleVariant.RUSSIAN ? longest(captures) : captures;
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
